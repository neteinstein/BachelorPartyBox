# Bachelor Party Box

**The send-off, sorted.** 39 games for bachelor and bachelorette parties, in one box, plus a way to split the bill.

- 💍 The games of the "Bachelor Parties" category of [pedrovicente.pt/games](https://www.pedrovicente.pt/games): the group, age, duration and place for each one, then the materials, the setup, the rules step by step, and variations and tips.
- 🔎 Search, filter by place, age or group size, roll a 🎲 "surprise me", and tick off materials as you gather them. Works offline.
- 🧾 **Virtual:** web apps that open inside the app. The first is [Quites](https://tnbahia.github.io/quites/) by Tiago Bahia (MIT, [code](https://github.com/tnbahia/quites)): add who paid what and it shows who pays whom, with the fewest transfers. It's in Portuguese and needs a connection; reach it from the "Virtual · Split the bill" card on the start screen.

It runs on Android, iOS and the web (an installable PWA), in English and Portuguese, in light and dark themes.

| Games | Filtered | Game | Rules | Settings |
| --- | --- | --- | --- | --- |
| ![](docs/screenshots/home-light.png) | ![](docs/screenshots/filtered.png) | ![](docs/screenshots/detail.png) | ![](docs/screenshots/detail-rules.png) | ![](docs/screenshots/settings-dark-pt.png) |

On a wide screen the list becomes a grid:

![](docs/screenshots/home-desktop.png)

## How it's built

This app is modelled on its sibling [GameBox](https://github.com/neteinstein/GameBox), which holds every other category of the same guide, and it keeps GameBox's stack and structure: Kotlin Multiplatform + Compose Multiplatform, MVVM with Koin, one module per feature. Its Virtual section is GameBox's Digital world (the same web view, `core/webview`), holding tools rather than games.

The catalog is a JSON snapshot extracted from the site's own pages (`docs/source/`). The site is built from [neteinstein/neteinstein.org](https://github.com/neteinstein/neteinstein.org), where these games are the `bachelor-olympics` category.

- [`AGENTS.md`](AGENTS.md): stack, module layout, conventions, build commands, gotchas.
- [`CI_CD.md`](CI_CD.md): pipelines, secrets, signing status.

```bash
./gradlew testAndroidHostTest                 # unit tests
./gradlew :androidApp:installDebug            # Android
./gradlew :webApp:wasmJsBrowserDevelopmentRun # web, with live reload
open iosApp/iosApp.xcodeproj                  # iOS (macOS + Xcode)
```

Game content © Pedro Vicente ([pedrovicente.pt](https://www.pedrovicente.pt)). Fonts: Bricolage Grotesque and Nunito (SIL OFL 1.1, see `licenses/`).
