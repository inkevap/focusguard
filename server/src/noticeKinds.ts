/**
 * Todos los avisos que puede recibir el compañero, en un solo sitio: si empiezan encendidos y si llegan del teléfono
 * como evento. Añadir uno es una entrada aquí y su texto en `i18n/`; el resto del código se deriva.
 */
export interface NoticeKind {
  /** Encendido por defecto. */
  on: boolean;
  /** Lo manda el teléfono (`POST /events`); si no, lo genera el servidor. */
  event: boolean;
  /** Minutos mínimos entre dos correos iguales del mismo dispositivo (solo eventos graves). Los raros no esperan. */
  gapMinutes?: number;
  /** Solo cuenta en el informe diario: no avisa por correo cuando llega (es un total del día, sin detalle). */
  quiet?: boolean;
}

export const NOTICE_KINDS = {
  // El resumen de bloqueos es ruidoso: empieza apagado y el compañero lo enciende si quiere.
  blocked: { on: false, event: true },
  settings_attempt: { on: true, event: true, gapMinutes: 10 },
  pin_recovery: { on: true, event: true, gapMinutes: 10 },
  uninstall_attempt: { on: true, event: true, gapMinutes: 10 },
  protection_off: { on: true, event: true, gapMinutes: 10 },
  panic: { on: true, event: true, gapMinutes: 2 },
  emergency_unlock: { on: true, event: true, gapMinutes: 0 },
  icon_changed: { on: true, event: true, gapMinutes: 0 },
  // El teléfono manda cada día cuántas consultas DNS se bloquearon y se permitieron, sin dominios: el detalle solo lo ve el usuario.
  dns_counts: { on: true, event: true, quiet: true },
  // El resumen semanal de impulsos solo sale del teléfono si el usuario lo permite; el compañero puede, además, no querer recibirlo.
  urge_report: { on: true, event: true, quiet: true },
  inactive: { on: true, event: false },
  daily_report: { on: true, event: false },
} as const satisfies Record<string, NoticeKind>;

export type PrefKey = keyof typeof NOTICE_KINDS;
export const PREF_KEYS = Object.keys(NOTICE_KINDS) as PrefKey[];

export type EventType = { [K in PrefKey]: (typeof NOTICE_KINDS)[K]["event"] extends true ? K : never }[PrefKey];
export const EVENT_TYPES = PREF_KEYS.filter((k) => NOTICE_KINDS[k].event) as [EventType, ...EventType[]];

/** ¿Es un aviso que solo entra en el informe diario? */
export const isQuiet = (kind: PrefKey) => (NOTICE_KINDS[kind] as NoticeKind).quiet === true;

/** Minutos mínimos entre dos correos iguales del mismo dispositivo (0 si el tipo no limita). */
export const gapMinutes = (kind: PrefKey) => (NOTICE_KINDS[kind] as NoticeKind).gapMinutes ?? 0;
