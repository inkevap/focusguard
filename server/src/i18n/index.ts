import { en } from "./en.js";
import { es, type Texts } from "./es.js";
import { fr } from "./fr.js";
import { pt } from "./pt.js";

/** Los idiomas de la app. El español es el de las apps que todavía no mandan ninguno. */
export const LANGS = ["es", "en", "pt", "fr"] as const;
export type Lang = (typeof LANGS)[number];

/** Lo que llega de fuera (o de la base) solo vale si es uno de los cuatro; lo demás es `es`. */
export const toLang = (value: unknown): Lang => LANGS.find((l) => l === value) ?? "es";

export const texts: Record<Lang, Texts> = { es, en, pt, fr };

/** Etiqueta para `Intl` de cada idioma. */
const LOCALE: Record<Lang, string> = { es: "es-ES", en: "en-GB", pt: "pt-BR", fr: "fr-FR" };

export const formatDate = (date: Date, lang: Lang) => `${date.toLocaleString(LOCALE[lang], { timeZone: "UTC", dateStyle: "long", timeStyle: "short" })} (UTC)`;

/**
 * Texto de la etiqueta de un evento. Vale un código o la etiqueta en español de una app antigua; cualquier otra cosa (un paquete,
 * un dominio) se deja como está.
 */
export function labelText(label: string, lang: Lang): string {
  const code = Object.hasOwn(es.labels, label) ? label : Object.keys(es.labels).find((k) => es.labels[k] === label);
  return code ? texts[lang].labels[code]! : label;
}

export type SummaryCode = keyof Texts["summaries"];

const PAUSE = new RegExp(`^${es.summaries.strict_pause.replace(/[()]/g, "\\$&").replace("{n}", "(\\d{1,6})")}$`);

/** Resumen de una solicitud en `lang`; `null` si el código no se conoce o falta el dato que lleva. */
export function summaryText(code: string, lang: Lang, params: { minutes?: number | undefined; email?: string } = {}): string | null {
  if (!Object.hasOwn(es.summaries, code)) return null;
  const template = texts[lang].summaries[code as SummaryCode];
  if (template.includes("{n}") && params.minutes === undefined) return null;
  if (template.includes("{email}") && params.email === undefined) return null;
  return template.replace("{n}", () => String(params.minutes)).replace("{email}", () => params.email!);
}

/** Lo que manda una app antigua es el texto en español: se reconoce y se traduce; si no se reconoce, queda como llegó. */
export function translateSummary(summary: string, lang: Lang): string {
  const minutes = PAUSE.exec(summary)?.[1];
  if (minutes !== undefined) return summaryText("strict_pause", lang, { minutes: Number(minutes) })!;
  const code = Object.entries(es.summaries).find(([, text]) => text === summary)?.[0];
  return (code && summaryText(code, lang)) || summary;
}

/** Los errores de la API se lanzan en español; aquí se traducen para quien usa la app en otro idioma. */
export const errorText = (message: string, lang: Lang) => texts[lang].errors[message] ?? message;
