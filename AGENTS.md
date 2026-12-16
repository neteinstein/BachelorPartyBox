# AGENTS.md — Bachelor Party Box

Guidance for coding agents (and humans) working in this repository. Read it before you change anything.

Bachelor Party Box is the bachelor-party sibling of [GameBox](https://github.com/neteinstein/GameBox), and is modelled on it: same stack, same module layout, same conventions and CI.

- **What it holds:** the 39 physical games of the "Bachelor Parties" category of <https://www.pedrovicente.pt/games> (the one category GameBox leaves out), rendered natively (searchable, filterable, offline). That site is built from the repository `neteinstein/neteinstein.org`.
- **Two halves, as in GameBox:** the start screen offers two big cards, *In person* (the catalog above) and *Digital*. The Digital tab holds web apps embedded in a web view, in two sections, games first:
  - **Games:** **Moral Hazard** (<https://moral-hazard.pedrovicente.pt/>, dark-humour games by the owner), listed first at the owner's request. It isn't on pedrovicente.pt yet, so its EN/PT descriptions are copied from the app's own "Fine print" text.
  - **Party helpers:** **Quites** by Tiago Bahia (<https://tnbahia.github.io/quites/>, a bill splitter), taken from <https://www.pedrovicente.pt/friend-apps>.

  Don't add GameBox's digital games (Pensatempo and the rest) here: add only what the owner asks for.
- **Digital apps feed:** the Digital tab's list comes from `https://www.pedrovicente.pt/bachelor-party-box/digital-games.json`, which neteinstein/neteinstein.org builds from its /my-games data (`src/pages/[showcase]/digital-games.json.ts`, logic in `src/lib/gamebox-feed.ts`). The two apps above are the **bundled fallback** (`DigitalGameCatalog.kt`).
  - An app is in the feed only when its listing in that repo's `src/data/apps.ts` has `showIn: { 'bachelor-party-box': '<section>' }` and a `web` link. `<section>` is this app's own section id: `games` (`DigitalSection.GAMES`) or `helpers` (`DigitalSection.HELPERS`), mapped in `RemoteDigitalCatalog.kt`. Player counts come from the listing's `players`. The feed's `minAge`/`maxAge` are read but not shown. Releasing a new web app to Bachelor Party Box means only opting it in there and deploying the site. No app release is needed.
  - The feed builder reads only `apps.ts`, not `friend-apps.ts` (where Quites lives), and Moral Hazard isn't a listing yet. Until the feed has at least one valid app, the bundled list stays.
  - `DigitalGameRepositoryImpl` serves the newest good list: the fetched feed, else the last one cached (multiplatform-settings, key `digital_catalog_json`), else the bundled one. A feed that fails to download or parse, has a newer `version`, or has no valid app (https `playUrl`, English title and description, a known section) never replaces a good list. The list screen shows what it has, then refreshes once.
  - The feed has no `author` field yet: an app whose id matches a bundled one keeps the bundled author (Quites: Tiago Bahia); an `author` in the feed, if the site adds one, wins.
  - Icons: the bundled icon by id, with the feed's `iconUrl` drawn over it (`GameIcon`). An app with no bundled icon shows a play mark on the night surface until its icon loads.

It ships on Android, iOS and the web (a wasm PWA), in English and Portuguese.

## Stack

- Kotlin Multiplatform + Compose Multiplatform (Material 3). Targets: `android`, `iosArm64`, `iosSimulatorArm64`, `wasmJs`. **No `iosX64`**: it was removed upstream.
- MVVM: ViewModels (`org.jetbrains.androidx.lifecycle`) expose `StateFlow<XxxUiState>`, and Coroutines do the work.
- Koin 4 for DI, navigation-compose (JetBrains) with type-safe `@Serializable` routes, and shared-element transitions.
- kotlinx.serialization for the bundled catalog, Coil 3 + Ktor for remote illustrations, and multiplatform-settings for the theme preference.
- Gradle Kotlin DSL with **all versions in `gradle/libs.versions.toml`**. AGP 9, compileSdk 37.1 (Compose 1.13 needs the minor release), targetSdk 37, minSdk 32.
- Tests use `kotlin.test` + kotlinx-coroutines-test in `commonTest`, run on the JVM. Coverage uses Kover; lint uses ktlint with Compose rules plus Android Lint.

## Module layout (and why)

```
core/model         Pure Kotlin domain models (InPersonGame, DigitalGame, GameFilter, FilterOptions, ThemeMode…). No Compose, ever.
core/designsystem  Theme (light/dark, two "worlds"), fonts, motion tokens, shared composables.
core/webview       GameWebView: expect/actual embedded browser (Android WebView, iOS WKWebView, iframe on wasm).
feature/home       The start screen: the two choice cards (In person / Digital), with counts, and the Settings gear.
feature/inperson   The game catalog: domain/ (repo interface, use cases), data/ (bundled JSON), ui/.
feature/digital    The Digital tab: the web-app list (pedrovicente.pt's feed, cached; DigitalGameCatalog.kt as the fallback) and the full-screen player.
feature/settings   Settings (gear on the start screen): theme, in-app language, About. domain/ + data/ own the
                   persisted theme and language preferences (multiplatform-settings).
composeApp         App shell: App(), navigation, di/AppModule.kt, di/InitKoin.kt, AppLanguageProvider.
                   Also builds the iOS framework "ComposeApp".
androidApp         com.android.application: manifest, MainActivity, BachelorPartyBoxApplication, R8 rules.
webApp             wasmJs executable: Main.kt, index.html, PWA manifest, service worker,
                   webpack.config.d (the Safari 27.2 workaround, see Gotchas).
iosApp             Hand-authored Xcode project + SwiftUI entry point.
```

Why it is split this way:
- **AGP 9 forbids** applying `org.jetbrains.kotlin.multiplatform` and `com.android.application` to the same module. Shared code therefore lives in KMP *library* modules (`com.android.kotlin.multiplatform.library`), and `androidApp` is a thin application module.
- **One module per feature**, each with its own clean-architecture layers: `domain/` (models, use cases, repository interfaces, no Compose types), `data/` (implementations, data sources), and `ui/{screens,components}`. Features never depend on each other. When one needs another's data, it declares an interface in its own domain and `composeApp` bridges it. Example: the catalog needs the language chosen in Settings. It depends only on `core/model`'s `LanguageProvider`, which `composeApp/.../data/AppLanguageProvider` implements on top of the Settings feature's preference. Likewise the start screen's counts: `feature/home` declares `PlayCountsProvider`, and `composeApp/.../data/PlayCountsProviderImpl` implements it on top of the catalog and Digital repositories.
- **commonMain first.** Platform source sets exist only where a platform genuinely can't share code: `composeApp/iosMain` (the `UIViewController` entry) and `webApp`. The device language comes from Compose's common `Locale.current`, so it needs no expect/actual.

## Screens

There are six, in `composeApp/.../navigation`, laid out as in GameBox: the start screen offers the two halves, and each choice card grows into its section's header (shared bounds, keys `world-IN_PERSON` / `world-DIGITAL`, declared in `feature/home` and again in each section, since features don't depend on each other).

| Route | Screen | What it shows |
| --- | --- | --- |
| `HomeRoute` (start) | `feature/home/ui/screens` | Two cards, In person (game count) and Digital (helper count), and the Settings gear |
| `InPersonRoute` | `feature/inperson/ui/screens/home` | Every game, with search, the filter chips and "Surprise me" |
| `InPersonGameRoute(id)` | `feature/inperson/ui/screens/detail` | One game: facts, materials to tick off, setup, rules, variations, original video |
| `SettingsRoute` | `feature/settings/ui/screens` | Theme, in-app language, About |
| `DigitalRoute` | `feature/digital/ui/screens/list` | The web apps (the site's feed, else Moral Hazard then Quites), by section, with author and an Open button |
| `PlayerRoute(id)` | `feature/digital/ui/screens/player` | The helper full screen in `GameWebView`, with a close handle and an offline error state |

Things that differ from GameBox, on purpose:
- **No category screens.** The catalog has one category, so the start screen lists its games directly. `Category` stays in the model (the detail screen shows its emoji and short title), and the code still copes with several.
- **The filter chips are data-driven.** `FilterOptions.of(games)` keeps a chip only if it matches some games but not all of them. With today's content that hides "No materials" (every game needs some), "Youngest 5" (no game is for under-8s) and "Adults only" (it would match everything). `YoungestPlayer.AGE_16` exists because a third of the games are 16+ or 12+.
- **The games' running numbers are hidden.** They are 296 to 334: the position in the whole pedrovicente.pt guide, which means nothing here.
- **The category's intro text is not shown.** The source's intro describes only the first five games (it predates the other 34). It is still in the JSON, verbatim.

## Conventions

### MVVM
- Every screen has a `XxxViewModel` (in `ui/screens/<screen>/`) with an immutable `data class XxxUiState`, exposed as `StateFlow`. UI events go back as plain method calls (`onQueryChange`, `onSurpriseMe`, …).
- One-shot navigation requests are state fields (e.g. `openGameId`) that the screen consumes and acknowledges (`onNavigated()`).
- `XxxScreen(…, viewModel = koinViewModel())` collects the state and forwards events. `XxxContent(state, callbacks…)` is **stateless** and has a `@Preview`. Composables hold no business logic.
- Parameterised ViewModels use `koinViewModel(key = …) { parametersOf(id) }`.

### Koin
- **All** registrations live in `composeApp/src/commonMain/.../di/AppModule.kt`: data sources, repositories, use cases and ViewModels of every feature. Don't add per-platform modules.
- Bootstrap lives separately, in `di/InitKoin.kt`:
  - Android calls `initKoin { androidContext(...) }` in `BachelorPartyBoxApplication`.
  - iOS calls `InitKoinKt.doInitKoin()` in `iOSApp.init()`.
  - Web calls `initKoin()` in `main()`.
- `AppModuleTest` resolves every ViewModel from the real graph. Add a line there when you add a ViewModel.

### Testing
- Every test goes in a module's `commonTest`, using `kotlin.test`. They run on the JVM through the Android host-test compilation: `./gradlew testAndroidHostTest` for all modules, or `:feature:inperson:testAndroidHostTest` for one. This is the KMP-library counterpart of `testDebugUnitTest`.
- **New domain/data code arrives with tests.** CI can verify them on every PR without an emulator.
- ViewModel tests use `Dispatchers.setMain(UnconfinedTestDispatcher())` and fakes. Don't use a mocking library.
- Coverage: Kover merges all modules at the root and excludes Compose UI. `koverVerify` enforces ≥ 80 % lines.

### Strings and UI
- User-visible text goes in each module's `composeResources/values/strings.xml` **and** `values-pt/strings.xml`. Never hardcode it.
- Apostrophes: write `’` (typographic). Compose resources do **not** unescape `\'`, so it would show literally.
- The theme is light and dark, with two worlds: `World.IN_PERSON` (coral → tangerine) and `World.DIGITAL` (indigo → teal). Take colours from `BachelorPartyBoxTheme.world(...)` / `MaterialTheme`, never literals in feature code.
- The look is a night out, not a kids' party. The big surfaces (the start screen's cards, the section headers they grow into, the player's loading screen) are **night surfaces**: `WorldColors.night`, dark in both themes, lit by `WorldDecoration` (the accent as a corner glow, bar lights and two rings in person, a dot grid digitally). Small text and line icons on them use `WorldColors.highlight`. The bright `start → end` gradient is for buttons and small marks. No emoji or cartoon art in the chrome: the brand mark is `AppMark`.
- Layout is edge to edge. Headers pad with `WindowInsets.safeDrawing`, and lists pad the navigation bar.

## Source content (authoritative — do not invent)

The game content is **derived from pedrovicente.pt**, not written for this app. The canonical sources are committed:

| Canonical file | What it is | Feeds |
| --- | --- | --- |
| `docs/source/games.en.html` | Snapshot of <https://www.pedrovicente.pt/games>; each `<section aria-labelledby="<id>-title">` is a category, each `<article data-spotlight>` a game | `feature/inperson/src/commonMain/composeResources/files/games.en.json` |
| `docs/source/games.pt.html` | Snapshot of <https://www.pedrovicente.pt/pt/games> (same ids/order) | `games.pt.json` |

Rules:
- The snapshots hold the whole guide (365 games in 9 categories). `scripts/extract_games.py` keeps the categories in `INCLUDED_CATEGORIES`: today only `bachelor-olympics` ("Bachelor Parties", 39 games).
- The site is built from `neteinstein/neteinstein.org`, where these games are the `bachelor-olympics` category of `src/data/games.ts` (English) and `src/i18n/pt/games.ts` (Portuguese). The app reads the built pages rather than those files because the pages carry the illustration URLs. A change in that repository reaches the app only after the site is deployed and the snapshots are refreshed.
- The JSON is **generated** by `scripts/extract_games.py` and checked by `--check` in CI. Never edit it by hand.
- Copy titles, rules, materials, descriptions and video links **verbatim**. Don't "clean up", shorten, translate, merge or invent games, rules or copy that aren't in the source. Typos and odd phrasing in the source stay as they are.
- The only derived data is the filter `facets` (indoor/outdoor, min age, max players, pairs, needs materials), computed from the English card in `extract_games.py`.
- To refresh the content, use the skill `.claude/skills/refresh-game-catalog`.
- Illustrations aren't bundled. They load from `https://www.pedrovicente.pt/_astro/*.webp`, and fall back to an emoji placeholder offline. The web build needs CORS on those images, because Coil downloads them with `fetch()`. pedrovicente.pt doesn't send the header itself: a Cloudflare response-header Transform Rule on the `pedrovicente.pt` zone sets `Access-Control-Allow-Origin: *` for `/_astro/*`. If web images show only placeholders, check that rule first (DevTools shows "blocked by CORS policy"). The file names carry a content hash, so a site rebuild can change them: refresh the catalog if illustrations stop loading everywhere.
- **Reachability:** pedrovicente.pt and `*.github.io` were reachable from the cloud agent container when this repo was set up. Other sandboxes may block them. If yours does, work from the committed snapshots and say so in the PR.

## Build and verify

```bash
./scripts/setup-android-sdk.sh --maven-mirror   # fresh container: Android SDK + Maven Central mirror
python3 scripts/extract_games.py --check        # catalog JSON matches docs/source
./gradlew ktlintCheck                           # style (ktlintFormat fixes most)
./gradlew :androidApp:lintDebug                 # Android Lint
./gradlew testAndroidHostTest                   # all unit tests (JVM)
./gradlew testAndroidHostTest koverVerify       # + coverage gate
./gradlew assembleDebug                         # Android debug APK
./gradlew assembleRelease && ./scripts/verify-obfuscation.sh   # R8 release + assertions
./gradlew :webApp:wasmJsBrowserDistribution     # web build → webApp/build/dist/wasmJs/productionExecutable
```

Play Store listing (text, graphics, screenshots, privacy policy, Play Console answers) lives in `store-listing/`; see its README. Regenerate the graphics with `store-listing/scripts/store_assets/build.sh` after a visible UI change.

The app icon ("Pint & ring": a beer mug with an engagement ring bobbing in the foam) is drawn once, in `scripts/app_icon/pint_and_ring.py`. It writes the Android launcher vectors (background, foreground, monochrome), `AppMark`'s drawable and the favicon, and checks that the drawing stays inside the adaptive icon's safe zone. Then `node scripts/app_icon/render_pngs.js` renders the iOS and PWA PNGs. The Play icon and feature graphic come from `store.html`'s `iconSvg`, which holds a copy of the same drawing: update it too if the icon changes, then run the store `build.sh`.

To check UI changes without a device, use the skill `.claude/skills/check-web-ui`: serve the web build and screenshot it with Playwright (`scripts/web-screenshots.js`).

### What a cloud/sandboxed agent can and cannot check

- **Can (verified in the setup session):**
  - the catalog check
  - ktlint and Android Lint
  - all unit tests and Kover
  - `assembleDebug`, `assembleRelease` + obfuscation check
  - the wasm build, screenshotted in headless Chromium

  These need Google Maven, Maven Central (through the mirror), services.gradle.org and the Android SDK download. A container that blocks those can't build at all. Then the only thing you can check offline is `python3 scripts/extract_games.py --check`.
- **Cannot:**
  - anything iOS (Kotlin/Native Apple targets and Xcode need macOS)
  - running the Android app (no emulator)

  The **CI on the PR is the real build signal**. The `Build iOS` job is disabled for now (`if: false` in `.github/workflows/pr.yml`), so iOS isn't built anywhere: the iOS project was carried over from GameBox and renamed, and has never been compiled for this app. Say this in the PR's "Not run, and why".

## Gotchas

- **Name and spelling:** the app is **Bachelor Party Box**, with package, Android application id and iOS bundle id `org.neteinstein.bachelorpartybox`. The GitHub repository is `neteinstein/BachelorPartyBox` and the site is `bachelorpartybox.pedrovicente.pt`. Both were once misspelled "batchelor" (with a "t"); that spelling is gone everywhere, so don't bring it back.
- **AGP 9 module split:** don't add `com.android.application` to a KMP module, or the KMP plugin to `androidApp`. KMP library modules configure Android inside `kotlin { android { … } }` (namespace, SDKs, `withHostTest {}`, `androidResources.enable`).
- **Version catalog only:** no version strings in any `build.gradle.kts`. Before bumping, check the new version supports every target (android, iosArm64, iosSimulatorArm64, wasmJs) and matches the Compose Multiplatform/lifecycle line. Koin comes in through its BOM. `composeApp` exports the BOM with `api(platform(...))` because `koin-core` is `api`. Without that, webApp fails with "Could not find io.insert-koin:koin-core:."
- **Compose resources:** every module with resources sets `generateResClass = always` and its own `packageOfResClass`. Without that, feature modules (which get `components-resources` transitively) generate no `Res`.
- **iOS Koin init name:** Kotlin/Native exports `initKoin()` as `doInitKoin()`, because Obj-C reserves `init*`. Default arguments aren't exported, which is why `InitKoin.kt` has a no-arg overload for Swift.
- **Hand-authored Xcode project:** `iosApp/iosApp.xcodeproj/project.pbxproj` was written by hand, not exported from Xcode, and there's no CocoaPods or xcodegen.
  - It's a single app target with a "Compile Kotlin Framework" Run Script phase that runs `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode`.
  - `FRAMEWORK_SEARCH_PATHS` points at `composeApp/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)`, and `OTHER_LDFLAGS` has `-framework ComposeApp` (a static framework).
  - Swift sources live in the *synchronized* folder `iosApp/iosApp`, so adding a file needs no pbxproj edit.
  - If you edit the pbxproj, keep object IDs unique 24-hex strings, and remember `x86_64` is excluded.
- **In-app language:** Settings stores an optional language override. `AppLanguageProvider` (composeApp) feeds it to the catalog, and `ProvideAppLanguage` (`core/designsystem/locale`) makes `stringResource` follow it by swapping compose-resources' `internal` `LocalComposeEnvironment` (hence `@file:Suppress("INVISIBLE_REFERENCE")`). If a Compose Multiplatform bump breaks that file, re-check `ResourceEnvironment.kt` in that version's components-resources.
- **Language change under Settings:** Settings opens from the start screen, which stays on the back stack under it. Its counts don't depend on the language; the catalog and Digital screens are created afresh after it. `InPersonHomeScreen` still calls `InPersonHomeViewModel.onShown()` on every `ON_RESUME`, which re-reads the catalog (cheap: the repository keeps one language in memory), so its texts stay right if it ever sits under Settings again. Any screen that can sit under Settings needs the same.
- **Web back navigation:** Compose for web already maps **Esc to Back**, so don't add a key listener, or Back fires twice.
- **`Dispatchers.IO` doesn't exist on wasm.** Use `Dispatchers.Default` in common code.
- **Safari 27.2 white page:** `webApp/webpack.config.d/skiko-no-tail-call.js` works around WebKit bug 329421 (JetBrains CMP-10986). In Safari 27.2, which every iPhone browser uses, an f32/f64 argument of 0 or 1 reaches Wasm as NaN once the JIT has optimised a JS function that tail-calls into Wasm. Skiko sends every Skia call through such a wrapper. Without the workaround, the app draws its first frames, then only Skiko's white clear. The plugin rewrites the wrappers in the emitted bundle so that the call is not a tail call. The build fails if it finds no wrappers, or if one is left. Playwright's WebKit (26.6) doesn't have the bug, so only a device on 27.2 can show it. Delete the file once the Safari versions in use have the WebKit fix.
- **Service worker and the HTTP cache:** `sw.js` must fetch the build's files with `cache: 'reload'` when it fills a new cache. The `pedrovicente.pt` Cloudflare zone lets browsers keep `.js` files for 4 hours, and `bachelorpartybox.js` keeps its name from build to build. A plain `cache.addAll()` would store the previous build's bundle in the new cache, and cache-first would then serve it until the next deploy. That is how phones kept the white-page bug after its fix had shipped.
- **R8:** the keep rules are minimal on purpose (see `androidApp/proguard-rules.pro`). `scripts/verify-obfuscation.sh` asserts app classes are renamed and the manifest classes and `@Serializable` serializers (catalog DTOs, nav routes) survive. Extend its lists when you add something reached by name.
- **Sandbox and CI Maven:** Maven Central can return 429/404 through the agent proxy. `scripts/setup-android-sdk.sh --maven-mirror` installs an init script that tries Google's mirror first. Even with it, the first resolution of a build can fail with "status code 429": wait a minute and run it again. CI's `scripts/gradle-retry.sh` passes the same script with `--init-script` on its last attempt, because runners occasionally can't reach Central or the Plugin Portal for minutes ("Plugin org.jetbrains.kotlin.multiplatform … was not found"). Never commit the mirror into the build files.
- **Kover + AGP 9:** run the test tasks explicitly before `koverXmlReport`/`koverVerify`, as CI does.
- **A game id used by name:** `AppModuleTest` resolves the detail ViewModel for `ring-hunt`. If a catalog refresh removes that game, point it at another one.

## Commits and PRs

- Use Conventional Commits, e.g. `feat(inperson): …`, `fix(settings): …`, `docs(agents): …`, `ci: …`. The PR title is checked by `.github/workflows/pr-title.yml`.
- Fill in `.github/pull_request_template.md`. The **Test plan must state what couldn't be run and why.**
- CI/CD topology, secrets and signing are documented in [`CI_CD.md`](CI_CD.md).
