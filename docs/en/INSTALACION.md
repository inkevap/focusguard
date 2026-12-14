[English](INSTALACION.md) · [Español](../INSTALACION.md)

# Installation

How to get FocusGuard running from start to finish: the services it needs, the server, the app and what changes depending on the phone. It is a personal-use app: you provide your own server and you sign your own APK. It does not go through Google Play.

The only setup tested end to end is a **Motorola edge 40 neo with Android 14** and a server on an Oracle VPS with nginx. The rest (other phones, other providers) is written from how Android usually works and from the public documentation of each service, and it may need adjustments. If something does not match, write it down in [PENDIENTES.md](PENDIENTES.md).

## 1. What you need before you start

| What | What for | Notes |
|---|---|---|
| A VPS with Docker and Docker Compose | Server and DNS filter | 1 vCPU and 1 GB of RAM are enough; ports 80 and 443 open |
| A domain (or subdomain) | HTTPS | Two names: one for the API and another for the DNS resolver |
| An SMTP email account | Approval emails and alerts | Without it the server does not start |
| A Firebase project | Push (optional) | Free; without it there is no push |
| Cloud storage for backups (optional) | Encrypted database backups | Any that works with rclone |
| A PC with JDK 17 and the Android SDK | Building the APK | Android Studio also works |
| A phone with Android 8 or later | The app | Image detection and safe search without a VPN need Android 11 or later |

## 2. External services

### Domain and DNS

Create two A records pointing to the VPS IP, for example `focusguard.midominio.com` (API) and `dns.midominio.com` (resolver). If you use Cloudflare, leave them as "DNS only" (no proxy): the resolver speaks DNS over HTTPS and the server requests the certificate itself.

