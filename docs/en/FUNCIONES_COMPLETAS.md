[English](FUNCIONES_COMPLETAS.md) · [Español](../FUNCIONES_COMPLETAS.md)

# Full feature catalog

FocusGuard is our own version that combines the best of two blocking apps: a productivity blocker (profiles, schedules, limits, strict mode) and an adult content blocker with recovery support (partner, DNS, urges, streaks). All features are always available: there are no paid plans, free-version limits, ads or license checks. The backend is your own VPS.

This catalog complements `ESPECIFICACION.md`. Where they differ, this document prevails. Each feature states its phase (F1 to F6, see `ROADMAP.md`).

Conventions: **[App]** runs on the phone; **[Srv]** needs your own server.

"(Pending)" marks what is not in the code of version 0.9.2 and "(Partial)" what is half done. Not every unmarked row has been checked one by one. Phase "—": no phase assigned.

---

## A. App blocking

| # | Feature | Phase |
|---|---|---|
| A1 | Block list mode: the chosen apps are blocked | F1 |
| A2 | Allow list mode: everything is blocked except what you choose; system apps, phone, emergencies and the app itself are left out | F1 |
| A3 | Foreground app detection (see `ESPECIFICACION.md` 1.1) | F1 |
| A4 | Full-screen block screen; if the overlay permission is missing, an activity of its own with the same content | F1 |
| A5 | On blocking, send to the home screen | F1 |
| A6 | Close Picture-in-Picture windows of the blocked app | F2 |
| A7 | Collapse floating windows and popups of blocked apps (option) | F3 |
| A8 | Pause the music or video of the blocked app (media session control) | F2 |
| A9 | Prevent background playback of blocked apps. (Partial) It only pauses when blocking the app that is on screen | F2 |
| A10 | Automatically add newly installed apps to the profile (per-profile option) | F2 |
| A11 | Block new apps by default for a period after they are installed (global "newly installed apps" switch) | F3 |
| A12 | Block by category, with a table of app and website categories downloadable from the server | F3 |
| A13 | Recommended apps when choosing what to block: the 5 apps or websites you use most, and the related websites of the chosen apps. (Pending) | F2 |
| A14 | Ignored list (they do not count in statistics and are not blocked), with editable default values | F2 |
| A15 | Block purchase dialogs inside apps | F4 |
| A16 | Detect real split screen (system divider, or two windows sharing the screen, for 0.4 s) and block if one of the apps is blocked; with strict mode any split is closed | F2 |
| A17 | Block the background task manager and user switching | F4 |
| A18 | Block the pull-down notification panel (option) | F3 |
| A19 | Block the power off and restart menu | F3 |
| A20 | Block the extreme battery saving mode | F4 |

## B. Website blocking

| # | Feature | Phase |
|---|---|---|
| B1 | Reading the address bar of at least 38 browsers, with a table updatable from the server. (Partial) The included table has 38 rows but 32 distinct browsers; the server only adds identifiers | F1 |
| B2 | Blocking by domain (with subdomains) or by keyword in the domain or anywhere in the URL | F1 |
| B3 | Configurable redirect on blocking (blank page by default). It cannot point to adult websites or to items on the block list | F2 |
| B4 | Detection of incognito tabs | F2 |
| B5 | Block unsupported browsers (those that cannot be read), with an editable exception list | F2 |
| B6 | Allow list for websites | F2 |
| B7 | Import websites or keywords from a text or CSV file (one per line, validated) | F2 |
| B8 | Block browsers inside other apps (web views) for the chosen apps or for all; suggest the detected apps | F3 |
| B9 | Forced safe search: on YouTube only with the DNS filter; without VPN, on Google, Bing, Yahoo, Yandex and DuckDuckGo (Android 11 or later) | F3 |
| B10 | Report a wrong block from the block screen (sent to the server to review the list) | F4 |

## C. Content inside apps (sub-apps)

Each one is an independent switch. When it is detected, the app goes "back". The view identifiers are downloaded from the server, because they change with each version of those apps.

YouTube Shorts · YouTube search · Instagram Reels · Instagram Stories · Instagram search · Instagram direct messages · Snapchat Stories · Snapchat Spotlight · Snapchat Community · Facebook Reels · WhatsApp channels · WhatsApp status · X search. Phase F3.

