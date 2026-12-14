<p align="center"><img src="docs/portada/icono.svg" width="84" alt="FocusGuard"></p>

<h1 align="center">FocusGuard</h1>

<p align="center"><b>Android blocker for apps, websites and adult content, with rules you can't drop on impulse.</b></p>

<p align="center">
  <a href="https://github.com/inkevap/focusguard/releases"><img src="https://img.shields.io/github/v/release/inkevap/focusguard?label=release&color=0B6E6A" alt="release"></a>
  <img src="https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white" alt="Android 8+">
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0-blue" alt="AGPL-3.0"></a>
</p>

<p align="center"><b>English</b> · <a href="README.es.md">Español</a></p>

<p align="center"><a href="https://github.com/inkevap/focusguard/releases">Download</a> · <a href="#what-it-does">Features</a> · <a href="#comparison-with-other-apps">Compare</a> · <a href="#how-to-set-it-up">Install</a> · <a href="#privacy-and-limits">Privacy</a> · <a href="#architecture">Architecture</a></p>

<p align="center"><a href="https://ko-fi.com/kevinpocon"><img src="https://ko-fi.com/img/githubbutton_sm.svg" height="27" alt="Support me on Ko-fi"></a></p>

<p align="center"><img src="docs/portada/portada-en.png" width="75%" alt="FocusGuard: home, block screen and protection"></p>

**TL;DR:** an Android blocker for apps, websites and adult content. You can make loosening your own rules require a wait, a challenge or an email approval from someone you trust. Free and open source (AGPL-3.0); the email features need your own server. Android 8 or later, tested on one phone so far.

A personal blocker for apps, websites, adult content and images on Android, with accountability partners who approve by email any change that weakens your protection. It is free software ([AGPL-3.0](LICENSE)) and runs on your own server, with no company account. It has no paid plans and no ads.

