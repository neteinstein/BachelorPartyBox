# Testing instructions for Google Play

Play Console asks for two things this covers: **App content → App access** (what a reviewer needs
to reach every feature) and a checklist for the **internal testing** track before promoting a
build.

## 1. App content → App access

**Answer: "All functionality is available without special access."** Bachelor Party Box has no
login, no account, no paywall and no region lock. Optional note for the reviewer:

> Bachelor Party Box has no account. It opens on its only list: 39 games for bachelor and
> bachelorette parties, bundled in the app, which work offline. Tap a game to read its rules.
> The gear at the top right opens Settings: theme (System/Light/Dark), app language
> (Automatic/English/Português) and About.

## 2. Internal testing checklist

Install the build from the internal track on at least one phone (Android 12L/API 32 or newer, the
app's minSdk) and, if possible, a tablet. Run each step in English, then switch to Português in
Settings and spot-check again.

**Games list (start screen)**
- [ ] Opens to "Games for the big send-off"; the line under it reads 39 games.
- [ ] All 39 games are listed, each with its illustration (online) or the emoji placeholder
      (airplane mode).
- [ ] Search finds a game by name, by a material (e.g. "balloon") and by age.
- [ ] Each filter chip narrows the list and shows "N games found"; "Clear filters" resets it.
- [ ] A search with no match shows "Nothing here… yet" and its "Clear filters" button.
- [ ] "Surprise me" opens a random game from the current list.
- [ ] The gear (top right) opens Settings; Back returns to the list.

**A game**
- [ ] Shows group, age, duration and where, then materials, setup, rules and variations.
- [ ] Materials can be ticked; "Watch original video" (on the games that have one, e.g. "Ring
      Hunt") opens Instagram/the browser.
- [ ] "Another game" replaces it with a random one.
- [ ] With airplane mode on, every game still opens.

**Settings**
- [ ] Theme: System follows the device's dark mode; Light and Dark force it, also after a restart.
- [ ] Language: Português switches the UI *and* the game texts; Automatic follows the device; the
      choice survives a restart.
- [ ] About shows "Version 1.0.<run>" and the pedrovicente.pt and Pedro Vicente links open the site.

**General**
- [ ] Rotation and resizing (split screen, tablet) keep the screen and its state.
- [ ] Nothing is hidden behind the status or navigation bar (edge to edge).
- [ ] No crash in Play Console → Android vitals after a session.
