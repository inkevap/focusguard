[English](CHANGELOG.md) · [Español](CHANGELOG.es.md)

# Changelog

## 0.10.0 (2026-12-14)

- New "Support the project" («Apoyar el proyecto») button in Settings (Ajustes): opens the Ko-fi page. The app still has no paid features.
- The app, the emails and the approval pages are available in Spanish, English, Portuguese and French, following the phone's language. Update the server before the app.

## 0.9.2 (2026-12-08)

- Images: more lenient thresholds at sensitivity steps 3 to 5 with both models, so that hands, videos and skin or pink tones don't trigger as often (especially for suggestive content, with dynamic mode raising the sensitivity).
- Approvals: when you are not signed in, a partner saved from a previous account no longer counts as active, so changes don't ask for approval from someone who is no longer there.

## 0.9.1 (2026-12-01)

Fixes from an audit.

- Approvals: while a request is pending on a setting (policies, monitoring, sensitivity or partner panel), that setting cannot be changed until you complete or cancel the request, so that approving it doesn't overwrite what you saved afterwards.
- Ignored apps: if the change is locked at that moment, the approval is no longer used up.
- In an always-active profile, adding the first condition now asks for approval even with "one is enough" («basta con una»).
- "Allow only this" («Permitir solo esto») no longer blocks the home screen picker.
- "Remove blocks" («Quitar bloqueos»): a profile that cannot be touched no longer stops the others.
- The PIN is not asked for again when you rotate the screen.
- Screens protected against screenshots stay protected when you move from one to another.
- The server changes: it no longer reports phones that have been silent for more than 60 days, and expired invitations free up their slot. Update it.

## 0.9.0 (2026-11-30)

- New blocking options: pause the blocked app's music or video (uses notification access), automatically add the apps you install to a profile, block browsers that cannot be read, choose which address the browser goes to when a website is blocked and force safe search without a VPN (Android 11 or later).
- Editable ignored apps, in Protection (Protección). You choose whether they also stay free in Help me (Ayúdame) and Sleep (Dormir).
- Profiles: import a list, duplicate a profile and lock it until a set time (24 hours at most).
- App entry: unlock pattern, and PIN or pattern recovery with a code sent to your account's email.
- The app can download new identifier and category tables from the server. They only add, never remove.
- Approvals: failed sends are retried, the quota is 5 requests every 24 hours, and inviting another partner is approved by one who has already accepted.
- Fixed: changing time zone no longer resets accumulated usage; the launcher, keyboard and dialer you are using are never blocked, even if you have changed them.
- The server changes (emails, login and recovery limits, backups): update it, preferably before the app. An old app with the new server fails when inviting a second partner.

## 0.8.6 (2026-11-19)

