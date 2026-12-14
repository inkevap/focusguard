[English](DESPLIEGUE.md) · [Español](../DESPLIEGUE.md)

# Deployment and test APK

Guide to getting FocusGuard running: the server on your VPS and the APK on your phone. Everything is for personal use; it is not published on Google Play.

## 1. Server (VPS)

You need a VPS with Docker and Docker Compose, a domain and ports 80 and 443 open.

1. **Domain DNS:** two A records pointing to the VPS IP: `focusguard.midominio.com` (API) and `dns.midominio.com` (resolver).
2. **Code:** `git clone https://github.com/inkevap/focusguard && cd focusguard`.
3. **Configuration:** `cp server/.env.example .env` and fill in:
   - `DOMAIN`, `DNS_DOMAIN`, `PUBLIC_URL` (with your domain) and `DNS_DOH_BOOTSTRAP` (the VPS IP).
   - `POSTGRES_PASSWORD`: `openssl rand -hex 24`.
   - `JWT_SECRET`: `openssl rand -base64 48`.
   - `SMTP_*` and `MAIL_FROM`: without SMTP the server does not start. Any email provider will do (use an account just for this).
   - `FCM_SERVICE_ACCOUNT_FILE`: optional; without it there is no push and the app relies on polling. With push (see "Push with Firebase" below) it is `/run/secrets/fcm.json`.
4. **Start:** `docker compose up -d --build`. The first time, it migrates the database (migrations 1 to 14) and publishes the lists; it takes up to a minute.
5. **Check:** `curl https://focusguard.midominio.com/health` should answer `ok`, and `docker compose ps` should show everything as `healthy`/`running`.
6. **AdGuard Home panel:** only from the VPS: `ssh -L 3001:localhost:3001 usuario@vps` and open `http://localhost:3001` (see `dns/README.md`).
7. **Backups:** the database is in the `db-data` volume. Daily backup: `set -o pipefail; f=copia-$(date +%F).sql.gz; docker compose exec -T db pg_dump -U focusguard focusguard | gzip > "$f" || { rm -f "$f"; echo "Falló la copia" >&2; false; }`, and store it outside the VPS. Use `bash`: with `pipefail`, if `pg_dump` fails the half-written file is deleted instead of leaving a backup that looks good.
8. **Updating:** `git pull && docker compose up -d --build`. Make a backup first. Update the server, preferably before the app: an app older than 0.9.0 with the new server fails when inviting a second partner.

### Without your own domain (only the VPS IP)

The app requires HTTPS (`cleartextTrafficPermitted="false"` and it only accepts a `dohUrl` with `https://`), and Caddy needs a name to request the certificate. Without buying a domain, use a name that already points to your IP:

- **sslip.io** (no sign-up): for the IP `203.0.113.5`, `DOMAIN=203-0-113-5.sslip.io` and `DNS_DOMAIN=dns.203-0-113-5.sslip.io`; both resolve to that IP.
- **DuckDNS** (free, with an account): you choose `midominio.duckdns.org` and `dns.midominio.duckdns.org` (the second as its own record) pointing to your IP.

Put the same value in `PUBLIC_URL` and the IP in `DNS_DOH_BOOTSTRAP`. The links in the emails and the app will use that name.

Untested: free services share Let's Encrypt limits, and if the certificate fails (`docker compose logs caddy`) you have to switch services. With only the IP, without any name, it does not work: Caddy's certificate is requested by name and the app does not accept untrusted certificates.

### Push with Firebase (optional)

The server notifies the phone when the partner resolves a request or accepts the invitation. Without push the app works the same: it finds out when you open it, every 6 hours or, with the Approvals (Aprobaciones) screen open, every 15 seconds.

