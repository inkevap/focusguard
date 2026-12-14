[English](TABLAS_Y_ALGORITMO.md) · [Español](../TABLAS_Y_ALGORITMO.md)

# Data tables and matching algorithm

Starting data so it does not have to be rebuilt by hand. It is factual data (package names and view identifiers of other apps) and a description of behavior. There is no code from other apps. The code that uses it is written from scratch.

The identifiers change when the apps are updated. The server can add new ones (`GET /selectors`) without publishing a new version. To check one on a real phone: `adb shell uiautomator dump` and look for the element's `resource-id`.

## 1. Files in `data/seed/`

| File | Content |
|---|---|
| `browser_view_ids.json` | 38 rows: `packageName`, `viewId` of the address bar and, in one, `clearUrl: false` (do not clean the URL before comparing). A package can be repeated (Chrome, Firefox, Naver): all its identifiers are stored and tried in order. The `viewId` values start with `:id/`; when searching, the package is prepended, for example `com.android.chrome:id/url_bar` |
| `incognito_view_ids.json` | 5 browsers with the identifier of the incognito badge (Chrome, Edge, Brave, Ecosia, Puffin) |
| `subapps.json` | sections inside apps (Shorts, Reels…): `id`, `label`, `packages`, and `viewIds` without the package (`paquete:id/` is prepended; those in `browser_view_ids.json` already carry `:id/`) or, if the app does not expose them, `activity` plus `texts`. The identifiers change with each app's versions: verify them on a real phone |
| `apps_webs_categories.csv` | 179 rows `paquete,dominio,categoría`. Categories: browsers, communication, social, shopping, video, tools, music, travel, photo, education, dating, news, games, none. It is used to block by category and to suggest an app's related website |

The app starts with these files as default values (in `assets/`). The tables it downloads from the server only add: they do not remove or change included entries. A new browser requires updating the app.

## 2. Content inside apps

The element is searched for with `findAccessibilityNodeInfosByViewId("<paquete>:id/<id>")` in the active window. If any of those on the list appears, the content is considered to be on screen and "back" is performed.

| Content | Package | Identifiers (one is enough) |
|---|---|---|
| YouTube Shorts | `com.google.android.youtube` and the variant `app.revanced.android.youtube` | `reel_player_page_container`, `reel_recycler` |
| Snapchat Stories | `com.snapchat.android` | `df_large_story` |
| Snapchat Spotlight | `com.snapchat.android` | `spotlight_attribution_title`, `spotlight_container`, `favorite`, `ngs_spotlight_icon_container` |
| Snapchat Community | `com.snapchat.android` | `ngs_community_icon_container` |
| Instagram Reels | `com.instagram.android` | `comment_count`, `gesture_manager` |
| Instagram Stories | `com.instagram.android` | `reel_viewer_timestamp` |
| Instagram search | `com.instagram.android` | `action_bar_search_edit_text`, `search_bar_real_field`, `search_bar_underline` |
| Instagram direct messages (text input field) | `com.instagram.android` | `row_thread_composer_edittext` |
| WhatsApp channels | `com.whatsapp` | `newsletter_quick_forwarding_pill_container_key`, `follow_channel_button` |
| WhatsApp status | `com.whatsapp` | `status_playback_image`, `status_playback_video` |
| YouTube search | `com.google.android.youtube` and ReVanced | `search_query`, `search_edit_text` |
| Facebook Reels | `com.facebook.katana` | visible text "Reels" and activity `com.facebook.katana.immersiveactivity.ImmersiveActivity` |
| X (Twitter) search | `com.twitter.android` | `query`, `query_view` |
| Google search results screen (Lens) | `com.google.android.googlequicksearchbox` | `lens_gallery_picker_button_m2_bg` |
| Reddit (titles and profile) | `com.reddit.frontpage` | `toolbar_title`, `profile_title`, `profile_name` |
| 9GAG | `com.ninegag.android.app` | `tvPostSectionTitle`, `recycler_view`, `home`, `drawer_handle` |

Text of 9GAG sections that is blocked when adult content is on: `girl`, `nsfw`, `girlcelebrity`, `guy`.

## 3. Browsers inside other apps

The following are considered a built-in browser:
- The view class `android.webkit.WebView` in the chosen apps (or in all).
- Facebook Lite: activity `com.facebook.browser.lite.BrowserLiteInMainProcessBottomSheetActivity`.
- Line: activity `com.linecorp.browser.OpenUriActivity` (package `jp.naver.line.android`).
- Outlook: `com.microsoft.office.outlook:id/browser_top_address`.
- Chrome in bottom sheet mode: `com.android.chrome:id/bottom_sheet`.

In Firefox Rocket (`org.mozilla.rocket`) the tab tray screens (`tab_tray_recycler_view`) and history screens (`browsing_history_recycler_view`) are ignored. In Chrome the new tab tiles (`tile_view_title`) are ignored.

## 4. System screens that are protected

Identifiers used to detect sensitive screens. The texts vary with language and manufacturer, so it is advisable to combine them with a check of the activity class and with a table of titles per language.

| Screen | Identifiers |
|---|---|
| Notification panel and Quick Settings | `com.android.systemui:id/notification_panel`, `tiles_edit`, `tile_label`, `edit_button`, `more_button`; `android:id/edit` |
| Detail of a quick setting | `com.android.systemui:id/qs_detail_header` |
| System dialog (title) | `android:id/alertTitle` |
| Package installer (name of the app to uninstall) | `com.android.packageinstaller:id/app_label` |
| Recent apps | `:id/recents_container`, `:id/overview_panel`, `:id/taskView` (the package depends on the launcher) |
| Power off and restart menu | dialog `globalactionsdialog` (and one specific to Xiaomi) |
| Xiaomi system UI plugin | `miui.systemui.plugin:id/touch_container` |

