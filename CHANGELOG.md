# Changelog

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
