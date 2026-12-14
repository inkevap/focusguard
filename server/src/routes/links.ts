import type { FastifyInstance } from "fastify";
import { z } from "zod";
import { effectiveStatus, resolveRequest, type RequestStatus } from "../approvals.js";
import { escapeHtml, htmlRoute, invalidLink, parse, schemas, sendPage, throttleAct, throttleView, type Deps } from "../http.js";
import { texts, toLang } from "../i18n/index.js";
import { consumeToken, peekToken } from "../tokens.js";
import { userLang } from "../users.js";

const decisionParams = z.object({ token: schemas.token, decision: z.enum(["approve", "reject"]) });

/** Qué textos usa cada respuesta. */
const decisions = {
  approve: { title: "approveTitle", button: "approveButton", done: "approved" },
  reject: { title: "rejectTitle", button: "rejectButton", done: "rejected" },
} as const;

const confirmForm = (action: string, button: string, fields = "", kind = "") =>
  `<form method="post" action="${escapeHtml(action)}">${fields}<button type="submit"${kind ? ` class="${kind}"` : ""}>${escapeHtml(button)}</button></form>`;

/**
 * Páginas que abren el compañero desde el correo. Un GET nunca cambia nada: muestra los datos y un botón que envía por POST,
 * para que un escáner de enlaces del correo no apruebe sin querer.
 */
export function linkPages(app: FastifyInstance, deps: Deps) {
  const { db } = deps;

  type RequestRow = { summary: string; status: RequestStatus; expires_at: Date; email: string; lang: string; device: string | null };
  const requestInfo = async (requestId: string) =>
    (
      await db.query<RequestRow>(
        `SELECT r.summary, r.status, r.expires_at, u.email, u.lang, d.name AS device
           FROM requests r JOIN users u ON u.id = r.user_id LEFT JOIN devices d ON d.id = r.device_id WHERE r.id = $1`,
        [requestId],
      )
    )[0];
  // La página sale en el idioma de quien pide: cada enlace es de una sola persona, aunque el compañero ayude a varias.
  const requestSummary = (row: RequestRow) => {
    const page = texts[toLang(row.lang)].page;
    return `<p>${page.wantsChange(`<strong>${escapeHtml(row.email)}</strong>`, escapeHtml(row.device ?? page.theirAccount))}</p><blockquote>${escapeHtml(row.summary)}</blockquote>`;
  };

  // ---- Invitación de compañero ----
  app.get("/partners/confirm", htmlRoute, async (req, reply) => {
    throttleView(deps, req.ip);
    const { token } = parse(schemas.tokenObject, req.query);
    const owner = await peekToken(db, "partner_confirm", token, deps.now());
    if (!owner) return invalidLink(reply);
    const [row] = await db.query<{ email: string; lang: string }>("SELECT email, lang FROM users WHERE id = $1", [owner.userId]);
    const lang = toLang(row!.lang);
    const page = texts[lang].page;
    return sendPage(
      reply,
      200,
      page.inviteTitle,
      `<p>${page.inviteAsks(`<strong>${escapeHtml(row!.email)}</strong>`)}</p>` +
        `<p>${page.inviteExplain}</p>` +
        confirmForm("/partners/confirm", page.accept, `<input type="hidden" name="token" value="${escapeHtml(token)}">`),
      lang,
    );
  });

  app.post("/partners/confirm", htmlRoute, async (req, reply) => {
    throttleAct(deps, req.ip);
    const { token } = parse(schemas.tokenObject, req.body);
    const now = deps.now();
    const userId = await db.tx(async (tx) => {
      const owner = await consumeToken(tx, "partner_confirm", token, now);
      if (!owner?.subjectId) return null;
      const rows = await tx.query("UPDATE partners SET status = 'aceptado', confirmed_at = $2 WHERE id = $1 AND status = 'pendiente' RETURNING id", [owner.subjectId, now]);
      return rows[0] ? owner.userId : null;
    });
    if (!userId) return invalidLink(reply);
    await deps.push.notifyUser(userId, { type: "partner_confirmed" });
    const lang = await userLang(db, userId);
    return sendPage(reply, 200, texts[lang].page.done, `<p>${texts[lang].page.accepted}</p>`, lang);
  });

  // ---- Respuesta a una solicitud ----
  // La página a la que lleva el correo: el cambio pedido y los dos botones. Un GET no cambia nada.
  app.get("/r/:token", htmlRoute, async (req, reply) => {
    throttleView(deps, req.ip);
    const { token } = parse(schemas.tokenObject, req.params);
    const now = deps.now();
    const owner = await peekToken(db, "request_respond", token, now);
    if (!owner?.subjectId) return invalidLink(reply);
    const row = await requestInfo(owner.subjectId);
    if (!row || effectiveStatus(row, now) !== "pendiente") return invalidLink(reply);
    const base = `/r/${encodeURIComponent(token)}`;
    const lang = toLang(row.lang);
    const page = texts[lang].page;
    return sendPage(
      reply,
      200,
      page.requestTitle,
      requestSummary(row) +
        confirmForm(`${base}/approve`, page.approveButton) +
        confirmForm(`${base}/reject`, page.rejectButton, "", "secondary") +
        `<p class="muted">${escapeHtml(texts[lang].mail.request.doubt(row.email))}</p>`,
      lang,
    );
  });

  app.get("/r/:token/:decision", htmlRoute, async (req, reply) => {
    throttleView(deps, req.ip);
    const { token, decision } = parse(decisionParams, req.params);
    const now = deps.now();
    const owner = await peekToken(db, "request_respond", token, now);
    if (!owner?.subjectId) return invalidLink(reply);
    const row = await requestInfo(owner.subjectId);
    if (!row || effectiveStatus(row, now) !== "pendiente") return invalidLink(reply);
    const lang = toLang(row.lang);
    const page = texts[lang].page;
    return sendPage(
      reply,
      200,
      page[decisions[decision].title],
      requestSummary(row) +
        confirmForm(`/r/${encodeURIComponent(token)}/${decision}`, page[decisions[decision].button], "", decision === "reject" ? "secondary" : ""),
      lang,
    );
  });

  app.post("/r/:token/:decision", htmlRoute, async (req, reply) => {
    throttleAct(deps, req.ip);
    const { token, decision } = parse(decisionParams, req.params);
    const outcome = await db.tx((tx) => resolveRequest(deps, tx, token, decision));
    if (!outcome) return invalidLink(reply);
    // A la vez: con el push caído, en fila se sumaría una espera por cada solicitud.
    await Promise.all(outcome.requestIds.map((requestId) => deps.push.notifyUser(outcome.userId, { type: "request_resolved", requestId })));
    const lang = await userLang(db, outcome.userId);
    const page = texts[lang].page;
    const done = outcome.applied ? page[decisions[decision].done] : page.notApplied;
    return sendPage(reply, 200, page.sentTitle, `<p>${done} ${page.canClose}</p>`, lang);
  });
}
