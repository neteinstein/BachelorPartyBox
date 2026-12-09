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
- **Web view (the Digital tab):** `core/webview`'s `GameWebView` opens the two web apps the user
  picks, with JavaScript and DOM storage on: **Moral Hazard** (`moral-hazard.pedrovicente.pt`, the
  owner's own site) and **Quites** (`tnbahia.github.io/quites`, by Tiago Bahia). Checked in a
  browser on 2026-12-09: Moral Hazard requested only its own host; Quites also sent a page view to
  `quites.goatcounter.com` (GoatCounter, cookie-free visit counting run by Quites' author). Neither
  set a cookie or localStorage on first load. Play asks you to declare what a web view collects
  "if your app is in control of the code/behavior delivered through that webview" (not when users
  browse the open web): that covers Moral Hazard, while Quites is a third-party site the app does
  not control. Re-check both before each submission, and whenever a web app is added.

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
| Financial info, health and fitness | No | No | Not applicable. |

**Security practices**
- **Is all user data encrypted in transit?** No user data is collected; every request the app
  makes (the illustrations and the two web apps) is HTTPS.
- **Can users request that data be deleted?** No data is collected. Preferences are removed by
  clearing app storage or uninstalling.
