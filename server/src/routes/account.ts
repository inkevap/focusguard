import type { FastifyInstance } from "fastify";
import { z } from "zod";
import { DAY, escapeHtml, htmlRoute, HttpError, invalidLink, limit, parse, schemas, sendPage, throttleAct, throttleView, type Deps } from "../http.js";
import { texts, toLang } from "../i18n/index.js";
import { enqueueMail } from "../mailqueue.js";
import { verifyEmailMail } from "../mails.js";
import { consumeToken, issueToken, peekToken } from "../tokens.js";
import { getUser, userLang } from "../users.js";

const VERIFY_TTL_MS = 7 * DAY;
const langBody = z.object({ lang: z.unknown() });

/** Datos de la cuenta y confirmación del correo. */
export function accountRoutes(app: FastifyInstance, deps: Deps) {
  const { db } = deps;

  app.get("/me", async (req) => {
    const user = await getUser(db, req.userId);
    return { email: user.email, emailVerified: user.verified };
  });

  /** La app lo manda cuando cambia el idioma en que se ve. */
  app.put("/me/lang", async (req, reply) => {
    const { lang } = parse(langBody, req.body);
    limit(deps, `lang:${req.userId}`, 100, DAY);
    await db.query("UPDATE users SET lang = $2 WHERE id = $1", [req.userId, toLang(lang)]);
    return reply.code(204).send();
  });

  app.post("/auth/email/verify/resend", async (req, reply) => {
    limit(deps, `verify-resend:${req.userId}`, 3, DAY);
    const user = await getUser(db, req.userId);
    if (user.verified) throw new HttpError(409, "Tu correo ya está confirmado");
    const now = deps.now();
    await db.tx(async (tx) => {
      const token = await issueToken(tx, "email_verify", req.userId, VERIFY_TTL_MS, now);
      await enqueueMail(tx, verifyEmailMail(deps.config, user.email, token, user.lang), now);
    });
    return reply.code(202).send({ ok: true });
  });
}

/** Páginas públicas del enlace del correo. El GET solo muestra; confirma el POST. */
export function verifyPages(app: FastifyInstance, deps: Deps) {
  const { db } = deps;
  app.get("/verify", htmlRoute, async (req, reply) => {
    throttleView(deps, req.ip);
    const { token } = parse(schemas.tokenObject, req.query);
    const owner = await peekToken(db, "email_verify", token, deps.now());
    if (!owner) return invalidLink(reply, texts.es.page.expiredLink);
    const lang = await userLang(db, owner.userId);
    const page = texts[lang].page;
    return sendPage(
      reply,
      200,
      page.verifyTitle,
      `<form method="post" action="/verify"><input type="hidden" name="token" value="${escapeHtml(token)}"><button type="submit">${escapeHtml(page.verifyButton)}</button></form>`,
      lang,
    );
  });

  app.post("/verify", htmlRoute, async (req, reply) => {
    throttleAct(deps, req.ip);
    const { token } = parse(schemas.tokenObject, req.body);
    const now = deps.now();
    const userId = await db.tx(async (tx) => {
      const owner = await consumeToken(tx, "email_verify", token, now);
      if (!owner) return null;
      await tx.query("UPDATE users SET email_verified_at = $2 WHERE id = $1 AND email_verified_at IS NULL", [owner.userId, now]);
      return owner.userId;
    });
    if (!userId) return invalidLink(reply, texts.es.page.expiredLink);
    const lang = await userLang(db, userId);
    const page = texts[lang].page;
    return sendPage(reply, 200, page.verifiedTitle, `<p>${page.verified}</p>`, lang);
  });
}
