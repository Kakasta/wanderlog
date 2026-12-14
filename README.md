# Quillfarer

A craftable journal that writes the story of your Minecraft world while you play.

Carry a **Quillfarer** and it records the first time you set foot in each biome, the structures you find,
your big advancements, the bosses you defeat, every death (with coordinates, dimension and cause) and
day milestones. The result is a normal vanilla written book: read it, give it to a friend, put it on a lectern.

**Server-side only.** Players do not need to install anything to join a server that runs Quillfarer.
It also works in single player (the mod is then needed on your own game, as for any Fabric mod).

> Status: beta. The jars build and the mod loads on a dedicated server for every supported version (checked in CI).
> In-game behavior is being tested by hand; please report anything odd in the issue tracker.

## Supported versions

| Minecraft | Status |
|-----------|--------|
| 26.4 | built, server starts |
| 26.3 | built, server starts |
| 26.2 | built, server starts |
| 26.1.2 | built, server starts |

Requires Fabric Loader 0.20.1 or newer, Fabric API, and Java 25.

## Crafting

Shapeless recipe: **Book + Feather + Compass** gives one Quillfarer.
Keep it anywhere in your inventory (hotbar, backpack slots, off hand). Only the first Quillfarer found is written to.

## What gets written

| Category | Example entry |
|----------|---------------|
| Biome | `Day 3: first steps in the Dark Forest.` |
| Structure | `Day 5: found Village Plains.` |
| Advancement | `Day 7: achieved "Adventuring Time".` (challenges and goals only, not simple tasks) |
| Boss | `Day 12: defeated Warden.` (Ender Dragon, Wither, Warden, Elder Guardian) |
| Death | `Day 9: died (fell from a high place) at 120, 64, -33 in the Overworld.` |
| Milestone | `Day 100: 100 days survived in this world.` |

Advancements you already had when you craft the book are remembered silently and are not written.
The journal lives inside the item, so it travels with the book. When a book is full (100 pages) it shows the newest volume;
use `/quillfarer export` to get everything.

## Commands

`/quillfarer export` writes the full journal of the Quillfarer you carry to `quillfarer/<name>-<date>.txt` in the server (or game) folder.
Everyone can use it.

## Configuration

`config/quillfarer.json` is created on first launch:

```json
{
  "language": "en_us",
  "maxPagesPerVolume": 100,
  "categories": { "BIOME": true, "STRUCTURE": true, "ADVANCEMENT": true, "BOSS": true, "DEATH": true, "MILESTONE": true }
}
```

- `language`: `en_us` or `fr_fr`. The journal text is written in this language for every player (a server-side mod cannot know each player's language).
- `maxPagesPerVolume`: 1 to 100.
- `categories`: switch any category off.

A missing or broken file falls back to the defaults.

## Performance

No work is done every tick for most players. Every 2 seconds, only players carrying a Quillfarer get one light check
(biome, structure, advancements). Deaths and boss kills use events.

## Known limitations

- Biome, structure, mob and advancement names come from the game's registry ids or the server's language files, so they are in English even when the journal language is `fr_fr`.
- The item looks like a book with an enchantment glint (it is a vanilla written book with custom data, which is what lets clients without the mod join).
- If another mod cancels a death after the game announced it, the death line may still be written.

## Building

```
gradle build -Pminecraft_version=26.4 -Pminecraft_dep=26.4 -Ploader_version=0.20.1 -Pfabric_api_version=<matching Fabric API> -Pcompat_variant=new
```

`compat_variant` is `new` for 26.4, `mid` for 26.3 and `old` for 26.1 and 26.2 (small game API differences, see `src/compat`).
The GitHub Actions workflow builds every supported version and starts a dedicated server with each jar.

## License

MIT, see `LICENSE`.