> Status: version 0.10.0, personal use, in testing. Requires Android 8 or later. It works on a Motorola edge 40 neo with Android 14; other phones are untested (see [installation by phone](docs/en/INSTALACION.md#5-by-phone)).

## What it does

The app has five tabs: Home (Inicio), Profiles (Perfiles), Progress (Progreso), Protection (Protección) and Settings (Ajustes). The app, the server emails and the approval pages are available in Spanish, English, Portuguese and French.

### Profiles, schedules and limits

- **Profiles**: apps and websites that get blocked or, with "Allow only this" («Permitir solo esto»), the only ones allowed. You can have several at once.
- **Schedules**: several blocks per day, which can cross midnight. There are breaks, a warning for clashing schedules and the "Block Me" shortcut to pick days and hours in one step.
- **Conditions**: Wi-Fi network, Bluetooth device, charger or location (inside or outside a place).
- **Usage limits**: by minutes, opens or consecutive minutes, per hour, day or week. Shared across the profile or one for each app. A notification tells you how much is left.
- **Categories and templates**: add social, video, games and other types of apps in one go, or start from a profile or schedule template.
- **Per-profile lock**: stops you from turning it off, editing it or deleting it until you complete the exit methods you choose, or until a set time (24 h at most).
- **While editing**: you can duplicate a profile and preview it. With strict mode off, editing a schedule asks you to wait 10 seconds.
- **Start of day**: you choose what time it begins, and therefore when daily limits reset.

### App and website blocking

- **Websites**: reads the address bar of more than 30 browsers. Blocks by domain or by keyword, supports allowlists and imports from text or CSV.
- **Browsers**: it can block the ones it cannot read and those built into other apps.
- **Parts of an app**: YouTube Shorts and search; Instagram Reels, stories, search and messages; Snapchat stories, Spotlight and Community; Facebook Reels; WhatsApp channels and statuses; X search.
- **New apps**: it can block them for a period or add them to a profile automatically.
- **More options**: pause music or video, close floating windows, prevent split screen, force safe search without a VPN (Android 11 or later) and mark ignored apps.

### Adult content

- **Text and websites**: on by default. Uses lists from the server and your own words. Reads on-screen text, except in notes, document and similar apps. If you turn it off, it turns itself back on after a while.
- **Mistakes**: you can let something through by typing a confirmation phrase, or report a wrongly blocked website from the block screen (with an account).
- **DNS filter**: a local VPN queries your server and filters domains in all apps, including in incognito.
- **Images** (Android 11 or later, off by default): two on-device models, GantMan and NudeNet, check screenshots. Explicit content is blocked and suggestive content triggers a warning. No image is saved or leaves the phone.
- **Private tabs**: with image detection on, it can block them or prepare compatible browsers so they can be checked.

### Quick blocks

- **Block now (Bloquear ya)**: a block with a duration. You decide beforehand whether it can be ended whenever you want, only at the end or when a condition is met.
- **Focus (Enfoque) (Pomodoro)**: alternates focus and breaks.
- **Help me (Ayúdame)**: a panic button that blocks the phone for a while. It cannot be undone.
- **Sleep (Dormir)**: blocks until your wake-up time and leaves the alarm and the apps you choose. It cannot be undone.
- **Emergency unlock**: a few minutes after answering some questions and writing a commitment, with a weekly cap.

Calls and emergencies are never blocked.

### So you don't get around your own rules

- **Approvals** (off by default): to loosen a protection you have to wait 24 or 72 h, type a long phrase, walk or ask your partner. Tightening is free.
- **Strict mode**, always or on a schedule: stops you from editing profiles and opening settings that turn the app off. You leave it by completing all the methods you chose: wait, request it and wait, follow the schedule, charger, PIN or partner.
- **Optional protections**: close recent apps, the power menu, the notification panel, the task manager, user switching, purchases or extreme battery saver.
- **Startup block**: covers the screen for a few minutes after a restart, until the app is ready.
- **Against uninstalling**: with device administrator, Android does not let you uninstall the app.
- **PIN or pattern** to get in, with recovery by email, and a **disguised icon** (calculator, notes or clock).

### Accountability partners

- **Up to three**. They receive each request by email, and approval from one is enough.
- **Alerts tailored to them**: you choose what the phone sends them and which changes or protections go through them, even without strict mode.
- **Parental mode**: the partner approves every change that weakens protection.
- **Mutual help**: you see whom you help and how many requests are waiting for your answer.

### Recovery and statistics

- **Streaks**, **urge mode** with guided breathing, a **journal** with up to three activities a day, a **seven-step program** and a **test** (it is not a diagnosis).
- **Urge report**: what time urges arrive and what triggers them. If you allow it, your partner receives a weekly summary.
- **Statistics and weekly report** of usage and blocks, with comparisons and trends, calculated on the phone. Saving visited websites is optional.
- **Habits**: time alerts, reminders and a mood question.

### Conveniences

- Block screen with your colors, emoji and messages.
- Status and action widgets, a "Help me" button in Quick Settings and four icon shortcuts: Help me, Block now, Remove blocks (Quitar bloqueos) and I have an urge (Tengo un impulso).
- Configurable alerts and saved notifications from blocked apps. It can hide the system's "app running in the background" notice for 24 h.
- Encrypted backup on your server, sync between devices and export to a file.
- The server adds new identifier and category tables without updating the app.
- Permission wizard, troubleshooter, error log and in-app help (Settings → Help (Ayuda), 39 articles with search).

Changes in each version are in [CHANGELOG.md](CHANGELOG.md).

## With or without a server

The app works on its own. A server of your own adds what needs email, DNS or a copy outside the phone.

| Feature | App only | With your server |
|---|:-:|:-:|
| Block apps, websites and parts of apps (Shorts, Reels) | ✅ | ✅ |
| Schedules, usage limits and conditions | ✅ | ✅ |
| Block now, Focus, Sleep and Help me | ✅ | ✅ |
| Strict mode (wait, schedule, charger, PIN) | ✅ | ✅ |
| Wait, long phrase or walk before loosening a rule | ✅ | ✅ |
| Uninstall protection, PIN and disguised icon | ✅ | ✅ |
| Image detection (Android 11+) | ✅ | ✅ |
| Statistics, streaks and recovery tools | ✅ | ✅ |
| Export to a file | ✅ | ✅ |
| Adult content filter | Basic: your words and “porn” | ✅ full domain and word lists |
| Partner approval and alerts by email | ❌ | ✅ |
| PIN recovery by email | ❌ | ✅ |
| DNS filter for all apps | ❌ | ✅ |
| Encrypted backup and sync between devices | ❌ | ✅ |
| Report a wrongly blocked website | ❌ | ✅ |
| New browser and category tables without updating the app | ❌ | ✅ |

## Comparison with other apps

| | FocusGuard | BlockerX | AppBlock | BlockSite | Covenant Eyes |
|---|---|---|---|---|---|
| **Price** | Free (your own server) | $109.92/year or $199.97 lifetime | Free with limits, paid premium | Paid plans, price not shown | $19/month or $209/year |
| **Open source** | ✅ AGPL-3.0 | ? | ? | ? | ? |
| **Blocks apps** | ✅ | 💲 | ✅ with limits | ✅ | ? |
| **Blocks websites** | ✅ | ✅ | ✅ with limits | ✅ | ✅ |
| **Blocks parts of apps** (Shorts, Reels) | ✅ | ? | ? | ? | ? |
| **Adult content filter** | ✅ text, websites, DNS | ✅ | ✅ | ✅ | ✅ |
| **Image detection** | ✅ on the phone, nothing is sent | Mentions explicit images, no detail | ? | ? | ✅ blurred screenshots go to their servers |
| **Accountability partner** | ✅ up to 3 | 💲 change notices | ✅ | ✅ notices | ✅ reports |
| **Partner approves loosening rules** | ✅ by email | ? | ✅ by email, in Strict Mode | ? | Only to unblock a website |
| **Wait before disabling** | ✅ 24 or 72 h | ? | ✅ 2 to 10 min | ? | ? |
| **Uninstall protection** | ✅ | 💲 | ✅ | ? | ? |
| **Schedules and limits** | ✅ | 💲 schedules | ✅ with limits | ✅ | ? |
| **Platforms** | Android | Android, iOS, Windows, macOS, Chrome | Android, iOS, browser extensions | Android, iOS, desktop, browser extensions | Android, iOS, Windows, macOS |

✅ yes · 💲 paid plan only · ? not stated on the pages we read, which does not mean the app lacks it.

**Where the others are ahead:** they work on more platforms, need no server and have support and many users. FocusGuard is Android only, you have to run your own server for email and DNS, and it has been tested on one phone.

<sub>Checked in December 2026 on each maker's website, without installing the apps: [BlockerX](https://blockerx.net/android), [AppBlock](https://appblock.app/android/), [BlockSite](https://blocksite.co/), [Covenant Eyes](https://www.covenanteyes.com/victory/how-it-works/). Prices and features change. Product names belong to their owners. Longer comparison with other apps: [docs/en/COMPARATIVA.md](docs/en/COMPARATIVA.md).</sub>

## Privacy and limits

Blocking is decided on the phone. On-screen text, images and your usage never leave it. The server receives only what is needed for what you turn on: account, partner alerts, encrypted backups and DNS filter queries.

You should know that:

- It does not stop safe mode or a factory reset.
- Android allows only one VPN at a time.
- Blocking parts of an app may fail when that app updates.

## Architecture

- **Phone**: the accessibility service detects the app, the web address and the text. The logic in `core-decision`, with data in Room, decides and shows the block screen.
- **Server** (Docker Compose): Caddy provides HTTPS to an API in Node and Fastify with PostgreSQL, and to AdGuard Home for DNS over HTTPS.
- **Outside**: the API sends the emails to the partner and, if you set up Firebase, a push when they respond.

Diagram: [docs/diagramas/arquitectura.en.html](docs/diagramas/arquitectura.en.html) (download it or clone the repository and open it in your browser).

## How to set it up

You need two things: a **server** (a small VPS with Docker) and the **APK** on your phone.

| Service | What for | Required? |
|---|---|---|
| VPS with Docker and a domain | API, blocklists and DNS filter | Yes |
| Email provider (SMTP) | Partner alerts and approvals | Yes, the server does not start without it |
| Firebase (FCM) | Push when the partner responds | No: without it the app checks when opened and every 6 h |
| Cloud storage (rclone) | Encrypted database backups | Recommended |

Full step-by-step guide, including what changes depending on the service and the phone: **[docs/en/INSTALACION.md](docs/en/INSTALACION.md)**. Shorter server reference: [docs/en/DESPLIEGUE.md](docs/en/DESPLIEGUE.md).

Summary:

```
git clone https://github.com/inkevap/focusguard && cd focusguard
cp server/.env.example .env            # fill in domain, secrets and SMTP
docker compose up -d --build           # server and DNS filter

echo "sdk.dir=/ruta/al/android-sdk" > local.properties
scripts/crear-keystore.sh ~/focusguard-release.jks       # once; keep a backup
FG_KEYSTORE_FILE=~/focusguard-release.jks FG_KEYSTORE_PASSWORD=... \
  ./gradlew :app:assembleRelease -PserverUrl=https://focusguard.midominio.com
adb install -r app/build/outputs/apk/release/app-release.apk
```

The two image detection models are included in `app/modelos/` (licenses in [NOTICE](NOTICE)).

## Structure

| Folder | Contents |
|---|---|
| `app/` | Android app (Kotlin, Jetpack Compose, Room). The `core-model` and `core-decision` modules are pure Kotlin and are tested without Android |
| `server/` | API (Node, Fastify, PostgreSQL): accounts, partners, approvals, emails, push and lists |
| `dns/` | Configuration of the self-hosted DNS filter (AdGuard Home) |
| `data/` | Category tables, templates and shared palette |
| `docs/` | Decisions, pending items, specification and guides |

## Test and build

```
./gradlew :core-decision:test :app:testDebugUnitTest      # logic and app tests
./gradlew :app:assembleDebug                              # debug APK
(cd server && npm ci && npm test)                         # server (tests use PGlite: no database needed)
```

You need JDK 17 and the Android SDK.

## Support the project

FocusGuard is free, with no paid features. If it helps you, you can buy me a coffee on [Ko-fi](https://ko-fi.com/kevinpocon).

## License and credits

FocusGuard is released under the **GNU Affero General Public License v3.0** ([LICENSE](LICENSE)). Anyone offering a modified version as a service has to share their changes with its users. The detection models have their own licenses: [NOTICE](NOTICE).

## Project rules

- Clean implementation: the code is written from scratch from a description of behavior. No decompiled code from other apps is copied or included.
- Analysis of commercial apps lives outside this repository.
- Design decisions and pending items are in [docs/en/DECISIONES.md](docs/en/DECISIONES.md) and [docs/en/PENDIENTES.md](docs/en/PENDIENTES.md).
