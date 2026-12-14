[English](ROADMAP.md) · [Español](../ROADMAP.md)

# Roadmap

## Decisions made

- Native Android app: Kotlin, Jetpack Compose, Room, coroutines.
- Detection of what gets opened: accessibility service for URLs and content, `UsageStatsManager` as a fallback for the foreground app.
- Block screen: overlay window from the accessibility service.
- DNS filter: a local `VpnService` that forwards only DNS queries to your own resolver (for example AdGuard Home on the VPS).
- Backend on the VPS: REST API, own database, transactional email and push notifications.

## Phases

The catalog of features by phase is in `FUNCIONES_COMPLETAS.md` ("Phase" column).

### F1: local core, no server
Base Android project and permissions wizard; Room model; accessibility service (foreground app and browser URL); block screen; profiles with schedules; block and allow lists.

### F2: local control and protection
Time and open limits; Quick Block and Pomodoro; full strict mode with its exit methods; own approvals (delay, long phrase, steps); basic statistics; export and import configuration; app PIN.

### F3: richer blocking
Conditions by location, Wi-Fi, charger; sub-apps (Shorts, Reels, Stories…); schedule templates; customizable block screen; panic button; emergency unlock with friction; notifications and troubleshooter; blocking of the power menu and the notification panel.

**Status (branch `claude/fase-3-bloqueo-avanzado`, 16 steps, each with its review):** everything local in the catalog is done. Conditions, sections inside apps, templates and conflicts, mindful editing, panic, emergency unlock, customizable block screen and message when trying to turn off, protections for the power menu and the panel, troubleshooter, categories, alerts (J3: before starting, before a limit runs out, when a schedule ends, daily phrase and weekly summary), newly installed apps, profile preview and Block Me, statistics by app, day and websites, saved notifications and background notice, welcome, icon shortcuts, browsers inside apps and closing floating windows. What needs a server or DNS is left for F4 (B9, partner alert H12) and streaks for F5. What remains to be checked on real phones is in `PENDIENTES.md`.

### F4: server and adult content
API, accounts and backups; partner by email with approvals and alerts; lists and selectors from the server; DNS-only VPN against your own resolver; boot lock; block screen timer; widgets.

### F5: recovery and extras
Streaks, urge mode, journal, insights, time nudge, mood; multi-device sync; parental mode; mutual partner; Bluetooth condition; icon change.

### F6: recovery program
Step-by-step program, addiction test, urge report for the partner.

## Known risks

- Some manufacturers kill background services; testing on real devices is needed.
- Google Play restricts the use of the accessibility service; the planned distribution is direct APK installation.
- Screen texts can contain personal data: do not upload them to the server unnecessarily.

## Current status

Version **0.9.2** (see `CHANGELOG.md`): phases F1 to F6 are done locally and on the server; what remains to be tested or decided is in `PENDIENTES.md`. The block screen timer (F4) was replaced by Sleep.

Since 0.7.0: new interface (0.8.0), private tabs (0.8.4), pending features and audit fixes (0.9.0 and 0.9.1) and more lenient image thresholds (0.9.2).
