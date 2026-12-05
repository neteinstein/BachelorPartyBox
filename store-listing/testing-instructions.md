# Testing instructions for Google Play

Play Console asks for two things this covers: **App content → App access** (what a reviewer needs
to reach every feature) and a checklist for the **internal testing** track before promoting a
build.

## 1. App content → App access

**Answer: "All functionality is available without special access."** Bachelor Party Box has no
login, no account, no paywall and no region lock. Optional note for the reviewer:

> Bachelor Party Box has no account. It opens on its list of 39 games for bachelor and
> bachelorette parties, bundled in the app, which work offline. Tap a game to read its rules.
> The "Virtual · Split the bill" card under the filters opens the Virtual section, whose one
> entry, Quites, is a third-party bill-splitting web page (in Portuguese) shown in a web view; it
> needs a connection. The gear at the top right opens Settings: theme (System/Light/Dark), app
> language (Automatic/English/Português) and About.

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
- [ ] The "Virtual · Split the bill" card shows under the filters, and hides while a search or
      filter is active.

**Virtual (Quites)**
- [ ] The card opens "Handy tools for the party" with one entry, Quites, by Tiago Bahia; in
      English it says the tool itself is in Portuguese, in Português it doesn't.
- [ ] "Open" shows "Opening Quites…", then the Quites page under a bar with Back, "Quites" and
      "Open in browser".
- [ ] Add two people and an expense; leave with Back, reopen Quites: the group is still there
      (DOM storage). Kill and restart the app: still there.
- [ ] Typing in Quites' fields keeps them above the keyboard.
- [ ] "Importar de ficheiro" opens the system file picker. "Código no GitHub" and "Paga-me um
      café" open in the browser, not inside the app.
- [ ] "Open in browser" opens the same page in the browser (for what a web view can't do, such as
      "Exportar para ficheiro").
- [ ] In airplane mode, Quites shows "Can’t reach this tool" with "Try again" and "Close"; after
      reconnecting, "Try again" loads it.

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
