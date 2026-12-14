# Wanderlog Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A server-side Fabric mod whose craftable book writes the story of a player's world, built as one jar per Minecraft version.

**Architecture:** Pure-Java core (entries, page layout, config parsing) that is unit-tested without Minecraft; a thin layer that hooks game events and writes a vanilla written book. Builds and tests run on GitHub Actions because the author's sandbox cannot reach Fabric/Mojang servers.

**Tech Stack:** Java 25, Gradle 9.8.0, Fabric Loom 1.19 (`net.fabricmc.fabric-loom`), Fabric Loader 0.20.1, Fabric API 0.169.2+26.4 (per-version for others), JUnit 5, GitHub Actions.

**Spec:** `docs/superpowers/specs/2026-12-14-wanderlog-design.md`

## Global Constraints

- Fabric Loader + Fabric API, official Mojang names, Java 25, Loom `net.fabricmc.fabric-loom` (no remap).
- Server-side only: vanilla clients can join; no client code in v1.
- No per-tick heavy work: event driven plus one light check every 2 s for players carrying a Wanderlog.
- Recipe and loot in data; config in `config/wanderlog.json`; text in fr_fr and en_us.
- Smallest possible mixins, only where no Fabric or vanilla API exists.
- Every game class or method is verified with javap in CI before use. Nothing is guessed.
- Mod id `wanderlog`, license MIT, repository `kakasta/wanderlog`.
- Target versions: 26.4 first, then 26.3, 26.2, 26.1.x.

## Review Focus

- A player without a Wanderlog gets no entries and no cost per tick.
- Journal longer than a written book allows rolls over to a new volume instead of crashing.
- Two players with a Wanderlog in the same world keep separate journals.
- Death with no killer (void, /kill, fall) still writes a readable cause.
- Missing or corrupt `config/wanderlog.json` falls back to defaults and logs one warning.

---

### Task 1: Project skeleton and CI on 26.4

**Files:**
- Create: `settings.gradle`, `build.gradle`, `gradle.properties`, `src/main/resources/fabric.mod.json`, `src/main/java/net/wanderlog/WanderlogMod.java`, `.github/workflows/build.yml`, `LICENSE`

**Interfaces:**
- Produces: `net.wanderlog.WanderlogMod implements ModInitializer` with `static final String MOD_ID = "wanderlog"`.

- [ ] **Step 1:** Write the Gradle project (Loom 1.19, no `mappings` line, `implementation` for Loader and Fabric API, `release = 25`).
- [ ] **Step 2:** Write the workflow: setup-java temurin 25, setup-gradle 9.8.0, `gradle build`, upload `build/libs/*.jar`.
- [ ] **Step 3:** Push; run: `gh run watch`. Expected: build job green, jar uploaded.
- [ ] **Step 4:** Add a CI job `inspect` that prints `javap` signatures of the vanilla classes later tasks use (death, advancement award, biome lookup, structure lookup, written book component, commands). Expected: output readable in the run log.
- [ ] **Step 5:** Commit.

### Task 2: Journal core (pure Java, unit tested)

**Files:**
- Create: `src/main/java/net/wanderlog/core/JournalEntry.java`, `PageBuilder.java`
- Test: `src/test/java/net/wanderlog/core/PageBuilderTest.java`

**Interfaces:**
- Produces: `record JournalEntry(Category category, int day, String text)`; `enum Category { BIOME, STRUCTURE, ADVANCEMENT, BOSS, DEATH, MILESTONE }`; `List<List<String>> PageBuilder.volumes(List<JournalEntry> entries, int maxPagesPerVolume)`.

- [ ] **Step 1:** Tests: `splitsIntoVolumesWhenOverLimit` (101 pages of text gives 2 volumes, first has 100 pages), `emptyJournalGivesOnePageWithTitle`, `longEntryNeverExceedsPageLength`.
- [ ] **Step 2:** Run `gradle test`; expected FAIL.
- [ ] **Step 3:** Implement `PageBuilder.volumes`; one entry per line, wrap at the written-book page limit read from the game by javap.
- [ ] **Step 4:** Run `gradle test`; expected PASS. Commit.

### Task 3: Config and language

**Files:**
- Create: `core/WanderlogConfig.java`, `core/Messages.java`, `src/main/resources/assets/wanderlog/lang/fr_fr.json`, `en_us.json`
- Test: `core/WanderlogConfigTest.java`

**Interfaces:**
- Produces: `WanderlogConfig WanderlogConfig.parse(String json)` returning defaults on bad input; fields `language`, `enabled(Category)`, `maxPagesPerVolume`; `Messages.death(String lang, String cause, String dim, int x, int y, int z)`.

- [ ] **Step 1:** Tests: `corruptJsonReturnsDefaults`, `unknownLanguageFallsBackToEnUs`, `categoryCanBeDisabled`.
- [ ] **Step 2-4:** Run fail, implement, run pass. Commit.

### Task 4: Item, recipe and book writing

**Files:**
- Create: `item/WanderlogItem.java`, `data/wanderlog/recipe/wanderlog.json`
- Modify: `WanderlogMod.java`

**Interfaces:**
- Consumes: `PageBuilder.volumes`.
- Produces: `boolean WanderlogItem.isWanderlog(ItemStack)`; `void WanderlogItem.write(ServerPlayer, List<JournalEntry>)`.

- [ ] **Step 1:** CI game test (server starts, recipe loads, crafting result carries the marker). Step 2-4 implement and run. Commit.

### Task 5: Event hooks

**Files:**
- Create: `events/DeathHook.java`, `AdvancementHook.java`, `ExplorationTicker.java`, `BossHook.java`
- Create (only if no API exists): `mixin/PlayerAdvancementsMixin.java`

**Interfaces:**
- Consumes: `WanderlogItem.write`, `Messages`, `WanderlogConfig`.

- [ ] **Step 1:** Per hook, write the CI server test that triggers it with a command (`/kill`, `/advancement grant`, `/execute in ... run tp` for biome). Expected: journal gains the matching entry.
- [ ] **Step 2-4:** Implement, run, commit. `ExplorationTicker` runs every 40 ticks and only for players holding a Wanderlog.

### Task 6: Export command

**Files:** Create `command/ExportCommand.java`.

- [ ] **Step 1:** CI test: `/wanderlog export` writes a `.txt` containing the journal text. Implement with permission check API from the 26.4 blog. Commit.

### Task 7: Multi-version build and release

**Files:** Modify `.github/workflows/build.yml`, create `README.md`, `CHANGELOG.md`, `MODRINTH.md`, `SCREENSHOTS.md`.

- [ ] **Step 1:** Matrix over 26.4, 26.3, 26.2, 26.1.x; each resolves its own Fabric API and Loader versions; `fail-fast: false`. Expected: one jar per green version.
- [ ] **Step 2:** Write the English README, changelog, Modrinth description, screenshot and GIF list with the exact in-game procedure for macOS.
- [ ] **Step 3:** Tag `v1.0.0`; the workflow attaches the jars to the release. Commit.
