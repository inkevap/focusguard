[English](MANUAL.md) · [Español](../MANUAL.md)

# FocusGuard manual

What each section and each option of the app is for, with examples and exceptions. Up to date with version 0.9.2 (anything later is marked). It is written from the real screens; if a feature changes, this manual must change with it (the app's **Help (Ayuda)** section summarizes the essentials and comes from `HelpTopics.kt`).

## Contents

1. [What it is and how it is organized](#1-what-it-is-and-how-it-is-organized)
2. [Home (Inicio)](#2-home)
3. [Profiles (Perfiles)](#3-profiles)
4. [Quick sessions: Block now (Bloquear ya), Focus (Enfoque), Help me (Ayúdame), Sleep (Dormir)](#4-quick-sessions)
5. [The block screen and emergency unlock](#5-the-block-screen-and-emergency-unlock)
6. [Statistics](#6-statistics)
7. [Protection (Protección)](#7-protection)
8. [Account, partner and backups](#8-account-partner-and-backups)
9. [Wellbeing and recovery](#9-wellbeing-and-recovery)
10. [Settings (Ajustes)](#10-settings)
11. [Welcome wizard](#11-welcome-wizard)
12. [Widgets and shortcuts](#12-widgets-and-shortcuts)
13. [What the app does NOT do](#13-what-the-app-does-not-do)
14. [Frequently asked questions](#14-frequently-asked-questions)

---

## 1. What it is and how it is organized

FocusGuard blocks the apps and websites you choose, at the times you choose, and holds you back when you want to get around your own rules. All features are always available: there are no paid plans or ads.

**Five tabs** at the bottom:

| Tab | What for |
|---|---|
| **Home** | See what is blocked now and start quick sessions |
| **Profiles** | Create, edit, turn on and turn off your profiles |
| **Progress (Progreso)** | Streak, statistics, reports, journal, program, test and habits |
| **Protection** | What stops you from getting around your rules: strict mode, approvals, adult content, DNS filter, image detection |
| **Settings** | Your account, alerts, backup, help and app appearance |

Three ideas explain almost everything:

- **Profile**: a rule with a name. It says *what* gets blocked, *when* and with what limit.
- **Approval**: to **loosen** a protection (turn off a profile, remove a website…) you have to ask for permission. To **tighten** it (add, create, turn on) you need nothing.
- **Partner**: a person you trust who receives alerts and can approve or reject your changes from their email.

**Always works, no matter what:** calls, emergencies, FocusGuard itself and the home screen, keyboard and phone app you are using are never blocked.

**What it needs to work:** some permissions that Android requires you to turn on by hand (section 7.9). Without the accessibility one, the app cannot see what you have open.

---

## 2. Home

The main screen. From top to bottom:

- **Status headline**: how many profiles are blocking now, or how many permissions are missing (with "Grant permissions" («Dar permisos»)).
- **Block now**, **Focus** and **Sleep**: quick sessions (section 4).
- **I have an urge (Tengo un impulso)**: a countdown with breathing (section 9.1).
- **In progress («En curso»)**: the active sessions. The ones that can be ended early have the "End" («Terminar») button.
- **Your streak**: your days in a row of meeting the goal (section 9.2).
- **Help me**: the panic button (section 4.3). While it is running it shows under "In progress".

Profiles have their own tab (section 3).

---

## 3. Profiles

A profile is a set of apps and websites that get blocked (or, the other way round, the only ones allowed), with a schedule, conditions and, if you like, a usage limit. You can have several at once: if **any** of them blocks something, it is blocked.

**The Profiles tab** has the list, with a switch for each profile, and "New" («Nuevo») at the top. With no profiles it shows "Create my first profile" («Crear mi primer perfil»). Below are **Templates (Plantillas)** (section 3.9) and **Remove blocks (Quitar bloqueos)** (section 4.5). Tapping a profile opens it; with strict mode on you cannot save changes.

**Turning off a profile** with its switch counts as loosening: with approvals on it creates a request, and with strict mode it cannot be done.

A new profile offers **Start from** («Empezar desde»): "Templates" (ready-made schedules) or "Block Me" (days and hours in one step, with a few emergency minutes a day if you like).

### 3.1 Name

A name and an emoji to recognize it: "Study", "Quiet night".

### 3.2 What it does (the mode)

- **Block this** («Bloquear esto»): what you put in the profile gets blocked.
- **Allow only this** («Permitir solo esto»): **everything except** what you put in gets blocked. It is the mode for concentrating (study, night). The phone, emergencies and FocusGuard are always left out.

> Careful: an "allow only" profile with no apps blocks almost the whole phone while it is active. Always set a schedule.

### 3.3 What to include

- **Apps**: the ones you have installed. The picker lets you search and see the chosen ones.
- **Websites**: domains (their subdomains are blocked too) or words that appear in the address. They are recognized in compatible browsers; **not in incognito** unless the DNS filter allows it (7.4).
- **Categories** (only in "Block"): when you tick "Social networks", "Video", "Games", "Shopping", "News", "Dating"… the apps of that type you have installed and their websites are **added to the profile's lists**, and you can see how many. The category stays active: apps of that type that you install later are blocked too. To let one through, untick the category and remove it from the list.
- **Inside apps**: blocks only one part of an app (YouTube Shorts, Instagram Reels and Stories, Snapchat Stories…). When it appears, the app goes back; the rest of the app keeps working.

**Add new apps.** In a profile that blocks what you chose, apps you install after turning this option on go into it. Turning it off asks for approval.

**Import from text or a CSV.** Paste or choose a file with websites and words (up to 256 KB and 1000 entries at a time). A domain goes in as a website; anything with a path or without a dot goes in as an address word. In "Allow only this", adding opens more things up and goes through the usual approval.

### 3.4 When: schedule

One or more schedules by days of the week, with a day selector (L M X J V S D, with the shortcuts "Weekdays" («Laborables»), "Weekends" («Fines de semana»), "Every day" («Todos»)), a "From" («Desde») and "To" («Hasta») time and a 24 h bar that shows the range. If "To" is earlier than "From", the schedule **continues into the next day** (for example, from 23:00 to 07:00). Without a schedule, the profile is always active while it is on.

**Several blocks on the same day.** A profile can have as many schedules as you want, including several on the same day (for example Monday from 9:00 to 12:00 and from 14:00 to 17:00): it only blocks within each block and the gap is left free. The list of schedules is sorted by day and time.

### 3.5 When else: conditions

Besides the schedule, the profile can activate only:

- with a specific **Wi-Fi network**;
- with a **Bluetooth device** connected (the car, some headphones);
- **while charging** (useful at night);
- in a **place** (a circle with a radius), or the other way round, **outside** it.

With several conditions you choose whether **all** are needed or **one** is enough. Without the location or Bluetooth permission those conditions cannot be read and are treated as met.

### 3.6 Usage limit

With a limit, the profile **only blocks when you use it up**: minutes of use, number of opens or consecutive minutes without a break, per hour, per day or per week. You choose how it is shared:

- **Across all** («Entre todas»): a single counter for all the apps and websites in the profile; what you spend on any one counts for all.
- **Each app separately** («Cada app aparte»): each app or website has its own counter, so using one up does not block the others.

Going from "Across all" to "Each app separately" gives more time in total, so it counts as loosening and asks for approval if there is one. While you use an app with a limit, a **pinned, silent notification** says how much you have used and how much is left («Llevas 18 de 30 min · quedan 12 min», that is, 18 of 30 min used, 12 min left); turn it off under Settings → Alerts (Avisos) → "How much you have left while using an app" («Cuánto te queda mientras usas una app»). If several limits count at once, it shows the one closest to running out. The day starts at the time you set under Settings → Start of day (Inicio del día).

### 3.7 Pause

Stops blocking for a while (5, 10, 15, 30 min…) and resumes on its own. With approvals on it asks for an approval; with strict mode it cannot be done. It shows the latest pauses.

### 3.8 Preview and strict mode

"Preview" («Vista previa») shows how the profile is set up, whether it is active now and how long is left. With strict mode on you cannot edit from there.

**Locking a profile.** On the edit screen of an existing profile, the "Profile lock" («Candado del perfil») card protects it **without turning on strict mode**: while it is on you cannot turn off, pause, edit or delete that profile (the others stay free). When you set it you choose one or more exit methods and you have to complete **all** of them to remove it: wait for a time, request it and wait (granted after the wait and valid for 10 minutes), charger connected, type the PIN or have your partner approve it by email. With the partner among the methods, "Ask to remove the lock" («Pedir quitar el candado») sends them the email. "Follow the schedule" is not offered. If the partner unsubscribes, the lock does not stay closed forever: after 72 h it can be removed. The lock is not saved in backups or synced between phones.

**Locking editing until a time.** A variant of the lock: you choose a time, at most 24 h ahead, and until then you cannot turn off, pause, edit or delete the profile. It cannot be removed earlier.

**Duplicating a profile.** Creates a copy that is off and unlocked, with "(copia)" in the name.

### 3.9 Profile templates

Profiles → **Templates**. Each card says what it would include **on your phone** («4 apps instaladas · 6 webs · 45 min al día», that is, installed apps, websites and minutes a day) and tapping it creates the profile and opens it for editing. There are general templates (social, video, games, gambling, dating, news, shopping, music, messaging with a schedule, study focus, night rest) and, if your app includes them, a **"For you" («Para ti»)** section. Creating never loosens anything, so it does not ask for approval.

### 3.10 Which changes ask for approval

Loosening: removing an app or website from the profile, removing a category, turning it off, deleting it, putting a limit on one that always blocked, raising a limit, shortening or removing a schedule, loosening conditions, pausing it. Changing a limit from "Across all" to "Each app separately" also counts as loosening. Removing a profile's lock does not go through here: it is removed by completing the methods chosen when it was set. Tightening or adding is free. One exception: in a profile that is always active, adding the first condition asks for approval, also with "one is enough".

---

## 4. Quick sessions

Four different tools. They are easy to confuse, so they are shown together:

| | **Block now** | **Focus** | **Help me** | **Sleep** |
|---|---|---|---|---|
| What it does | Blocks what you choose now | Alternates focus (blocks) and break (does not) | Blocks the **whole** phone | Blocks everything **until wake-up time** |
| What for | "45 min without social media" | Studying with the Pomodoro technique | A strong urge | So the phone does not steal your sleep |
| Can it be ended early? | Depends on what you choose when starting (4.1) | Yes (not with strict mode; with approvals, it asks) | **No**, not even with approval | **No**, not even with approval |

### 4.1 Block now

Choose **what** (apps and websites, in "block this" or "allow only this" mode) and **for how long**: a shortcut (15 min, 30 min, 1 h, 2 h) or "Other duration" («Otra duración»), where you slide or adjust in steps of 5 and see what time it ends. It does not create a permanent profile: it disappears when it ends.

Under **How it can be ended** («Cómo se puede terminar») you decide, before starting and without being able to change it later:

- **Whenever I want** («Cuando yo quiera»): with "End" on Home (strict mode or approvals hold it back).
- **Only when the time runs out** («Solo cuando acabe el tiempo»): there is no going back, not even with approval.
- **Earlier, if something happens** («Antes, si se cumple algo»): reach a place, connect the charger, connect to a Wi-Fi network or a Bluetooth device, or wait a while and ask for approval. One is enough. Without the permissions, the place, Wi-Fi and Bluetooth ones are never met.

### 4.2 Focus (Pomodoro)

Focus, break and number of blocks. Shortcuts 25/5, 50/10 and 90/20, with "−" and "+". It sums up the total («4 bloques · 1 h 55 min en total», that is, 4 blocks, 1 h 55 min in total). It only blocks during the focus periods and notifies you when the phase changes.

### 4.3 Help me

The panic button. You choose a time and for all of it the **whole phone** is blocked except calls, emergencies, FocusGuard, the home screen, the keyboard and the apps you have on the ignored list, if you leave them free here too (7.10). While it lasts you have an optional breathing exercise. It asks you to confirm («No podrás deshacerlo hasta que termine el tiempo», meaning you cannot undo it until the time ends). It **cannot be undone**, not even with an approval. It shows the countdown in the app and on the widget, and can alert your partner. It is meant for an urge, not for planning.

### 4.4 Sleep

Blocks the phone **until the time you wake up**, not for a number of minutes. You choose the time (shortcuts from 6:00 to 8:00 or the time picker), see how long is left («dentro de 8 h 12 min», in 8 h 12 min) and confirm. The **clock and alarm** stay allowed, so it rings when you wake up, as do the apps you add (for example, your journal). Calls, emergencies and FocusGuard are never blocked, and neither are ignored apps, if you leave them free here too (7.10). It **cannot be undone** until that time, not even with approval. For the night; for an urge, Help me.

### 4.5 Remove all blocks

Profiles → **Remove blocks** (also a long-press shortcut on the icon) asks to turn off all the profiles that are on at once. Each one follows its own path: with strict mode nothing is done, with approvals it creates **one request per profile**, and without them they are turned off. A profile that cannot be touched does not hold back the others. It does not touch sessions in progress or Help me.

---

## 5. The block screen and emergency unlock

### 5.1 What you see when something is blocked

A full screen showing **what** is blocked, **why** (which profile or profiles, or which protection) and, if it is because of a limit, when it resets. Buttons: go back to the home screen and, where it applies, **Emergency unlock (Desbloqueo de emergencia)**. If more than one profile blocks it, it names them all.

When it blocks, the app sends you to the home screen (and, in a browser, leaves the blocked page).

If Android does not allow the overlay, a dedicated activity opens with the same content.

### 5.2 Emergency unlock

For when you really need something while a block is active. Steps: an introduction, questions to answer calmly («qué estás sintiendo», what you are feeling; what you write **is not saved and nobody reads it**), typing a commitment phrase by hand and waiting one minute. Then the block lifts for a few minutes and **comes back on its own**. There is a **weekly cap** (the screen says how many you have left). It alerts the partner.

It does not work for protections (strict mode, administrator): only for your profiles' blocks.

### 5.3 Reporting a wrong block

If the adult content filter blocks something by mistake, you can report it from the block screen; it is sent to the server to review the lists. You need an account.

---

## 6. Statistics

They are in the **Progress** tab → "Statistics" («Estadísticas») and "Weekly report" («Informe semanal»).

- **Usage**: average time per day, comparison with the previous week, chart of the week, and by day: most used apps, websites (if you save them), blocks, avoided and unlocks.
- **Weekly report**: summary of the week: usage, best and worst day, streak achieved, urges let go and given in to.
- Everything is calculated **on the phone**. None of this goes to any server.
- It needs the **usage access** permission; without it the screen asks for it.
- Browsing statistics (websites visited, time in incognito) are turned on separately in Settings and save only the domain, for 35 days.

---

## 7. Protection

The tab with what stops you from getting around your rules. At the top it says whether any permission is missing. Below:

- **Commitment**: strict mode, approvals, against uninstalling.
- **Filters**: adult content, safe search without a VPN, lists and exceptions, DNS filter, image detection.
- **More blocks**: newly installed apps, browsers, blocked websites, ignored apps, floating windows, music and video.
- At the end: "Something not blocking?" («¿Algo no bloquea?») and "Permissions" («Permisos»).

### 7.1 Strict mode

While it is active **you cannot edit your profiles** or open the settings that turn the app off. You choose:

- **When it is active**: always, or on a schedule.
- **What it protects**: profile editing, settings that disable or uninstall the app, recent apps, split screen, power menu, purchase dialogs, task manager and user switching, extreme battery saver, notification panel.
- **How you get out** (to pause or turn it off; **all** the ones you tick are needed): wait for a time; request it and wait; follow the schedule; charger connected; type a PIN; **have your partner approve it**.

A strict mode that the partner approves: when you ask to get out they receive an email; when they approve, **you do not get out on your own**: you confirm once you meet the rest of the methods.

It does not prevent: booting in safe mode, factory reset. The "?" button opens its help.

### 7.2 Approvals

How loosening something gets approved. You choose **one** method:

| Method | What you have to do |
|---|---|
| Wait 24 h / 72 h | Request it and let the time pass |
| Long phrase | Type a long text by hand (pasting does not count) |
| Steps | Walk a number of steps |
| Partner | Have them approve it from their email |

The screen shows the **pending requests** (when they were made, when they expire) and lets you **cancel** them. What your partner approves is **applied on its own**, without tapping anything. A request to the partner expires after 48 h and you can create at most 5 in 24 h.

While there is a pending request about a setting (policies, monitoring, sensitivity or partner panel), that setting cannot be changed until the request is completed or cancelled.

**The email to the partner** has the app's design (with dark mode) and **a single button**, "Review the request" («Revisar la solicitud»), which opens a page with the requested change and the two buttons, "Approve the change" («Aprobar el cambio») and "Reject the change" («Rechazar el cambio»). Opening the link decides nothing: one has to be tapped. Only in the request to deactivate the administrator (uninstall), if you chose a 24 h or 72 h wait in Approvals, that wait comes **before** the email is sent to them; for all other changes, the chosen method replaces the partner.

### 7.3 Adult content

**It comes turned on.** It blocks adult content websites (including adult manga) with the server's lists and yours. It updates on its own with internet. It is turned off under Protection → "Adult content" («Contenido adulto»); doing so asks for approval and **it turns itself back on after a day**. Under "Lists, words and exceptions" («Listas, palabras y excepciones»):

- **Your words and websites**: adding is free; removing asks for approval.
- **Let through** («Dejar pasar»): for something that gets blocked without being adult content; you have to type a confirmation phrase by hand.
- **Apps whose text is not read**: in notes, document, calendar and similar apps the text is not looked at. You can add more (asks for approval). Browsers are always looked at.
- **Update now**: downloads the lists without waiting.

**Image detection.** Off by default. Needs Android 11 or later. It captures the screen and two models on the phone (GantMan and NudeNet) score what is explicit and what is suggestive; only the explicit level, once confirmed, covers the screen. It does not look at the camera or the phone's photo viewer. It is set up under Protection → **Image detection (Detección de imágenes)**:

- **Sensitivity**, from "Minimum" («Mínima») to "Maximum" («Máxima»); by default **"Low" («Baja»)** (level 2). Raising it is free; lowering it asks for approval if there is a partner.
- **Dynamic mode**: the more explicit blocks there are in the period, the higher the alert level goes (1 block, level 1; 3, level 2; 6, level 3). Each level captures 20 % more often and raises the sensitivity one step. By default a block **counts for 6 h** and the level goes up to 2.
- **Monitoring after explicit content** and **warnings for suggestive content**, with their time periods.
- **Block private tabs** (on by default): private browser tabs (Brave, Chrome incognito) protect the screen and the capture comes out black, so they cannot be checked. With detection on, a browser on a private tab is blocked with its own reason; apps that are not browsers are not. Turning it on is free; turning it off asks for approval if there is a partner. With it on, experiment pages (`chrome://flags`, `brave://flags`…) are also closed.
- **Prepare browsers (Preparar navegadores)**: opens Chrome, Brave and the other Chromium-based browsers you have, sets "Incognito Screenshot" to Enabled and restarts them. That way their private tabs can be checked instead of blocked. Do not touch the screen while it works (about 20 s per browser). If a browser shows "Do it by hand" («Hazlo a mano»), follow the instructions on that screen. Samsung Internet and Firefox do not have that option.

Since 0.9.2, sensitivity steps 3 to 5 are more lenient, so that hands, videos and skin tones trigger less often.

The values saved on a phone do not change when you update; only the defaults do.

### 7.4 DNS filter

A phone-wide filter: it creates a local VPN and asks **your** FocusGuard server, over an encrypted connection, whether each address is allowed. It rejects adult domains and forces safe search, in **all** apps and browsers, including incognito. It only sees domain names, never what you read. It needs your account.

- **Queries**: which domains the phone requested in 30 days; only you see them.
- **Apps outside the filter**: some apps do not work with a VPN; leaving them out asks for approval, filtering them again does not.
- Android only allows one VPN at a time; so that it cannot be turned off without notice, turn on "Always-on VPN" for FocusGuard in the system settings.

### 7.5 Newly installed apps

A new app stays **blocked for a while** (24 h by default), so it cannot be used to get around the rules. Turning this off or shortening it asks for approval.

### 7.6 Browsers inside apps

Facebook, Instagram and others open websites in their own view and get around website blocking. With this, the app is blocked while it is showing one. You can choose all of them or only some (there are suggested ones).

### 7.7 Floating windows

It tries to close the picture-in-picture window of a blocked app. It depends on the phone.

### 7.8 Against uninstalling

While the **device administrator** is active, Android does not let you uninstall FocusGuard (not even with `adb`). **Deactivating it takes effort**: the settings screens where FocusGuard's administrator or accessibility are turned off are closed (with or without strict mode), unless you ask for permission here ("Ask for permission to disable them" («Pedir permiso para desactivarlos»)). With approvals a request is created and, once approved, a **10-minute** window opens. Entering that screen alerts your partner. **With a linked partner, they always approve that permission by email**, even if you chose another method in Approvals; if you chose to wait 24 h or 72 h, that wait comes before the email is sent to them. Without a partner the usual method applies.

It does not stop: safe mode, factory reset.

### 7.9 Permissions and troubleshooter

**Something not blocking?** checks what is missing, in three groups: *essential*, *recommended* and *in order*. The permissions, one by one:

| Permission | What for | What it does NOT do |
|---|---|---|
| Accessibility | See which app or website you have open, so it can be blocked | Does not save what you see or what you type |
| Display over other apps | Put the block screen on top | — |
| Usage access | Count time per app (limits and statistics) | — |
| Device administrator | Prevent uninstalling | Does not erase data or see your files |
| Unrestricted battery | So the system does not shut the app down | — |
| Location / Bluetooth | Profiles by place, Wi-Fi or device | Only if you use them |
| Notification access | Save those from blocked apps | Only if you turn it on |

The app grants none of them for you: they are turned on from Android settings.

---

### 7.10 Other protections

- **Pause music and video**: when an app that is playing sound is blocked on screen, it is sent a pause. It needs notification access.
- **Split screen**: if one of the two apps is blocked by your profiles, the split is closed. With "Prevent split screen" («Impedir la pantalla dividida») (strict mode or partner) any split is closed.
- **Ignored apps**: profiles do not block them and they do not show in statistics. With "Also free in Help me and Sleep" («Libres también en Ayúdame y Dormir») (on by default) you choose whether they also escape those two; turning it off is free and turning it on asks the same as adding an app. The adult filter, new apps and browsers inside apps still apply. Adding one asks for approval and cannot be done with Help me, Sleep or a lock active; browsers cannot be ignored.
- **Unsupported browsers**: off by default. Blocks browsers whose address bar the app cannot read, with exceptions. Turning it off or adding an exception asks for approval.
- **When blocking a website**: instead of the blank page you can choose an address (Android 11 or later). It cannot be an adult or blocked one; if it gets blocked when opened, the blank page is used.
- **Safe search without a VPN**: off by default (Android 11 or later). Rewrites the address of searches on Google, Bing, Yahoo, Yandex and DuckDuckGo. For YouTube you need the DNS filter.

---

## 8. Account, partner and backups

Settings → **Account (Cuenta)** (the "Partner" («Compañero») row in Settings opens the same screen).

### 8.1 Account

Email and password on **your** server (no social network sign-in). You have to **confirm the email** with the link you receive. Without an account the whole app works, but there is no partner, no backup on the server and no PIN recovery by email.

### 8.2 Accountability partner

You invite them by email and **they have to accept** (the link is valid for 7 days). When they accept, you get a notification. They receive alerts (attempts to turn off protection, urgent blocks) and approve or reject your requests with a button in their email. They also have to approve their own removal. If you already have a partner who accepted, **they also have to approve inviting another**; while nobody has accepted there can only be one pending invitation.

You can have **up to three partners**. Each request reaches all of them and it is enough for one to approve it. A partner's removal is approved by that partner.

Without a signed-in session, no previously saved partner counts: changes do not ask them for approval.

- **Alert them about what happens** («Avisarle de lo que pasa»): they have to approve turning it off.
- **Parental mode** («Modo parental»): all your changes go through them.
- **Signing out** with an active partner asks for approval (it would silence their alerts).
- **People you help** («Personas a las que ayudas»): if you are someone's partner.

### 8.3 Backup on the server

Settings → **Backup (Copia de seguridad)**. It saves your configuration (profiles, settings, block screen and strict mode) **encrypted with a phrase that only you know**: the server stores bytes it cannot read. Without the phrase it cannot be recovered; you are warned before saving. **Restoring only adds profiles** and never removes or loosens a protection you already have. It can be deleted from the server.

### 8.4 Syncing several devices

With the same phrase on all of them, lists and switches are synced every few hours, applying only what tightens.

### 8.5 Backup to a file

Settings → **Backup to a file (Copia en un archivo)**: saves profiles and settings to a file. It **does not include** strict mode, the PIN or places (Wi-Fi and location). On import, only new profiles are added.

### 8.6 Server

The address of your FocusGuard server (https only), under Account → "Server" («Servidor»). To change it you have to sign out first. Changing it asks for approval (the blocklists come from it).

---

**What they are alerted about and what is protected.** With an active partner, Account → "Accountability partner" («Compañero de responsabilidad») → "What they are alerted about and what is protected" («Qué se le avisa y qué se protege») has two tabs, "Alert them about what happens" and "Parental mode"; the one for the mode in use applies. In each one you choose:

- **What they are alerted about**: each alert the phone sends (trying to open something blocked, entering the settings that disable protection, uninstalling, turning off a protection, requesting the code to recover the PIN or pattern, panic, emergency unlock, changing the icon, daily DNS total and weekly urge summary). An alert that is turned off does not leave the phone.
- **Of what is blocked, what they are alerted about**: within the "tries to open something blocked" alert, you choose by kind of thing (profile apps and websites, what is not allowed, used-up limits, app sections, newly installed apps, built-in browsers, unsupported browsers, adult content, explicit images, private tabs) and by profile.
- **Which changes they approve**: a checkbox for each app feature whose change always goes through the partner, even without strict mode: profiles (edit, turn off, delete, limits and schedules), pauses, adult filter, DNS filter, image detection, newly installed apps, built-in browsers, floating windows, approval mode, start of day, server and session, partner settings (including this panel), app icon and restoring the streak.
- **Which screens are closed with your partner**: the same protections as strict mode (settings that disable the app, recent apps, split screen, power menu, notification panel, purchases, task manager, battery saver), but they apply whenever there is a partner, **without turning on strict mode**. "They approve profile changes" («Los cambios de perfiles los aprueba él») sends editing, turning off or deleting profiles and loosening lists to their approval instead of rejecting them.

Adding more alerts or more protections is free; the partner has to approve turning off an alert or removing a protection, in either of the two tabs. By default everything is sent and there are no extra protections. This is independent of what the partner chooses to receive on their own preferences page (they get what the phone sends and what they leave turned on).

## 9. Wellbeing and recovery

Support tools; **they block nothing** except where stated. What you write in them **does not leave the phone**. "I have an urge" is on Home; the streak, urge report, journal, program, test and habits are in the **Progress** tab.

### 9.1 Urge ("I have an urge")

A countdown with guided breathing (breathe in 4 s, hold 4, breathe out 6) and things to do while it passes. At the end you record whether you **let it pass** or **gave in**, and, if you like, what triggered it. «Si cedes, no pasa nada: se apunta sin juicio.» ("If you give in, it's fine: it is recorded without judgment.") Only when it starts and how it ends are saved.

### 9.2 Streak

Days in a row of **goal met**: a day is met with at least a certain amount of active blocking time (the screen says how many hours) and is lost with a pause of more than 15 minutes or with more than 3 pauses. It shows the current and best streak, a calendar (filled = met, light = lost, ring = today) and why a day was lost. You can change the goal, **reset it** (the best one is kept) and **restore** a lost day (asks for approval).

### 9.3 Journal

Each day: how you feel, "what could I have done better?" («¿qué podría haber hecho mejor?») (editable today, fixed tomorrow) and up to **3 activities** you are going to do instead of using the phone (once planned they cannot be changed, only marked as done). It goes neither to the backup nor to the server nor to the partner.

### 9.4 Recovery program

Seven steps, one per day, to recognize what leads you to open the phone and what you do then. You can start again (it deletes your answers).

### 9.5 Addiction test

Ten questions with a score, to compare yourself with yourself over time. **It is not a diagnosis.** You keep the score on the phone; if you like, only the score and date in your account (not the answers, and not to the partner).

### 9.6 Urge report

How many urges, what time they arrive and what triggers them. If you allow it, your partner receives a weekly summary (total, time and reason).

### 9.7 Habits and reminders

Progress → **Habits and reminders (Hábitos y recordatorios)**. They are **alerts, not blocks**:

- **Time alert**: a notification when you have been on the phone for a while without a break.
- **Reminders**: at the same time each day (drink water, take a walk, call someone). Up to a maximum.
- **Mood question**: once a day, at the time you choose.

---

## 10. Settings

| Option | What for |
|---|---|
| **Account** and **Partner** | Section 8 |
| **Backup** | Section 8.3 |
| **Backup to a file** | Section 8.5 |
| **Block screen (Pantalla de bloqueo)** | Your own message, a different message per app, rotating motivational phrases, a phrase for when someone tries to get out of FocusGuard, color and emoji |
| **App icon (Icono de la app)** | Changes the icon and name (for example, "Notes" or "Calculator") so it goes unnoticed. Asks for approval |
| **Start of day (Inicio del día)** | Time when daily limits reset (for example 04:00 if you go to sleep in the early hours) |
| **Alerts (Avisos)** | Before a schedule starts, before a limit runs out, how much you have left while using an app with a limit (pinned notification), when a schedule ends, when a pause is about to end, a phrase every day, summary of the week, your streak |
| **App notifications (Notificaciones de apps)** | Remove those from blocked apps and keep them for 7 days on the phone to see later; hide for 24 h the system notice that FocusGuard is still running. You need to grant notification access |
| **Browsing statistics (Estadísticas de navegación)** | Save visited websites (domain only, 35 days) and count time in incognito |
| **Help** | Cards with a search box, examples and exceptions, and a button to open each screen |
| **Support the project (Apoyar el proyecto)** | Opens the Ko-fi page. The app still has no paid features (later than 0.9.2) |
| **Error log (Registro de fallos)** | The app's errors, the 60 most recent. They stay on the phone; they can be copied or deleted |
| **Repeat the welcome (Repetir la bienvenida)** | Goes back to the wizard. It only creates a profile; it loosens nothing |
| **PIN or pattern (PIN o patrón)** | Asked for when opening FocusGuard, and again every time you leave it (rotating the screen does not count). The pattern joins at least 4 dots and does not work as the strict mode PIN. If you forget it, with a signed-in session you can request a code to your email: it opens the app and, without strict mode or a profile lock, lets you set a new one. The partner receives an alert |

---

## 11. Welcome wizard

Nine steps the first time (and repeatable from Settings). You can go back and skip.

1. **Welcome**: what it does, what it does not, and your privacy.
2. **Goal**: cut down on social media, study or work, sleep, quit adult content or a bit of everything. It pre-fills the following steps.
3. **What to look after**: categories; your installed apps and their websites are added to the profile.
4. **When**: always, working hours, evenings or night.
5. **Adult content**: already on; for information only.
6. **Partner** (optional): for information only; you set it up later.
7. **Strict mode and emergency**: explained; turning on strict mode after the first week is recommended.
8. **Permissions**: the essential ones, one by one, with a check when you come back.
9. **Test**: you see a sample block screen.

When you finish, **"My first profile" («Mi primer perfil»)** is created. The wizard never turns off or loosens anything.

---

## 12. Widgets and shortcuts

- Home screen **widgets**: "FocusGuard: status" («FocusGuard: estado») (active profiles, the next schedule and the days with a schedule) and "FocusGuard: actions" («FocusGuard: acciones») (Block now, Sleep and Help me).
- **Long-press on the icon**: four shortcuts: Help me, Block now, Remove blocks and I have an urge. They only open the screen: they change nothing until you confirm inside the app.
- System **Quick Settings** (the panel you pull down from the top): a **Help me** button.

---

## 13. What the app does NOT do

- It does not block calls or emergencies.
- It does not read what you type or save what you see on screen. Your usage and your statistics stay on the phone.
- It is not impossible to remove: **safe mode** and **factory reset** can always beat it, and the device administrator only blocks the normal route.
- It is not a treatment or a diagnosis: the test and the recovery program are support.
- It does not work without the Android permissions, which only you can grant.
- Unsupported browsers cannot be read; the DNS filter covers their traffic, but not by website name within the page.

---

## 14. Frequently asked questions

**What is the difference between Block now and Help me?** Block now blocks what **you choose** and you decide when starting how it can be ended (4.1). Help me blocks **everything** and **cannot be undone**.

**And between Sleep and Help me?** Both are irreversible. Help me is for an urge: a few minutes and it does not let you choose apps (except the ignored ones, 4.3). Sleep is for the night: it lasts until wake-up time and leaves the alarm and the apps you choose.

**I remove an app from a profile and it is still blocked.** If the category is still ticked, it blocks it. Untick the category and remove it from the list.

**I requested something and my partner already approved it, but nothing changed.** It should be applied on its own as soon as the notification arrives. Open Approvals (Aprobaciones) to force a sync; if strict mode is on, it is not applied.

**I want to turn off strict mode.** Protection → Strict mode → "Turn off strict mode" («Desactivar el modo estricto») and complete the methods you chose. If they include your partner, wait for their approval and then confirm.

**It does not let me deactivate the administrator.** That is on purpose. Protection → "Against uninstalling" («Contra la desinstalación») → "Ask for permission to disable them".

**The block does not kick in.** Protection → "Something not blocking?". The most common cause: the accessibility permission is missing or the system shut the app down to save battery.

**I changed phones.** Install FocusGuard, sign in and restore the backup with your phrase. Without the phrase there is no way to open it.

**A block is a mistake.** Report it from the block screen or add the exception under Protection → "Lists, words and exceptions" → "Let through".