(Pending): Telegram search, image and video search in search engines, and purchases in store apps and shopping websites (only the blocking of purchase dialogs, A15, exists).

## D. Adult content

| # | Feature | Phase |
|---|---|---|
| D1 | Global switch; turning it off requires approval (section I) | F1 |
| D2 | Domain and word lists from the server, with a local copy and incremental updates, plus the user's own | F4 |
| D3 | Word matching on screen text and address bar (normalized, see `ESPECIFICACION.md` 5) with an exception list | F4 |
| D4 | Comparison of the domain without `www.` and also of the main domain if it is a subdomain; ignore new tabs | F4 |
| D5 | Own DNS filter through a local VPN that captures only DNS (see `BACKEND.md` 6); allows excluding apps | F4 |
| D6 | Automatic reactivation: if the block is turned off for a while, it turns itself back on | F4 |
| D7 | Adding to the allow list requires typing a confirmation phrase by hand ("confirmo que este elemento no es pornográfico", meaning "I confirm that this item is not pornographic") | F4 |
| D8 | Your own DNS records blocked queries per device and feeds the report to the partner | F5 |
| D9 | Detection of explicit images on the phone (Android 11 or later), with sensitivity, dynamic mode, blocking of private tabs and "Prepare browsers" («Preparar navegadores») | — |
| D10 | Apps whose text the adult filter does not read (notes, documents, calendar…), extendable by the user | — |

## E. Profiles and schedules

| # | Feature | Phase |
|---|---|---|
| E1 | Several profiles with a title and emoji | F1 |
| E2 | Schedule condition (intervals per day of the week, they can cross midnight) | F1 |
| E3 | Location condition (geofence with radius, and inverted mode: active when outside) | F3 |
| E4 | Wi-Fi condition (by network name) | F3 |
| E5 | Condition by usage time limit and by number of opens | F2 |
| E6 | Charger condition | F3 |
| E7 | Bluetooth condition (connected device). It does not exist in the original app; it is added | F5 |
| E8 | Combine conditions with all (AND) or any (OR); custom combination screen | F2 |
| E9 | Pause a schedule for a while, with a warning before the pause ends | F2 |
| E10 | Warning countdown before a schedule starts | F3 |
| E11 | Schedule preview: title, tags, sessions, progress, what it blocks, used and allowed limits, pause history, countdown | F3 |
| E12 | Detection of conflicting schedules (same days, same mode, overlapping intervals) with an explanatory screen | F3 |
| E13 | Duplicate schedule | F2 |
| E14 | Schedule templates (13): back to school, Black Friday, New Year, spring renewal, summer vacation, focus, app limit, me time, at home, study, digital detox, night wind-down, mindful morning. Separately there are profile templates (social media, video, games, gambling…) in Profiles → Templates (Perfiles → Plantillas) | F3 |
| E15 | Lock profile editing until a given time | F2 |
| E16 | Mindful editing: with strict mode off, opening a schedule to edit it requires waiting 10 seconds with a warning | F3 |
| E17 | Configurable start-of-day time (affects daily limits) | F2 |
| E18 | "Block Me" schedule: simple schedule by day of the week with emergency time | F3 |

## F. Quick Block, Pomodoro and panic button

| # | Feature | Phase |
|---|---|---|
| F1 | Quick Block: block now with a quick list and a duration; block or allow modes | F2 |
| F2 | Pomodoro: 25 min of focus, 5 of break, 4 sessions (configurable), notification on phase change | F2 |
| F3 | Button in the system's Quick Settings | F3 |
| F4 | Home screen widgets: Quick Block, schedules, "help me" and active days | F4 |
| F5 | Four icon shortcuts (long press): Help me, Block now, Remove blocks (with approval if there is one) and I have an urge | F3 |
| F6 | **Panic button ("help me")**: the user chooses a time and for that time maximum blocking is activated; it cannot be turned off until it ends. Countdown visible in the app and in the widget. On activation the partner can be alerted | F3 |
| F7 | Quick Block card on the main panel, hideable. (Partial) The button is on Home, but it cannot be hidden | F2 |
| F8 | Sleep: total blocking until wake-up time, with no way back, with the alarm and the chosen apps | — |

## G. Usage limits

