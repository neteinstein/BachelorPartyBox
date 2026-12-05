# Bachelor Party Box

**The send-off, sorted.** One box, 39 games:

- 💍 **In person**: 39 games for bachelor and bachelorette parties, from the "Bachelor Parties" chapter of [pedrovicente.pt/games](https://www.pedrovicente.pt/games). Search, filter by place, age or group size, roll a 🎲 "surprise me", and tick off materials as you gather them. Works offline.
- 🎁 **The rest of the guide**: its sibling [GameBox](https://github.com/neteinstein/GameBox) holds the other 326 party games and the screen games. This box is modelled on it, with the in-person games only for now.

It runs on Android, iOS and the web (an installable PWA at <https://batchelorpartybox.pedrovicente.pt>), in English and Portuguese, in light and dark themes.

| Start | Games | Filtered | Game | Rules | Settings |
| --- | --- | --- | --- | --- | --- |
| ![](docs/screenshots/start.png) | ![](docs/screenshots/home-light.png) | ![](docs/screenshots/filtered.png) | ![](docs/screenshots/detail.png) | ![](docs/screenshots/detail-rules.png) | ![](docs/screenshots/settings-dark-pt.png) |

## How it's built

Kotlin Multiplatform + Compose Multiplatform, MVVM with Koin, one module per feature. The catalog is a JSON snapshot extracted from the site's own pages (`docs/source/`). The site is built from [neteinstein/neteinstein.org](https://github.com/neteinstein/neteinstein.org), where these games are the `bachelor-olympics` category.

- [`AGENTS.md`](AGENTS.md): stack, module layout, conventions, build commands, gotchas.
- [`CI_CD.md`](CI_CD.md): pipelines, secrets, signing status.

```bash
./gradlew testAndroidHostTest                 # unit tests
./gradlew :androidApp:installDebug            # Android
./gradlew :webApp:wasmJsBrowserDevelopmentRun # web, with live reload
open iosApp/iosApp.xcodeproj                  # iOS (macOS + Xcode)
```

Game content © Pedro Vicente ([pedrovicente.pt](https://www.pedrovicente.pt)). Fonts: Bricolage Grotesque and Nunito (SIL OFL 1.1, see `licenses/`).
