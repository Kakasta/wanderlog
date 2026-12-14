# Wanderlog - design (approved by the author on 2026-12-14)

## Intent
Players want a keepsake of their world. Wanderlog is a craftable journal that writes itself
while it sits in the inventory: first visit of each biome, structures found, big advancements,
boss kills, deaths (coordinates, dimension, cause) and day milestones. The result is a normal
vanilla written book that can be read, given away or put on a lectern.

## Goals
- Server-side only: vanilla clients can join, so one jar serves solo, LAN and dedicated servers.
- No per-tick heavy work. Event driven, plus one light check every 2 s for players carrying a Wanderlog.
- Recipe and loot in data. Config in one small JSON file. fr_fr and en_us text.
- Smallest possible mixins, only where no Fabric or vanilla API exists.
- As many Minecraft versions as possible: 26.4 first, then 26.3, 26.2, 26.1.x.

## Non-goals
- No client code, no custom models, no new blocks or entities in v1.
- No copied content from other mods.

## Anti-goals
- A mod that lags a server, or that needs players to install anything to join.

## Constraints
- Fabric Loader + Fabric API, official Mojang names, Java 25, Loom `net.fabricmc.fabric-loom` (no remap).
- The author's sandbox cannot reach the Fabric/Mojang maven servers, so every build and test runs on GitHub Actions.
- Every game class or method is checked against the real game before use (javap in CI). Nothing is guessed.

## Approaches considered
1. Server-only mod, item is a vanilla book with custom data components (chosen). Works for every client; the
   cost is a book icon and journal text written in the language set in the config.
2. Client + server mod with a real custom item and per-player translations. Better look, but players must install it.
3. Datapack only. No way to react to deaths and biomes with enough detail.

## Decisions
- Mod id `wanderlog`, license MIT, repository `kakasta/wanderlog`.
- Item = written book carrying `custom_data` marker, custom name and glint, crafted from data recipe.
- Config `config/wanderlog.json`: language, per-category switches, max pages.
- Command `/wanderlog export` writes a .txt next to the world.

## Left to the builder
- Exact API for advancement and death hooks (mixin only if needed), page layout, wording of entries.
