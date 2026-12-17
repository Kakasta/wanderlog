# Changelog

## 1.0.0-beta.4

### Fixed
- Clicking the bookmark tabs and the small page arrows drawn on the book did nothing, although hovering them worked. Clicks now use the same mouse position as the hover, and the mouse button is no longer tested for the book art.

### Changed
- The first eight clicks on the journal screen are written to `logs/latest.log`.

## 1.0.0-beta.3

### Added
- Real buttons under the book: `< Previous`, a `Filter` button that cycles through the categories, and `Next >`. They are greyed out when there is nowhere to go.
- Keyboard shortcuts: `1` to `7` pick a category, `Home` and `End` jump to the first and last spread, `Page Up` and `Page Down` turn pages.
- `/quillfarer test` (short form `/qtest`): gives you a new logbook filled with 35 sample entries of every category, so the screen can be tried and photographed right away. The journal you already carry is left untouched.

### Changed
- The first click on the journal screen is written to `logs/latest.log`, which helps to diagnose input problems.

## 1.0.0-beta.2

Quillfarer's first release on Modrinth.

### Added
- Journal screen: right-click the logbook to open a hand-drawn parchment book with two pages, an ink icon for every entry and bookmark tabs to filter by category.
- Page turning with the arrow buttons, the mouse wheel, `Left`/`Right` and `A`/`D`.
- New 3D-style mod icon and a new logbook item texture: a green leather book with golden corners, a compass star and a red ribbon.
- Own item model, so the logbook no longer looks like a plain written book.
- Interface texts in `en_us` and `fr_fr`, shown in each player's own language.

### Changed
- Project renamed to **Quillfarer** (it was called Wanderlog during development; nothing was published under that name).
- The mod must now be installed on the client **and** on the server, because the texture and the screen are client-side.

### Technical
- Per-version client code for 26.4, 26.3, 26.2 and 26.1.2; the dedicated server never loads it.
- Still no mixins and no per-tick work.

## 1.0.0-beta.1

Internal first build, not published.

- Craftable Quillfarer (Book + Feather + Compass) that writes itself into a written book.
- Entries for biomes, structures, challenge and goal advancements, bosses, deaths and 100-day milestones.
- `/quillfarer export` command and `config/quillfarer.json`.