| # | Feature | Phase |
|---|---|---|
| G1 | Time limit per app or website (1 s counter while it is in the foreground) | F2 |
| G2 | Open limit (counts if 30 s or more have passed since the previous one) | F2 |
| G3 | Daily or hourly period | F2 |
| G4 | Persistent notification with what is left | F2 |
| G5 | Warning before the limit runs out | F2 |
| G6 | Specific screen when the limit ends | F3 |
| G7 | The limit is shared among all the apps and websites of the profile or each one has its own ("Each app separately" («Cada app aparte»)) | F2 |
| G8 | The pinned notification says how much you have used and how much is left of the closest limit (turned off in Settings → Alerts (Ajustes → Avisos)) | F2 |

## H. Strict mode and app protection

| # | Feature | Phase |
|---|---|---|
| H1 | States and options of `ESPECIFICACION.md` section 4 | F2 |
| H2 | Exit methods: timer, follow schedules, charger, PIN, wait and partner approval, and their combinations | F2 |
| H3 | Extend the exit timer with strict mode running. (Pending) The configuration cannot be changed while it is active | F2 |
| H4 | Device administrator to prevent uninstalling and force stop | F2 |
| H5 | **Boot lock:** after restarting, show an overlay until the services are ready, so there is no access gap (only in the first 5 minutes after boot) | F4 |
| H6 | **Block restarting the phone:** if strict mode is active, close the power menu | F3 |
| H7 | **Blank screen on entering protected settings**, if the app has administrator permission | F2 |
| H8 | Backup and restore of the strict mode configuration | F4 |
| H9 | PIN or pattern to open the app; if forgotten, a recovery code is sent to the email | F2 |
| H10 | Change the app icon (several aliases) to disguise it | F5 |
| H11 | Alert to the partner when accessibility is turned off, when the pattern is forgotten, on uninstall and on factory reset. (Partial) There is no alert on factory reset | F4 |
| H12 | Emergency unlock with friction: introduction, why you blocked it, what you gain, how you would feel, commitment phrase typed by hand, wait, success. Configurable quota (3 per week by default, 5 minutes each) and alert to the partner. (Partial) The quota is fixed, not configurable | F3 |
| H13 | Profile lock, without strict mode: it cannot be turned off, paused, edited or deleted until the chosen exit methods are met (wait, request and wait, charger, PIN, partner) | F2 |
| H14 | Deactivating the administrator (uninstalling) with a linked partner is always approved by the partner by email; the Approvals wait, if any, comes before sending | F4 |
| H15 | Partner panel: choose which alerts the phone sends, in "Alert them about what happens" («Avisarle lo que pasa») and in parental mode (turning one off is approved by the partner) | F5 |
| H16 | Partner panel: choose which strict mode protections apply with a partner without activating strict mode, per mode; includes "They approve profile changes" («Los cambios de perfiles los aprueba él») | F5 |

## I. Approvals and partner

See `ESPECIFICACION.md` sections 7 and 8. Additions:

| # | Feature | Phase |
|---|---|---|
| I1 | Real partner by email (single-use link, with a confirmation page) | F4 |
| I2 | "Be my own partner": 24 or 72 h delay, long phrase or steps | F3 |
| I3 | "I help a partner and I block myself too": mutual relationship; each one is the other's partner | F5 |
| I4 | The partner confirms their email before becoming active; if they unsubscribe from the alerts there is a screen to resume them | F4 |
| I5 | Change or remove the partner: the partner approves or rejects | F4 |
| I6 | Alert to the partner when the user tries to open something blocked (it does not exist in the original; it does here) | F4 |
| I7 | Parental mode: a "child" device managed by a "parent"; if the child uninstalls, the parent gets an alert | F5 |
| I8 | Paid instant approval: omitted | — |
| I9 | Up to three partners: each request reaches all of them and it is enough for one to approve | — |

## J. Notifications

| # | Feature | Phase |
|---|---|---|
| J1 | Clear and save the notifications of blocked apps; screen to see them | F3 |
| J2 | Hide the system "app running in the background" notice for 24 h | F3 |
| J3 | Configurable alerts: blocked apps, limit reached, streak, before a schedule starts, before a limit ends, when a schedule or Quick Block ends, before a pause ends, statistics, weekly report, Pomodoro, daily motivation | F3 |
| J4 | Optional scheduled reminders of your own (daily at fixed times) | F5 |

