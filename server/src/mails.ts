import type { Config } from "./config.js";
import { formatDate, labelText, texts, type Lang } from "./i18n/index.js";
import type { Mail } from "./mailer.js";
import { renderEmail, type EmailDoc } from "./theme.js";
import type { UrgeSummary } from "./notices.js";
import { EVENT_TYPES, isQuiet, type EventType, type PrefKey } from "./noticeKinds.js";

/** El mismo correo con su versión HTML; el texto no cambia. */
const withHtml = (mail: Omit<Mail, "html">, doc: EmailDoc): Mail => ({ ...mail, html: renderEmail(doc) });

export const resetMail = (c: Config, to: string, token: string, lang: Lang = "es"): Mail => {
  const url = `${c.PUBLIC_URL}/reset?token=${token}`;
  const t = texts[lang].mail.reset;
  return withHtml(
    { to, subject: t.subject, text: t.text(url) },
    { lang, title: t.title, preheader: t.preheader, paragraphs: [t.body], buttons: [{ label: t.button, url }], fine: t.ignore },
  );
};

export const verifyEmailMail = (c: Config, to: string, token: string, lang: Lang = "es"): Mail => {
  const url = `${c.PUBLIC_URL}/verify?token=${token}`;
  const t = texts[lang].mail.verify;
  return withHtml(
    { to, subject: t.subject, text: t.text(url) },
    { lang, title: t.title, preheader: t.preheader, paragraphs: [t.body], buttons: [{ label: t.button, url }], fine: t.ignore },
  );
};

/** `lang` es el de quien invita. */
export const partnerInviteMail = (c: Config, to: string, inviter: string, token: string, lang: Lang = "es"): Mail => {
  const url = `${c.PUBLIC_URL}/partners/confirm?token=${token}`;
  const t = texts[lang].mail.invite;
  return withHtml(
    { to, subject: t.subject(inviter), text: `${t.intro(inviter)}\n\n${t.explain}\n\n${t.howTo(url)}\n\n${t.ignore}` },
    {
      lang,
      title: t.title(inviter),
      preheader: t.preheader,
      paragraphs: [t.intro(inviter), t.explain],
      buttons: [{ label: t.button, url }],
      fine: `${t.validity} ${t.ignore}`,
    },
  );
};

export const requestMail = (c: Config, p: { to: string; user: string; device: string; summary: string; expiresAt: Date; token: string; lang?: Lang }): Mail => {
  // Un solo enlace a la página donde están los dos botones: así en el correo no hay un «Aprobar» a un toque de distancia.
  const url = `${c.PUBLIC_URL}/r/${p.token}`;
  const lang = p.lang ?? "es";
  const t = texts[lang].mail.request;
  const wants = t.wants(p.user, p.device);
  const expires = `${t.expires(formatDate(p.expiresAt, lang))} ${t.doubt(p.user)}`;
  return withHtml(
    { to: p.to, subject: t.subject(p.user), text: `${wants}\n\n${p.summary}\n\n${t.howTo(url)}\n\n${expires}` },
    {
      lang,
      title: t.title(p.user),
      preheader: p.summary,
      paragraphs: [wants, p.summary],
      buttons: [{ label: t.button, url, kind: "primary" }],
      fine: `${t.pageHint} ${expires}`,
    },
  );
};

const footer = (prefsUrl: string, lang: Lang) => `\n\n—\n${texts[lang].mail.footer.text(prefsUrl)}`;

const about = (user: string, kind: PrefKey, lang: Lang) => `${user} ${texts[lang].notices[kind].text}`;

export const noticeMail = (p: { to: string; user: string; device: string; type: EventType; at: Date; label: string; prefsUrl: string; lang?: Lang }): Mail => {
  const lang = p.lang ?? "es";
  const t = texts[lang].mail.notice;
  const subject = about(p.user, p.type, lang);
  const what = t.onDevice(subject, p.device);
  const time = t.time(formatDate(p.at, lang));
  const detail = p.label ? t.detail(labelText(p.label, lang)) : "";
  return withHtml(
    { to: p.to, subject, text: `${what}\n\n${time}${detail && `\n${detail}`}\n\n${t.support}${footer(p.prefsUrl, lang)}` },
    { lang, title: subject, paragraphs: [what, `${time}${detail && `. ${detail}`}`, t.support], prefsUrl: p.prefsUrl },
  );
};

/** En `top`, una etiqueta vacía es un bloqueo sin nombre. */
export const digestMail = (p: { to: string; user: string; total: number; top: Array<[string, number]>; prefsUrl: string; lang?: Lang }): Mail => {
  const lang = p.lang ?? "es";
  const t = texts[lang].mail.digest;
  const intro = t.intro(p.user, p.total);
  const items = p.top.map(([label, n]) => `${label ? labelText(label, lang) : t.blocked}: ${n}`);
  return withHtml(
    { to: p.to, subject: t.subject(p.user, p.total), text: `${intro}\n\n${items.map((i) => `- ${i}`).join("\n")}${footer(p.prefsUrl, lang)}` },
    { lang, title: t.title(p.user), paragraphs: [intro], list: items, prefsUrl: p.prefsUrl },
  );
};

export const inactiveMail = (p: { to: string; user: string; device: string; lastSeen: Date; prefsUrl: string; lang?: Lang }): Mail => {
  const lang = p.lang ?? "es";
  const t = texts[lang].mail.inactive;
  const subject = t.subject(p.user);
  const body = t.body(p.device, p.user, formatDate(p.lastSeen, lang));
  return withHtml({ to: p.to, subject, text: `${body}${footer(p.prefsUrl, lang)}` }, { lang, title: subject, paragraphs: [body], prefsUrl: p.prefsUrl });
};

export const reportMail = (p: { to: string; user: string; counts: Record<string, number>; dns?: { blocked: number; allowed: number } | null; urges?: UrgeSummary | null; prefsUrl: string; lang?: Lang }): Mail => {
  const lang = p.lang ?? "es";
  const t = texts[lang].mail.report;
  const lines = EVENT_TYPES.filter((type) => p.counts[type] && !isQuiet(type)).map((type) => `${about(p.user, type, lang)}: ${p.counts[type]}`);
  if (p.urges) {
    const u = p.urges;
    const extra = [
      u.peakHour === null ? "" : ` ${t.peak(`${String(u.peakHour).padStart(2, "0")}:00`)}`,
      u.trigger === null ? "" : ` ${t.trigger(texts[lang].triggers[u.trigger])}`,
    ].join("");
    lines.push(`${t.urges(u.total, u.passed, u.gaveIn)}${extra} ${t.shared(p.user)}`);
  }
  if (p.dns) lines.push(t.dns(p.dns.blocked, p.dns.allowed, p.user));
  const subject = t.subject(p.user);
  const summary = t.summary(p.user);
  return withHtml(
    { to: p.to, subject, text: `${summary}\n\n${lines.length ? lines.map((l) => `- ${l}`).join("\n") : t.none}${footer(p.prefsUrl, lang)}` },
    { lang, title: subject, paragraphs: [summary, ...(lines.length ? [] : [t.none])], list: lines, prefsUrl: p.prefsUrl },
  );
};

export const pinRecoveryMail = (to: string, code: string, validMinutes: number, lang: Lang = "es"): Mail => {
  const t = texts[lang].mail.pin;
  const body = t.code(code, validMinutes);
  return withHtml({ to, subject: t.subject, text: `${body} ${t.ignore}` }, { lang, title: t.title, paragraphs: [body], fine: t.ignore });
};
