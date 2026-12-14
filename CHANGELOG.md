# Changelog

## 1.0.0-beta.2

- New name: **Quillfarer** (the project was called Wanderlog before; nothing was published under that name).
- New journal screen: opening a Quillfarer shows a parchment book with two pages, an ink icon per entry, bookmark tabs to filter by category, and page turning with the arrows, the mouse wheel, Left/Right or A/D.
- Own item texture and model (a green leather logbook with a golden compass star and a red ribbon) instead of a vanilla book with a glint.
- Interface texts in `en_us` and `fr_fr`, in the language of each player. The journal entries themselves still follow `config/quillfarer.json`.
- The mod must now be installed on the client **and** the server: the texture and the screen live on the client. A player without the mod will not see the new texture and the item may show as a missing-texture block.
- Per-version client code (`src/clientcompat`) for 26.4, 26.3 and 26.2, and 26.1.2. The dedicated server never loads client code.

## 1.0.0-beta.1

First public build.

- Craftable Quillfarer (Book + Feather + Compass) that writes itself into a vanilla written book.
- Entries for biomes, structures, challenge and goal advancements, bosses, deaths and 100-day milestones.
- `/quillfarer export` command, `config/quillfarer.json`, journal text in `en_us` and `fr_fr`.
- Server-side only: clients without the mod can join.
- Builds for Minecraft 26.1.2, 26.2, 26.3 and 26.4 (Fabric, Java 25).
