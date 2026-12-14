[English](ESPECIFICACION.md) · [Español](../ESPECIFICACION.md)

# Behavior specification

Description of what the app must do. The numbers are reasonable, adjustable starting values. Where it says "open decision" you have to choose and write it down in `DECISIONES.md`.

## 1. Detection

### 1.1 Foreground app
- Base: accessibility service with window change events. It is the main source.
- Fallback: query of usage events (`UsageStatsManager`) for the last hour, every 300 ms while the screen is on and there is at least one active profile. It stops with the screen off.
- Always ignore: the app itself, the system UI and the launcher, the keyboard and the dialer you are using, even if you have changed them.

### 1.2 Web pages
- The accessibility service reads the browser's address bar. A browser → address bar view identifier table is needed. It must be updatable from the server without publishing a new version.
- Browsers to support at the start: Chrome, Firefox, Edge, Brave, Opera, Samsung Internet, DuckDuckGo, Vivaldi, Kiwi.
- Unsupported browser: option to block it entirely.
- Browsers inside other apps (Facebook, Instagram, Line) and generic web views: detect them by the class of the activity or view and treat them as a browser.
- Domain matching: "contains" (the domain appears in the URL) or "exact" (only the domain and its subdomains). It is normalized by removing the protocol, `www.` and the tracking parameter.

### 1.3 Content inside apps
Independent switches, each with its own view identification (updatable from the server):
- YouTube Shorts (vertical list of Shorts).
- Instagram and Facebook Reels.
- Instagram search, Telegram, Snapchat Stories.
- Image and video search in search engines.
- Purchases inside store apps.

## 2. Blocking decision

Evaluation order, from highest to lowest priority. The first rule that blocks wins:
1. Exceptions: apps that are never blocked (phone, emergencies, the app itself).
2. Current pause (strict mode paused, emergency unlock granted).
3. Profile active now (see section 3) that includes the app or website, in "block" mode. In "allow only this" mode, everything not on the list is blocked, except the home screen selector. Ignored apps are not blocked by any profile; in Help me and Sleep the user chooses (by default, they are free there too).
4. Usage limit used up.
5. Adult content (section 5).
6. Switches for content inside apps (1.3).

Result: the decision states the reason, to show it on the block screen and for the alert to the partner.

## 3. Profiles

A profile groups: apps, websites (with match type), sub-apps, Wi-Fi networks, usage limits, and conditions.

Activation conditions (you choose whether all must be met, the default, or one is enough; those not defined are not evaluated):
- **Schedule:** intervals per day of the week (start and end, can cross midnight).
- **Wi-Fi:** active when the phone is connected to one of the networks on the list.
- **Location:** active within a radius (100 m by default) of a point.
- **Charger:** active while charging.
- **Bluetooth:** active with one of the devices on the list connected.
- **Manual / Quick Block:** active until a set time.

A profile can be enabled or disabled and paused until a given time. There is a special profile for strict mode (section 4) that is not shown in the normal list.

### Usage limits
- Types: usage time, number of opens, and "no more than N minutes in a row".
- Periods: hourly, daily, weekly.
- When the limit is reached, the app stays blocked until the next reset of the period.
- A countdown on the block screen shows how long until the reset.

### Quick Block
Immediate blocking with a quick list of apps and websites and a chosen duration. Modes: block list or allow list.

### Pomodoro
Focus 25 min, break 5 min, 4 sessions by default, configurable. During focus it blocks the chosen list; during the break it does not. Each phase ends with a notification.

## 4. Strict mode

It prevents the user from getting around their own blocks.

### States
- **Inactive:** not configured.
- **Waiting:** configured, outside its schedule.
- **Active:** within its schedule.
- **Paused:** pause in force until a given time.