## K. Statistics and insights

| # | Feature | Phase |
|---|---|---|
| K1 | Usage time, opens and screen unlocks, per app and per day | F3 |
| K2 | Website and incognito statistics, each activated separately | F3 |
| K3 | Insights: daily and weekly comparison, longest streak of continuous use and of rest, blocking sessions | F5 |
| K4 | Weekly report | F5 |
| K5 | Mood log with optional automatic prompt | F5 |
| K6 | Daily trend badge | F5 |
| K7 | *Time nudge* without blocking: 15 minutes of use in an hour, one hour wait between nudges | F5 |

## L. Recovery and habits

| # | Feature | Phase |
|---|---|---|
| L1 | Streaks: days achieved, calendar, reasons for losing it, pause, milestones 1, 3, 7, 14, 30, 50, 100, alerts so as not to lose it | F5 |
| L2 | Streak goals, reset and restore (restoring requires approval) | F5 |
| L3 | **Urge mode:** countdown when facing the urge, messages ("an urge lasts about 20 minutes"), breathing exercise and built-in distraction activities | F5 |
| L4 | Journal with "what I could have done better" and a planner of up to 3 activities per day that cannot be edited afterwards | F5 |
| L5 | Step-by-step recovery program, with identification of triggers | F6 |
| L6 | Addiction test (questionnaire with severity score), score stored on your own server | F6 |
| L7 | Urge report (when, what time, what triggered it) visible to the user and, if they allow it, to the partner | F6 |

## M. Customizable block screen

| # | Feature | Phase |
|---|---|---|
| M1 | Own colors, emoji, background, image and message, with preview. (Partial) There is no own image | F3 |
| M2 | A different message when a particular app is blocked (for example, when trying to uninstall) | F3 |
| M3 | **Block timer:** for a chosen duration you cannot leave the screen. (Pending) | F4 |
| M4 | Rotating motivational messages | F3 |

## N. Account, sync and backups

| # | Feature | Phase |
|---|---|---|
| N1 | Own account with email and password (no social network sign-in) | F4 |
| N2 | Backup on the server: profiles, apps, websites, schedules, Wi-Fi, limits, Pomodoro, history, settings, block screen, statistics and strict mode. (Partial) It does not include statistics or history | F4 |
| N3 | Export and import the configuration to a local file | F2 |
| N4 | Sync lists (words, websites, apps) and switches across several devices | F5 |
| N5 | Device registration for push notifications | F4 |

## O. Help and setup

| # | Feature | Phase |
|---|---|---|
| O1 | Step-by-step permissions wizard: accessibility, usage, overlay, administrator, unoptimized battery, autostart for manufacturers that require it | F1 |
| O2 | Troubleshooter: stack of steps with what is missing | F3 |
| O3 | Onboarding with questions and a blocking test | F3 |
| O4 | General settings: language, light and dark theme, start-of-day time, blocking, statistics, notification and time nudge settings, and developer mode. (Partial) The theme follows the system's; there is no language or theme selector, nor developer mode. The time nudge is in Progress | F2 |
| O5 | Crash log in Settings: stored on the phone, can be copied or deleted | — |
| O6 | "Support the project" («Apoyar el proyecto») in Settings: opens Ko-fi; unlocks nothing (later than 0.9.2) | — |

---

## Out of scope

These are left out because they add nothing to blocking and would require community and moderation: coins and redemption, community, posts, chat between users, partner finder among strangers, public leaderboard, courses and academy, support chatbot, group sessions, subscriptions, ads, referrals, free trials, license checking and pirated version warnings.

They may be considered later, but none is needed to have a complete blocking and partner version.

## Phase map

- **F1:** core (apps, websites, profiles, schedules, block screen, permissions wizard).
- **F2:** limits, Quick Block and Pomodoro, strict mode, local approvals, basic statistics.
- **F3:** advanced conditions, sub-apps, templates, customizable screen, panic, emergency, notifications.
- **F4:** server, partner, full adult content, DNS, backups.
- **F5:** recovery extras, insights, multi-device sync, parental mode.
- **F6:** recovery program, test and urge report.