Without a domain of your own, a free name that points to your IP works (sslip.io, DuckDNS): see [DESPLIEGUE.md](DESPLIEGUE.md#without-your-own-domain-only-the-vps-ip).

### Email (SMTP)

The server emails the invitation to partners, the approval requests, the alerts and the daily report. Any SMTP provider will do. What changes is the configuration:

| Provider | `SMTP_HOST` | `SMTP_PORT` | `SMTP_USER` / `SMTP_PASSWORD` |
|---|---|---|---|
| Resend | `smtp.resend.com` | `465` | user `resend`, the API key |
| Gmail with an app password | `smtp.gmail.com` | `465` | your email and the app password (needs two-step verification) |
| Other (Brevo, Mailgun, Postmark, your hosting's) | the one it gives | `465` or `587` | your account's |

`MAIL_FROM` has to be an address that the provider lets you use. Use an account just for this: the emails carry the approval links. If the emails end up in spam, set up SPF and DKIM for the domain at your provider.

### Firebase (push, optional)

Without push, the app learns of the partner's answer when it is opened, every 6 hours or every 15 s with the Approvals (Aprobaciones) screen open. With push it learns at once.

1. In the Firebase console, create a project (without Analytics) and register an Android app with the package `com.focusguard`.
2. Download `google-services.json` and put it in `app/google-services.json` (it is not committed to the repository).
3. Under *Project settings → Service accounts*, generate a private key and save it in `secrets/fcm.json` on the VPS, with the folder set to `700` and the file to `400`. The container reads it as the `node` user (uid 1000): `sudo chown 1000:1000 secrets/fcm.json`.
4. Mount the file in the container (in `docker-compose.override.yml`) and set `FCM_SERVICE_ACCOUNT_FILE=/run/secrets/fcm.json` in `.env`.
5. Rebuild the APK with `google-services.json` in place: an earlier APK does not register the token.

The private key never goes into the repository or into chats. Restrict the Android API key to your package and to the SHA-1 of your signature.

Phones without Google services (recent Huawei, some with custom ROMs) do not receive push: the app keeps working by polling.

### Backups (recommended)

The database is in the `db-data` volume. A minimal daily backup:

```
set -o pipefail; f=copia-$(date +%F).sql.gz; docker compose exec -T db pg_dump -U focusguard focusguard | gzip > "$f" || { rm -f "$f"; echo "Falló la copia" >&2; false; }
```

Use `bash` (in a scheduled task, `SHELL=/bin/bash` and write `\%` instead of `%`). With `pipefail`, if `pg_dump` fails the half-written file is deleted instead of leaving a backup that looks good.

To upload it encrypted to a cloud, use [rclone](https://rclone.org) with a `crypt` remote over your provider. Keep **a copy of the rclone configuration file outside the server**: without its keys, the cloud backups cannot be read. Test a restore at least once.

## 3. Server

```
git clone https://github.com/inkevap/focusguard && cd focusguard
cp server/.env.example .env
```

Fill in `.env`:

- `DOMAIN`, `DNS_DOMAIN`, `PUBLIC_URL` (with your domain) and `DNS_DOH_BOOTSTRAP` (the VPS IP).
- `POSTGRES_PASSWORD`: `openssl rand -hex 24`.
- `JWT_SECRET`: `openssl rand -base64 48` (32 characters minimum).
- `SMTP_*` and `MAIL_FROM`: see above.
- `FCM_SERVICE_ACCOUNT_FILE`: optional.

```
docker compose up -d --build
curl https://focusguard.midominio.com/health      # debe responder ok
```

The first time, it migrates the database and publishes the lists; it can take up to a minute.

### If the VPS already has a web server on ports 80 and 443

`docker-compose.yml` includes Caddy to request the certificates. If you already use nginx (or similar) on the host, disable Caddy with a `docker-compose.override.yml` that exists only on the VPS (do not commit it to git):

```
services:
  server:
    ports:
      - "127.0.0.1:3000:3000"
  caddy:
    profiles: ["caddy"]
```

Then set up a virtual host in nginx for each name: the API to `127.0.0.1:3000` and the resolver to the AdGuard port only for the `/dns-query/<id>` path (with the regular expression in quotes if it contains `{24}`). The certificates are requested with certbot.

### The VPS's own DNS

If the VPS's DNS depends on another machine (for example a VPN service that forwards it to a computer at home), an outage on that machine leaves the container unable to resolve names and push fails (`ENOTFOUND oauth2.googleapis.com`). Give the server its own DNS in the override:

```
services:
  server:
    dns:
      - 1.1.1.1
      - 8.8.8.8
```

### Updating

```
git pull && docker compose up -d --build
```

Back up the database before updating. Migrations cannot be undone. Update the server, preferably before the app: an app older than 0.9.0 with the new server fails when inviting a second partner.

## 4. The app

### Signing

Android only installs signed APKs. The key identifies your app: **if you lose it, you will not be able to update the installed one** (you would have to uninstall it and lose the data), and **it must never be committed to the repository**.

```
scripts/crear-keystore.sh ~/focusguard-release.jks     # una sola vez; copia el fichero y la contraseña
```

### Image models

Image detection uses two TFLite models that are included in `app/modelos/models/` (each has its own licence, see [NOTICE](../../NOTICE)):

| File | Model | Input |
|---|---|---|
| `gantman_mobilenetv2_224.tflite` | GantMan NSFW (MIT) | 224×224 image with values from 0 to 1; 5-class output (drawings, hentai, neutral, porn, sexy) |
| `nudenet_320n_w8a32.tflite` | NudeNet 320n (AGPL-3.0), weights quantized to 8 bits | `[1, 3, 320, 320]`, letterboxed image; output `[1, 22, 2100]` |

Without them, the app builds and works, but image detection stays off. NudeNet was converted to TFLite with Ultralytics' `litert` export; there is no script for it in the repository, so you will have to repeat it.

### Building

```
echo "sdk.dir=/ruta/al/android-sdk" > local.properties
export JAVA_HOME=/ruta/al/jdk-17
FG_KEYSTORE_FILE=~/focusguard-release.jks FG_KEYSTORE_PASSWORD=... \
  ./gradlew :app:assembleRelease -PserverUrl=https://focusguard.midominio.com
```

The APK is left in `app/build/outputs/apk/release/app-release.apk`. Each published version also has the already signed APK on the repository's **Releases** page (`focusguard-<versión>.apk`, with its SHA-256 in the notes); install it over the previous one, which has the same signature. Each new APK must have a higher `versionCode` (`app/build.gradle.kts`) and the same key. `-PserverUrl` is optional: without it, you type the server address in the app.

### Installing

With the phone connected over USB and USB debugging enabled:

```
adb install -r app/build/outputs/apk/release/app-release.apk
```

Or copy the APK to the phone and open it (Android will ask you to allow installing from that source). **Play Protect** may say "unrecognized app": that is normal for an APK that does not come from Play Store; choose "Install anyway".

### First start

1. Open the app and follow the permission wizard.
2. Create the account (Settings (Ajustes) → Account (Cuenta)), confirm the email and, if you like, invite a partner.
3. Activate the device administrator: without it, Android does not prevent uninstalling the app.

## 5. By phone

The accessibility service is the heart of the app, and manufacturers kill it or restrict it in different ways. On all of them you also need to turn off battery optimization and keep the app "unrestricted".

### Android 13 or later: "restricted settings"

With a manually installed APK, the accessibility switch is greyed out. Go to *Settings → Apps → FocusGuard → ⋮ (top right) → Allow restricted settings* and try again. This works on any brand.

### Motorola (tested: edge 40 neo, Android 14)

- All the wizard's permissions are granted without extra steps.
- Set the app to *Battery → Unrestricted*.
- After installing a new APK, check that the accessibility service is still on: once it was left off after an update.
- If the IDE or `adb` often loses the connection, `adb kill-server && adb start-server` restores it.

### Google Pixel and "stock" Android (untested)

These are usually the easiest: *Battery → App battery usage → Unrestricted* and the wizard's permissions.

### Samsung (One UI, untested)

- *Settings → Battery → Background usage limits*: remove FocusGuard from "Sleeping apps" and "Deep sleeping apps", and add it to "Never sleeping apps".
- Turn off "Auto optimization" or "Adaptive battery" if you see the service shutting down.
- Under *Settings → Apps → FocusGuard → Battery*: "Unrestricted".

### Xiaomi, Redmi and POCO (MIUI and HyperOS, untested)

- *Settings → Apps → Permissions → Autostart*: turn on FocusGuard.
- *Battery saver → FocusGuard → No restrictions*.
- Open recent apps, long-press the FocusGuard card and tap the lock: this way it is not closed when you clear recents.
- Grant "Display pop-up windows while running in the background" and "Show on Lock screen" if the app asks for them.

### Huawei and Honor (untested)

- Without Google services there is no push: the app checks on its own.
- *Battery → App launch → FocusGuard → Manage manually*: turn on all three switches (auto-launch, secondary launch and run in background).

### OnePlus, Oppo, Realme and Vivo (untested)

- *Battery → Battery optimization → FocusGuard → Don't optimize*.
- Turn on autostart and lock the app in recents.
- On some skins, "Allow background activity" is inside the app's info page.

For other brands, the website [dontkillmyapp.com](https://dontkillmyapp.com) lists what each one does.

### Permissions the app asks for (on any phone)

- **Accessibility:** detects the app in the foreground, reads the address bar and on-screen text (processed only on the phone), takes screenshots for image detection and performs gestures in the "Prepare browsers" («Preparar navegadores») assistant.
- **Usage access, overlay, notifications, unrestricted battery and VPN:** the wizard and the troubleshooter explain them.
- **Notification access (optional):** among other things, it pauses the music or video of a blocked app.
- **Location and Bluetooth (optional):** for the place, Wi-Fi and Bluetooth conditions.
- **Device administrator:** prevents uninstalling without permission. It does not stop safe mode or a factory reset.
- **Android 14:** on some settings screens, the exact wording changes with the manufacturer and the language; if a protected screen does not close, write it down.

## 6. Check that it works

1. Block an app and open it: the block screen should appear.
2. DNS filter: turn on the VPN and check that a domain on the list does not load.
3. Account and partner: create an account, confirm the email, invite a partner and test an approval from start to finish (with the app closed, to see the push).
4. Restart the phone: blocking should come back on its own.
5. Image detection: turn it on under Protection (Protección) → Image detection (Detección de imágenes) and check that the card is counting screenshots.
6. Write down what fails in [PENDIENTES.md](PENDIENTES.md).
