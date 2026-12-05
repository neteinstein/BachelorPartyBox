# Source content (canonical)

These files are **snapshots of the pages the app's content comes from**. They are the single source of truth: don't edit them by hand, and don't add content to the app that isn't in them.

| File | Fetched from | Used by |
| --- | --- | --- |
| `games.en.html` | https://www.pedrovicente.pt/games | `scripts/extract_games.py` → `feature/inperson/src/commonMain/composeResources/files/games.en.json` |
| `games.pt.html` | https://www.pedrovicente.pt/pt/games | → `games.pt.json` |

The pages hold the whole group-games guide (365 games in 9 categories). The app takes one category from them: `bachelor-olympics`, "Bachelor Parties" / "Despedidas de Solteiro" (39 games).

The site is built from [neteinstein/neteinstein.org](https://github.com/neteinstein/neteinstein.org). There the same games are the `bachelor-olympics` category in `src/data/games.ts` (English) and `src/i18n/pt/games.ts` (Portuguese). The snapshots are taken from the built pages rather than from those files because the pages also carry the illustration URLs (`/_astro/*.webp`) the app loads.

Snapshot date: 2026-12-05. To refresh, follow `.claude/skills/refresh-game-catalog/SKILL.md`.
