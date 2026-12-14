[English](PRUEBAS_NIVEL1.md) · [Español](../PRUEBAS_NIVEL1.md)

# Tests on the phone, level 1

Test over `adb` of FocusGuard 0.2.0 (versionCode 2) on a Motorola edge 40 neo with Android 15, against the deployed server, on 2026-10-28. Only what does not require changing system settings, entering passwords or waiting for days was done.

**This is not a 100 % test.** The catalogue (`FUNCIONES_COMPLETAS.md`) has about 125 functions; 39 rows appear here. What is not listed (conditions by location, Wi-Fi, charger and Bluetooth; 37 of the 38 browsers; split screen; floating windows; real limits and schedules; parental mode; other manufacturers) **has not been tested**. The app's 260 unit tests and those of `core-decision` cover the decision logic, but they do not replace tests with the phone.

Legend: **PASS** = verified on the phone; **SEEN** = the screen exists and shows what is expected, without running the action; **FAIL** = does not behave as it should; **FAIL?** = doubtful behaviour or due to a design decision; **NOT TESTED** = it could not or should not be tested.

Summary: FAIL: 1, FAIL?: 1, NOT TESTED: 6, PASS: 18, SEEN: 13.

| ID | Function | Result | Detail |
|---|---|---|---|
| A1 | Block list mode | PASS | Quick Block and Pomodoro with Maps; profile "My first profile" («Mi primer perfil») (1 category) blocks Instagram |
| A4 | Full-screen block screen | PASS | With "Back" («Volver») and "Emergency unlock" («Desbloqueo de emergencia») (or "This should not be blocked" («No debería bloquearse») on adult content) |
| A5 | On block, send to home | PASS | After the block screen it goes back to home |
| A11 | Newly installed apps | SEEN | Active by default, 12/24/48/72 h; not tested by installing an app |
| B1 | Reading the address bar | PASS | Brave (`:id/url_bar`) reads `007dating.com`; only 1 of 38 browsers tested |
| B2/D3 | Blocking by list domain | PASS | With Adult content on: "007dating.com has adult content…" («007dating.com tiene contenido para adultos…») |
| B10 | Report a wrong block | SEEN | "This should not be blocked" («No debería bloquearse») button on the adult block screen; not pressed |
| D1 | Adult content switch | FAIL? | It comes OFF by default; with it off the browser is not blocked (only DNS acts). See CORRECCIONES, findings |
| D2 | Server lists | PASS | 76795 domains and 26 words (version 1), matches the server |
| D5 | DNS filter over VPN | PASS | Blocks `007dating.com` (resolves to 127.0.0.1) and lets `example.com` through; also after restarting the phone |
| D7 | Add to allowed with a phrase | SEEN | Screen with the phrase to copy by hand; not tested |
| E1 | Several profiles with title and emoji | SEEN | "Your profiles" («Tus perfiles»): "🌱 My first profile" («🌱 Mi primer perfil»), with a switch and "New profile" («Nuevo perfil»); no other one created |
| F1 | Quick Block | PASS | 1 min: Maps blocked during it and free when it ended; notice "Quick block finished" («Bloqueo rápido terminado») |
| F2 | Pomodoro | PASS | 1/1/1: Maps blocked in focus, free in the break; notice "Pomodoro finished" («Pomodoro terminado») |
| F6 | "Help me" («Ayúdame») panic button | PASS | 1 min with confirmation; blocked Maps and Messages and went back to normal when it ended |
| G | Usage limits (G1–G6) | NOT TESTED | Needs real usage time |
| H1 | Strict mode | SEEN | 10 options; it was not activated (it prevents changing system settings) |
| H12 | Emergency unlock | SEEN | First step: "You have 3 of 3 left this week and each one lasts 5 min" («Te quedan 3 de 3 esta semana y cada uno dura 5 min»); not completed (it notifies the partner). It can only be reached by tapping very fast: the block window closes after 3 s |
| I1 | Real partner by email | PASS | Invitation, acceptance, approval request, approval and notification |
| I2 | Being my own partner | NOT TESTED | 24/72 h waits, long phrase and steps |
| J1 | Notifications from blocked apps | SEEN | Option "Remove those from blocked apps" («Quitar las de apps bloqueadas») and "See the saved ones" («Ver las guardadas»); not tested |
| J3 | Configurable notices | PASS | "Pomodoro finished. You completed 1 sessions" («Pomodoro terminado. Completaste 1 sesiones») (wrong plural) and "Quick block finished" («Bloqueo rápido terminado») |
| K1 | Usage and block statistics | FAIL | "Blocks in the last 7 days: No blocks yet" («Bloqueos de los últimos 7 días: Todavía no hay bloqueos») and "What was blocked most: Nothing" («Lo que más se bloqueó: Nada») after ≥8 blocks today; "Phone usage: No usage recorded that day" («Uso del teléfono: No hay uso registrado ese día») with "8 h 35 min" above. Clue: `StatsViewModel.kt` line 87 (`blockLog.since(...)`) and `BlockLog.record` from `FocusAccessibilityService.record` |
| K5 | Mood | SEEN | 5 emojis; nothing recorded |
| L1 | Streaks | PASS | 0 days, goals, "Today you have 39 min of 1 h of active blocking" («Hoy llevas 39 min de 1 h de bloqueo activo») |
| L3 | Urge mode | SEEN | Text, countdown and report; countdown not run |
| L4 | Journal | SEEN | Screen opens |
| L5 | Recovery program | SEEN | 7 steps, 0 of 7 |
| L6 | Addiction test | SEEN | "Ten questions…" («Diez preguntas…»); not answered |
| M1 | Customizable block screen | SEEN | Section in Settings with your own message; not changed |
| M3 | Block timer | NOT TESTED | Blocks the phone with no way out: risky |
| N1 | Account | PASS | Sign-up, email confirmed, device registered, server at `https://focusguard.midominio.com` |
| N2 | Backup on the server | NOT TESTED | Asks for an encryption phrase from the user ("Backup phrase" («Frase de la copia»)); I do not enter it |
| N3 | Export and import to a file | NOT TESTED | Not found in the screens visited |
| N4 | Sync between devices | NOT TESTED | Needs another device |
| N5 | Device registration for push | PASS | 142-character token on the server; FCM notice arrives in ~1 s |
| O1 | Permissions wizard | PASS | Accessibility, usage, overlay and notifications |
| O2 | Troubleshooter | PASS | Only the "Recommended" («Recomendado») item is missing: device administrator |
| H5 | Boot blocking after restart | PASS | After restarting, the accessibility service, the blocking and the VPN came back on their own |