- Split-screen blocking is back, now reliable. The screen only counts as split when the system reports the divider between the two apps (or, if the phone doesn't report it, when two windows share the screen without overlapping and neither is full screen) and this lasts about 0.4 seconds. Switching apps, opening the keyboard, viewing a WhatsApp status or wireless debugging no longer count as split screen or send you to the home screen.
- With strict mode (or a partner) and "Prevent split screen" («Impedir la pantalla dividida»), any split is closed. Without that protection, it is closed only if one of the two apps is blocked by your profiles.

## 0.8.4 (2026-11-18)

- New "Block private tabs" («Bloquear pestañas privadas») setting in image detection (on by default). Browsers' private tabs (Brave, Chrome incognito) protect the screen and the screenshot comes out black, so detection could not check them and let explicit content through. With detection on, a browser in a private tab is blocked with its own message. Apps that are not browsers are not blocked for this. Turning the setting off requires your partner's approval if you have one, and it cannot be done with strict mode.
- With that same setting on, browsers' experiment pages are closed (`chrome://flags`, `brave://flags`, `internet://flags`…). From there you could prevent private tabs from being captured again.
- When a flags page is blocked, the tab moves to a blank page. That way "Back" doesn't leave you in a loop of blocks.
- New "Prepare browsers" («Preparar navegadores») assistant in image detection. It opens each installed browser that has the "Incognito Screenshot" option (Chrome, Brave, Edge, Vivaldi, Kiwi, Ecosia), sets it to Enabled and restarts it, so that its private tabs can be captured and checked. Below, you see how each one ended up: "Enabled" («Activada»), "Already enabled" («Ya estaba») or "Do it by hand" («Hazlo a mano»), with instructions for doing it manually. To tap for you, the accessibility permission can now also perform gestures.
- Fixed: FocusGuard was not reading Chrome's address bar (the table listed Chrome twice and kept the second row). Blocking by address works again in Chrome, including on unencrypted pages, where Chrome adds "Connection is not secure" («La conexión no es segura»).

## 0.8.3 (2026-11-16)

- Image detection no longer looks at the phone's camera or photo viewer (the default gallery and image viewer), so it doesn't block the photos you take. All other blocking works the same in those apps.

## 0.8.2 (2026-11-16)

- Error log in Settings (Ajustes): what fails inside the app (image detection, blocking service, DNS filter, alerts, widgets, streak), when the blocking service stops and the errors that crash the app. It is kept on the phone even after several days (the 60 most recent), is not sent anywhere and can be copied or deleted.

## 0.8.1 (2026-11-16)

Image detection fix; no features change.

- Image detection could stall without warning, with the switch on, until you reopened the app. Now a screenshot the system doesn't deliver is treated as failed after 5 s, a one-off failure doesn't stop detection and, if it makes no progress for 30 s, it restarts itself.
- The system log (`FGimg`) now also records skipped screenshots, failed ones and each restart.

## 0.8.0 (2026-11-13)

New interface. No change to features or to what gets blocked: what changes is where everything is and how it looks.

- Plainer look: grouped lists of short rows, no borders or cards inside cards, large titles and a centered top bar.
- Five tabs: Home (Inicio), Profiles (Perfiles), Progress (Progreso), Protection (Protección) and Settings (Ajustes).
- Home keeps only what is urgent: the current status, Block now (Bloquear ya), Focus (Enfoque), Sleep (Dormir), I have an urge (Tengo un impulso), what is in progress, the streak and Help me (Ayúdame).
- Profiles has its own tab. Each profile is a card of rows (apps, websites, categories, schedule, conditions, limit, break, lock) and each row opens its own screen.
- Progress brings together the streak, statistics, reports, journal, recovery program, test and habits.
- Protection brings together strict mode, approvals, adult content, DNS filter and image detection (previously in Settings).
- Settings and the other long screens are split into subscreens: you go to what you're looking for instead of scrolling through one page.

## 0.7.2 (2026-11-11)

Fixes from a general audit; no features change.

- The blocking service no longer crashes because of a one-off error when saving or cleaning up data (full disk, database error): it loses that second and keeps blocking.
- An approved request with data that cannot be understood (edit, turn off or delete a profile, change the approval method) is discarded with a message instead of closing the app.
- Server tests: more time for the test database to start. The deployed server doesn't change; there is no need to update it.

## 0.7.1 (2026-11-09)

- Partner panel: alerts about what gets blocked by type of item and by profile, and a checkbox for each app feature (profiles, filters, images, sensitive settings…) whose changes the partner always approves, without strict mode.

## 0.7.0 (2026-11-09)

- Several time blocks on the same day in a profile (already supported; now the editor sorts them and explains it).
- Partner panel (Account (Cuenta)): which alerts the phone sends and which protections apply with a partner without turning on strict mode, separately for "Tell them what happens" («Avisarle lo que pasa») and for parental mode. The partner approves removing anything.

## 0.6.0 (2026-11-08)

**App**
- Usage limit with a scope: "Across all of them" («Entre todas») (one counter per profile) or "Each app separately" («Cada app aparte»).
- Persistent, silent notification with your usage so far and what is left of the nearest limit (Settings → Alerts (Avisos)).
- Per-profile lock, without strict mode: the profile cannot be turned off, paused, edited or deleted until you complete the exit methods you chose.
- With a linked partner, turning off the administrator (uninstalling) is approved by them by email; the Approvals wait, if there is one, comes before the request is sent.
- Image detection with fewer false alarms: default sensitivity "Low" («Baja»), a block counts for 6 h in dynamic mode and higher thresholds at steps 4 and 5.
- Database version 20 (migration 19 → 20, no data loss).

**Server**
- Emails are sent with the app's design (HTML and dark mode): the send queue was saving only the text (migration 13).
- The request email has a single button that opens the page with "Approve" («Aprobar») and "Reject" («Rechazar»).

**How to update:** install the APK over the previous version (same signature) and, on the server, `git pull && docker compose up -d --build`.

## 0.5.22 and earlier

See the git history: several accountability partners (up to 3), help with 39 articles, adult filter, image detection with GantMan and NudeNet, AGPL-3.0 license.