### What it protects (options, they combine)
- No editing profiles or lists during a block.
- No access to the phone settings (the app's screen, accessibility, administrators, uninstall).
- No uninstalling the app.
- No using the recent apps screen.
- No using split screen: only real splitting (the system divider, or two windows sharing the screen) lasting 0.4 s; the keyboard, switching apps and full-screen viewers do not count.
- Block freshly reinstalled apps.

### How it is unlocked or paused
Access methods, alone or combined:
- **Timer:** you have to wait a fixed time.
- **Follow schedules:** it can only be turned off when the schedule ends.
- **Charger:** you have to plug the phone into the charger.
- **PIN:** a code of 4 to 8 digits.
- **Wait (cooldown):** you request it, and it is granted after a waiting time.
- **Partner approval:** it is requested by email and the partner accepts or rejects.

Pauses: 5, 10, 15 or 30 minutes. When the pause ends the block returns on its own.

### Settings protection
The accessibility service detects that the user is entering sensitive system screens: accessibility settings, device administrators, app info, uninstall, factory reset. If strict mode protects them, the screen is closed (back, then home) and the attempt is recorded. An alert must be sent to the partner when an uninstall or reset is attempted.

## 5. Adult content

- Global switch. When it is on, it cannot be turned off without an approval (see section 7).
- Sources: domain and word lists that come from the server (with a local copy), plus the user's own.
- Words: the text on the screen and in the address bar is normalized (lowercase, no accents, no spaces, dots or hyphens) and the word is searched for as a substring. To avoid false positives, keep an exception list and require a minimum length.
- Forced safe search in search engines and on YouTube through the DNS filter. Without VPN there is an option (Android 11 or later, off by default) that rewrites the search address; YouTube can only be forced through DNS.
- DNS filter (section 6 of `BACKEND.md`): all the phone's DNS queries go to your own resolver, which rejects adult domains.
- On blocking: show the block screen, send the app to the background and record the event.

## 6. Block screen

- Full-screen overlay on top of the app. Customizable message and block reason.
- If a web page is blocked: close the tab with the back action, three times 500 ms apart; if it is still visible, go to the home screen after 5 s.
- You can choose which address the browser goes to when a website is blocked; if that address also ends up blocked, it goes to `about:blank`.
- If an app is blocked: go to the home screen. Optionally its music or video is paused (uses notification access).
- Buttons depending on context: "Request unlock", "Back", "Emergency unlock" (if allowed).
- Avoid loops: do not reopen the block screen more than once per second.

## 7. Approvals to turn off or change a protection

**Approval is only requested when loosening a protection** (turning off a switch, removing an item from a list, removing the partner, deactivating strict mode). Enabling or adding is free.

Approval modes, chosen by the user:
1. **Real partner:** the partner receives an email with the detail and two buttons. They answer on the server.
2. **Own delay:** the action is applied after 24 or 72 h. It can be cancelled.
3. **Long phrase:** you have to type by hand a long quote from a fixed list. The text field blocks pasting and screenshots.
4. **Steps:** you have to walk 250 steps (step counter sensor).
5. **Paid instant approval:** open decision, probably omitted.

Each action carries an identifier of what is being loosened, and when it is approved the server returns it to the phone so it can apply it.

Limits to prevent abuse: at most 5 approval requests per user every 24 h (only those that actually get created count).

Rules that prevent losses or shortcuts:
- With a pending request about a profile, a policy setting, image monitoring or sensitivity, or the partner panel, that thing is not changed until the request is completed or cancelled.
- In ignored apps, if the change is locked at that moment, the approval is not spent.
- In a profile with no conditions (always active), adding the first one asks for approval also with "one is enough".

### Automatic reactivation
Today only the adult content filter turns itself back on: 24 h after it was turned off with approval. The time cannot be configured.

### Emergency unlock
3 per week, each one grants 5 minutes, and the partner is alerted. The quota and the duration are fixed.

## 8. Accountability partner

- Invited by email. The partner does not need the app; they use links in the email.
- Up to 3 per account; it is enough for one to approve. With one already accepted, inviting another is approved by them. An invitation that is not accepted expires after 7 days and frees its slot.
- Without a signed-in session, the partner saved on the phone does not count as active: what depends on an active partner (for example, parental mode or its panel) does not ask it for approval.
- Events that reach them by email, each one can be enabled:
  - Unlock request (with approve and reject buttons).
  - Attempt to open a blocked app or page (with name, time and how many times today).
  - Attempt to uninstall or to enter protected settings.
  - Protection turned off.
  - Daily report of the last 24 h, at the time (UTC) the partner chooses; by default, 8:00.
  - Panic, emergency unlock, icon change, request for a code to recover the PIN, DNS and urge totals.
  - The app stops sending signals (48 h by default); it is reminded after a month and, after 60 days with no signal, there are no more alerts.
- Avoid spam: group repeated attempts into a single alert every 10 minutes.

## 9. Streaks and statistics

- A day counts as achieved if blocking was active for at least 1 hour.
- It is lost if there was a pause of more than 15 minutes or more than 3 pauses in the day.
- Streak milestones: 1, 3, 7, 14, 30, 50 and 100 days.
- Statistics: time per app, opens, blocks per day, with an ignored apps filter.

## 10. Time nudges (optional)

If the use of the chosen apps adds up to 15 minutes within the last hour, show a warning and wait 1 hour before repeating it.

## 11. Persistence

Room with: profiles, apps per profile, websites per profile, Wi-Fi per profile, intervals, usage limits, blocking history, usage events, configuration, strict mode state. Optional backup on the server (profiles, settings, strict mode).

## 12. Per-app limits, profile lock and uninstalling (0.6.0)

- **Limit scope** (`LimitScope`): `SHARED` (one counter per profile, as always) or `PER_TARGET` (one counter per app or website of the profile, with key `(perfil, destino)`; each counter's target is the same one the decider gives when blocking). Going from `SHARED` to `PER_TARGET` loosens (more time in total) and asks for approval.
- **Notice of what is left**: while the foreground app counts towards some limit, a pinned, silent notification shows `Llevas X de N min · quedan M min` (or opens, or minutes in a row). It refreshes every 10 s or when switching apps, shows the limit closest to running out and is removed when it runs out or on leaving.
- **Profile lock**: it reuses `StrictMode.evaluateExit` with the methods `Timer`, `Cooldown`, `Charger`, `Pin` and `Partner` (not `FollowSchedule`); all of them must be met. It prevents turning off, pausing, editing and deleting only that profile. If the `Partner` method is set and the partner no longer exists, after 72 h it can be removed with a wait.
- **Uninstalling**: with an active partner, `requestUninstall` always creates a request to the partner (`ApprovalMode.PARTNER`); with strict mode active it cannot be done. The 24 h or 72 h Approvals wait, if chosen, delays sending the email (`sendAfter`) instead of replacing it.
- **Images**: default sensitivity 2; a block counts for 6 h in dynamic mode (maximum level 2 by default). Thresholds with both models, steps 1 to 5 (since 0.9.2): explicit 0.45, 0.30, 0.26, 0.24 and 0.22; suggestive 0.60, 0.52, 0.46, 0.40 and 0.34 (see `DECISIONES.md`).

## 13. Several blocks per day and partner panel (0.7.0)

- **Schedules**: a profile keeps a list of weekly intervals; there can be several on the same day and the profile is active if the time falls in any of them. The editor sorts them by day and time.
- **Partner panel** (`PartnerPanel`): for each way of having a partner (`watch` and `parental`) it stores `noticesOff` (alert types the phone does not send) and `protections` (strict mode protections that apply with an active partner). The one for the mode in use applies. `PartnerEventOutbox.record` discards the alerts that are turned off; the accessibility service adds those protections to the strict mode ones; with `EDIT_LOCK`, `ChangeGuard.check` sends changes through the partner (`ApprovalMode.PARTNER`) instead of rejecting them.
- **Loosening**: turning off an alert or removing a protection (in either of the two) asks for the partner's approval (`partner_panel`, with the whole panel as payload); adding is free.
- **0.7.1**: `PartnerChoices` adds `areas` (`PartnerArea`: one per function; `PartnerArea.of(clave)` gives the area of each `Approvals` request; with the area chosen `ChangeGuard.check` sends the change through the partner), `blockedReasonsOff` and `blockedProfilesOff` (of the blocks, which kind of thing and which profiles are not alerted; the service checks it before saving the alert). The panel is saved as `avisos;protecciones;áreas;clases;perfiles` per mode; the two-field format is still read.

## 14. Changes from 0.8.3 to 0.9.0

- **Images**: the camera and the photo viewer are not looked at. With "Block private tabs" (on by default) a browser in private mode is blocked and its `flags` pages are closed; turning it off loosens.
- **Profiles**: you can import a list, duplicate a profile, lock it until a given time (24 h maximum, with no early exit) and automatically add apps as they are installed.
- **Unreadable browsers**: option to block them, off by default.
- **App entry**: PIN or pattern, with recovery through a code to the account's email.
- **Downloaded tables**: they only add to those in the APK.
