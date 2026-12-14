# Modrinth page for Quillfarer

## Fields

- **Name:** Quillfarer
- **Slug:** quillfarer
- **Summary (max 256 characters):** A craftable adventurer's logbook that writes the story of your world (biomes, structures, bosses, deaths) and opens in a hand-drawn parchment screen with category tabs.
- **Categories:** Adventure, Utility
- **Environment:** Client: required. Server: required (install on both).
- **License:** MIT
- **Links:** Source and issues: https://github.com/kakasta/wanderlog
- **Versions to upload:** one entry per Minecraft version (26.1.2, 26.2, 26.3, 26.4), loader Fabric, release channel Beta, dependency Fabric API (required).

## Description (paste below)

Quillfarer is a journal that writes itself.

Craft it, keep it in your inventory, and it records the story of your world: the first time you step into each biome, the structures you find, your big advancements, the bosses you defeat and every death, with coordinates, dimension and cause. The result is a normal written book you can read, share or put on a lectern.

Open it and you get a hand-drawn parchment screen: two pages, a small ink icon for every entry, and bookmark tabs to filter by category. Turn pages with the arrows, the mouse wheel, Left/Right or A/D.

**Install it on the server and on every client.** It works in single player too.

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

- No per-tick work: one light check every 2 seconds, only for players carrying a Quillfarer
- `config/quillfarer.json`: language (en_us or fr_fr), page limit, switch any category off
- `/quillfarer export` writes the whole journal to a text file
- No mixins. The server never loads client code; the screen only runs while you read the journal

### Good to know

- Beta: please report problems on the issue tracker
- The journal text is written in the language chosen in the config, for all players
- Requires Fabric API, on the client and the server
- Interface texts are available in English and French
