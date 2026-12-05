# Data safety cheat-sheet (Play Console → App content → Data safety)

A starting point for the **Data safety** questionnaire, derived from
[`privacy-policy.md`](privacy-policy.md) and the code. It is **not legal advice**: complete the
live questionnaire yourself, since its wording and categories change over time.

Google's key rule: **"collected" means transmitted off the device** to the developer or a third
party. Data the app only keeps locally is not "collected".

What the app actually does (verify before each submission):
- **Stored locally only:** the theme and language preferences (`feature/settings/data/`), via
  multiplatform-settings (SharedPreferences). Android backup/transfer includes them
  (`androidApp/src/main/res/xml/data_extraction_rules.xml`): that is Android's own backup, not the
  developer collecting data.
- **Permissions:** `INTERNET` only (`androidApp/src/main/AndroidManifest.xml`).
- **SDKs:** no analytics, crash reporting, ads or Firebase. Network code is Ktor + Coil for images
  (`gradle/libs.versions.toml`).
- **Network:** illustrations from `www.pedrovicente.pt`. Links the user taps (original game
  videos, pedrovicente.pt) open in the browser or the matching app, outside this app.
- **WebView (Virtual section):** when the user opens Quites, the app loads the third-party page
  `https://tnbahia.github.io/quites/` (by Tiago Bahia, MIT, github.com/tnbahia/quites) in a WebView
  (`core/webview`), with JavaScript and DOM storage on. Quites keeps the group, people and
  expenses the user types in that page's own localStorage, on the device; it has no account and
  no server. The page itself loads GoatCounter (`quites.goatcounter.com`), a cookie-less
  page-view counter run by Quites' author. The app adds nothing to those requests and receives
  none of that data. Links that leave the page open in the browser (Android).

## Suggested answers

**Does your app collect or share any of the required user data types?** → **No.**

| Data type | Collected? | Shared? | Notes |
|---|---|---|---|
| Personal info (name, email, IDs…) | No | No | No account or sign-in. |
| Location | No | No | No location permission. |
| App activity / app interactions | No | No | No analytics. |
| App info and performance (crash logs, diagnostics) | No | No | No crash-reporting SDK. |
| Device or other IDs | No | No | No advertising ID; no `AD_ID` permission. |
| Photos, files, contacts, messages, calendar, audio | No | No | Never accessed. |
| Financial info, health and fitness | No | No | Not applicable. The amounts typed into Quites stay in that page's storage on the device. |

**Security practices**
- **Is all user data encrypted in transit?** No user data is collected; every request the app
  makes (the illustrations, the Quites page) is HTTPS.
- **Can users request that data be deleted?** No data is collected. Preferences, and what Quites
  stored in the WebView, are removed by clearing app storage or uninstalling ("Começar de novo"
  in Quites also clears its group).

Re-check the Quites page before each submission (it is someone else's and can change): if it
starts collecting more than an anonymous page-view count, the answers above may need revisiting.
