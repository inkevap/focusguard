[English](CORRECCIONES.md) · [Español](../CORRECCIONES.md)

# Fixes and improvements pending after the test session

Things that were found or requested while testing FocusGuard 0.2.0 on a real phone (Motorola edge 40 neo, Android 15) against the deployed server (2026-10-28). **Nothing is fixed until the test session ends**; then each point is done in its own branch (`claude/<tema>`), with tests, `/simplify`, `/code-review` and, where applicable, `/security-review`.

Status of each point: `pendiente` (untouched). New findings from the test session are added at the end.

---

## Status of each point (2026-10-28, updated on closing points 14 to 18)

The branches are stacked: they are merged in order, from #7 to #19. "Done" means implemented with automated tests; **none has been tested on the phone yet** (install `focusguard-0.5.0.apk`, which includes all of them and the personal templates; it is not shared) and `/simplify`, `/code-review` and `/security-review` have not been run.

| Point | Status | Where |
|---|---|---|
| 1. The block window does not close on its own | Done | PR #7 `claude/pantalla-bloqueo` |
| 2. Emails and pages in the app's style, with buttons | Done (single palette `data/theme/tokens.json`; **0.6.0**: the HTML was not arriving through the send queue and this was fixed, and the request email carries a single button to the page with approve and reject; still to be seen in real email clients) | PR #11 `claude/correos-y-paginas` |
| 3. Notification when the partner accepts | Done | PR #8 `claude/notificaciones` |
| 4. Apply what was approved on its own | Done; **requires `/security-review`** | PR #10 `claude/aplicar-aprobado` |
| 5. See and cancel pending ones clearly | Done | PR #13 `claude/aprobaciones-visibles` |
| 6. Which profiles are blocking | Done | PR #7 |
| 7. Browser loop on pressing "Back" («Volver») | Done (not tested in real browsers) | PR #7 |
| 8. Adult content by default | Done | PR #9 `claude/adulto-por-defecto` |
| 9. Modern time selectors | **Almost done**: slider, "− +", days in circles, time picker, 24 h bar and Pomodoro with presets; still missing: dragging the bar, "Duplicate from another day" («Duplicar de otro día») and the usage limit field | PR #16 `claude/selectores-de-tiempo` |
| 10. Strict mode can be turned off with the partner | Done; **requires `/security-review`** (the only request that is applied with strict mode active) | PR #14 `claude/modo-estricto-companero` |
| 11. More complete first-time wizard | **Almost done**: 9 steps, back, skip and repeat from Settings; the partner and strict mode steps only inform and the test does not open a real app | PR #17 `claude/asistente-y-ayuda` |
| 12. Help section | **Almost done**: 20 cards with search, "?" on two screens and the Timer vs Help me card; minor cards are missing, and generating them from a common source with the catalogue | PR #17 |
| 13. Profile by categories fills in apps and websites | **Almost done**: installed apps and websites are added and the category stays active; manual exclusions are missing, and apps installed later appearing in the list | PR #15 `claude/categorias-rellenan-perfil` |
| 14–16. Templates (generic and personal) by default | **Almost done**: 11 generic ones in the repo and personal ones in `app/personal/plantillas.json` (outside git), creatable from Home; still missing "Suggestions from your usage" («Sugerencias a partir de tu uso») and cross-checking the personal package names against the phone | PR #18 `claude/plantillas` |
| 17. Manga within adult content | Done (4 domains checked) | PR #9 |
| 18. Anti-uninstall | **Partial**: administrator essential (#12) and its deactivation screen closes unless there is an approved permission (#19); **0.6.0**: with a linked partner, requesting that permission is always approved by them by email, with the Approvals wait before sending if there is one; the partner notices already existed; still missing: the barriers for Play Store and third-party installers and reinstalling while recovering the protection | PR #12 `claude/anti-desinstalacion`, PR #19 `claude/anti-desinstalacion-2` |
| Finding K1: Statistics without blocks | Done by deduction from the code; **to be confirmed on the phone** | PR #7 |

## 1. The block window must not close on its own

**What is seen.** On opening a blocked app (Instagram) "Blocked… Instagram is blocked right now by one of your profiles" («Bloqueado… Instagram está bloqueada ahora mismo por uno de tus perfiles») appears, with "Back" («Volver») and "Emergency unlock" («Desbloqueo de emergencia»). After a few seconds the window disappears on its own and the home screen remains.

**Cause (in the code).** `FocusAccessibilityService`:
- `OVERLAY_TIMEOUT_MS = 3_000L` (line ~846): when the overlay is shown, `removeOverlayRunnable` is scheduled, which removes it after 3 s.
- In addition, `block()` presses `GLOBAL_ACTION_HOME` as soon as it blocks, and in browsers it repeats "Back" and returns to home.

**What is wanted.** The window stays until the user presses "Back" («Volver») (or the emergency unlock), with no timer.

**Proposal.**
- Remove the timer-based closing, or leave it only as a safeguard when the blocked app is no longer in the foreground (so as not to leave an orphan overlay if the service misses the event).
- Check that the overlay does not cover or block the system (status bar, calls): it is already `TYPE_ACCESSIBILITY_OVERLAY`, which allows it.
- Check in `ESPECIFICACION.md` and `FUNCIONES_COMPLETAS.md` whether the 3 s are a design decision; if they are, note the change in `DECISIONES.md`.

**How to verify it.** Open a blocked app with `adb shell monkey -p <paquete> -c android.intent.category.LAUNCHER 1`, wait 30 s and check with a screenshot and `dumpsys window | grep mCurrentFocus` that the window is still there. Also try rotating the screen, locking/unlocking the phone and the recents button.

---

## 2. Server emails and pages with the app's theme and palette, following the app

**What is seen.** The emails are plain text only (`server/src/mails.ts`) and the accept, confirm and reset pages are minimal HTML with a one-line style sheet (`page()` in `server/src/http.ts`): system font, no colours or branding.

**What is wanted.**
0. **In the approve or reject emails (and in the partner invitation, the email confirmation and the reset) the links look like buttons**, not like a bare URL: "Approve" («Aprobar») and "Reject" («Rechazar») are buttons in the email itself that lead to the page, and that page also has the app's style. (Today `requestMail` only puts `Aprobar: <url>` and `Rechazar: <url>` as text.)
1. Emails and pages with the same theme as the app: "Guard" («Guardia») palette (teal `#0B6E6A`, ember amber for notices, coral for danger), light and dark, the app's typography and rounded corners.
2. That **if the app's style or palette changes, it changes in the email and the page too**, without having to remember to touch two places.

**Source of truth today.** `app/src/main/java/com/focusguard/ui/theme/Theme.kt`: two Material 3 `ColorScheme`s (`Light`, `Dark`), plus `BrandColors` (brand gradient), shapes and typography.

**Design proposal.**
- A single design token file in the repository, for example `data/theme/tokens.json`, with the light and dark colours (`primary`, `onPrimary`, `background`, `surface`, `error`, `tertiary`…), the brand gradient, the corner radius and the font stack.
- **The app** reads it at build time: a Gradle task generates `ThemeTokens.kt` and `Theme.kt` stops repeating values by hand.
- **The server** reads it at build time (the `Dockerfile` already copies `data/seed`): a `theme.ts` module generates the style sheet for the pages and the inline styles for the emails from the same JSON.
- **Consistency test** on both sides that fails if the colours in `Theme.kt` and those in the JSON differ, so that nobody retouches them separately.
- The pages use `prefers-color-scheme` for light/dark.
- The emails are HTML with **inline** styles and tables (email clients do not accept CSS variables or external sheets), with a **text version** as an alternative (Resend sends `html` and `text`), the logo as an image hosted on the server itself or inline (SVG is not reliable in email), and at least AA contrast. Dark mode in email only where the client respects it.
- A single layout template shared between emails (brand header, card, main button, footer with the link to preferences) and pages, so that a style change touches a single place.

**Things to bear in mind.**
- Today `Mail` only has `text`; `html` has to be added in `server/src/mailer.ts` (nodemailer supports it) and in the tests (`MemoryMailer`).
- The buttons point to the same URLs as today (`/r/:token/approve`, `/r/:token/reject`, `/partners/confirm`, `/verify`, `/reset`): do not change routes or tokens. Each button must be an `<a>` styled as a button (filled with `bgcolor` on the table cell, so that Outlook respects it) and, underneath, the same link as text in case the client does not paint buttons; "Approve" («Aprobar») in the primary colour and "Reject" («Rechazar») in a secondary or danger style, with space between them so as not to press the wrong one.
- Affected pages: confirm email (`/verify`), reset password (`/reset`), accept partner (`/partners/confirm`), approve/reject (`/r/:token/...`), notice preferences, invalid link and the confirmations.
- Document the decision in `DECISIONES.md` ("the design tokens live in `data/theme/tokens.json`") and mention it in `CLAUDE.md`, so that any palette change goes through there.
- Visual design: use the repository's design skills and, if needed, a mockup before implementing.

**How to verify it.** Send the real test emails to an inbox and open the pages on the phone, in light and dark; change a colour in `tokens.json` and check that it changes in the app, in the email and on the page after rebuilding.

---

## 3. No notification reaches the phone when the partner accepts

**What is seen.** When the partner accepted the invitation (22:32:34 UTC, `POST /partners/confirm`), the phone showed no notification.

**What does work (checked and confirmed on the phone).** When the partner approves a request the notification arrives almost instantly (approved at 22:43:50; the phone requested `GET /requests/<id>` in that same second). The notice over FCM arrives: one second later (22:32:35) the phone requested `GET /partners` from the server, with the app in the background. The same with the test notices sent by hand from the server.

**Cause (in the code).** `PushHandler` only shows a notification for `request_resolved` and only when a request moves to approved or rejected. For `partner_confirmed` it only calls `refreshPartner()`: it updates the state silently. It is what was designed in `docs/DECISIONES.md` (F4 push), but it is not what is expected.

**What is wanted.** A visible notification when the partner accepts ("Your partner accepted the invitation" («Tu compañero aceptó la invitación»)).

**Proposal.**
- `PushHandler`: add a fourth parameter `notifyPartnerConfirmed` and call it after `refreshPartner()` **only if** the state went from "invited" to "active" (like `syncReportingResolved`, so as not to notify twice or because of repeated notices).
- `Notifier`: new notification in the "Replies from your partner" («Respuestas de tu compañero») channel (or one of its own), with title/text in `strings.xml` and opening "Account and partner" («Cuenta y compañero»).
- Tests in `PushHandlerTest` and in the `PartnerRepository` layer (detect the transition).
- Review the rest of the server notices that today have no visible notification (rejections, expiry, partner leaving) and decide which ones should have one; note the list in `DECISIONES.md`.

**How to verify it.** Invite a partner with the app in the background and accept from their email; check with a screenshot that the notification appears and that tapping it opens the right screen.

---

## 4. An approved request must be applied on its own, immediately

**What is seen.** After the partner approves ("Turn off the DNS filter" («Apagar el filtro DNS»)), the request stays in "Pending requests" («Solicitudes pendientes») with an **"Apply" («Aplicar»)** button and nothing is done until the user presses it (that is what happened: approved at 22:43:50 and consumed by hand at 22:46:22).

**What is wanted.** As soon as the partner approves, the change is applied immediately, with no waiting list or button, and with the app open or closed.

**Cause (in the code).** `PartnerApprovals.sync()` only updates the status to `APPROVED`; what consumes the approval (`consume`) and applies the change (`ApprovalExecutor.apply`) is `ApprovalsViewModel`, that is, it only happens from the Approvals screen and on pressing "Apply" («Aplicar»).

**Proposal.**
- After `syncReportingResolved()` (in `PushHandler` and in the periodic send), go through the approved requests and, for each one: **first `consume` on the server** (an approval is valid only once; if it fails, nothing is applied) and **then `ApprovalExecutor.apply`**, and remove it from the list. It is the same sequence the ViewModel does today; it has to be moved to a class without a screen (for example `ApprovalApplier` in `data/`) and the ViewModel should reuse it.
- Watch out for concurrency: two notices in a row, or the notice and the ViewModel at the same time, must not apply twice (a `Mutex` per request and the server's `consume` as the gate: only whoever gets it applies).
- What happens if applying fails after consuming (e.g. the change is no longer valid): the request is discarded with a notification saying so, it is not retried.
- Notification to the user: "Your partner approved: <change>. It is already applied" («Tu compañero aprobó: <cambio>. Ya está aplicado») (instead of "open FocusGuard to see your request"); if it is rejected, the current text.
- Security: apply from the background only the actions that the request itself describes (`action_type`), without trusting the content of the notice; the server is still the one that says whether it is approved and not consumed. Review with `/security-review`: it is the point that decides whether a protection change happens without the user seeing it.
- With the "Have my partner approve it" («Que lo apruebe mi compañero») mode, the Approvals screen no longer needs the "Apply" («Aplicar») button (it can stay as a fallback if the change could not be applied offline).

**How to verify it.** Create a request, approve it from the email with the app in the background and check, without opening the app, that the filter turns off on its own and that the notification arrives; repeat with the app closed, with the phone locked and with two approvals in a row.

---

## 5. See and cancel the requests awaiting the partner's reply

**What is requested.** Approvals should clearly show the requests waiting for the partner's reply and allow cancelling them when needed.

**What there is today (seen on the phone).** The list already exists, but hidden: it is in *Protection → Approvals → "Configure" («Configurar»)*, at the end of the "How turning something off is approved" («Cómo se aprueba apagar algo») screen, under "Pending requests" («Solicitudes pendientes»). Each request shows its description ("Turn off the DNS filter (it stops applying to the whole phone)" («Apagar el filtro DNS (deja de aplicarse a todo el teléfono)»)), "Waiting for your partner. They have received an email; it expires in 48 hours." («Esperando a tu compañero. Le ha llegado un correo; caduca a las 48 horas.») and two buttons, "Apply" («Aplicar») (disabled while waiting) and **"Withdraw" («Retirar»)** (`ApprovalsScreen.kt`: "Withdraw" («Retirar») if it is waiting for the partner, "Cancel" («Cancelar») in the other modes). `PartnerApprovals.cancel` notifies the server (`POST /requests/:id/cancel`) so that the email links stop being valid.

**What is missing.**
- **Discoverability.** Whoever does not go into "Configure" («Configurar») sees nothing. The "Approvals" («Aprobaciones») card in Protection and/or Home should show "1 request waiting for your partner" («1 solicitud esperando a tu compañero») and lead directly to the list.
- **Clarity.** For each request: what was asked, of whom, since when (time), when it expires, and its status in words (waiting, approved, rejected, expired).
- **Cancel without doubts.** The "Withdraw" («Retirar») button becomes "Cancel request" («Cancelar solicitud»), with a brief confirmation, and the result is visible (it disappears from the list and the partner can no longer approve it; if the email has already gone out, the link gives "request cancelled" («solicitud cancelada»)).
- **Cancel offline.** Today, if the server call fails, the local request is removed but the email link may stay alive until it expires: retry the cancellation on the next send and show it (or do not remove it until the server confirms).
- With point 4 (apply what was approved on its own) the "Apply" («Aplicar») button disappears from partner requests; the list remains for seeing and cancelling the waiting ones, and the already resolved ones move to a short history.

**How to verify it.** Create a request, check that it is visible without going into "Configure" («Configurar»), cancel it and check on the server that its status is `cancelada` and that the email link no longer approves (`GET /r/:token/approve` does not let it be approved).

---

## 6. The block screen must say which profile or profiles are blocking

**What is seen.** On opening a blocked app "Instagram is blocked right now by one of your profiles" («Instagram está bloqueada ahora mismo por uno de tus perfiles») appears, without saying which.

**What is wanted.** When something is blocked, show **which profile or profiles** are blocking it (profile title and emoji), for example "Blocked by: 📵 Work, 🌙 At night" («Bloqueada por: 📵 Trabajo, 🌙 De noche»). Also in the notice to the partner and in the block log, if applicable.

**Where to look.** `BlockDecision.Block` (`core-decision`) already carries `profileId` and the reason (`BlockReason.PROFILE_APP`); the generic text comes from `lock_reason_*` in `strings.xml` and `LockScreenContent` composes it. Today only one `profileId` travels: if several profiles block at once, it has to be decided whether `decide()` returns the first or the full list.

**Proposal.**
- `core-decision`: have `Block` carry the list of matching profiles (ordered stably), with unit tests for one, several and none (blocks that do not come from a profile: global limit, adult content, newly installed apps, strict mode, Quick Block).
- `LockScreenContent`: a text with the titles (and emojis), shortened with "and 2 more" («y 2 más») if there are many, and a different line when the reason is not a profile.
- Privacy: the profile name stays on the phone; only what already goes today goes to the partner (see `docs/DECISIONES.md`).
- New Paparazzi snapshots of the block screen with one and with several profiles.

**How to verify it.** With two profiles that block the same app (one by schedule and another by list), open the app and check that both appear; with a single profile, that one appears; with the adult content block, that no profile appears but its reason does.

---

## 7. The browser goes into a loop on pressing "Back" («Volver») on a block screen

**What happens.** With a blocked website (adult content or a website in a profile), "Back" («Volver») leaves the user in the browser again with the same page; the app blocks it again and so on endlessly: **the browser cannot be used**.

**Probable cause.** "Back" («Volver») only closes the block window (`LockScreenView.onDismiss`); the browser tab is still on the blocked URL and it is read again as soon as the browser regains focus. `closeBrowserTab` already tries "Back" three times and, if it is still blocked, "Home", but it does not run when the user presses "Back" («Volver») or when the block screen is already open.

**What is wanted.** On pressing "Back" («Volver») on a website block, the blocked page **disappears**: it goes back to the previous page (back) and, if there is no allowed one, the tab is closed or a blank one is opened (`about:blank`, which is what B3 "Redirect on block, blank page by default" («Redirección al bloquear, por defecto página en blanco») describes). The blocked URL must never remain on screen.

**Proposal.**
- On dismissing a website's block screen: `performGlobalAction(GLOBAL_ACTION_BACK)` until the URL read is no longer blocked (at most 3–4 times, with a short wait between each); if it is still blocked, write `about:blank` in the address bar (`ACTION_SET_TEXT` and Enter) or close the tab with the tabs button; if that does not work either, go to home and leave a notice.
- Make the redirect configurable (B3) with blank as the default value.
- Do not block the same URL again in a loop: a cooldown of a few seconds after "Back" («Volver») and a counter; with more than N blocks in a row of the same page, close the tab.
- Test with several browsers (Brave, Chrome, Firefox, Edge, Samsung Internet) and with incognito tabs.

**How to verify it.** Open `007dating.com` in Brave with adult content on, press "Back" («Volver») and check that an allowed page is reached and that the browser remains usable, without a loop, and that tabs do not pile up.

---

## 8. Adult content must come blocked by default

**What is requested.** That adult content blocking (D1) be **on** from the very first time.

**What there is today.** The "Adult content" («Contenido adulto») switch in *Protection* comes off; with it off the browser shows no block (only the DNS filter acts).

**Proposal.**
- `SettingsRepository.adultBlockEnabled` with initial value `true` (and migration for those who already had the value saved: do not touch what the user already chose).
- Turning it off still asks for approval and it reactivates on its own after one day (D6, already existing).
- The first-time wizard (point 11) explains it and does not offer to turn it off in the first step.
- Unit test of the default value and that an existing installation keeps its choice; document in `DECISIONES.md`.

---

## 9. Choose schedules and times in an intuitive and modern way (without typing numbers)

**What is requested.** The way of defining a schedule or a waiting time must be more intuitive and modern, not just typing the number by hand.

**What there is today (seen on the phone).** Quick Block, Pomodoro and Help me ask "How long" («Cuánto tiempo») with fixed chips (15 min, 30 min, 1 h, 2 h) and an "Another value, in minutes" («Otro valor, en minutos») field that is typed by hand; Pomodoro asks for three numbers by hand; profile schedules are defined by typed intervals.

**Proposal.**
- **Durations:** a slider with marks and a preview "Until 18:42" («Hasta las 18:42»), chips that can be combined with ±5 min steps (`− 5 +`), and a wheel picker (hours/minutes) for odd values; all accessible with keyboard and TalkBack.
- **Schedules:** day selector in the form of circles (L M X J V S D), with shortcuts "Weekdays" («Laborables»), "Weekends" («Fines de semana»), "Every day" («Todos»); time range with the Material 3 time picker (`TimePicker`/`TimeInput`) and a draggable 24 h bar that shows the range and warns if it crosses midnight; several slots per day with "Duplicate from another day" («Duplicar de otro día»).
- **Pomodoro:** presets ("25/5", "50/10", "90/20") plus the three values with selectors, and a summary "4 blocks · 2 h 0 min in total" («4 bloques · 2 h 0 min en total»).
- Readable format throughout the app ("2 h 30 min", "until 18:42" («hasta las 18:42»)) and help text with examples.
- Mockups before implementing (use the repo's design skills) and new Paparazzi snapshots.

---

## 10. It must be possible to turn off strict mode with the partner

**What is requested.** To be able to turn off strict mode with the partner's approval (like other changes that weaken a protection).

**What there is today.** `FUNCIONES_COMPLETAS.md` H2 lists among the exit methods "wait and partner approval" («espera y aprobación del compañero»); on the phone's *Strict mode* screen that option was not seen (only "Activate strict mode" («Activar modo estricto») and what it protects). It has to be checked whether it is missing in the interface or in the logic.

**Proposal.**
- On activating strict mode, the user chooses their exit method; with an active partner "Have my partner approve it" («Que lo apruebe mi compañero») is offered (email with buttons, expires after 48 h) in addition to timer, schedules, charger and PIN.
- To turn it off: create a request (new `action_type`) and, when the partner approves it, apply it on its own (point 4).
- If the partner is lost (they unsubscribe), define what happens: strict mode must not be left with no exit; notify and require another method.
- Document in `DECISIONES.md`; server and `core-decision` tests.

---

## 11. A more complete first-time wizard (setup wizard)

**What there is today.** A 5-step wizard: welcome, "What do you want to take care of?" («¿Qué quieres cuidar?») (social networks, video, games, shopping, news), "When?" («¿Cuándo?») (always, work, evenings, night), permissions and end. It creates a single profile "My first profile" («Mi primer perfil»).

**What is requested.** A wizard that helps choose the options that fit best.

**Proposed steps.**
1. Welcome and what the app does and does not do (privacy: the screen text stays on the phone).
2. Goal ("cut down on social networks", "quit adult content", "study or work better", "sleep better").
3. What to take care of, with the templates from point 15 already filled with the installed apps and websites, which the user ticks or unticks.
4. When and how much, with the selectors from point 9.
5. Adult content: **on** (point 8), with a line explaining the DNS filter and why it is a good idea.
6. Accountability partner (optional): create an account, invite and choose how turning something off is approved.
7. Strict mode and emergency unlock: explained with examples; recommended to activate it after the first week.
8. Permissions, with one screen per permission (what it does, what it does NOT do), and live checking.
9. Block test: open a chosen app and see the block screen, to check that it works.
- Be able to skip, go back and repeat the wizard from Settings.

---

## 12. Help section inside the app

**What is requested.** A section explaining what each function is for, with examples and exceptions.

**Proposal.**
- New tab or entry in Settings: "Help" («Ayuda»), with search and one card per function in the catalogue (A–O): what it does, example, exceptions ("does not block calls or emergencies", "does not work if the accessibility permission is missing") and a direct link to the screen.
- Texts in `strings.xml`, generated from a single source (for example `docs/AYUDA.md` or a JSON in `data/`), so that the help and the catalogue do not drift apart; a test that fails if a catalogue function has no card.
- Contextual "?" button on every complex screen (schedules, approvals, strict mode).
- **Example card, difference between "Timer" («Temporizador») and "Help me" («Ayúdame»):**
  - **Timer** (M3, Home → "Timer" («Temporizador»)): "Blocks the phone for a while, with no way out until it ends" («Bloquea el teléfono un rato, sin poder salir hasta que acabe»). During the chosen duration **you cannot leave the timer screen**: it is a concentration lock-in (studying, sleeping without touching the phone). It is not meant for an emergency.
  - **Help me** (F6, Home → "Help me" («Ayúdame»)): "Blocks everything now for the time you choose. It cannot be undone" («Bloquea todo ahora durante el tiempo que elijas. No se puede deshacer»). It applies the **maximum block to all apps** except calls, emergencies and FocusGuard, asks for confirmation ("You will not be able to undo it until the time is up" («No podrás deshacerlo hasta que termine el tiempo»)), shows a countdown in the app and in the widget and can notify the partner. It is designed for an urge. Verified on the phone with 1 min: it blocked Maps and Messages and was released when it ended.
  - In one sentence: the Timer **keeps you inside one screen**; Help me **keeps you out of everything else**.

---

## 13. When creating a profile by categories, fill it with default applications and pages

**What there is today.** "My first profile" («Mi primer perfil») shows "Blocks 1 category" («Bloquea 1 categoría»): the category is applied with the table of about 140 apps and websites (`CategoryCatalog`, `data/seed/`), but the profile does not show which apps and pages it includes, nor can they be removed one by one.

**What is requested.** That when creating a profile and ticking categories, default applications and pages get **added**.

**Proposal.**
- On ticking a category in "New profile" («Nuevo perfil»): add to the profile's lists the **installed apps** of that category and the **websites** from the table, as explicit entries that the user sees and can remove or add (with a notice "7 apps and 12 websites were added" («se añadieron 7 apps y 12 webs»)).
- Keep the link with the category so that new apps of that category are added when installed (A10) and the server lists are updated without overwriting what the user removed by hand.
- Expand the category table (today about 140 entries) with the templates from point 15.
- Tests in `core-decision` for ticking and unticking a category, entries removed by hand that do not come back and newly installed apps.

---

## 14. Profile templates based on real usage and the user's context

**What is requested.** Create profile templates with websites and apps that are seen installed and that would be worth limiting, according to the user's **screen time** and what is known about them from other conversations, including their personal Obsidian vault.

**Privacy decision (important, the repo may become public):**
- **Generic templates** (useful to anyone, see point 15): go into the repository, in `data/seed/`, with well-known apps and domains.
- **Personal templates** (made with the phone's usage and the context from the vault): **do not go into the repository or git**. They are saved only in the user's vault (`10 IA y Herramientas/`) and loaded into the app with "Import settings" («Importar configuración») (N3) or from the wizard. No data from the vault travels to the server or to repo documents.
- Screen time is read from the phone itself (`UsageStatsManager` in the app; via `adb` during tests) and stays on the phone.

**Proposal for the function in the app.**
- "Suggestions from your usage" («Sugerencias a partir de tu uso»): on the phone, with the usage access permission already granted, list the most used apps in 7 days and propose profiles ("This takes 2 h 10 min a day from you: limit it?" («Esto te quita 2 h 10 min al día: ¿lo limitas?»)), without sending anything out.
- Templates with name, emoji, apps, websites, keywords and suggested schedule, which the user accepts, edits or discards.

---

## 15. List of generic templates to include (for the repo)

Social networks (Instagram, Facebook, X, TikTok, Snapchat, Threads, Reddit, Pinterest, LinkedIn), Video (YouTube, Twitch, Netflix, Disney+, Prime Video, Shorts and Reels), Games (Steam, Epic, Roblox, Clash, Candy Crush, Free Fire, PUBG), Gambling (betting sites and casinos), Dating (Tinder, Bumble, Badoo), News (portals and aggregators), Shopping (Amazon, Temu, AliExpress, Shein, Mercado Libre), Adult content (server list), Music and podcasts (optional), Messaging (optional, with schedule), Concentration for studying (everything except what is chosen) and Night rest (22:00 to 7:00).

---

## 16. All of the above must come by default in the application

**What is requested.** That the templates, the blocked adult content, the wizard, the help and the rest of the fixes **come already included in the app**, without the user having to set them up by hand.

**How it is split (important for privacy: the repository may become public).**
- **In the repository (for anyone):** the generic templates (point 15), adult content on out of the box (point 8), the manga pages within the adult list (point 17), the wizard (11), the help (12), the selectors (9), the browser fix (7), partner approval for strict mode (10), automatic application of what was approved (4), etc.
- **Only in the user's APK (not in git):** the personal templates (point 14), made with their real usage and context. They are packaged at build time from a local file ignored by git, as is already done with `google-services.json`:
  - Path: `app/personal/plantillas.json`, added to `.gitignore`. If it exists, `build.gradle.kts` copies it to the APK's `assets`; if not, the app builds just the same without it.
  - The app reads it on first launch, before the wizard, and offers it as "Templates for you" («Plantillas para ti»): the user accepts, edits or discards them; they are normal profiles and can always be modified.
  - A test that fails if that file slips into a commit (`gitleaks` with a custom rule or a check in `.gitignore`).
- The source of the personal templates is still the vault note (`10 IA y Herramientas/FocusGuard - plantillas personales.md`); `plantillas.json` is generated from it by hand or with a local script that does **not** go into the repo.

**Proposed work plan (branches, one per topic, each with tests and reviews):**
1. `claude/estadisticas-bloqueos` (finding K1) and `claude/bucle-navegador` (point 7): the most broken.
2. `claude/pantalla-bloqueo` (points 1 and 6): do not close on its own and say which profile or reason is blocking.
3. `claude/aplicar-aprobado` (points 4, 5 and 10): apply what was approved on its own, visible list and strict mode with partner. With `/security-review`.
   `claude/anti-desinstalacion` (point 18): device administrator as a requirement, barriers and notices. With `/security-review`.
4. `claude/notificaciones` (point 3 and the J3 plural).
5. `claude/correos-y-paginas` (point 2): design tokens and buttons.
6. `claude/adulto-por-defecto` (points 8 and 17).
7. `claude/selectores-tiempo` (point 9).
8. `claude/categorias-y-plantillas` (points 13, 14, 15 and 16).
9. `claude/asistente-y-ayuda` (points 11 and 12), at the end because it uses the previous pieces.

---

## 17. Manga pages go into the adult content block

**What is requested.** Block manga pages within "Adult content" («Contenido adulto»), with the same rule (turning it off asks for the partner's approval and it reactivates on its own the next day).

**Proposal.**
- Add to the server's own list (`server/data/own/`, the one published by `GET /blocklists/...` and also consumed by the DNS resolver) the well-known manga domains, for example `mangadex.org`, `manganato.com` and `mangapill.com`, **verifying them one by one first** (that they exist, that they are manga sites and that they do not drag in legitimate sites); document the list in `DECISIONES.md`.
- Same list for the browser filter and for DNS, so that it counts in "Adult content" («Contenido adulto») and in the block statistics.
- Since it is a category decision ("manga = content to avoid"), keep it in a separate list within adult (`manga`) so that any user can see what is in it and remove it with approval.
- Test: the domain is blocked in the browser and in DNS, and a similar legitimate domain is not.

---

## 18. The application must prevent being uninstalled

**What is requested.** That FocusGuard prevent its own uninstallation (and that the block cannot be dodged by removing it).

**What there is today.**
- The device administrator exists (`FocusDeviceAdminReceiver`, H4), but on the test phone it is **not activated** and the troubleshooter marks it only as "Recommended" («Recomendado»): the APK can be uninstalled normally.
- With strict mode on, the accessibility service closes the "Uninstall" («Desinstalar») screens and the app's settings (`SensitiveScreens.isUninstallScreen`, `StrictProtection.SETTINGS_GUARD`). With strict mode off (as it is now), there is no barrier at all.
- H11 foresees notifying the partner when accessibility is turned off, on uninstalling and on factory reset.

**What is wanted (in layers).**
1. **Active device administrator as a requirement.** While it is active, Android does not let the app be uninstalled either from settings or with `adb uninstall`: the administrator has to be deactivated first. It goes from "Recommended" («Recomendado») to **"Essential" («Imprescindible»)** in the troubleshooter, it is requested in the wizard (point 11) with its own screen explaining what it does and what it does not, and it is requested again if deactivated.
2. **Deactivating the administrator must cost something:** that system settings screen is closed by the accessibility service (like the uninstall ones) unless there is an approval from the partner or the chosen wait has passed; it is the same "turning something off" path (points 4 and 10).
3. **Barriers to uninstallation outside the system:** the app's page on Play Store, the package installer and the "file manager" apps that offer to uninstall; and the gesture of dragging the icon to "Uninstall" («Desinstalar») in the launcher.
4. **Notice to the partner (H11)** when it is attempted or achieved: accessibility turned off, administrator deactivated, DNS VPN turned off and the app without a `heartbeat` for more than 48 h (the server that notifies on inactivity already exists; check that it also covers an uninstallation).
5. **Reinstalling must not erase the protection:** on reinstalling with the same account, register the device again and recover the settings from the backup on the server (N2) with strict mode and the partner active; the partner sees the "new device" («dispositivo nuevo») notice.

**Honest limits (the user has to be told in the help):**
- Android does not allow a normal app to be 100 % impossible to uninstall. With the administrator active the normal route is slowed, but the following are **not**: booting in safe mode, a factory reset, `adb` with owner permissions or deactivating the administrator from settings (as long as that screen is not closed).
- The complete barrier only exists with a **device owner**, which requires setting it up with the phone freshly reset; it remains an optional improvement for those who want it, with separate documentation.
- Every attempt is recorded and, if there is a partner, they are notified.

**How to verify it.** Activate the administrator and check with `adb shell pm uninstall com.focusguard` (it must fail with `DELETE_FAILED_DEVICE_POLICY_MANAGER`) and from Settings → Apps → FocusGuard (the "Uninstall" («Desinstalar») button is disabled or the screen closes); deactivate the administrator from settings and check that the screen closes and the notice reaches the partner; reinstall and check that the protection comes back.

---

## Findings from the test session (added here)

Session of 2026-10-28, Motorola edge 40 neo (Android 15), APK 0.2.0 signed with the release key, server at `https://focusguard.midominio.com`.

**Works (verified):**
- Installation, wizard and permissions (accessibility, usage access, overlay, notifications).
- Account, email confirmation, device registration with push token (142 characters) on the server.
- Instagram blocking with the block screen ("Back" («Volver») and "Emergency unlock" («Desbloqueo de emergencia»)), also after restarting the phone.
- DNS filter through the app's VPN: `007dating.com` is blocked (resolves to `127.0.0.1`) and `example.com` resolves; "DNS queries" («Consultas DNS») counts 1 blocked and 52 allowed; after restarting, the VPN and the blocking come back on their own.
- Push: real notice over FCM from the server, with the app in the background, and the phone queries the server in ~1 s.
- Partner: invitation, acceptance by email, approval request ("Turn off the DNS filter" («Apagar el filtro DNS»)), approval from the partner's email and "Your partner replied" («Tu compañero respondió») notification almost instantly.
- Restart: the accessibility service and the app process start on their own; the server sees the device (`last_seen`) within a few seconds.

**Not tested on the phone:**
- Signing out and the server forgetting the token (`DELETE /devices/:id/push-token`): covered with automated tests (server and app), but signing out with an active partner requires their approval; not done.
- Notification with the app process completely dead (the accessibility service keeps it alive, so `am kill` does not kill it).
- Phones from other manufacturers and each one's battery saving.
- The device administrator (recommended, not activated).

**Findings from level 1 testing (see `docs/PRUEBAS_NIVEL1.md`):**
- **Statistics do not count blocks (FAIL).** After ≥8 blocks on the same day (Instagram, Maps, Brave on adult content, Quick Block and panic), "Blocks in the last 7 days" («Bloqueos de los últimos 7 días») says "No blocks yet" («Todavía no hay bloqueos») and "What was blocked most" («Lo que más se bloqueó») says "Nothing in these days" («Nada en estos días»); "Phone usage" («Uso del teléfono») says "No usage recorded that day" («No hay uso registrado ese día») although above it reads "8 h 35 min". `FocusAccessibilityService.record` calls `blockLog.record(...)` in a coroutine; `StatsViewModel.kt` (line ~87) reads with `blockLog.since(...)`. Investigate whether it is written and not read, whether it is read with another time zone or with the "day start time" (E17), or whether the ViewModel does not refresh on returning to the tab. Add a test.
- **Adult content comes off by default (D1).** With the switch off only DNS blocks: the browser opens the page without a block screen. Decide whether it should come on out of the box or whether the setup wizard should offer it; note in `DECISIONES.md`.
- **The block window closes after 3 s and that prevents using its buttons** (reinforces point 1). "Emergency unlock" («Desbloqueo de emergencia») and "This should not be blocked" («No debería bloquearse») (B10) can only be pressed if tapped blindly within the first second and a half.
- **The text "one of your profiles" («uno de tus perfiles») also appears with Quick Block and with the panic button**, which are not profiles (reinforces point 6): it should say "Quick block" («Bloqueo rápido»), "Pomodoro" or "Panic button" («Botón de pánico»).
- **Wrong plural:** "You completed 1 sessions" («Completaste 1 sesiones») (J3); use Android `plurals`.

**Minor observations:**
- The Approvals screens come out black in screenshots (looks like `FLAG_SECURE`): it is a privacy protection, but it is worth confirming that it is intentional and documenting it.
- The first request with the expired token gets a 401 and is retried after renewing: normal, but it produces two `POST /requests` in the server log (the second one, 201).
- The wizard asks for the notification permission in a dialog on top of the welcome screen: correct, but the welcome screen stays covered until you answer.
- The server's backups, certificates and DoH are verified separately (see `DESPLIEGUE.md` and the project memory).
