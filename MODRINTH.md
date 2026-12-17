# Modrinth page for Quillfarer

Everything below is meant to be pasted into the Modrinth "Create a project" and "Create a version" forms.

## Project fields

| Field | Value |
|---|---|
| **Name** | Quillfarer |
| **URL / slug** | `quillfarer` |
| **Summary** (max 256 chars) | A craftable adventurer's logbook that writes the story of your world: biomes, structures, bosses, deaths. Right-click to open a hand-drawn parchment journal. |
| **Categories** | Adventure, Utility |
| **Client side** | Required |
| **Server side** | Required (install on both) |
| **License** | MIT |
| **Source / issues / wiki / Discord links** | leave empty (the repository is private) |
| **Icon** | `src/main/resources/assets/quillfarer/icon.png` (512x512) |
| **Creator** | Kakasta |

## Description (paste below)

# 📖 Quillfarer

A logbook that writes itself. Craft it, carry it, and it tells the story of your world.

---

## ✨ Features

- **Self-writing journal** – first visit of every biome, structures you walk into, big advancements, bosses and every death
- **Hand-drawn parchment screen** – two pages, a small ink icon per entry, bookmark tabs to filter by category
- **Deaths with details** – day, cause, coordinates and dimension
- **100-day milestones** – a line in the book every time your world turns another hundred days old
- **Real written book** – read it, share it, put it on a lectern, export it to a text file
- **Server friendly** – no per-tick work, no mixins, simple config
- **Translated** – English and French (`en_us`, `fr_fr`)

---

## 🔨 Crafting

Shapeless recipe:

`Book` + `Feather` + `Compass` → **Quillfarer**

---

## 🎮 How to use

Keep the Quillfarer in your inventory and play. Right-click it to open the journal.

| Action | Control |
|---|---|
| Open the journal | Right-click with it in hand |
| Turn the page | `< Previous` / `Next >` buttons under the book, arrows, `←` `→`, `A` `D`, `Page Up` `Page Down` or mouse wheel |
| Jump to first / last page | `Home` / `End` |
| Change category | Click a bookmark tab, the `Filter` button, or press `1` to `7` |
| Close | `Esc` |

---

## 🗺️ What it writes

- 🌿 **Biomes** – the first time you step into each one
- 🏰 **Structures** – villages, temples, strongholds and the rest
- 🏆 **Advancements** – challenge and goal advancements
- 🐉 **Bosses** – Ender Dragon, Wither, Warden, Elder Guardian
- 💀 **Deaths** – day, cause, coordinates, dimension
- 📅 **Milestones** – every 100 days

---

## ⚙️ Config

`config/quillfarer.json`

- `language` – `en_us` or `fr_fr` (language of the journal entries)
- page limit
- switch any category on or off

Commands:

- `/quillfarer export` writes the whole journal to a text file
- `/quillfarer test` (or `/qtest`) gives you a new logbook filled with sample entries, handy for trying the screen

---

## 🌐 Multiplayer and performance

- Install the mod on the **server and on every client**
- One light check every 2 seconds, and only for players who carry a Quillfarer
- The dedicated server never loads client code
- Works in single player, on LAN and on dedicated servers

---

## 📌 Good to know

- Requires **Fabric API**
- Beta: please report problems in the comments of this page
- Made by **Kakasta**
