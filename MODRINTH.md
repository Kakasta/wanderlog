# Modrinth page for Wanderlog

## Fields

- **Name:** Wanderlog
- **Slug:** wanderlog
- **Summary (max 256 characters):** A craftable journal that writes the story of your world: biomes, structures, bosses and deaths, in a vanilla book. Server-side only, no client install needed.
- **Categories:** Adventure, Utility, Decoration is not needed. Pick Adventure and Utility.
- **Environment:** Client: optional. Server: required.
- **License:** MIT
- **Links:** Source and issues: https://github.com/kakasta/wanderlog
- **Versions to upload:** one entry per Minecraft version (26.1.2, 26.2, 26.3, 26.4), loader Fabric, release channel Beta, dependency Fabric API (required).

## Description (paste below)

Wanderlog is a journal that writes itself.

Craft it, keep it in your inventory, and it records the story of your world: the first time you step into each biome, the structures you find, your big advancements, the bosses you defeat and every death, with coordinates, dimension and cause. The result is a normal written book you can read, share or put on a lectern.

**Server-side only.** Nobody needs to install anything to join your server. It works in single player too.

### Crafting

Book + Feather + Compass (shapeless).

### What it writes

- First visit of each biome
- Structures you walk into
- Challenge and goal advancements
- Bosses: Ender Dragon, Wither, Warden, Elder Guardian
- Deaths: day, cause, coordinates, dimension
- Day milestones

### Made for servers

- No per-tick work: one light check every 2 seconds, only for players carrying a Wanderlog
- `config/wanderlog.json`: language (en_us or fr_fr), page limit, switch any category off
- `/wanderlog export` writes the whole journal to a text file
- No client code, no mixins

### Good to know

- Beta: please report problems on the issue tracker
- The journal text is written in the language chosen in the config, for all players
- Requires Fabric API
