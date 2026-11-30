# Rudolph & Clarice – Forge 1.20.1 mod

Custom-modeled, animated, tamable reindeer from the 1964 special. Mod id `rudolph`.

## Build the .jar
**Option A – locally (Java 17):** install Gradle 8.1.1 (or drop `src/`, `build.gradle`, `settings.gradle`
into the official Forge 1.20.1-47.3.0 MDK) and run `gradle build`. Jar: `build/libs/rudolph-reindeer-1.20.1-1.0.0.jar`.
Test in dev with `gradle runClient`.

**Option B – no setup:** push this folder to a GitHub repo; the included Actions workflow builds the jar
(Actions tab -> latest run -> Artifacts).

Drop the jar in `.minecraft/mods` with Forge 1.20.1 (47.x).

## Gameplay
* Spawn eggs (Spawn Eggs creative tab) or natural spawns in snowy/taiga biomes (`data/rudolph/forge/biome_modifier`).
* Feed **sweet berries** to tame. Rudolph: 1-in-3 chance per berry. Clarice: shy (runs away unless you hold berries), needs 3 berries.
* Tamed: right-click (owner) toggles sit/stand; berries heal; they follow you and never despawn.
* Flying: tamed reindeer take off when you elytra/creative-fly or are 3.5+ blocks above them and land beside you.
  Wild Rudolph occasionally takes a short flight (and flees by air when hurt). Sleigh-bell chimes play in flight.
* Rudolph's nose pulses, emits red particles and places a self-removing invisible light block (level 12).

## Files you may want to tweak
* `generate_textures.py` – regenerates the 64x64 textures (UV layout mirrors `ReindeerModel.java`).
* `ReindeerModel.java` – model + all procedural animations (idle, walk/trot, gallop, jump, land, fly, sit/stand, graze, tail, ears, nose pulse).
* `ReindeerEntity.java` – AI, taming, flight rules. Sounds use vanilla donkey/horse sounds (pitched up); add your own via sounds.json.
