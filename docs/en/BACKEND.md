[English](BACKEND.md) · [Español](../BACKEND.md)

# Backend design

Your own server on a VPS. A new design; it does not replicate any existing server.

## 1. Components

| Component | Purpose | Proposal |
|---|---|---|
| API | accounts, devices, backup profiles, approvals | Ktor (Kotlin) or Node + TypeScript |
| Database | users, devices, partners, requests, events | PostgreSQL |
| Email | alerts and approvals to the partner | Own SMTP or a transactional provider, with SPF, DKIM and DMARC |
| Push | tell the phone that a request was resolved | Firebase Cloud Messaging (FCM) |
| DNS | adult domain filter | AdGuard Home with blocklists |
| Proxy | HTTPS | Caddy or Nginx with automatic certificates |
| Orchestration | deployment | Docker Compose |

## 2. Data model

- `users`: id, email, password hash (argon2), created.
- `devices`: id, user_id, name, FCM token, last connection.
- `partners`: id, user_id, partner's email, status (`pendiente`, `aceptado`, `revocado`), chosen alerts (JSON). Up to 3 live ones per account.
- `requests`: id, device_id, partner_id, action type (which protection is being loosened), detail (JSON), status (`pendiente`, `aprobada`, `rechazada`, `caducada`, `cancelada`), single-use response token, created, expires, resolved.
- `events`: id, user_id, device_id, type (`blocked`, `settings_attempt`, `pin_recovery`, `uninstall_attempt`, `protection_off`, `panic`, `emergency_unlock`, `icon_changed`, `dns_counts`, `urge_report`), detail (JSON), time.
- `backups`: id, user_id, format, encrypted content, created.
- `list_versions` and `list_entries`: published domains, exceptions and words, by version (unsigned).
- `datasets`: view identifiers (`selectors`) and categories (`categories`), versioned.

## 3. API (outline)

Authentication: short-lived JWT and refresh token. Everything over HTTPS.

