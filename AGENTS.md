# AGENTS.md — Bachelor Party Box

Guidance for coding agents (and humans) working in this repository. Read it before you change anything.

Bachelor Party Box is the bachelor-party sibling of [GameBox](https://github.com/neteinstein/GameBox), and is modelled on it: same stack, same module layout, same conventions and CI.

- **What it holds:** the 39 physical games of the "Bachelor Parties" category of <https://www.pedrovicente.pt/games> (the one category GameBox leaves out), rendered natively (searchable, filterable, offline). That site is built from the repository `neteinstein/neteinstein.org`.
- **Plus a Virtual section:** web apps opened inside the app's web view, the counterpart of GameBox's "Digital" world. Its one entry today is **Quites** (<https://tnbahia.github.io/quites/>), a bill-splitting calculator by Tiago Bahia. It is a tool, not a game: don't call it one in copy. `core/webview` and `feature/virtual` were brought over from GameBox's `core/webview` and `feature/digital`.

It ships on Android, iOS and the web (a wasm PWA), in English and Portuguese.

## Stack

- Kotlin Multiplatform + Compose Multiplatform (Material 3). Targets: `android`, `iosArm64`, `iosSimulatorArm64`, `wasmJs`. **No `iosX64`**: it was removed upstream.
- MVVM: ViewModels (`org.jetbrains.androidx.lifecycle`) expose `StateFlow<XxxUiState>`, and Coroutines do the work.
- Koin 4 for DI, navigation-compose (JetBrains) with type-safe `@Serializable` routes, and shared-element transitions.
- kotlinx.serialization for the bundled catalog, Coil 3 + Ktor for remote illustrations, and multiplatform-settings for the theme preference.
- Gradle Kotlin DSL with **all versions in `gradle/libs.versions.toml`**. AGP 9, compile/target SDK 37, minSdk 32.
- Tests use `kotlin.test` + kotlinx-coroutines-test in `commonTest`, run on the JVM. Coverage uses Kover; lint uses ktlint with Compose rules plus Android Lint.

## Module layout (and why)

```
core/model         Pure Kotlin domain models (InPersonGame, GameFilter, FilterOptions, ThemeMode…). No Compose, ever.
core/designsystem  Theme (light/dark, two "worlds"), fonts, motion tokens, shared composables.
core/webview       expect/actual WebPage: Android WebView, iOS WKWebView, web <iframe> overlay.
feature/inperson   The game catalog: domain/ (repo interface, use cases), data/ (bundled JSON), ui/.
                   Its home screen is the app's start screen.
feature/settings   Settings (gear on the start screen): theme, in-app language, About. domain/ + data/ own the
                   persisted theme and language preferences (multiplatform-settings).
feature/virtual    The Virtual section: domain/ (repo interface, use cases), data/ (the tool list, in code),
                   ui/ (list screen + tool screen hosting the page in core/webview).
composeApp         App shell: App(), navigation, di/AppModule.kt, di/InitKoin.kt, AppLanguageProvider.
                   Also builds the iOS framework "ComposeApp".
androidApp         com.android.application: manifest, MainActivity, BachelorPartyBoxApplication, R8 rules.
webApp             wasmJs executable: Main.kt, index.html, PWA manifest, service worker.
iosApp             Hand-authored Xcode project + SwiftUI entry point.
```

Why it is split this way:
- **AGP 9 forbids** applying `org.jetbrains.kotlin.multiplatform` and `com.android.application` to the same module. Shared code therefore lives in KMP *library* modules (`com.android.kotlin.multiplatform.library`), and `androidApp` is a thin application module.
- **One module per feature**, each with its own clean-architecture layers: `domain/` (models, use cases, repository interfaces, no Compose types), `data/` (implementations, data sources), and `ui/{screens,components}`. Features never depend on each other. When one needs another's data, it declares an interface in its own domain and `composeApp` bridges it. Example: the catalog needs the language chosen in Settings. It depends only on `core/model`'s `LanguageProvider`, which `composeApp/.../data/AppLanguageProvider` implements on top of the Settings feature's preference.
- **commonMain first.** Platform source sets exist only where a platform genuinely can't share code: `core/webview` (web views), `composeApp/iosMain` (the `UIViewController` entry) and `webApp`. The device language comes from Compose's common `Locale.current`, so it needs no expect/actual.

## Screens

There are five, in `composeApp/.../navigation`:

| Route | Screen | What it shows |
| --- | --- | --- |
| `InPersonRoute` (start) | `feature/inperson/ui/screens/home` | Every game, with search, the filter chips, "Surprise me" and the Settings gear |
| `InPersonGameRoute(id)` | `feature/inperson/ui/screens/detail` | One game: facts, materials to tick off, setup, rules, variations, original video |
| `SettingsRoute` | `feature/settings/ui/screens` | Theme, in-app language, About |
| `VirtualRoute` | `feature/virtual/ui/screens/list` | The Virtual tools (today only Quites): name, author, description, "the tool itself is in Portuguese" when it is, Open |
| `VirtualToolRoute(id)` | `feature/virtual/ui/screens/tool` | The tool's live page in the web view |

Things that differ from GameBox, on purpose:
- **No landing screen.** GameBox opens on two big cards (in person / digital). Here, 39 games face one tool, so the games stay the start screen and a compact "Virtual · Split the bill" banner (`WorldBanner`, in the Virtual colours) under the filter chips leads to the Virtual section. It hides while a search or filter is active, so it never pushes results down. If the section grows, revisit this.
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
- The theme is light and dark, with two worlds: `World.IN_PERSON` (coral → tangerine) and `World.VIRTUAL` (indigo → teal, GameBox's digital accent). Take colours from `BachelorPartyBoxTheme.world(...)` / `MaterialTheme`, never literals in feature code.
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
- **Virtual tools are other people's web apps.** They're listed in `feature/virtual/.../data/VirtualToolCatalog.kt` (id, title, URL, author, the page's languages, a one-line description in EN and PT). Load the live page; never copy a tool's code into this repository. Quites' Portuguese description is its page's own meta description, the English one a translation. The page is in European Portuguese only (`pageLanguages = PT`), so the card tells English users. Quites keeps the group in the browser's localStorage, so the web view must keep DOM storage on. It loads GoatCounter for a page-view count; `store-listing/data-safety.md` and `privacy-policy.md` describe it. Adding a tool means updating those two files and the content-rating notes in `store-listing/README.md`.
- **Reachability:** pedrovicente.pt and `*.github.io` (including `tnbahia.github.io`) were reachable from the cloud agent container when this repo was set up. Other sandboxes may block them. If yours does, work from the committed snapshots and say so in the PR.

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

- **Name and spelling:** the app is **Bachelor Party Box**, with package, Android application id and iOS bundle id `org.neteinstein.bachelorpartybox`. The GitHub repository is spelled `neteinstein/BatchelorPartyBox` (with a "t"). Use that spelling only where the repository itself is named (URLs, checkout folder); everywhere else it is "bachelor".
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
- **Language change under Settings:** the start screen stays on the back stack under Settings, with its ViewModel and the games it loaded. So the screen calls `InPersonHomeViewModel.onShown()` on every `ON_RESUME`, and the ViewModel reads the catalog again (the repository keeps one language in memory, so it is cheap). Without that, the list keeps the old language's game texts after a switch. Any new screen that can sit under Settings needs the same.
- **Web back navigation:** Compose for web already maps **Esc to Back**, so don't add a key listener, or Back fires twice.
- **Web view per platform (`core/webview`):**
  - **Web:** the page is an `<iframe>` overlay above the Compose canvas (`drawsOwnChrome = true`), with its own Close and "Open in new tab" pills in a bar that slides away. Compose for web already maps **Esc to Back**, so don't add a key listener. Offline, the overlay isn't added, so the Compose error state with Retry stays visible. Quites sends no `X-Frame-Options` or `frame-ancestors`, so framing works; if a tool ever does, the iframe stays blank. The iframe isn't sandboxed (the tool needs scripts, storage, downloads and the clipboard), and in a framed page the browser partitions its storage, so the group a user made in Quites directly isn't the one they see in the web app.
  - **Android:** `WebView` with JavaScript and DOM storage on. Main-frame links to another host (Quites' GitHub and Ko-fi links) open in the browser; `<input type="file">` opens the system picker. File downloads (Quites' "Exportar para ficheiro") aren't handled: the tool screen's "Open in browser" covers them. Not immersive: the tool screen keeps the system bars and a top bar with Back, and pads the keyboard (`safeDrawing`).
  - **iOS:** `WKWebView` (persistent data store, so localStorage survives). Links aren't intercepted: same-window links open inside the web view (Back leaves the screen), `target="_blank"` links do nothing. Never compiled: iOS isn't built anywhere yet (see "Build and verify").
- **`Dispatchers.IO` doesn't exist on wasm.** Use `Dispatchers.Default` in common code.
- **R8:** the keep rules are minimal on purpose (see `androidApp/proguard-rules.pro`). `scripts/verify-obfuscation.sh` asserts app classes are renamed and the manifest classes and `@Serializable` serializers (catalog DTOs, nav routes) survive. Extend its lists when you add something reached by name.
- **Sandbox and CI Maven:** Maven Central can return 429/404 through the agent proxy. `scripts/setup-android-sdk.sh --maven-mirror` installs an init script that tries Google's mirror first. Even with it, the first resolution of a build can fail with "status code 429": wait a minute and run it again. CI's `scripts/gradle-retry.sh` passes the same script with `--init-script` on its last attempt, because runners occasionally can't reach Central or the Plugin Portal for minutes ("Plugin org.jetbrains.kotlin.multiplatform … was not found"). Never commit the mirror into the build files.
- **Kover + AGP 9:** run the test tasks explicitly before `koverXmlReport`/`koverVerify`, as CI does.
- **Ids used by name:** `AppModuleTest` resolves the detail ViewModel for `ring-hunt` and the tool ViewModel for `quites`. If a catalog refresh removes that game, point it at another one.

## Commits and PRs

- Use Conventional Commits, e.g. `feat(inperson): …`, `fix(settings): …`, `feat(virtual): …`, `fix(webview): …`, `docs(agents): …`, `ci: …`. The PR title is checked by `.github/workflows/pr-title.yml`.
- Fill in `.github/pull_request_template.md`. The **Test plan must state what couldn't be run and why.**
- CI/CD topology, secrets and signing are documented in [`CI_CD.md`](CI_CD.md).
