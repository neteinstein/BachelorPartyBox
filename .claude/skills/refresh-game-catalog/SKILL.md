---
name: refresh-game-catalog
description: Re-download the pedrovicente.pt game pages into docs/source/ and regenerate the bachelor-party catalog JSON with scripts/extract_games.py. Use when the user asks to update, refresh or re-sync the games/content from pedrovicente.pt (neteinstein/neteinstein.org), or when a game is missing or outdated in the app.
---

# Refresh the game catalog from pedrovicente.pt

The app's game content is derived, verbatim, from two pages: the group-games guide in English and in Portuguese. Never type game content by hand.

The pages are the built output of the repository `neteinstein/neteinstein.org`. A change merged there (the `bachelor-olympics` category in `src/data/games.ts` and `src/i18n/pt/games.ts`) reaches the app only after the site has been deployed and the snapshots re-fetched.

## 1. Re-fetch the canonical snapshots

```bash
curl -sSL https://www.pedrovicente.pt/games    -o docs/source/games.en.html
curl -sSL https://www.pedrovicente.pt/pt/games -o docs/source/games.pt.html
```

If the host is unreachable from your sandbox, stop. Tell the user the snapshots couldn't be refreshed, and don't edit the JSON by hand.

Update the snapshot date in `docs/source/README.md`.

## 2. Regenerate the catalog

```bash
python3 scripts/extract_games.py
python3 scripts/extract_games.py --check
```

The script asserts:
- 365 games per language in the source, of which the `INCLUDED_CATEGORIES` (the "Bachelor Parties" section, 39 games) are kept (update `SOURCE_GAMES`/`APP_GAMES` only if the site really gained or lost games, and say so)
- the same ids and order in EN and PT
- the same optional fields present in both languages
- a title, group, age, duration, where, rules and an image for every game

If it fails on a new heading or label, map it in `SECTION_KEYS`/`FACT_KEYS`/`GOAL_HEADINGS`. Unknown headings already fall through to `extraSections`. Never drop content to make it pass.

Review `git diff --stat feature/inperson/src/commonMain/composeResources/files/`, and summarise added, removed and changed games for the user.

The filter chips are data-driven (`FilterOptions.of`): a chip shows only when it matches some games but not all of them. After a refresh, open the app (skill `check-web-ui`) and check the chip row still makes sense.

## 3. Verify

```bash
./gradlew testAndroidHostTest ktlintCheck
```

`AppModuleTest` and the store-listing capture open the game `ring-hunt` by id. If that game was removed or renamed in the source, point them at another one.

Then commit as `feat(content): refresh catalog from pedrovicente.pt (<date>)`. Mention any games that changed in the PR summary.
