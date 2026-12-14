[English](PENDIENTES.md) · [Español](../PENDIENTES.md)

# Pending items

Known things that were not resolved in their step, with the reason. They are removed from here once resolved.

## Clock and time tampering

- **Forward jump just before restarting.** After a restart the monotonic clock goes back to zero and it is not known how long the phone was off, so `ClockGuard` accepts the phone's time if it does not go backwards. Closing it completely requires a network time (SNTP), which does not exist without a connection.
- **Time zone.** `TrustedClock` uses the system zone, because changing it when travelling is legitimate. It is only prevented by closing the date and time screens.
- **`AUTO_TIME` / `AUTO_TIME_ZONE` signal.** Warn or harden when automatic time is off with an active protection. It does not depend on the language. Not done.
- **`TrustedClock` as `java.time.Clock` and a lint rule** that forbids `Instant.now()`, `System.currentTimeMillis()` and `LocalDateTime.now()` without an argument outside an allowed list. Today the use of the trusted clock depends on the discipline of whoever edits. Proposed by `/simplify` (altitude); discarded for now because of cost versus benefit.
- **Monotonic-only redesign** (trust = anchor + monotonic time, no tolerance). Discarded: it forces a resync after every restart and does not solve the restart window.

## Interface

Full audit in `docs/ui/AUDITORIA.md`.

- **Test with TalkBack and with font at 130 %** on a real phone; it has only been reviewed by code and snapshots.
- **Navigation rail on tablets** instead of the bottom bar. Today the content is limited to 640 dp wide.
- **Landscape and foldables** unchecked.
- **Snapshots of the secondary screens** (profile editing, strict mode, approvals, session, settings): they need their state separated from the ViewModels, as Home, Protection and Statistics already do.
- **Profile editor:** it keeps everything in a single state, so every keystroke repaints the whole screen. Acceptable with a short form; review if it grows.
- **Session validation** split between screen and ViewModel (`SessionScreen`, `SessionViewModel`).
- **Navigation routes** as loose strings; move to typed routes.
- **Notice for automatic time being off** and routes with nested scaffolds: see the clock and structure section of `DECISIONES.md`.
- **Mockups with `imagegen-frontend-mobile`:** there is no image generation tool in this session; the mockup was made in HTML (`docs/ui/maquetas/`).

## F3 step 2: sections inside apps

- No identifiers in the specification: Telegram search, image and video search in search engines, purchases in store apps and shopping websites. They are added to `data/seed/subapps.json` when verified on a real phone.
- The app identifiers (Instagram, Snapchat, YouTube…) change between versions: check on a device that each section is detected and that there are no false positives (for example `comment_count`, `favorite`).
- A single traversal of the tree per check and recycle nodes, if the consumption is noticeable on a device.

## F3 step 4a: panic button

- Notice to the partner when panic is activated: done in F4. The "Help me" («Ayúdame») widget opens the panic screen (done in step 11d).
- The protections of `ProfileRepository.delete` and `setEnabled` over panic have no automated test (they need Room on a device or an instrumented test).

## F3 step 4b: emergency unlock

- Configurable quota and duration (today 3 per week and a fixed 5 minutes) and being able to turn the function off: changing them weakens, so it must go through the change guard and approvals.
- **Done:** notice to the partner on every use (`emergency_unlock` event).
- The steps screen has no Paparazzi snapshot (it depends on a ViewModel); test on a real phone the flow from the block screen, the wait and going back to the app.

## F3 step 5: block screen

- Custom image or background and free colour (M1): the fixed palettes ensure contrast; an image requires checking it on top of it.
- M2: your own phrase applies to all protected settings alike; it does not distinguish "uninstall" from "turn off accessibility".
- The preview and the per-app message editor have no Paparazzi snapshot (they use `AndroidView` and the app picker).

## F3 step 6: protections and troubleshooter

- Check on real devices (Samsung, Xiaomi, Pixel) the identifiers of the power menu and the notification panel.
- "Essential" («Imprescindible») and "Recommended" («Recomendado») are told apart only by the label text; a colour variant is missing in `StatusChip`.

## F3 step 7: categories

- **Done:** the app downloads categories from the server (0.9.0; they only add). The included table has 179 rows; apps that are in none are not blocked by category.

## F3 step 8: notices

- **Done** the streak notices. The daily statistics one (J3) is missing.

## F3 step 9: newly installed apps

- The install time comes from the system (`firstInstallTime`); if the user moves the clock forward, the date and time protection (approvals or strict mode) is what prevents it.
- There is no exception list ("this new app is fine"): allowing it would weaken the setting and would need its own approval. Not done.

## F3 step 10: preview and Block Me

- The preview is not updated with what the service holds in memory: the limit usage is read from what is saved, which the service writes every few seconds.
- Preview screen and Block Me dialog not tested on a device with TalkBack; the snapshots are from Paparazzi.

## F3 step 11: statistics

- **Done:** each day's summary is saved on the phone (`day_usage` table), because the system only keeps usage events for about 7 days.
- Incognito only in the five browsers in the table; check on a real phone that the badges still have those identifiers.
- Website statistics do not include web views inside other apps (B8).
- Statistics screen not checked with TalkBack or large font: the seven day chips take up two rows.

## F3 step 12: notifications

- J2 is recognised by the `android` package and the app name in the text; check on real phones that the notice really gets hidden (those of foreground services may not allow being snoozed) and in other system languages.
- With saved notifications, the actions and quick replies of the original notification are lost; only the text remains.
- New screens not checked with TalkBack.
- Web notifications that arrive through a browser (push notifications from a blocked website) are not removed: the service only knows which website is on screen, not which one the notification comes from.
- `NotificationLog` (retention of 200 notifications and 7 days) has no automated test: it needs Room on a device.

## F3 step 13: shortcuts and message on turning off

- The icon shortcuts can only be checked on a real phone (different launchers show them differently). The icons are provisional.
- "Remove blocks" («Quitar bloqueos») does not ask for approval once for everything: it creates one request per profile.

## F3 step 14: welcome

- The test shows the block screen but does not test real detection: that would require the accessibility service to be active and an app from the list open. If permissions are missing, the permissions step warns but lets you continue.
- **Done:** the wizard has adult content and partner steps.

## F3 step 15: more notices

- The time of the daily phrase and of the summary (9:00) cannot be changed.
- The weekly summary only counts blocks; usage time and comparison with the previous week are missing.

## F3 step 16: in-app browsers and floating windows

- B8 and A7 have not been checked on a real phone: the web view class may not appear in apps with their own engines (Flutter, Unity, Chrome Custom Tabs, which run inside the browser), and the picture-in-picture close button changes by manufacturer.
- Chrome Custom Tabs (the page opens inside Chrome on top of the app): the decision looks at the foreground package, which is Chrome; websites are blocked by the profiles if the address bar can be read.
- **Done:** B9, safe search (by the DNS filter and, without VPN, by rewriting the address since 0.9.0; YouTube only by DNS).
- Popups and bubbles that are not picture-in-picture (A7) are not closed.

## F4 step 1: base server

- The attempt limits are called by hand in each route and live in memory (a single process). Move them to a per-route declaration with a single hook when there are more routes.
- Sign-up returns 409 if the email already has an account (reveals that it exists); accepted for now.
- No automated test that a fake token does not get as far as computing the password hash (`isLive`).
- The Docker Compose deployment already works on a VPS with nginx (see `INSTALACION.md`). Unchecked: Caddy's HTTPS and the email's SPF, DKIM and DMARC.

## F4 step 2: partner and approvals (server)

- Push (FCM): done in the `claude/push-fcm` branch (registered token, notice service, `PushHandler`). Not tested on a real phone: it has to be checked that it arrives with the app closed and with each manufacturer's battery saving (Xiaomi, Huawei, Samsung…), and that the server sends it with the key mounted on the VPS.
- Push, from the security review: (a) restrict in the Google Cloud console the API key of `google-services.json` to the `com.focusguard` package and to the fingerprint of the release APK (the key goes inside the APK, it is not secret, but unrestricted others could use it); (b) `PUT /devices/register` removes the token from other devices with a separate query, with no unique index: two simultaneous registrations of the same token could leave both, and a partial unique index on `fcm_token` would close it with a migration; (c) on sign-in the app registers the device twice (`refresh` and then `ensureDevice`): it is harmless, but removing it requires changing the semantics of `ensureDevice`, which the tests today fix as "confirm with the server"; (d) the token is requested on every `refresh` up to 5 s after `/me`: it could be requested in parallel or the last one sent could be saved in `AccountStore` so as not to repeat it after restarting; (e) signing out waits up to 5 s for the server: if it is annoying, lower the cap or send the token removal without waiting.
- **Done:** blocked attempts are grouped every 10 min and the notices carry a link to choose them.
- **Done:** the partner turns notices off from their preferences page (I4).
- **Done:** up to 3 partners per account; it is enough for one to approve.
- 90-day retention for resolved requests and removed partners: review with privacy in the backup phase.
- The notice push is best effort: there is no queue with retries like the email one. Decide at the events step whether the outbox needs to be generalised with a channel.
- The partial index `mail_outbox_next` fixes `attempts < 30` (migration 14) and `MAX_ATTEMPTS` is in `mailqueue.ts`: if one changes, the other has to change (with a new migration).

## F4 step 3: events and notices (server)