1. **Project:** in the Firebase console, create a project (without Google Analytics) and register an Android app with the package name `com.focusguard`.
2. **App:** download `google-services.json` and put it in `app/google-services.json` (it is not committed to the repository). Without that file the APK builds without push.
3. **Server:** under *Project settings → Service accounts*, generate a private key and save it in `./secrets/fcm.json` on the VPS with `secrets/` set to `700`. The container reads the file as the `node` user (uid 1000): if your VPS user is not that one, `sudo chown 1000:1000 secrets/fcm.json` and `chmod 400`; do not leave it readable by everyone (`644`). Uncomment the server's volume in `docker-compose.yml` (or add it in a `docker-compose.override.yml`) and set `FCM_SERVICE_ACCOUNT_FILE=/run/secrets/fcm.json` in `.env`. Restart with `docker compose up -d`.
4. **Build the APK** with `google-services.json` in place and distribute the new version: the earlier APK does not register the token.

The service account key is a private key: never put it in the repository or in chats.

### Pi-hole instead of AdGuard Home

To get started you do not need to have an AdGuard Home: **it already comes in `docker-compose.yml`** and starts with everything else. Pi-hole is only worth it if you already have it running, and **it is neither supported nor tested**:

- The app speaks DNS over HTTPS (`/dns-query/<id>`) and Pi-hole does not offer it; you would need a DoH→DNS converter in front (for example `dnsproxy` or `cloudflared`) and change the `Caddyfile` route to point to it.
- The server's list for the resolver (`/blocklists/dns-rules.txt`) uses AdGuard syntax (`||dominio^`, `@@` exceptions), which Pi-hole does not understand. You would have to use the server's plain-text domain lists (one domain per line), without the exceptions and without automatic subdomains.
- With Pi-hole's default blocking (it answers `0.0.0.0`) the app does count the query as blocked.
- Safe search (B9) does not come ready-made either: it would be done with local CNAME records.

If you want to go that way, it is a separate job: design it, test it and record it in `docs/DECISIONES.md`.

## 2. APK

### Signing

Android only installs signed APKs. The signing key identifies your app: **if you lose it you will not be able to update the installed one** (you would have to uninstall it and lose its data), and **it must never be committed to the repository** (`*.jks` is in `.gitignore`).

```
scripts/crear-keystore.sh ~/focusguard-release.jks      # una sola vez; haz copia del fichero y de la contraseña
FG_KEYSTORE_FILE=~/focusguard-release.jks FG_KEYSTORE_PASSWORD=... \
  ./gradlew :app:assembleRelease -PserverUrl=https://focusguard.midominio.com
```

The APK is left in `app/build/outputs/apk/release/app-release.apk`. `-PserverUrl` is optional: without it, you type the server address in the app.

Each new APK must have a higher `versionCode` (`app/build.gradle.kts`) and the same key. The test `focusguard-0.1.0.apk` delivered with this guide is signed with a temporary key that was not kept: the next version signed with your key will be installed by **uninstalling the test one first**.

### Installing

1. Copy the APK to the phone and open it; Android will ask you to allow installing from that source.
2. **Play Protect** may say "unrecognized app" or offer to scan it. That is normal for an APK that does not come from Play Store: it cannot be avoided and you should not try to. Choose "Install anyway" (or "Scan app" and then install).
3. Open the app and follow the permission wizard.

### Permissions Android asks for (and why)

- **Accessibility:** detects the app in the foreground and the on-screen text, which is processed only on the phone.
- **Android 13 or later, "restricted settings":** with a manually installed APK, the accessibility switch is greyed out. Go to *Settings → Apps → FocusGuard → ⋮ (top right) → Allow restricted settings* and try again.
- **Usage access, overlay, notifications, unrestricted battery, VPN:** the app's wizard explains them.
- **Manufacturers that kill services** (Xiaomi, Huawei, Samsung…): turn off battery optimization and lock the app in recents; see `dontkillmyapp.com`.

## 3. What to test first

1. Block an app and open it: the block screen should appear.
2. DNS filter: turn on the VPN and check that a domain on the list does not load. Check under "DNS queries" («Consultas DNS») that it appears as blocked.
3. Account and partner: create an account, verify the email, invite a partner and test an approval.
4. Restart the phone: blocking should come back on its own.
5. Write down what fails in `docs/PENDIENTES.md`.
