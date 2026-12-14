import { readdirSync, readFileSync } from "node:fs";
import { fileURLToPath } from "node:url";
import { afterEach, beforeEach, describe, expect, it } from "vitest";
import { errorText, labelText, LANGS, summaryText, texts, toLang, translateSummary } from "../src/i18n/index.js";
import { digestMail, reportMail } from "../src/mails.js";
import { checkHeartbeats, sendBlockedDigests } from "../src/notices.js";
import { advance, bearer, clearMail, flushMail, form, linkToken, post, putDevice, requestToken, startServer, type TestServer, verifyEmail } from "./helpers.js";

const PASSWORD = "contraseña-larga";

describe("diccionarios", () => {
  it("un idioma desconocido o que no es texto cuenta como español", () => {
    expect(["en", "pt", "fr", "es"].map(toLang)).toEqual(["en", "pt", "fr", "es"]);
    expect(["de", "EN", "en-US", "", 3, null, undefined, {}].map(toLang)).toEqual(Array(8).fill("es"));
  });

  it("todos los idiomas traen las mismas etiquetas y todos los errores que lanza el servidor", () => {
    const src = fileURLToPath(new URL("../src", import.meta.url));
    const code = readdirSync(src, { recursive: true, encoding: "utf8" })
      .filter((f) => f.endsWith(".ts") && !f.startsWith("i18n"))
      .map((f) => readFileSync(`${src}/${f}`, "utf8"))
      .join("\n");
    // Los que van como literal, también los que pasan por `requireVerifiedUser` o una plantilla con el tope de compañeros.
    const thrown = [...code.matchAll(/(?:HttpError\(\d+,\s*|requireVerifiedUser\(db, req\.userId,\s*)(["`])(.+?)\1/g)].map((m) => m[2]!.replace("${MAX_PARTNERS}", "3"));
    expect(thrown.length).toBeGreaterThan(25);
    for (const lang of LANGS.filter((l) => l !== "es")) {
      expect(Object.keys(texts[lang].labels).sort()).toEqual(Object.keys(texts.es.labels).sort());
      for (const message of [...thrown, "Error interno", "Petición no válida"]) expect(errorText(message, lang), `${lang}: ${message}`).not.toBe(message);
    }
  });

  it("los resúmenes en español son los mismos que redacta la app (`Approvals.describe`)", () => {
    const kotlin = readFileSync(new URL("../../app/core-decision/src/main/kotlin/com/focusguard/decision/Approvals.kt", import.meta.url), "utf8");
    const described = [...kotlin.matchAll(/ApprovalSubject\.([A-Z_]+) -> "(.+)"/g)];
    expect(described.length).toBeGreaterThan(35);
    for (const [, subject, text] of described) {
      const code = subject!.toLowerCase();
      expect(summaryText(code, "es", { minutes: 15 }), code).toBe(text!.replace("${pauseMinutes(actionKey)}", "15"));
      expect(translateSummary(text!.replace("${pauseMinutes(actionKey)}", "15"), "en"), code).toBe(summaryText(code, "en", { minutes: 15 }));
    }
  });

  it("las etiquetas antiguas y los códigos dan el mismo texto; un paquete o un dominio no se toca", () => {
    expect(labelText("accesibilidad", "en")).toBe("accessibility");
    expect(labelText("accessibility", "es")).toBe("accesibilidad");
    expect(labelText("guard_uninstall", "fr")).toBe("désinstaller l’application");
    expect(labelText("tiktok.com", "fr")).toBe("tiktok.com");
    expect(labelText("constructor", "en")).toBe("constructor");
  });

  it("los plurales siguen al idioma y en francés el 0 es singular", () => {
    const dns = (lang: "fr" | "es", blocked: number) => reportMail({ to: "c@x.org", user: "Ana", counts: {}, dns: { blocked, allowed: 2 }, prefsUrl: "u", lang }).text;
    expect(dns("fr", 0)).toContain("0 bloquée et 2 autorisées");
    expect(dns("fr", 1)).toContain("1 bloquée et");
    expect(dns("es", 0)).toContain("0 bloqueadas y 2 permitidas");
    const digest = (lang: "en" | "pt", total: number) => digestMail({ to: "c@x.org", user: "Ana", total, top: [["", total]], prefsUrl: "u", lang }).text;
    expect(digest("en", 1)).toContain("blocked 1 time:");
    expect(digest("en", 2)).toContain("blocked 2 times:");
    expect(digest("pt", 2)).toContain("2 vezes");
    expect(digest("en", 2)).toContain("- something blocked: 2");
  });
});

describe("idioma de la cuenta", () => {
  let s: TestServer;
  beforeEach(async () => (s = await startServer()));
  afterEach(() => s.close());

  const langOf = async (email: string) => (await s.deps.db.query<{ lang: string }>("SELECT lang FROM users WHERE email = $1", [email]))[0]!.lang;

  async function account(email: string, lang?: unknown) {
    const res = await post(s, "/auth/register", { email, password: PASSWORD, ...(lang === undefined ? {} : { lang }) });
    expect(res.statusCode).toBe(201);
    return (res.json() as { accessToken: string }).accessToken;
  }

  it("el registro guarda el idioma y ya el primer correo y su página salen en él", async () => {
    await account("bob@example.com", "en");
    const mail = await flushMail(s);
    expect(mail.subject).toBe("Confirm your FocusGuard email");
    expect(mail.html).toContain('<html lang="en">');
    const page = await s.app.inject({ method: "GET", url: `/verify?token=${linkToken(mail.text)}` });
    expect(page.body).toContain('<html lang="en">');
    expect(page.body).toContain("Confirm my email");
    expect((await form(s, "/verify", { token: linkToken(mail.text) })).body).toContain("You can go back to the app.");
  });

  it("sin idioma o con uno desconocido queda en español", async () => {
    await account("ana@example.com");
    await account("cleo@example.com", "de");
    await account("dan@example.com", 7);
    for (const email of ["ana@example.com", "cleo@example.com", "dan@example.com"]) expect(await langOf(email)).toBe("es");
  });

  it("iniciar sesión sin idioma no lo cambia; con él sí, y también `PUT /me/lang`", async () => {
    const token = await account("bob@example.com", "fr");
    await post(s, "/auth/login", { email: "bob@example.com", password: PASSWORD });
    expect(await langOf("bob@example.com")).toBe("fr");
    await post(s, "/auth/login", { email: "bob@example.com", password: PASSWORD, lang: "pt" });
    expect(await langOf("bob@example.com")).toBe("pt");
    expect((await s.app.inject({ method: "PUT", url: "/me/lang", headers: bearer(token), payload: { lang: "en" } })).statusCode).toBe(204);
    expect(await langOf("bob@example.com")).toBe("en");
    expect((await s.app.inject({ method: "PUT", url: "/me/lang", payload: { lang: "en" } })).statusCode).toBe(401);
    await clearMail(s);
    await post(s, "/auth/password/reset", { email: "bob@example.com" });
    const mail = await flushMail(s);
    expect(mail.subject).toBe("Reset your FocusGuard password");
    expect((await s.app.inject({ method: "GET", url: `/reset?token=${linkToken(mail.text)}` })).body).toContain("New password");
  });

  it("los errores que enseña la app salen en su idioma", async () => {
    const token = await account("bob@example.com", "en");
    expect((await post(s, "/partners", { email: "luis@example.com" }, token)).json()).toEqual({ error: "Confirm your email before inviting a partner" });
    expect((await post(s, "/auth/register", { email: "bob@example.com", password: PASSWORD, lang: "fr" })).json()).toEqual({ error: "Cette adresse a déjà un compte" });
    expect((await post(s, "/auth/register", { email: "bob@example.com", password: PASSWORD })).json()).toEqual({ error: "Ese correo ya tiene cuenta" });
  });

  /** Cuenta con correo confirmado, dispositivo y un compañero (el mismo para todas) que aceptó. */
  async function helped(email: string, lang: string) {
    await clearMail(s);
    const token = await account(email, lang);
    await verifyEmail(s);
    const device = ((await putDevice(s, token, { name: "Pixel" })).json() as { deviceId: string }).deviceId;
    await post(s, "/partners", { email: "luis@example.com" }, token);
    const invite = await flushMail(s);
    const link = linkToken(invite.text);
    const invitePage = (await s.app.inject({ method: "GET", url: `/partners/confirm?token=${link}` })).body;
    const acceptedPage = (await form(s, "/partners/confirm", { token: link })).body;
    return { token, device, invite, invitePage, acceptedPage };
  }

  it("un compañero que ayuda a dos personas recibe cada cosa en el idioma de cada una", async () => {
    const bob = await helped("bob@example.com", "en");
    const zoe = await helped("zoe@example.com", "fr");
    expect(bob.invite.subject).toBe("bob@example.com wants you to be their partner on FocusGuard");
    expect(bob.invitePage).toContain('<html lang="en">');
    expect(bob.acceptedPage).toContain("You are now an accountability partner");
    expect(zoe.invite.subject).toBe("zoe@example.com veut que tu sois son partenaire sur FocusGuard");
    expect(zoe.invitePage).toContain("Accepter");

    // Una app antigua manda el resumen en español; la nueva, además, su código.
    const ask = async (who: typeof bob, payload: object) => {
      await clearMail(s);
      expect((await post(s, "/requests", { deviceId: who.device, actionType: 1, ...payload }, who.token)).statusCode).toBe(201);
      return flushMail(s);
    };
    const old = await ask(bob, { summary: "Pausar el modo estricto 15 minutos (se salta tus reglas durante ese tiempo)" });
    expect(old.subject).toBe("bob@example.com is asking for your approval on FocusGuard");
    expect(old.text).toContain("Pause strict mode for 15 min");
    const coded = await ask(zoe, { summary: "Apagar un perfil", summaryCode: "profile_off" });
    expect(coded.text).toContain("Désactiver un profil");
    expect(coded.text).not.toContain("Apagar un perfil");
    const paused = await ask(zoe, { summary: "x", summaryCode: "strict_pause", summaryMinutes: 30 });
    expect(paused.text).toContain("pendant 30 min");
    const unknown = await ask(zoe, { summary: "Algo <nuevo>", summaryCode: "de_una_app_futura" });
    expect(unknown.text).toContain("Algo <nuevo>");
    expect(unknown.html).toContain("Algo &lt;nuevo&gt;");

    const page = (await s.app.inject({ method: "GET", url: `/r/${requestToken(coded.text)}` })).body;
    expect(page).toContain('<html lang="fr">');
    expect(page).toContain("Approuver le changement");
    expect(page).toContain("Désactiver un profil");
    expect((await form(s, `/r/${requestToken(old.text)}/approve`, {})).body).toContain("You approved the change.");

    await clearMail(s);
    await post(s, "/events", { deviceId: zoe.device, events: [{ type: "protection_off", label: "accessibility" }] }, zoe.token);
    const notice = await flushMail(s);
    expect(notice.subject).toBe("zoe@example.com a désactivé une protection");
    expect(notice.text).toContain("Détail : accessibilité");
    const prefs = (await s.app.inject({ method: "GET", url: `/prefs?token=${/prefs\?token=([\w-]+)/.exec(notice.text)![1]}` })).body;
    expect(prefs).toContain('<html lang="fr">');
    expect(prefs).toContain("Rapport quotidien");

    await clearMail(s);
    await post(s, "/events", { deviceId: bob.device, events: [{ type: "uninstall_attempt", label: "desinstalar la app" }] }, bob.token);
    expect((await flushMail(s)).text).toContain("Detail: uninstall the app");

    await clearMail(s);
    advance(s, 49 * 3_600_000);
    await checkHeartbeats(s.deps);
    await sendBlockedDigests(s.deps);
    await flushMail(s);
    expect(s.mailer.outbox.map((m) => m.subject).sort()).toEqual(["FocusGuard de zoe@example.com ne donne plus de nouvelles", "FocusGuard for bob@example.com stopped reporting"]);
  });
});