Screens that are protected with strict mode: accessibility settings, device administrators, the app's own info, uninstall, factory reset, extreme battery saving. Extreme saving is recognized by the screen title. The original app only covers the saving mode of Samsung and similar, with these 17 strings (compared without spaces and in lowercase, by substring): `Ultra battery saver`, `초절전모드`, `초절전`, `סוללה חסכ'`, `חיסכון גבוה במיוחד`, `ウルトラ 省電力`, `ウルトラ省電力の`, `Ultrabatería`, `ahorro de energía ultra`, `Ultra-Akku`, `Akkuopti`, `Energiesparmodus`, `Ultra-Stromsparen`, `Gestion d'alim. Ultra`, `gestion d'alimentation Ultra`, `Режим Ультра`, `ultra power saving`. It covers English, Korean, Hebrew, Japanese, Spanish, German, French and Russian. Other manufacturers and languages have to be added by testing on the device.

User switching (blocked to prevent getting around the block with another profile): titles `Add user` and `Add guest`, compared the same way.

Search engine domains that are treated as search: `duckduckgo.`, `google.`, `yandex.com`, `bing.`, `yahoo.`.

## 5. Fixed lists by category

The original app carries internal lists per content category (social networks, stores, dating, gambling, games and variants of Facebook domains). Here they are replaced by the category CSV and by a domain list that the server maintains (`GET /blocklists`). Long domain lists are not copied into the repository: they are downloaded from public blocklist sources (for example StevenBlack) and complemented with your own list.

## 6. Word matching algorithm

Input: the text of a screen node or of the address bar, the package, and three flags ("user only" allow list, the text comes from the address bar, the browser is supported). Steps, in order:

1. **Early URL blocks.**
   - If the URL contains `instagram.com/explore` with the Instagram search switch, or `youtube.com/shorts` with the Shorts one, and it is not on the allow list → block.
   - Image and video search parameters (not implemented): Google `tbm=isch`, `udm=7`, `udm=2`, `tbm=vid`; Bing `form=hdrsc2` and `hdrsc3`; Yahoo.
2. **Language.** If the phone's language changed since last time, reload the server words for that language. If any list is empty, reload it.
3. **Decode** the text as a URL (UTF-8).
4. **Two normalized versions, both in lowercase:**
   - *A:* without symbols or punctuation, keeping spaces, and the `+` only if it forms "18+".
   - *B:* same as A but without spaces or separators. In Portuguese and Spanish the spaces are not removed.
5. **Allow list.** If A or B contain an allowed entry, or an allowed domain label → it is recorded and not blocked.
6. **Fixed "porn" rule.** With adult content blocking on and a supported browser, remove everything that is not a letter; if the substring `porn` remains → block.
7. **Server words and domains.** With adult content on, search A (substring) for the word list; if the text comes from the address bar and the VPN or safe search conditions are met, use the domain list. If it matches → block.
8. **User's block list.** With the general list switch, search A and then B for their words and websites.
9. **9GAG.** If the package is `com.ninegag.android.app` and A contains any of the sections in part 2 → block.
10. If nothing matches, do not block.

Matching is always by substring on already cleaned text; there is no splitting into words and no edit distance. The reason and the words that matched are passed to the block screen.

Assessment: it is simple and prone to false positives (for example "pornography" in a news article). For our own version it is advisable to add an exception list per domain and a threshold: more than one match, or a match in the address bar, before blocking on screen text.

### Safe search without VPN
Recognize whether the URL already carries the safe parameter: Google `safe=active`, Bing `adlt=strict`, Yahoo `vm=r`, Yandex `family=yes`, DuckDuckGo on `safe.duckduckgo.com`. If it does not carry it, rewrite the address with the parameter. It requires Android 11 or later and is off by default. Each search is rewritten at most twice in a row, so as not to enter a loop. YouTube can only be forced through DNS.

### Validation of a website added by the user
Remove spaces and convert to lowercase; collapse repeated dots; require at least one dot; minimum length 2 if the phone's language is Korean, Chinese or Japanese and 3 for any other; remove `http://`, `https://` and `www.`; reject if it contains a word from the adult content list (there is no point adding it, it is already blocked).

## 7. Approvals: action identifier

Each approval request carries the identifier of the protection being loosened. Initial values for the server and the phone:

| Id | Protection |
|---|---|
| 1 | Website strict mode and main adult block |
| 2 | Prevent uninstalling |
| 4 | Accountability partner |
| 6 | Image and video search |
| 9 | Newly installed apps |
| 11 | VPN / DNS |
| 12 | Safe search without VPN |
| 13 | Report sending |
| 14 | Notification panel |
| 15 | URL redirect |
| 16 | Prevent uninstalling for one day |
| 20 | Built-in browser |
| 21 | All browsers |
| 23 | YouTube Shorts |
| 24 | Instagram Reels |
| 25 | Instagram search |
| 26 | Telegram search |
| 27 | Snapchat Stories |
| 28 | Custom schedule |
| 29 | Purchases in apps and web |
| 30 | Phone restart |
| 31 | Extreme battery saving |
| 1001 to 1006 | Remove an item (word, website or app) from the block list or the allow list |

The app also uses its own codes, for example 2033 (apps whose text is not read), 2036 (turning off private tab blocking) and 2037 to 2039 (unreadable browsers, new apps in a profile and ignored apps).

It can be renumbered; what matters is that the phone and the server share the table.
