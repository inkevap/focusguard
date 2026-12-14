import type { Db } from "./db.js";
import { HttpError } from "./http.js";
import { toLang, type Lang } from "./i18n/index.js";

export interface UserRow {
  email: string;
  verified: boolean;
  lang: Lang;
}

export async function getUser(db: Db, userId: string): Promise<UserRow> {
  const [row] = await db.query<{ email: string; email_verified_at: Date | null; lang: string }>("SELECT email, email_verified_at, lang FROM users WHERE id = $1", [userId]);
  // Un token de acceso aún válido de una cuenta ya borrada.
  if (!row) throw new HttpError(401, "Sesión no válida");
  return { email: row.email, verified: row.email_verified_at !== null, lang: toLang(row.lang) };
}

/** Idioma de la cuenta; `es` si ya no existe. */
export async function userLang(db: Db, userId: string): Promise<Lang> {
  const [row] = await db.query<{ lang: string }>("SELECT lang FROM users WHERE id = $1", [userId]);
  return toLang(row?.lang);
}

/** Para lo que solo debe hacer quien demostró que el correo es suyo. */
export async function requireVerifiedUser(db: Db, userId: string, message: string): Promise<UserRow> {
  const user = await getUser(db, userId);
  if (!user.verified) throw new HttpError(403, message);
  return user;
}