- The partner already chooses the report time, but in UTC. A time zone per partner is missing.
- The summary interval (10 min) and the throttling of serious notices are fixed.
- The daily report does not include usage time or streak (F5); it only counts events.
- Blocks store one row per attempt for 30 days and there is no per-user cap (only the one of 120 batches per hour). Aggregate by window if it weighs.
- The wrong block reports are stored with no review screen or purge: they are read from the database.
- The daily report goes through all partners every hour and, if they coincide in the hour, they go out in a burst through the same queue as the serious notices: add priority to the queue when there are many.
- The event purge is a `DELETE` by date without its own index (a BRIN index or deleting in batches would be enough with a lot of volume).
- `users` has no display name: the emails call "user" («usuario») by their address. It will be needed with family mode.
- **Done:** Android client (account, events, heartbeat, code by email).

## F4 step 4: lists, selectors, categories and backups (server)

- The initial word list is short (about 13 per language): it has to be expanded and tested with real content before relying on it, and more languages added.
- The per-domain exception list starts empty.
- The lists are not signed (see `DECISIONES.md`). A compromised server could send a list that blocks or stops blocking whatever it wants.
- The categories have 179 rows; the server's category table is the same as the repository's, without expansion from public sources.
- **Done:** the server backup is encrypted on the phone with a phrase from the user (without it, it cannot be recovered) and restoring only adds.
- No background download tested against the real source from the VPS (the parser was tested with today's list: 76,795 of 76,801 lines).
- `applyList` loads the current list into memory and computes the difference in Node (about 100-200 ms with 77,000 domains, once a day): if DNS moves to lists of hundreds of thousands of domains, do it in SQL.
- No `ETag`/`304` on the lists: the cache avoids the computation but the full response (2 MB) is still sent; Caddy compresses it.
- The backup limit (10 a day) is applied when the body arrives (up to 2 MB), not before.

## F4 step 5: own DNS

- The AdGuard Home configuration and its service in Compose have not been tested against a real image (there is no Docker in this session): the image version, the `schema_version` number, whether it accepts an internal network address as a filter and whether it identifies the client by the `/dns-query/<id>` path have to be checked at first start.
- **Done** in another way (D8): the phone counts the queries and sends the day's totals; `GET /dns/stats` does not exist.
- Apps with their own encrypted DNS to other servers do not go through this resolver; the app's VPN only captures normal DNS. A list of known DoH domains can be added to the rules.
- **Done:** B9 also without VPN (0.9.0, Android 11 or higher); YouTube still needs the VPN.
- The AdGuard Home panel has no password (it is only reachable through an SSH tunnel).
- **Done:** D8 uses a history on the phone; the resolver does not store queries.
- Restrict the resolver to the registered identifiers (sync AdGuard Home's `allowed_clients` from the server when a device is created).
- Changes in `dns/AdGuardHome.yaml` do not reach an existing deployment (the template is copied only the first time): delete the `dns-conf` volume or edit in the panel.
- Second filter with known DoH domains (`/blocklists/dns-doh.txt`): the derived `Map` already supports it.

## F4 step 6 (Android): account and server client

- **Done:** with an active partner, signing out asks for their approval.
- Push token registration: done (see F4 push in `DECISIONES.md`). A phone without Google Play or without `google-services.json` in the build keeps working without push: it finds out on opening the app.
- The client was tested with a fake transport and against a local server, not against the real server or on a phone; storage with the keystore is only tested on a device.
- The account has no "change password" or "delete account"; the server does not have those endpoints either.
- No certificate pinning: the system certificates are trusted.
- The 60 s margin of the refresh token does not detect a theft if the thief acts within that minute; shortening it or requiring a client identifier would be stricter.
- `ServerApi.call` only works with JSON objects: event batches and lists will need a variant with arrays; separate `ApiClient` from the functions by area when there are about ten endpoints.
- An instrumented test of `KeystoreAccountStore` on a phone is missing (encryption, key invalidation).
- The app does not use certificate pinning.


## F4 step 7 (Android): partner and approvals

- The full flow still has to be tested on a phone with the real server and a real email (invite, accept, approve, apply); what is covered are tests with a fake transport and the server ones.
- With push (FCM), when a request is resolved a notification arrives ("Your partner replied" («Tu compañero respondió»)) even if the app is closed; the approved change is still applied on opening Approvals, not on its own. Without push (phone without Google Play) the Approvals screen queries every 15 s while it is open and, with the app closed, the change is applied on opening it again.
- Whoever clears the app data or uninstalls it loses the local pending request; the server one expires on its own after 48 h.
- A user can create a second account without a partner: it is inherent to a personal blocker and strict mode makes it harder, it does not prevent it.
- The invitation and request email only describes the action in a short sentence; it does not include which profile or list is touched.
- Design: the mandatory approver of an action (`viaPartner`) goes through `ChangeGuard`, `ApprovalGate` and `ApprovalRepository` as a parameter. If another "partner only" action appears, a per-key policy (`requiredApprover`) is better than another parameter. The `describe` keys (in `core-decision`) and the executor's `KEY_*` are two lists; the `DescribeActionsTest` test warns if one is missing, but the clean way is a single table.
- The "signing out asks the partner" policy lives in the `AccountViewModel`; `AccountRepository.signOut()` is still public. Today only the screen and the executor call it; if there are more callers, move it to the repository.
- `sync()` queries the waiting requests one by one; with a few that is enough, and an endpoint that returns all of the device's ones would leave it at one call.
- `POST /requests` is not idempotent: if the response is lost before saving the id, the next attempt creates another request and sends another email. It would need an idempotency key generated on the phone (`clientId`) and stored on the server.
- If the partner's approval is spent and the action is no longer applicable (the profile was deleted in the meantime), it is lost and has to be requested again. Since 0.9.1, in ignored apps the lock is checked before spending it.
- With the "partner" mode and signed out, changes that weaken wait until you sign in again.

## F4 step 8 (Android): notices to the partner and heartbeat

- Still to be tested on a real phone: that the email arrives in each case, that WorkManager sends the serious notice within seconds with network, that the brands' battery saving does not delay the heartbeat more than 48 h (the troubleshooter already warns about it) and that a restart for an update does not count as "protection off".
- **Done:** uninstall attempts are sent as `uninstall_attempt`.
- "Protection off" does not cover other ways of leaving it without effect (removing usage or overlay permissions, force stop): the server would notice it by the lack of heartbeats after 48 h.
- The daily report (`daily_report`) and the server's block summary do not yet use data from the phone beyond the events; the day report with statistics would come with the endpoints of `docs/BACKEND.md` §8.
- Push only notifies resolved requests and confirmed partner; the server still does not wake the phone on inactivity: the heartbeat is only from the phone to the server.
- Events are recorded in five places (accessibility service, administrator receiver, panic and emergency on their screens). Cleaner: have the domain repositories (`EmergencyRepository.grant`, saving of panic) notify by callback, like `partnerGone`, and a single permission observer emit "protection off" also for usage access and overlay.
- The periodic work is always scheduled, whether or not there is a partner; with an active partner only does it do something useful. Scheduling and cancelling it according to `PartnerRepository.state` would avoid waking the process every 6 h for those who do not use it.
- Whoever already had an active partner before this step starts with notices off (they turn on when a partner is accepted); today there are no previous installations, but it would have to be migrated if there were.

## F4 step 9 (Android): server lists and adult content

- Still to be tested on a phone with the real lists: the time to build a filter of about 100,000 entries (it is done in the background; meanwhile the previous one applies) and the memory it takes. If it weighs too much, move to a set of domains saved already normalised (the server already validates them).
- The JSON response of a whole list has the client's 8 MB cap; if the domain list exceeds it, it has to be downloaded as text (`GET /blocklists/domains.txt`, which already exists) and in parts.
- **Done** the rewrite with the safe search parameter (0.9.0). The URL pre-blocks of the algorithm are missing (step 1 of `TABLAS_Y_ALGORITMO.md` 6: `tbm=isch`, `udm=…`).
- The screen text is only evaluated in the active window and not in every view of a browser built into another app; whether it is enough is measured on a phone.
- Automatic reactivation (D6) is a fixed 24 h; letting the user configure it (and having lengthening or removing it ask for approval) is left for later.
- **Done:** the user's words go into the server backup (not into the exported file).
- Main domains are computed by removing labels until two remain: `co.uk` and similar are treated as a main domain (there is no public suffix list).
- **Done:** DNS filter (D5) with a DNS-only VPN.
- Screen reading (`readScreen`, WebView detection) deserves its own collaborator instead of growing inside the accessibility service; `PartnerSyncWorker` mixes partner and public lists (the lists need no account): split into two jobs if it grows more.
- A base list of domains and words inside the APK (that the server cannot remove) would make the filter independent of what a server publishes; today a list that loses more than half is rejected, but a server that empties it little by little is not detected.
- The D7 phrase is not tied to the entry: writing it once works for the next attempt. With approvals on, each "allow" asks for its approval; without them it is only friction.

## F4 step 10 (Android): DNS filter through local VPN

- **Not tested on a real phone or against a real AdGuard Home**: setting up the VPN (address, route, `addDisallowedApplication`), reading the tunnel and replying through the same tunnel are only tested on a device. The pure part (IPv4/UDP packets, DNS messages) and the DoH client have unit tests.
- Android "Private DNS" (DoT) in strict mode skips the VPN for DNS: the user has to be warned to set it to automatic or off. Apps with their own encrypted DNS to another server are not covered either (the list of known DoH covers it, pending on the server).
- No TCP in the tunnel: a DoH response never carries the TC bit, so it is not needed; but an app that forces DNS over TCP to the VPN address gets no response.
- There is no automatic reactivation of the DNS filter turned off with approval (D6 only in adult content). Start after restart (H5) is **done**.
- The VPN permission is requested by the filter screen; if the user withdraws it from the system, only the partner finds out (event) and the state goes back to "off".
- Failing open does not distinguish a query blocked by the resolver from one that did not answer: if the resolver returns NXDOMAIN or a null IP for a domain on the lists, it is respected.
- The client identifier in the URL does not authenticate (see `dns/README.md`): anyone who knows another device's URL spends its query quota.
- No HTTP/2 or deduplication of identical queries: each query is a POST over a reused connection (`HttpURLConnection`). If latency or consumption are noticeable on a real phone, move to a client with multiplexing (OkHttp or Cronet) and group identical A/AAAA queries in flight.

## F4 step 11b (Android): backup on the server

- No automatic periodic backup (it would require storing the phrase encrypted with the phone's keystore, and it would be lost when changing phones, which is exactly when it is needed). Today it is "Save now" («Guardar ahora»).
- The block history, statistics and streaks are not included in the backup (privacy decision in DECISIONES); streaks will go in F5 with their own route.
- Restoring does not change existing profiles or remove the current ones: it only adds. If someone restores twice they will have duplicate profiles.
- Still to be tested on a real phone: the time to derive the key (210,000 iterations) on modest phones.
- There is no automated test of the full restore (it needs Android); there is one for the encryption and the client.

## F4 step 11c (Android): block report, timer and protections A15/A17/A20

- A15, A17 and A20 are recognised by activity names and titles that have not been checked on real phones: other manufacturers (Xiaomi, Huawei, OnePlus), other app stores and other languages have to be added by testing. Extreme saving is only in the 17 known strings (Samsung and similar); normal Android saving is not closed.
- The timer does not prevent going to the phone's home or using the launcher (they are needed for calling and for emergencies); it prevents using apps. The countdown is only seen in FocusGuard.
- The wrong block report is not queued offline (you are warned and have to retry); there is no button on the alternative screen (`LockActivity`) either.
- The server stores the reports but there is no panel or process yet to review them and publish exceptions (`wrong_block_reports` is queried by hand).

## F4 step 11d (Android): widgets

- None of this has been seen in a real launcher: the snapshots paint the same `RemoteViews`, but resizing, colours over wallpapers and behaviour on Samsung, Xiaomi or Pixel have to be looked at on a phone.
- The status widget only knows schedules and pauses: Wi-Fi, charger and place are taken as met, usage limits do not count and a Pomodoro changes phase on the next refresh (at most 30 min if the system delays the alert).
- The block stopwatch may show a negative time for a few minutes if the system delays the end alert (battery saving).
- There is no lock screen widget or per-widget configuration (which profiles to show).
- The snapshot tests cannot use the shortest form (a background changed by code); the form of three views per day is a compromise to be able to test.

## F5 stage 1 (Android): streaks

- Streaks are not included in the backup or in the exported file: when changing phones they start from zero (it will be done with the server backup, not with files).
- "Active blocking" only looks at the adult filter and the profiles; the DNS filter on its own does not add. Turning off a profile or ending a session early does not count as a pause.
- It has not been seen on a real phone that the service adds correctly with the screen off or after a service restart (the 5 s cap per reading is deliberate: a stopped service does not count).
- The time of the streak notice (20:00) and the restore rules (2 days, streak of 3, every 14 days) cannot be changed.
- Changing the start of the day reinterprets only the new days.
- A widget or lock screen notice for the streak is missing; today it is only on Home and on its screen.

## F5 stage 2 (Android): urges and journal

- There is no "delete all my data": the journal and the urges stay on the phone until the app is uninstalled (a general gap, not only of this stage).
- The database is not encrypted; the journal is readable with root access or ADB.
- The distraction activities, the messages and the breathing rhythm (4-4-6) are fixed and cannot be changed, nor can your own be added.
- **Done:** urge report (L7, F6 stage 3).
- Snapshot tests do not see the animation: the breathing circle has to be looked at on a phone (smoothness and battery consumption with the screen on for 20 minutes).
- The cases of opening the app in the middle of a countdown (process dead) and of passing midnight with the journal open have no automated test.

## F5 stage 3a (Android): insights and weekly report

- Nothing has been seen with real data from a phone: the stretch of continuous use, the longest break and the trend depend on how each manufacturer reports the events (some do not emit the end of use when the screen is turned off).
- The first week after installing there is no previous week (the system no longer keeps its events): the report says "no data" («sin datos») in the comparison.
- A day without usage cannot be told apart from a day the system has already forgotten; it does not count in the averages.
- Blocks from old days are read from the block history (35 days), not from `day_usage`.
- The Monday weekly summary notification still counts only blocks; it does not open the report or include usage.

## F5 stage 3b (Android): time notice, reminders and mood

- The reminders and the mood question only appear with the accessibility service active and the screen on; with the protection off they do not ring. If it fails on phones with aggressive battery saving, it will be necessary to move to system alarms.
- Tapping a notice does not open the corresponding screen (today it only opens the app).
- The time notice does not distinguish websites or count time with the screen off; it resets when the service restarts.
- There is no mood chart or cross-reference with streaks, urges or usage (left for later, with real data).
- A reminder cannot be edited: it is deleted and another one is created.

## F5 stage 4 (Android): Bluetooth and icon

- The Bluetooth condition has not been tested with real devices (headphones, car, watches): what is connected at start only covers audio and hands-free, and manufacturers differ in when they report disconnections.
- Two devices with the same name count as the same one; if one disconnects before the other, the list loses the name even though the other is still connected.
- The four disguised icons were drawn by hand with vectors: they have to be seen in a real phone's launcher (the round crop, the system colour theme, some launchers take a while to refresh the change). There is no monochrome icon for Android 13 themes.
- Changing the icon does not change the name in Settings > Apps, in recents or in FocusGuard's notifications.
- The `icon_changed` event requires the updated server: with an old one, sending that event is rejected and discarded (it does not block the others).

## F5 stage 5 (Android): parental mode

- There is no family link of its own: a parent with several children is the partner of each one separately. The "people you help" list (I3) is **done**.
- The I7 "the child uninstalled the app" notice does not exist: uninstalling without administrator permission cannot be detected from the phone (only the server could notice it by the lack of signals).
- The parental mode decision lives in `ChangeGuard` (it depends on Android preferences) and has no unit test; it is tested on a device. The pure rule (`ChangeRule`) is tested.
- It has not been tested with a real partner: email approval of every change is inconvenient if the changes are very frequent.

## Visual redesign

- The launcher icons and the brand have not been seen on a real phone (round and square crop, themed icon, manufacturer launchers).
- Only Home, the welcome, the block screen and the titles of the main screens sport new badges; the rest of the screens inherit palette and icons but not the new composition.
- Home repaints the whole screen every second if there is a countdown (it was already so); it would be good to move the time into the session cards.
- Custom typography pending (today the system Roboto).

## F5 stage 6: mutual partner

- Approving or rejecting requests from the people I help is still done from the email link; the app only counts the pending ones. Approving from the app itself (and with a notice to the partner's phone) is left for later.
- If the person I help changes their account email, they stop appearing (the partner is stored by email, not by account).
- The list is only updated on opening Account or with "Check again" («Comprobar de nuevo»): there is no notice when someone chooses me as partner.
- A recycled email (the partner releases it and another person registers and confirms it) sees whom that email was helping and their pending requests; to avoid it the partner would have to be tied to the account, not to the email.
- With several people who chose me and no partner, each row offers to invite them; only one live partner fits, so the second invitation is rejected with the server's notice.

## F5 stage 7: sync between devices

- Profiles (with their apps and websites) are not synced: they are transferred with the backup. Syncing them needs a stable identifier per profile and a rule for deletions and changes.
- Removing a word or turning off a switch on one phone does not reach the others (on purpose); to remove it from all of them you have to do it on each one.
- There is no "it was synced with another device" notice: the changes appear at the next sync (every 6 hours or with the "Sync now" («Sincronizar ahora») button).
- If two phones choose different phrases the first time, the second one gets "the phrase is not the one of your other devices" («la frase no es la de tus otros dispositivos»); there is no way to recover a document encrypted with a forgotten phrase: it is deleted and created again.
- The sync phrase lives on the phone (encrypted with the keystore); whoever has the phone unlocked and the app open can sync, but cannot read it from Settings.
- Today each account repository is cleared by hand on sign-out and sign-in (`AppModule`); an interface of "account things" that cleans itself on every account change would avoid forgetting when adding another.
- Each sync derives the PBKDF2 key when decrypting and again when encrypting, and downloads the document even if it has not changed (conditional GET by version).

## F5 stage 8: DNS queries

- An app that uses its own encrypted DNS to another server, or an app excluded from the filter, does not go through the VPN: its queries do not appear in the history.
- Blocking is recognised by the empty address in the response; if the resolver's blocking mode is changed (for example to NXDOMAIN) `DnsMessages.isBlocked` has to be adjusted. A domain that really resolves to 0.0.0.0 counts as blocked.
- The history goes by full domain (without grouping by main domain), and the phone's own queries (system, services) also appear.
- Without a connection to the server there is no daily total for the partner (it goes with the next send if the phone still has notices on); the day that is not sent is not recovered.
- There is no selective deletion (one domain): only the whole history.
- It has not been checked against a real AdGuard Home that the block comes out as REFUSED or an empty address (it is what its documentation says): if the history shows everything as allowed, start there.
- `DnsMessages` walks the names in three places (`questionName`, `skipName`, `questionLength`); a single walk would be better. If the history grows a lot, a table of totals per day would avoid walking the whole table on opening the screen.

## F6 stage 1: recovery program

- The content of the seven steps is mine (written from scratch) and no professional has reviewed it; it would be good for someone with training to read it before offering it to more people.
- The answers to the steps are not copied to the backup or synced: when changing phones the program starts from zero.
- The chosen triggers are not yet cross-referenced with the real urges (that comes with the L7 report).
- `RecoveryStore.complete` (checking the step and the answer on saving) is tested by its pure rules; saving in Room will be tested on a device.

## F6 stage 2: addiction test

- The ten questions and the bands are mine, not from a validated instrument: the score guides, it does not diagnose; if the test is going to be a serious piece, a professional should review it or it should be replaced by a validated questionnaire used with permission.
- The app does not read `GET /assessments`: the history from another phone does not appear (only what is saved here).
- The result is not copied to the backup or synced.

## F6 stage 3: urge report

- Urges are not included in the backup or synced: the report is for this phone.
- The report counts what the user answers: an urge not closed after an hour counts as abandoned, and without saying the trigger it does not go into that list.
- The summary for the partner goes out with the periodic send (every 6 hours) and enters their next daily report; it may take up to two days for them to read it.
- If the partner turns off the weekly urge summary in their preferences, the server stops storing it; the phone does not find out.
- Decision for the user: the weekly urge summary sends, with their permission, the most frequent hour and the main trigger. If the privacy rule in `CLAUDE.md` is read strictly ("only what was blocked and when"), it would be better to trim it to the totals only or widen the rule.
- A summary queued by the phone may be lost if the event queue is full of other serious ones (limit of 200); the week already shows as sent.

- (F6, /simplify) The six trigger names are copied in `server/src/notices.ts` (`URGE_TRIGGERS`) from `UrgeTrigger`: if one is added or renamed in the app, the server has to be touched or the email loses the line. A test that compares them is missing.
- (F6, /simplify) `RecoveryStore.today()` and `JournalStore.today()` are the same pass-through to `StreakStore.today()`; `UrgeLog.calendarToday` uses the calendar day (not the logical one with day start). Product decision: unify or leave it stated.
- (F6, /simplify) `takeQuiet` could use a partial index `WHERE type IN ('dns_counts','urge_report') AND NOT reported`; `GET /assessments` and `uploaded` are not used by the app.

## Block screen, browser and statistics (2026-10-28)

- Confirm on a real phone: that `leaveBlockedPage` gets out of the blocked page in Brave, Chrome, Firefox, Edge and Samsung Internet (the bar identifier and whether it accepts `ACTION_SET_TEXT` change from one to another; on Android 10 or lower Enter cannot be pressed without a keyboard and it falls back to "Home").
- Confirm that Statistics now counts today's blocks (finding K1). If not, look with `adb shell dumpsys dbinfo com.focusguard` at whether `block_events` receives rows.
- Paparazzi snapshots of the block screen with one and with several profiles, and of a system profile: not done.
- The block screen no longer closes on its own: it remains to decide whether a way out is needed when a call comes in with the window open (today it depends on "Back" («Volver») or the 10-minute cap).

## Partner notification, adult content and manga (2026-10-28)

- Test on the phone: that when the partner accepts, "Your partner accepted" («Tu compañero aceptó») arrives with the app in the background, and that a new installation comes with "Adult content" («Contenido adulto») on.
- Add `manganato.com`, `mangakakalot.com` and other manga domains to `server/data/own_domains.txt` once it is confirmed they are still in use.
- No automated test of the default value of `adult_block_enabled` (it needs `Context`): checked by hand.

## Apply what was approved (2026-10-28)

- Test on the phone: create a request, approve it from the email with the app in the background and check, without opening the app, that the change is applied and "Your partner approved" («Tu compañero aprobó») arrives; repeat with the app closed and with two approvals in a row.
- Point 10 of `CORRECCIONES.md` (turning off strict mode with the partner): **done** (see "Strict mode with the partner"). It was noted that it required a new exit method in `ExitMethod` (`core-model`), `StrictMode.evaluateExit`, the serialisation of `StrictConfig` (backup, sync and `RestorePolicy`), the `StrictScreen` screen and a new action in `ApprovalExecutor`; in addition, with strict mode active `ChangeGuard` blocks any application, so that action has to be the exception.
- Point 5 (see and cancel pending ones): **done** (see "Visible pending requests").
- Security: it is the point that decides whether a protection change happens without the user seeing it. Run `/security-review` before merging.

## Emails and pages in the app's style (2026-10-28)

- See the emails in real clients (Gmail, Outlook, Apple Mail, light and dark): the check was with tests of the HTML, not with a client. Run the email through a client testing tool if needed.
- Changing a colour in the app requires doing it in `data/theme/tokens.json` too (the test warns); it remains pending that the app reads it from the JSON at build time and that `Theme.kt` stops repeating the values (a Gradle task that generates `ThemeTokens.kt`).
- Typography and shapes: the JSON carries the radii; the app's typography (weights) is not in the JSON and the emails use the system font.
- Brand image in the emails (logo): not done.
- Test in production after deployment: request an approval and check the email and the approve/reject pages.

## Anti-uninstall (point 18 of `CORRECCIONES.md`), what is missing (2026-10-28)

- Done: the device administrator is essential (mandatory permission and `REQUIRED` problem).
- The **deactivate administrator** screen now closes (**done**, see "Anti-uninstall, second part"). Not done: the uninstall ones outside Settings (Play Store, package installer, dragging the icon) even with strict mode off, with an exit by partner approval or wait (points 4 and 10); notice to the partner when the administrator is deactivated or the VPN turned off; reinstalling while recovering the protection from the server backup.
- Test on the phone: that `adb shell pm uninstall com.focusguard` fails with `DELETE_FAILED_DEVICE_POLICY_MANAGER` once the administrator is active, and that the app asks for the permission on opening it in an installation that did not have it.
- Limits that have to be stated in Help: safe mode, factory reset and device owner.

## Visible pending requests (2026-10-28)

- Test on the phone: create a request, check that it is visible on opening Approvals, cancel it with and without a connection and that the email link stops being valid (`GET /r/:token/approve` does not let it be approved).
- A short history of the already resolved ones (approved, rejected, expired) is still not done.
- The Home card says nothing about the pending ones; only the Protection one.
- Paparazzi snapshots of the Approvals screen: not done (the screen uses `SecureWindowEffect`).

## Strict mode with the partner (2026-10-28)

- Test on the phone with a real partner: request turning off with "Have my partner approve it" («Que mi compañero lo apruebe») (+ wait 1 min), check that the email with buttons arrives, that on approving the notification arrives and it can be confirmed, and that cancelling the exit leaves the email link without effect.
- An exit that the partner approved and the user did not get to confirm stays marked as approved until it is cancelled; it does not expire on its own. Putting a cap on it (e.g. 10 minutes like the cooldown) is a possible improvement.
- If the partner unlinks while having that method, strict mode can only be paused or turned off after linking a new one.
- Paparazzi snapshots of `StrictScreen`: not regenerated (it will be done together with the time selectors of point 9, which touch the same screen).

## Categories that fill in the profile (2026-10-28)

- Test on the phone: new profile → tick "Social networks" («Redes sociales») and see that the installed apps appear in "Apps" and the websites in "Websites" («Webs») with the notice; ticking and unticking quickly does not leave half-done entries.
- Not done: that apps of a category installed **later** appear in the list (today the category blocks them but they are not seen as an entry; 0.9.0 only allows adding to a profile all the apps you install) and that the lists arriving from the server are added "without overwriting what the user removed by hand". Both require storing exclusions per profile (new column + migration + going through `Weakening`).
- The category table is still at about 140 entries; it will be expanded with the templates of point 15.
- `Weakening` still counts unticking a category as "weakening" even if its entries stay in the list (conservative on purpose).

## Time selectors (2026-10-28)

- Test on the phone: the time picker (clock and keyboard), the slider with TalkBack, and that "− +" respect minimums and maximums. Only snapshots have been seen (Paparazzi: `selectoresDeHorario`, `selectoresDeHorarioOscuro`, `selectorDeDuracion`, `bloqueMe`); the time in "Until…" («Hasta las…») in the snapshot depends on the time zone of the PC that recorded it.
- Not done from point 9: the 24 h bar **cannot be dragged** (it only shows the range), there is no "Duplicate from another day" («Duplicar de otro día») or several slots with one gesture, and the minutes field of a profile's usage limit is still a typed number (`LimitCard`).
- The Paparazzi snapshots of `StrictScreen`, `SessionScreen` and `PanicScreen` still do not exist.

## Help and wizard (2026-10-28)

- Test on the phone: open Settings → Help, search, use "Open" («Abrir») from each card, the "?" of Strict mode and Approvals, and "Repeat the welcome wizard" («Repetir el asistente de bienvenida») (it must go back to step 1 without closing the app).
- Help: the texts are written by hand and are not generated from the function catalogue (`docs/`): the test only checks a fixed list of mandatory cards. There are 39 cards: those for the disguised icon, widgets, parental mode, Journal, Recovery and test are **done**; none names Block Me or Habits. The "?" is only on two screens; schedules, profile and adult content are missing.
- Wizard, not done: the partner and strict mode steps **only inform** (they do not open the account or activate anything; it is done later), the permissions do not have a screen each or explain "what it does NOT do", and the block test shows the example screen but does not really open a chosen app.
- The repeated wizard creates another "My first profile" («Mi primer perfil») (it does not replace the previous one).
- New Paparazzi snapshots: `ayuda`, `ayudaBuscando`, `bienvenidaObjetivo`, `bienvenidaAdulto`, `bienvenidaCompanero`, `bienvenidaEstricto`, `bienvenidaPrueba`; re-recorded `bienvenida`, `bienvenidaQueCuidar`, `bienvenidaCuando`, `bienvenidaPermisos`.

## Templates (2026-10-28)

- Test on the phone: Home → Profile templates, create one and see that its installed apps and its websites appear; an "allow only" one with its schedule; that without `app/personal/plantillas.json` the app builds and does not show "For you" («Para ti»).
- **The package names of the personal templates are a first version not checked against the phone** (some are from memory): an app with a wrong package name simply does not go into the profile. With the phone connected they have to be cross-checked with `pm list packages` and `app/personal/plantillas.json` fixed (which is not in git).
- The personal templates carry a common limit per profile, not one per app (the profile model only has a shared limit).
- Not done from point 14: "Suggestions from your usage" («Sugerencias a partir de tu uso») inside the app (propose profiles with the most used apps of 7 days). The personal templates were made by hand with the data from the test session.
- The generic templates do not include the sections inside apps (Shorts, Reels): they are activated when editing the profile.
- A template created twice creates two profiles; it does not warn about duplicates.

## Anti-uninstall, second part (2026-10-28)

- Done: the deactivate administrator screen closes unless there is an approved permission (10 min). The partner notices for administrator, accessibility and DNS already existed.
- Test on the phone (the only thing that cannot be known without it): that the text of that screen matches on Motorola's Android 15 (if it does not close, its phrases have to be added to `deviceAdminPhrases`), that the normal app page is not closed, that the approval opens the window and that `adb shell pm uninstall com.focusguard` fails with `DELETE_FAILED_DEVICE_POLICY_MANAGER`.
- Not done: layer 3 (barriers on the Play Store page, the third-party package installer, file managers and the gesture of dragging the icon), and layer 5 (reinstalling while recovering the protection from the server backup and warning of "new device" («dispositivo nuevo»)).
- Known warning: the 10-minute permission can be opened by anyone who has the phone unlocked when there are no approvals on; with them (and more so with a partner) it really costs.
- Re-recorded Paparazzi snapshots: `proteccionClaro`, `proteccionOscuro`.

## Administrator and phantom events (2026-10-29)

- Test with Help me active (it cannot be undone, so whoever has it at hand tests it): that on returning to home "Google is not on your allowed list" («Google no está en tu lista de permitidos») no longer appears and that opening the real Google app is still blocked.
- Other packages that live inside the launcher (widgets from other apps) may give the same phantom event; `WindowEvents` covers them by a general rule, not by name.
- Unchecked: `adb shell pm uninstall com.focusguard` with the administrator active (it must fail with `DELETE_FAILED_DEVICE_POLICY_MANAGER`); it was not tested so as not to risk the data.

## Timer with allowed apps (2026-10-29)

**Obsolete:** the timer was replaced by Sleep (see `DECISIONES.md`).

- Test on the phone: Timer → "Choose allowed apps" («Elegir apps permitidas») → start → that the chosen app can be opened and the rest appear blocked, and that it cannot be removed before time.
- To be decided: a Timer with repeated block **hours**, or remembering the last allowed apps for next time. Today they are chosen every time.
- **Done:** `docs/MANUAL.md` is up to date with 0.9.2.

## Breathing in Help me (2026-10-29)

- Test on the phone with a short Help me (1 minute; it cannot be undone): that the screen stays with the countdown, that "Start" («Empezar») animates the circle with each rhythm, that it can be stopped, and that the Help me card on Home opens that screen.
- Not done: gentle vibration or sound on changing phase (today only the circle and the text), remembering the last chosen rhythm, and offering the same rhythms in "Urge" («Impulso») (which keeps the fixed 4-4-6).
- The mockup (`Propuesta: Ayúdame`) does not yet show the breathing card.

## Breathing: what was left (2026-10-29)

- Done: gentle vibration and sound, remembering rhythm and settings, same rhythms in Urge, Help me at the top of Home.
- Test on the phone: that the vibration is noticeable and not annoying, that the sound is soft, and that Urge starts on its own with the last rhythm. The sound uses a system tone (there is no own audio): if it is not liked, it is changed for a short file.
- Not done: own rhythms (choosing the seconds), and a fixed duration of the exercise ("3 minutes").

## Sleep (2026-10-29)

- Test on the phone: open Sleep, choose 7:00 and look at "in X" («dentro de X»), choose "Another time" («Otra hora») with the Material picker, and **that the Motorola clock appears as allowed** (if it is not found by "see alarms" («ver alarmas»), its package has to be added). With a short test Sleep (for example, until a time 2 minutes ahead) check that the alarm rings even though everything is blocked.
- Not done: **starting later** ("in 30 or 60 minutes", like "screens off an hour before sleeping"): it requires a deferred start in the panic profile, which does not exist today; and **repeating every night** at the same time (today it is a one-off block; repetition is already covered by a "Night rest" («Descanso nocturno») profile).
- The mockup already has "Sleep" («Dormir») and "Sleep in progress" («Dormir en curso»); the manual is **done**.

## Widget fixes and end conditions (2026-10-29)

- Test on the phone: Block now with "Earlier, if something happens" («Antes, si se cumple algo») → **charger** (plug it in and see that the block is lifted within a few seconds with its notice), **Wi-Fi** (connect to the chosen network), **place** (get to the circle; with location on) and **Bluetooth** (connect the device). Also test "Only when the time runs out" («Solo cuando acabe el tiempo») (that "End" («Terminar») does not appear and that an attempt to delete it from approvals says no) and the **wait** (that "End" («Terminar») appears after the while). And that with the charger already plugged in it does not let you start.
- Test on the phone: with Help me or Sleep active, that the block notice says "Help me" («Ayúdame») or "Sleep" («Dormir») and not "Panic button" («Botón de pánico»); and that the widget shows "25 min" and, on finishing, goes back to "Nothing blocked" («Nada bloqueado») with no negative numbers.
- Not done: an "already met" friendlier than an error (for example, "the charger is already plugged in: start when you unplug it?"); deciding whether a block lifted by a condition should notify the partner (today they are not notified); and showing on Home the chosen place by its name instead of "a place" («un lugar»).
- The mockup (`Propuesta: cómo se puede terminar`) is still the one from before it was programmed. The manual already explains it (**done**).

## Image detection on screen (2026-10-29)

- Done: the pure logic (cascade, weighted vote, weights by reliability, threshold by false alarm rate, gates, confirmation window and adaptive frequency), with tests. **It now runs in the app** (GantMan and NudeNet).
- Original plan (models, prototype, acting and notifying: **done**; evaluation with more images is still pending): (1) **models**: download and convert to TensorFlow Lite GantMan (MobileNetV2, level 1) and NudeNet `320n` (level 2), with `open_nsfw` as a third candidate if it improves the results; **check their licences** before including them and do not put third-party files in without the user authorising them; (2) **prototype that only records**: capture with `AccessibilityService.takeScreenshot` (Android 11 or higher; the app supports from Android 8, so it has to be guarded), shrink to 224 px and score, measuring milliseconds per capture, battery and what fraction of captures reaches level 2; apps with a secure window return an empty capture; (3) **evaluation**: the user provides test images with a known answer and with them weights and thresholds are set (the factory values are provisional); (4) only then **act**: cover with the block screen, with the option to start by only warning; (5) decide whether the partner is notified and with what.
- Care: the capture permission is very invasive, so nothing would leave the phone and no images would be saved; the weights that the user could change by hand must not be able to weaken the filter with strict mode active.
- Measurements so far: **none**. The sizes and consumption given to the user are estimates.

### Models downloaded for evaluation (2026-10-29)

Downloaded **outside the repository** (the session's working folder, never in git) and only for local evaluation; they have not been run on the phone.

- **GantMan `nsfw_model`** (`mobilenet_v2_140_224.1.zip`, version 1.2.0, 100.6 MB, SHA-256 `22c0892695929639c16ea302996b8f64df9c52e7a6c1d874c1de1047bfe109f7`). **MIT** licence (with the caveat that it carries third-party material under other licences). It brings the model **already in TensorFlow Lite**: `saved_model.tflite`, **16.55 MB in floating point** (MobileNetV2 with width 1.4 at 224 px; SHA-256 `380f98f7…fab40`). Five classes: drawings, hentai, neutral, porn, sexy. Its own training log gives a validation accuracy of between 91 and 92 % (on its data, not ours). **Correction of what was said before**: the file that would be shipped weighs about 16.5 MB, not 3 to 4 MB; that figure would only hold after **quantising it to 8 bits**, which the package itself suggests (the version quantised for web weighs 4.1 MB), but it has not been done or measured.
- **NudeNet `320n`** (`320n.onnx`, v3.4-weights, 12.15 MB, SHA-256 `c15d8273adad2d0a92f014cc69ab2d6c311a06777a55545f2c4eb46f51911f0f`). It is a YOLOv8n **detector** (320 px input; box output with 18 body part classes), not a classifier: to use it in the cascade its detections would have to be turned into a single probability (for example, the highest score among the "exposed" classes). **AGPL-3.0 licence**: the repository declares it and the file's own metadata says Ultralytics' "AGPL-3.0 License". Including it in an APK that is distributed would oblige offering the source code of the whole app. **It must not go into the APK without an express decision from the user**; for private use without distributing the app that obligation is not triggered, but it has to be borne in mind if the repository or the APK ever become public. Permissively licensed alternative already identified: Yahoo's `open_nsfw` (BSD 2-Clause, repository archived since 2018, about 24 MB), not downloaded yet; other models with a permissive licence would also have to be searched for and checked.
- The first download of `320n.onnx` with `curl` returned a GitHub HTML page instead of the file (51 KB); it was redone with `gh release download` and the size matches the published one. It is advisable to always verify the size and signature of what is downloaded.
- Next: run GantMan and NudeNet with **neutral** images on the PC to check the input and output format and the mapping to a probability; then measure times on the phone. To run the `.tflite` on the PC a TensorFlow Lite interpreter has to be installed (additional download, not done: awaiting authorisation).

## Before publishing the code (2026-10-29)

- **Done** (AGPL-3.0, with `LICENSE` and `NOTICE`). Choose the project's licence (see the decision of 2026-10-29 in `docs/DECISIONES.md`): AGPL-3.0 if you want to use NudeNet and that modified copies also stay open; MIT or Apache-2.0 if maximum adoption is preferred, and then only permissively licensed models. Add the `LICENSE` and the third-party notices required by the licences of the dependencies and models.
- Clean everything personal from the git history (the commit with `app/personal/plantillas.json` in `claude/correcciones`) and check that no key, email or own address remains. Today `gitleaks` found no secrets, but that does not cover personal data.
- Review the name, the icon and the texts in case they coincide with third-party trademarks, and write a `README` meant for those arriving from outside.

### Experimental image logging: what was seen when building (2026-10-29)

- The APK with the model weighs **42 MB** (before 9.9 MB): 16.6 MB of the unquantised model and about 14 MB of TensorFlow Lite native libraries for four architectures (arm64 alone is 3.3 MB). Limiting the APK to `arm64-v8a` (and `armeabi-v7a` if needed) would remove about 10 MB; quantising the model to 8 bits, about 12 MB more. Neither of the two is done.
- **Not tested on the phone**: the USB connection dropped when going to install. It remains to check that the accessibility service stays on after updating (Android may ask to grant it again because of the new capture permission), that capture works, that the scores of normal screens are low (if not, try the −1 to 1 input range), the milliseconds per capture and per model, and that apps with a secure window return an error and not an image.
- With the phone's own screens it can only be checked that the circuit works and that normal content scores low; the accuracy with explicit content has to be assessed by the user with their test images.

### First measurements on the phone (2026-10-29, Motorola edge 40 neo, 0.5.7)

- **Installing** 0.5.7 over 0.5.6 with `adb install -r` **did not turn off the accessibility service** (it stayed in `enabled_accessibility_services`) even though `canTakeScreenshot` was added. There was no need to grant it again.
- **The circuit works**: `takeScreenshot` returned an image, it was shrunk to 224 px and the model scored. After a few minutes with the phone's own screens (Settings, FocusGuard) there were 5 attempts: 2 scored and 3 skipped (foreground in a trusted app), none failed.
- **Measured times**: capture between 147 and 172 ms on average; model about **106 ms** on average (107 ms the maximum) with 2 threads and the unquantised model. It is about three times more than estimated (15 to 40 ms). With one capture every 40 s that is about 0.25 s of CPU per capture (less than 1 % of the time); the battery figure is still a rough calculation, not measured: about 360 captures in 4 h of screen would be of the order of 0.3 % of battery a day. Quantising the model to 8 bits or using the GPU would shorten it; not done.
- **Scores**: all in the first band (0 to 0.1), as expected for normal screens. **That does not prove that the preprocessing is correct**: with a badly fed model low values could also come out. A positive control with the user's test images is needed, comparing the input between 0 and 1 with that of −1 to 1. Not done.
- An app with a protected window was not tested and the `logcat` record was not noted (the `FGimg` tag did not come out with the filter used); the counters on the Settings screen do work.
- State of the cascade: **only level 1 (GantMan) is in the app**. NudeNet is downloaded but not integrated, and `open_nsfw` not even downloaded.

### Pace by app (2026-10-29)

- Done and tested with unit tests (62 across `ImageCapturePlanTest`, `CaptureRiskTest`, `ImageEnsembleTest`, `ModelReliabilityTest` and `GantManOutputTest`; all pass): risk by app and by website, gradual rise, sudden drop, burst and bounded memory. **Not tested on the phone**: the USB connection dropped before installing 0.5.8.
- To be tested: in Chrome with a neutral website "one capture every 80 s (browser, more spaced out)" («una captura cada 80 s (navegador, más espaciado)») should appear; in FocusGuard's Settings, "normal pace" («ritmo normal»); and that after some safe captures the number grows. With a social or video app "more often" («más seguido») should appear; I did not test it on purpose so as not to open the user's accounts or recommendations.
- Not done: letting the user choose which categories count as risky (today fixed in the code), and being able to mark specific apps as "low risk".

### First evaluation with the user's images (2026-10-29)

Folder of 83 images provided by the user and sorted by them: **41 "safe", 22 "explicit" and 20 "doubtful"**. They were scored with a program on the PC (nobody opened or saw them); the per-image results are only in the working folder, not in the repository. Small sample and the thresholds were chosen on the same data, so **the figures are indicative, not a reliable measurement**.

- **GantMan preprocessing**: the input **between 0 and 1 (the app's) is the correct one**. Compared with −1..1 it gives more confidence (0.76 against 0.67), better recognition of the safe ones as "neutral" (mean 0.78) and fewer false alarms at 0.5 (3 of 41 against 8). What was pending is now verified.
- **GantMan alone** (porn + hentai): at 0.5 it flags 17 of 22 explicit but also **3 of 41 safe**; the highest of the safe ones reaches 0.83. To have no false alarms in this sample the threshold has to be raised above 0.83 and then it detects 10 of 22.
- **NudeNet alone** (exposed intimate parts): the highest safe one is 0.16; with the threshold just above it detects 13 of 22 explicit and 2 of 20 doubtful.
- **Weighted vote of both** (mean of logits, weights 0.70 and 0.59 by Youden's index): with no false alarms in the 41 safe ones (threshold just above 0.20) it detects **18 of 22 explicit and 9 of 20 doubtful**, clearly better than each one separately. It works because NudeNet almost always gives 0 on the safe ones that GantMan wrongly flags. The cost: two explicit ones that GantMan sees (0.77 and 0.60) and NudeNet does not are left out.
- **Floor for NudeNet** (so that an "I detect nothing" does not weigh so much): it did not improve anything in this sample; the plain mean of logits was the best.
- **GantMan's "sexy" class separates the doubtful ones**: 6 of 20 doubtful ones exceed it at 0.5, and no safe one; only 1 of 22 explicit. It suggests a **second "suggestive" level** apart from the explicit one, to watch more closely or warn with a different intensity. It is not done.
- A few images that both models score almost at zero are left out of the explicit-type set; if they were really explicit they would be false negatives of both.
- Not done: putting the real threshold and weights in the code (today they are provisional), integrating NudeNet into the app (it is AGPL-3.0, see above), and repeating the evaluation with more images and with a threshold chosen on one part of them and checked on another.

### Third model: `open_nsfw` (2026-10-29)

The same 83 images of the user (41 safe, 22 explicit, 20 doubtful), scored with a program; nobody saw them. Small sample: indicative. **File used**: `open-nsfw.onnx` (23.6 MB, SHA-256 `864bb37b…305fa`), extracted from `opennsfw_standalone-0.0.6-py3-none-any.whl` from PyPI (21.9 MB; wrapper with MIT licence; Yahoo model with BSD 2-Clause licence). Only the wheel was downloaded and the model was run with `onnxruntime`; the package was not installed and its code was not run. The app's preprocessing (whole screen at 224, values in BGR minus the dataset mean); the package's one (centre crop and a pass through JPEG) gave a somewhat better Youden (0.56 against 0.52) but cannot simply be replicated in the app.

- **Alone**: it is the weakest of the three. Youden's index 0.52, 3 of 41 safe at 0.5 or more, and with no false alarms it detects 8 of 22 explicit and 2 of 20 doubtful.
- **Threshold chosen with half of the safe ones and tested on the other half** (200 draws; false alarm rate on unseen safe ones almost the same in all, from 4.4 to 5.1 %): explicit detected, GantMan alone 59 %, NudeNet alone 68 %, `open_nsfw` alone 44 %, **GantMan + NudeNet 82 %**, GantMan + `open_nsfw` 70 %, NudeNet + `open_nsfw` 77 %, **all three 82 %**. Doubtful detected: GantMan + NudeNet 47 %, all three 48 %.
- **Conclusion**: adding `open_nsfw` to GantMan + NudeNet **does not improve** (the difference is noise) and would cost about 24 MB more and an ONNX engine on the phone. **If the project ends up with a permissive licence and NudeNet (AGPL-3.0) cannot go inside, GantMan + `open_nsfw` is the best permissive combination**: it goes from 59 % to 70 % over GantMan alone. If the project is AGPL-3.0, GantMan + NudeNet is enough.
- With a threshold that lets through about 5 % of safe captures, the confirmation of 2 out of 3 captures (already in the logic) is needed so that false alarms do not annoy.
- Not done: deciding the licence, quantising or converting the chosen model for the phone, and repeating the evaluation with more images.

### Second "suggestive" level with the other classes (2026-10-29)

The user's decision: **`open_nsfw` is left out**; it continues with GantMan + NudeNet (so, if the project is published, it will have to be AGPL-3.0). The same 83 images; indicative, small sample.

- **Classes used so far**: from GantMan only porn + hentai; from NudeNet only the maximum of five **exposed** parts. Adding the rest was tried.
- **Single signals** (detection with no false alarms in the 41 safe ones): GantMan "sexy" 7 of 20 doubtful (1 of 22 explicit); NudeNet **covered** parts (covered breast, buttocks, genitals and anus) 9 of 20 doubtful (3 of 22 explicit); "drawings" contributes nothing (hentai is already in the explicit one); NudeNet's "mild" parts (belly, armpits, feet, male chest) detect 12 of 20 doubtful but are noisy (one safe reaches 0.47) and are not used.
- **Suggestive level** = weighted vote of "sexy" (weight 0.30) and covered (weight 0.70; weights by Youden against the doubtful ones): it detects 13 of 20 doubtful with no false alarms (threshold 0.34).
- **Both levels together** (explicit OR suggestive, each threshold just above its highest safe one): 0 of 41 safe flagged, **20 of 22 explicit and 17 of 20 doubtful**.
- **With the honest test** (threshold with half of the safe ones, test on the other half): explicit only, false alarms 4.4 %, explicit 82 %, doubtful 47 %; **explicit + suggestive, false alarms 9.8 %, explicit 91 %, doubtful 91 %**. That is, the suggestive level doubles the false alarms in exchange for almost doubling what it detects of the doubtful ones.
- **Design decision**: the suggestive level does not act: it only counts as "doubtful" (watch more closely with the short pace and, if wanted, warn), and only the explicit level, after the 2 out of 3 confirmation, covers the screen. That way its false alarm share does not annoy.
- Not done: putting it in the code (`ImageResult` with a suggestive level and the weights and thresholds), integrating NudeNet into the app (YOLOv8 ONNX model: an ONNX engine on Android is needed or converting it to TensorFlow Lite), and repeating with more images.

### Sensitivity and suggestive level (2026-10-29)

- Done and tested with unit tests (`ImageAssessmentTest`: levels, thresholds valid and decreasing with sensitivity, that lowering weakens and raising does not, and that a failing model does not nullify the other). **Not tested on the phone**: the USB connection dropped before installing 0.5.9.
- To be tested: that the slider changes and stays in place when raising; **that lowering it with a linked partner creates a request and the slider goes back to its value** (and that without a partner and without strict mode it does go down); that with strict mode active it does not go down; that the partner receives the request text; and that on approving it the value changes.
- Not done: putting NudeNet in the app (YOLOv8 ONNX model; an ONNX engine on Android is needed or converting it to TensorFlow Lite) and then recalculating the sensitivity thresholds for the two models; having the suggestive level be able to warn with a notification (today it only watches more closely); and repeating the calibration with more images.

### Sensitivity tested on the phone (2026-10-29, 0.5.9)

- 0.5.9 installed over the previous one with `adb install -r`: the accessibility service stays on and the logging keeps running. Log measurements: capture between 112 and 220 ms, model between 80 and 90 ms.
- The slider shows five steps with "Medium" («Media») by default. **Raising** from Medium to Maximum: applied on release. **Lowering** from Maximum to Low on this phone (no account signed in, no partner and no strict mode): applied. It was left at Medium again.
- **Not tested**: lowering with a linked partner (this phone has no account signed in, so there is no partner and it would have sent a real request); lowering with strict mode active; and the partner receiving the request and, on approving it, the value changing. The logic of `ImageSensitivity.weakens` has unit tests, but the path through `ChangeGuard` with `viaPartner` has only been checked by reading the code.
- To bring NudeNet to the phone: the ONNX Runtime engine for Android (`onnxruntime-android` 1.31.1, 55 MB the AAR with four architectures) weighs much more than TensorFlow Lite, which is already in the app (the `tensorflow-lite` 2.16.1 AAR is 6.2 MB). It is advisable to convert NudeNet to TensorFlow Lite and check with the same 83 images that its scores do not change.

### Image detection that blocks and warns (2026-10-29, 0.5.11)

- Done and tested with unit tests (`ImageResponderTest`, `ImageAssessmentTest`): the explicit blocks (immediately if clear; if doubtful, with 2 out of 3 captures), the suggestive offers to block with a notification at most once every N minutes (1, 2, 5, 10, 15 or 30; default 5), and turning off detection or lowering its sensitivity goes through `ChangeGuard`.
- Tested on the phone: the new card ("Detect images" («Detectar imágenes») switch, minutes of the notices, sensitivity); turning off and on without a partner or strict mode works. **Not tested**: that the explicit really blocks, that the notification comes out with its "Block now" («Bloquear ahora») button and that the button closes the app (content that the model flags is needed; the user tests it), turning off with a linked partner and with strict mode, and the partner receiving the request.
- **NudeNet converted to TensorFlow Lite**: in WSL (Ubuntu 24.04, isolated environment `~/conv`) with Ultralytics 8.4 (`litert` format) `320n_w8a32.tflite` was obtained, **3.25 MB** (8-bit weights, input `[1,3,320,320]` in floating point, output `[1,22,2100]`). The 32-bit variant failed because of a tooling error (`duplicate registrations for aten.miopen_batch_norm.default`). **Compared with the ONNX version on the 83 images: correlation 0.999 in the exposed and covered parts, mean difference 0.006 and maximum 0.058**; with the threshold just above the highest safe one it detects the same (13 to 15 of 22 explicit; the difference is noise). It serves as a substitute for the ONNX. The files are only in the working folder, not in the repository (NudeNet is AGPL-3.0).
- Points 1 and 2 of this list are **done**. Original list: (1) put `320n_w8a32.tflite` in `app/modelos/models/` (ignored by git) and integrate it as the second level of the cascade (prepare the image like NudeNet: square with black padding at the bottom and right, 320 px, 0 to 1, channels first; take the highest score of the five exposed parts for the explicit and of the four covered ones for the suggestive); (2) recalculate the sensitivity thresholds for the vote of the two models (with the 83 images: explicit 0.20 with no false alarms and suggestive 0.34, as a starting point) and the weights (GantMan 0.70 and 0.59 NudeNet for explicit; "sexy" 0.30 and covered 0.70 for suggestive); (3) repeat the evaluation with more images and a threshold chosen on one part and checked on another; (4) delete the WSL `~/conv` environment when it is no longer needed.

## Pending items for next week (decided on 2026-10-29; not done now)

Reminder set in the user's calendar for **Tuesday, 3 November 2026 at 8:00** (when their weekly session resets). In order:

Status at 0.9.2: **done** 1 (Help), 3 (installation), 4 (licence) and 6 (`COMPARATIVA.md`).

1. **Help at 100 %**: add to the Help section (`HelpTopics`) all the new functions (image detection with its two levels, sensitivity and its protection, the notices and the "Block now" («Bloquear ahora») button, how it is turned off and what protects it, the conditions to end a Block now, Sleep, Help me with breathing, the widgets, the templates, anti-uninstall, the capture pace by app and website…). Goal: that **100 % of the application's functions** are explained; `HelpTopicsTest` already fails if the card of a mandatory function is missing: expand its list.
2. **Upload everything to the repository and `push` to `main`**: today there is a stack of branches (`claude/…`) with open unmerged PRs; merge them in order, resolve conflicts and leave `main` up to date. **Only when the user confirms it that day**, and checking first that no third-party model or personal file goes in (`app/modelos/`, `app/personal/`).
3. **README up to date with instructions to install everything**: server (Docker, `.env`, nginx or Caddy, backups, Firebase for push notifications, email with Resend), building and signing the app (JDK 17, Android SDK, keystore), installing on the phone and the image models (where to put them and where to download them from). **Include the changes needed for each service** (server, DNS/AdGuard, Firebase, email, domain and certificates) **and for each phone** (accessibility, usage, overlay, unrestricted battery, device administrator, location and Bluetooth permissions; particularities of Xiaomi, Samsung, Motorola, Pixel and Huawei; Android 11 or higher for image detection).
4. **Add the licence** to make the repository public. The user says they had already indicated which one; no express choice remained in the conversation, but having decided that GantMan (MIT) and NudeNet (**AGPL-3.0**) continue to be used, the consistent one is **AGPL-3.0**. **Confirm it with the user before adding the `LICENSE`**, along with the third-party notices and the history cleanup (the commit with `app/personal/plantillas.json` in `claude/correcciones`).
5. **Install the `/brag` skill and create a presentation** of the application.
6. **Compare with the competition**: all the features of this free app against what is on the market, **free and paid** (Covenant Eyes, Accountable2You, Bark, Qustodio, Canopy, Net Nanny, Forest, Freedom, Opal, AppBlock, Digital Wellbeing, Family Link, Block Me, Ever Accountable, etc.), with a table by function and what this app does not have. Search for and cite sources; do not invent features.

### Vigilance and NudeNet in the app (2026-10-29, 0.5.12)

- Done and tested with unit tests: vigilance (`ImageVigilanceTest`: times, renewal, scope, intensity, settings, what weakens), NudeNet's output (`NudeNetOutputTest`: which classes count) and the thresholds by set of models. It builds and the release APK is generated (45 MB, with both models). **Not tested on the phone**: it was disconnected before installing 0.5.12.
- To be tested on the phone, in order: (1) **that NudeNet loads** with the app's TensorFlow Lite 2.16.1 engine (the model was generated by a newer version of the tools and could use operations that this engine does not know; if it fails, the card will say "NudeNet is not in this version" («NudeNet no está en esta versión») and the system log, tag `FGimg`, will say why; the solution would be to upgrade the engine to LiteRT); (2) that the scores of normal screens are still low and how long each capture takes with both models (before 80 to 90 ms with GantMan); (3) that with content that NudeNet flags the card counts explicit or suggestive ones; (4) **the parity test**: put on the phone one of the "safe" captures with a NudeNet score other than zero on the PC and compare with what the app gives, in case the image preparation on Android differs from that of the PC; (5) that after a block the card shows "Vigilance active" («Vigilancia activa») and the pace drops; (6) that lowering vigilance with a linked partner or with strict mode is not applied.
- Not done: running the parity test with many images on the phone (today it is only compared on the PC); measuring battery consumption with both models; recalculating weights and thresholds with more images; and having vigilance also shorten the times of trusted apps (today they are never captured).

### Vigilance and NudeNet tested on the phone (2026-10-29, 0.5.16, Motorola edge 40 neo)

- **NudeNet loads and runs** with the app's TensorFlow Lite 2.16.1 engine (the fear that the converted model used unknown operations did not come true). With both models, a capture takes about **90 to 340 ms** of scoring (the first one, with loading, 450 ms; usually 100 to 200 ms) and about 50 to 130 ms of capture. NudeNet delegates 190 of 256 nodes to XNNPACK (103 partitions): it could be sped up, not done.
- **Parity with the PC**, with a "safe" capture of the user shown in Google Photos and scored by the app: NudeNet exposed parts 0.006 (PC 0.005) and covered 0.136 to 0.145 (PC 0.116). They match. GantMan gave 0.63 to 0.68 (PC 0.83): less similar, to be expected because on the phone the capture includes the status bar and the viewer's interface and GantMan receives the screen squashed to 224×224; it was not investigated further.
- **Bug found and fixed**: image blocking **was silently discarded** when the service did not yet know the foreground app (for example, just after starting), because `currentState` is only filled with the first window change. Now the active window is asked as an alternative (`foregroundState()`). With the fix, the capture flagged as explicit twice in a row blocked (log: `decisión=BLOCK`) and went to home.
- **"Maximum" («Máxima») sensitivity flags safe images as explicit** (the combined vote of a safe image came out at 0.12 and the Maximum threshold is 0.10), as calculated: it is the step that lets about 20 % of the safe ones through. With that step and the 2-capture confirmation, that image was blocked. It is not a bug, but the user should know it: Medium (0.21) flagged no safe one in the sample.
- **Vigilance verified**: after a block, 15 minutes of vigilance (in the log, «vigilancia=851s» and going down); in the browser the time between captures went from 68 s to **34 s** (half, medium intensity), after the 6.8 s burst that follows everything suspicious. The card shows "Blocks" («Bloqueos») and "notices sent" («avisos enviados») (the counter line did not come out because of a mistake of mine, now fixed) and "Vigilance active: N min left" («Vigilancia activa: quedan N min») (also missing and now there).
- **Limitation**: vigilance and the flag count live **in memory**; if the accessibility service restarts (update, the system kills it, or a testing tool such as `uiautomator`, which disconnects the accessibility services for a moment), they are lost and vigilance starts again from zero. Possible improvement: save until when vigilance lasts with the wall-clock time.
- Untested: the suggestive notification with its "Block now" («Bloquear ahora») button (content that gives "suggestive" is needed), the partner receiving the block notice, and lowering vigilance or turning off detection with a linked partner or with strict mode.

### Dynamic mode (2026-10-29, 0.5.18)

- Done and tested with unit tests (`ImageAdaptationTest`: levels by times and period, that it goes down with time, cap, exact limit of the period, that the off mode and future hours are not counted, time factor, sensitivity that never goes below the chosen one, vigilance duration with cap, settings and what weakens, history with cap and cleanup, and recoverable vigilance). It builds and the APK is generated. **Not tested on the phone**: it was disconnected before installing 0.5.18.
- To be tested: (1) that a block raises the level to 1 (in the log, `nivel=1`) and the card shows "Dynamic mode" («Modo dinámico»); (2) with three blocks, level 2; (3) that **after forcing a service restart** (a `uiautomator dump` is enough) the vigilance and the level persist (they are not lost); (4) that once the period passes the level goes down (it can be checked by choosing 6 h and waiting, or testing with the time); (5) that the applied sensitivity rises one step per level (the user has it at "Maximum" («Máxima»), which is already the cap: it has to be lowered to "Medium" («Media») to see it) and comes back; (6) turning off the mode or shortening the period with a partner or strict mode.
- Not done: being able to see the incident history (today only the count on the card); distinguishing a clear block from a doubtful one when counting it; and a false alarm cap that prevents a streak of false blocks from raising the sensitivity up to "Maximum" («Máxima»).

- 2026-10-29, test of dynamic mode on the phone: a pace bug was found and fixed. With the screen still, a doubtful capture was reused ("no changes" («sin cambios»)) and each reuse renewed the burst of captures every 3 s, so the pace did not grow again. Now a reused result does not renew the burst (`CaptureScheduler.record(..., fresh)`, with a test) and on the phone the pace grows again (17 s, 25.5 s, 51 s). **Still not tested on the phone** is that a block raises the level to 1 or 2, that it survives a service restart and that it raises the applied sensitivity: the test image came out safe this time and a screen that the program flags as explicit is needed.
- 2026-10-29, second pass on the phone (0.5.18): with an image that the program flags as explicit (0.94) it blocked, the level went to 1 and, with more blocks, to 2; the vigilance lasted 420 s at level 1 and 600 s at level 2 (5 min plus half per level), as the rule says. Still unchecked: that the applied sensitivity rises one step per level (the user has it at "Maximum" («Máxima»), the cap), that the level goes down once the period passes, the real service restart and the mode with a partner or strict.

### 2026-11-03 (0.5.19)

- Untested on the phone (it was disconnected): the new pace (1 s for 2 minutes and then growing; see the intervals in the `FGimg` log and measure battery drain), that FocusGuard's accessibility screen closes without permission and opens with it, and that the adult block screen shows the words.
- Done on 2026-11-04 (0.5.21): list of apps whose text the adult filter does not read (by default the notes and productivity ones; the user's ones with approval). Tested on the phone only that Obsidian is no longer blocked on opening it; the app picking screen and the approval with a partner are untested.

### Review of "several partners" (2026-11-04, high `/code-review`)

- Fixed: the daily report spent the DNS and urge totals with the first partner (now they are marked as counted when all the partners with a report received it); "People you help" («Personas a las que ayudas») only showed the pending requests of the main partner; `DESPLIEGUE.md` said migrations 1 to 11. With tests.
- Not done, on purpose: (1) a **rejection** by one closes the request for everyone, although "it is enough for one to approve"; it has to be decided whether a rejection should wait for the others or for it to expire; (2) the request still stores a "main" `partner_id` and the other recipients only live in the tokens: a `request_recipients` table would be cleaner; (3) in the block summary, a partner who was still within their 10-minute wait loses those blocks when another one does receive them; (4) with several partners, the Account card shows two "Ask to be removed" («Pedir que me quite») buttons (the main one's and the list's).
- Not run: full `/simplify` and `/security-review` (the latter needs a session whose directory is the repository). The pending security reviews of #10, #12, #14 and #19 are still not done.

### Version 0.6.0 (2026-11-08)

- Done and tested on the phone (Motorola edge 40 neo): "Each app separately" («Cada app aparte») limit with its notification of what is left, profile lock with wait, uninstall approved by the partner (rejection and approval by email) and the new image detection values. Unit tests of the app and the server pass (1016+ and 166).
- Untested on the phone: the other exit methods of the lock (charger, PIN, "ask and wait", partner); the prior 24 h or 72 h wait before sending the uninstall email.
- Not done, on purpose: the lock is not included in backups or sync; "turn off all profiles" no longer stops at the first one with a lock (**done** in 0.9.1); if the scope of a limit changes with the counter halfway, the shared counter is left unused.
- **Emails with design**: the HTML was not arriving through the send queue; fixed (migration 13). It remains to see how they render in real Gmail, Outlook and Apple Mail and, above all, in dark mode.
- **Image detection**: the thresholds of steps 4 and 5 and the default values come from 13 Instagram captures (false alarms) scored on the PC; the folder of 83 labelled images no longer exists, so it was not measured how many real detections are lost. There is a vicious circle to be decided: each false block counts as an incident, raises the dynamic mode level and with it the sensitivity. Options: count only the very clear blocks, or have dynamic mode not raise the sensitivity.
- The VPS server and the `claude/deteccion-de-imagenes` branch had not been merged with `main` until this release.

### Version 0.7.0 (2026-11-09)

- Done with unit tests: several blocks on the same day, partner panel (notices and protections, by mode). **Untested on the phone**: it was not connected at the end.
- Not done: having the panel also decide the notices that the server generates; applying the approval of a panel change in parts (today the whole panel is applied); notifying the partner that the panel changed.

### Versions 0.9.1 and 0.9.2

- Test on the phone: start selector in "allow only this" (also with Help me and Sleep), PIN on rotating, approvals by email, second partner and PIN recovery.
- 0.9.2 image thresholds: see in use whether hands or pink tones still trigger (`FGimg` log). They replace those of steps 3 to 5 noted above.
