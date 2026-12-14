[English](COMPARATIVA.md) · [Español](../COMPARATIVA.md)

# FocusGuard compared with other apps

Comparison made in November 2026 from what the apps' own websites say and third-party reviews. **Other products' prices and features are indicative**: they come from comparison articles, many with affiliate links, and were not checked on the official pages or by trying the apps. What is said about FocusGuard comes from the code and the tests in this repository. Where there is no reliable data, the table says "not verified".

## In one sentence

FocusGuard is free and open source, is installed on your own server and brings together in a single app what you usually have to split between an app blocker, an adult content filter, an accountability app and a parental control. What it does not have: an iPhone version, and the solidity of a company with support.

## The closest ones (accountability and adult content)

| | FocusGuard | Covenant Eyes | Accountable2You | EverAccountable | Canopy |
|---|---|---|---|---|---|
| Price | Free (your server) | 19 USD a month; 209 a year; 950 lifetime (official site, December 2026) | About 9.99 USD a month (several devices) | About 9.99 USD a month | Not verified |
| Open source | Yes (AGPL-3.0) | No | No | No | No |
| Where the data runs | On your phone and your server | On the company's service | On the company's service | On the company's service | On the company's service |
| Report to a partner | Yes, by email, up to 3 | Yes | Yes | Yes | Yes |
| The partner approves changes | Yes: it blocks until they approve, with parental mode | Not verified | Not verified | Not verified | Not verified |
| Screenshots to the partner | No (by design) | Yes, blurred (according to the store listing) | Not verified | Not verified | Not verified |
| Image detection | Yes, on the phone; it blocks | Yes, it reports to the partner | Not verified | Not verified | Not verified |
| Own DNS filter | Yes | Not verified | Not verified | Not verified | Not verified |
| iPhone | No | Yes (with restrictions) | Yes, but with its own browser | Yes | Yes |

Two basic differences. **Privacy:** in FocusGuard the partner receives what happened and when, never what you see; among the others there are services that review your activity on their servers. **Control:** in FocusGuard the partner does not just watch, they also decide on every change that loosens the protection.

## Parental control and family

| | FocusGuard | Qustodio | Bark | Net Nanny |
|---|---|---|---|---|
| Price | Free (your server) | About 55 USD a year (5 devices), 110 unlimited | About 99 USD a year (unlimited children and devices) | From about 50 USD a year (5 devices) |
| Free with limits | Everything | Yes (according to reviews) | No | No |
| Blocks apps | Yes | Yes | According to one review, it blocks internet and not apps | Not verified |
| Monitors messages and social media | No | Text messages (according to reviews) | Yes, it is its strong point | Filters networks, not conversations |
| Designed for | Adults who control themselves and families | Families | Families | Families |
| iPhone | No | Yes | Yes | Yes |

FocusGuard has parental mode (a partner approves the changes on a child's phone), but **it does not monitor conversations**: that is not its purpose.

## App and website blockers for concentrating

| | FocusGuard | Freedom | Opal | AppBlock | BlockSite | Cold Turkey |
|---|---|---|---|---|---|---|
| Price | Free | About 40 USD a year (or 199 lifetime) | About 100 USD a year (one source) | Free or about 30 to 36 USD a year | Free or about 3 USD a month | Free; 39 to 45 USD one-time payment |
| Platforms | Android | Several | iPhone and iPad | Android, iPhone and extensions | Extensions and mobile | Windows and macOS |
| Schedules and limits | Yes | Yes | Yes | Yes | Basic | Yes |
| Blocking by location, Wi-Fi, charger, Bluetooth | Yes | Not verified | Not verified | Not verified | No | No |
| Prevents turning it off without another person | Yes (partner, strict mode) | No | No | Yes (Strict Mode, with approval) | No | Locked mode, can be bypassed with administrator permissions |
| Adult content and DNS | Yes | No | No | No | By list | No |

## What the phone includes

Android has **Digital Wellbeing** and **Family Link**; iPhone, **Screen Time**. They are free and built in, but they can be turned off from the phone itself, have no image detection or a partner who approves changes, and their adult website filter is limited (not verified point by point).

## Where FocusGuard wins, where it loses

**Wins**
- It is free, open and with your own data: nobody but you and your partners sees anything.
- It brings together blocking, adult filter, DNS, images and partners in one app.
- The partner decides, not just watches; with several partners it is enough for one to approve.
- It detects images without taking them off the phone.

**Loses**
- **There is no iPhone version**, and several features cannot be done there (see the iOS summary below).
- You have to set up and maintain a server, a domain and an email.
- A single person tests it, on a single phone. The other brands have years of testing on thousands of models.
- It does not monitor messages or social media, which is what many families are looking for.
- Image detection gives false alarms, especially at high sensitivity. 0.9.2 raised the thresholds of steps 3 to 5.
- A knowledgeable user can get around the protection with safe mode, adb or a factory reset.

## iPhone

iOS does not allow reading or capturing other apps' screens, closing them, or preventing an app from being uninstalled. A reduced version could be made with the Screen Time APIs and a DNS filter through a network extension, which require special permissions from Apple. Image detection cannot be ported.

## Sources

Comparisons and listings consulted in November 2026: [Canopy, alternatives to Covenant Eyes](https://canopy.us/blog/covenant-eyes-alternatives/), [Covenant Eyes listing on the App Store](https://apps.apple.com/gb/app/covenant-eyes/id335318146), [AirDroid: Bark, Qustodio and Net Nanny](https://www.airdroid.com/parental-insights/bark-vs-qustodio-vs-net-nanny/), [All About Cookies: Bark pricing](https://www.allaboutcookies.org/bark-price), [Content Mavericks: accountability software](https://contentmavericks.com/best-accountability-software/), [TechCrunch: distraction blockers](https://techcrunch.com/2025/12/25/the-best-distraction-blockers-to-jumpstart-your-focus-in-the-new-year), [Freedom: Freedom, Opal and BlockSite](https://freedom.to/blog/freedom-vs-opal-vs-blocksite-which-one-should-you-choose/). Check the prices on the official websites before deciding.