Account and device
- `POST /auth/register`, `/auth/login`, `/auth/refresh`, `/auth/password/reset`, `/auth/password/reset/confirm`, `/auth/email/verify/resend`
- `GET /me`, `GET /health`
- `PUT /devices/register` (FCM token)
- `DELETE /devices/:id/push-token` (forgets the device's push token; called on sign-out)

Partner
- `POST /partners` `{email}` (invites; sends a confirmation email and responds 201 `{id, email, status: "pendiente"}`). While nobody has accepted there can only be one pending invitation (409 for a different person). With a partner who accepted, adding another needs approval: nothing is created yet, permission is asked from those who already accepted (a `partner_add` request) and it responds 202 `{requestId, status: "pendiente", expiresAt}`; only one pending at a time. When approved, the invitation is sent; if at that moment it can no longer be done (cap, email already invited or no accepted partners), the request is left `cancelada` and nobody is invited. An invitation that is not accepted expires after 7 days; inviting again drops it and frees its slot.
- `GET /partners` (my live partners)
- `GET /partners/confirm?token=` and its `POST` (the partner accepts)
- `DELETE /partners/{id}` (requires approval if there is an active partner)

Approval requests
- `POST /requests` (the phone creates one; the server sends the email)
- `GET /requests/{id}` (status)
- `POST /requests/{id}/cancel`
- `POST /requests/{id}/consume` (spends an approval: it is good only once)
- `GET /r/{token}`: the page the single button in the email leads to; it shows the requested change and the two buttons (approve and reject). A GET never changes anything.
- `GET /r/{token}/approve` and `GET /r/{token}/reject` (direct, single-use links, which still work for emails already sent; they ask for confirmation by POST to prevent an email scanner from approving by accident)

Events and alerts
- `POST /events` (batches; the server decides whether to alert by email according to the partner's preferences)
- The daily report has no route: a server task generates it from `events`.
- `GET /prefs` and `POST /prefs`: page where the partner chooses their alerts.

Data
- `GET /blocklists` (version manifest) and `GET /blocklists?list=&since=` (incremental download)
- `GET /blocklists/{lista}.txt` and `/blocklists/dns-rules.txt`
- `GET /selectors?since=`, `GET /categories?since=`
- `GET /dns/config`
- `POST /backups`, `GET /backups/latest`, `DELETE /backups` (the last 5 of each format are kept and, at most, 10 per account)

## 4. Flow of an approval

1. The user tries to loosen a protection on the phone.
2. The phone creates `POST /requests` with the action type and the detail.
3. The server stores the request (it expires in 48 h), generates a single-use token and sends the partner an email with the detail and a single button, "Review the request" («Revisar la solicitud»).
4. The partner opens the link, sees the page with the change and the two buttons, and presses Approve or Reject (the POST is what decides).
5. The server marks the request and sends a push notification to the phone.
6. The phone queries `GET /requests/{id}`; if it is approved, it applies the action. If the phone is offline, it queries when it is back online.
7. The approved action is applied only once; the server marks the request as consumed.

Security: tokens are random, 128 bits or more, they expire, are stored hashed and are good only once. Limit to 5 requests per user every 24 h (including those to remove or add a partner; requests rejected by validation do not use up the quota) and to 20 per IP per hour on `POST /requests`. Sign-in allows 30 attempts per IP, 10 per email from the same IP and 100 per email in total, each hour. Requesting a password reset allows 10 per IP, 3 per email from the same IP and 10 per email in total, each hour, whether or not the account exists.

## 5. Emails

The queue retries a failing email up to 30 times, with increasing delay (1, 2, 4… up to 60 minutes); anything that has not gone out in 2 days is deleted.

All emails carry an HTML version with the app's design (`src/theme.ts`, the same palette as the app, with dark mode) and plain text as an alternative. The `mail_outbox` queue stores both versions (column `html`, migration 13) and sending sends both. Before migration 13 the queue stored only the text and all emails went out without the design.

Templates in Spanish. Each email says: what happened, on which device, at what time, and a link to stop receiving that type of alert. Sender on your own domain with SPF, DKIM and DMARC configured, or the emails will end up in spam.

Types: partner invitation, unlock request, blocked attempt (grouped every 10 min), attempt to uninstall or to enter settings, protection turned off, panic, emergency unlock, icon change, PIN recovery, app with no signal, daily report.

## 6. DNS

- AdGuard Home on the VPS with DNS over HTTPS (DoH) or DoT, so the phone can send encrypted queries.
- Lists: StevenBlack unified with the porn extension, or similar, plus your own list.
- On the phone: a local `VpnService` that captures only DNS traffic and forwards it to your own resolver. The rest of the traffic is not routed.
- The server can tell the phone which resolver to use (in case the address changes).
- If the phone cannot reach the DNS server, it fails open, so as not to leave it without internet.

## 7. Operation

- Daily PostgreSQL backups.
- Logs without sensitive content: do not store full URLs, only the domain and the reason.
- Environment variables in `.env` outside the repository.
- Minimal monitoring: health check and an alert if email sending fails.

## 8. Additional routes for the full features

See `FUNCIONES_COMPLETAS.md`.

- `GET /categories` and `GET /selectors`: table of app and website categories and of view identifiers per app (B1, A12, section C).
- `POST /reports/wrong-block`: report of a wrong block (B10); the list is reviewed by hand.
- Panic button: there is no `/panic`; it goes as a `panic` event through `POST /events`.
- DNS query history (D8): **it is not on the server**. The phone records which domains it queries and whether they were blocked (30 days, only for the user) and sends the partner, once a day, only the two totals (`POST /events`, type `dns_counts`, label `bloqueadas,permitidas`), which appear in the daily report. The resolver keeps no history. See DECISIONES.
- `GET /sync`, `PUT /sync`, `DELETE /sync`: settings across devices (N4). A single document per account, encrypted on the phone (opaque bytes, up to 256 KB), with a version: `PUT` carries `X-Sync-Base` (the version read, 0 if there is none yet) and `X-Sync-Format`; if another device wrote first it responds 409 with code `sync_conflict` and the phone reads, merges and writes again. The merge (it only adds, never loosens) is done by the phone.
- Streaks (L1, L2): the server has no routes for them.
- Urge report (L7): **there is no `/urges` on the server**. Urges stay on the phone and, if the user allows it, once a week the phone sends a summary (`POST /events`, type `urge_report`, label `total,pasados,cedidos,hora,desencadenante`) that the server validates and adds to the partner's daily report. See DECISIONES.
- `POST /assessments`, `GET /assessments`, `DELETE /assessments`: total score (0 to 40) of the addiction test (L6) and when it was taken; the answers do not leave the phone, the partner sees nothing and only the last 50 are kept. The phone only sends it if the user asks.
- `GET /partners/helping`: the people who chose me as their partner (I3), with how many requests are waiting and whether the relationship is mutual. Only for accounts with a confirmed email. The mutual partner needs no new table: each one invites the other through `POST /partners`. Parental mode (I7) is local: it reuses the partner (see DECISIONES).
- `POST /heartbeat`: periodic heartbeat from the device. If heartbeats are missing for a configurable time (48 h by default), the server alerts the partner that the app was uninstalled or stopped working (H11). It reminds them after a month; after 60 days with no signal it sends no more alerts.
- `POST /recovery/pin-code`: sends the PIN or pattern recovery code to the user's email (H9), with a limit of 3 per day. The code expires after 15 minutes and is checked with `POST /recovery/pin-code/verify`.
