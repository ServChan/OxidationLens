# Oxidation Lens — User Guide

Mod version: 1.0.0 · Minecraft 26.3 · Fabric · client-only

[Русская версия](USER_GUIDE_RU.md)

## Contents

1. [What the mod does](#what-the-mod-does)
2. [Installation](#installation)
3. [Getting started](#getting-started)
4. [The panel next to the crosshair](#the-panel-next-to-the-crosshair)
5. [Labels on nearby blocks](#labels-on-nearby-blocks)
6. [How the forecast works](#how-the-forecast-works)
7. [Settings](#settings)
8. [Files](#files)
9. [FAQ](#faq)
10. [Building from source](#building-from-source)

## What the mod does

Copper in Minecraft ages in four stages: unaffected, exposed, weathered and oxidized. Neighbouring stages are easy to confuse, and wax is not visible at all. Oxidation Lens shows all of that in game:

- the stage of the block you look at, by name, by number and as a four-segment bar;
- whether the block is waxed;
- the chance to age per random tick and the expected time to the next stage;
- why the block is not aging right now, if less oxidized copper is nearby;
- what you can do with it: an axe scrapes off wax or one stage, honeycomb waxes it;
- "1/4"…"4/4" labels on every oxidizing block around you.

It works with any block that ages the way copper does (`ChangeOverTimeBlock` in the game code): copper blocks, stairs, slabs, doors, trapdoors, grates, bulbs, chains, chests, copper golem statues and blocks from other mods built the same way.

The mod sends nothing to the server and does not change the world. It only reads blocks the client already sees, so it works on any server.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) `0.19.3` or newer for Minecraft 26.3.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for 26.3 (`0.161.0+26.3` or newer) into the `mods` folder.
3. Put `oxidation-lens-1.0.0.jar` into `mods`. See [Building from source](#building-from-source) for how to build it.
4. Optional: [Mod Menu](https://modrinth.com/mod/modmenu), which opens the settings screen.

Java 25 is required. The server does not need the mod.

## Getting started

1. Join a world with copper, or place a copper block.
2. Look at it and hold `G`.
3. A panel with the stage appears next to the crosshair, and labels appear on copper blocks around you.
4. Release `G` and everything disappears.

If `G` is taken, change the key in **Options → Controls → Oxidation Lens → Show oxidation**, or with the Change key button on the mod's settings screen.

## The panel next to the crosshair

The panel shows the block you look at, up to the Look distance (24 blocks by default, up to 64, which is beyond arm's reach).

| Line | Meaning |
|---|---|
| `Stage: Weathered (3 of 4)` and the bar | the current stage |
| `Not waxed` / `Waxed: will not oxidize` | whether it is waxed. Waxed copper reports the stage of its unwaxed pair |
| `Next: Oxidized in about 2 h` | the next stage and the average time until it |
| `Chance per random tick: 5.69%` | the probability that one random tick ages the block |
| `Faster: 3 more oxidized blocks nearby` | neighbours that speed aging up |
| `Paused: will not oxidize now` | less oxidized copper is nearby, and this block waits for it |
| `Final stage` | the block is fully oxidized |
| `Axe: one stage back. Honeycomb: wax it` | what you can do with it |
| `Server speed unknown, assuming randomTickSpeed 3` | on a server the client does not know the real `randomTickSpeed`, so the time assumes the default 3 |
| `Random ticks are off in this world` | `randomTickSpeed` is 0, copper does not age at all |

The forecast lines and the tool hint can be turned off in the settings.

## Labels on nearby blocks

While the key is held, every oxidizing block within the radius (6 blocks by default) gets a `stage/4` label. Waxed blocks get a `W` after the number.

- By default only blocks you can see get a label. Turn on Through walls to see hidden ones too.
- The number of labels is capped (64 by default); closer blocks win.
- The block list refreshes every 4 ticks, so the mod stays light even next to large copper builds.

## How the forecast works

The mod follows the game's own rule:

1. The game looks at oxidizing blocks of the same kind within a Manhattan distance of 4 (the sum of the X, Y and Z differences is at most 4).
2. If any of them is **less** oxidized than this block, the block does not age. The panel says Paused.
3. Otherwise the chance per random tick is `0.05688889 × ((higher + 1) / (higher + same + 1))²`, times the block's own modifier. "Higher" counts neighbours at a later stage, "same" counts neighbours at the same stage.
4. Each block in a section gets a random tick with probability `randomTickSpeed / 4096` per game tick. That gives the average time to the next stage.

What this means in practice:

- Copper surrounded by the same copper ages more slowly than a lone block.
- More oxidized neighbours speed it up.
- A single unaffected block nearby stops every darker neighbour within 4 blocks.
- The time is an average. A particular block may change noticeably sooner or later.

In singleplayer the mod reads the real `randomTickSpeed` from the world's game rules. On a server the client does not know it and assumes 3.

## Settings

Open the screen through Mod Menu (**Mods → Oxidation Lens → settings icon**). Changes apply when you press Save.

| Section | Setting | Default | What it does |
|---|---|---|---|
| Key | Key mode | Hold | Hold shows the lens while the key is held. Toggle turns it on with one press and off with the next |
| Key | Change key | `G` | opens the vanilla controls menu |
| Panel | Look distance | 24 blocks | 4, 8, 16, 24, 32, 48 or 64 blocks |
| Panel | Forecast | on | chance, time to the next stage and the reason for a pause |
| Panel | Tool hint | on | the axe and honeycomb line |
| Blocks around | Label nearby blocks | on | `n/4` labels on oxidizing blocks |
| Blocks around | Radius | 6 blocks | 2, 3, 4, 6, 8, 10, 12 or 16 blocks |
| Blocks around | Most labels | 64 | 16, 32, 64, 128 or 256 |
| Blocks around | Through walls | off | labels on blocks you cannot see too |

## Files

- `config/oxidationlens.json` holds the settings. It is written atomically with a backup copy `oxidationlens.json.bak`; if the main file is damaged, the mod reads the backup.

Out-of-range values are clamped on load: look distance 4–64, radius 2–16, labels 8–256.

## FAQ

**The panel does not appear.** Make sure you look at an oxidizing block that is within the Look distance, and check in the controls menu that no other mod uses the same key.

**Why is the time to the next stage so long?** Copper really ages slowly: at `randomTickSpeed` 3 a lone block takes about 20–30 minutes on average (roughly one game day), and a block surrounded by the same copper takes far longer: with 6 neighbours at the same stage the chance drops about 50 times.

**On a server the time does not match what I see.** The client cannot know the server's `randomTickSpeed` and assumes 3. If the server changed that rule, the real time differs.

**Some blocks have no label.** Either the Most labels cap was reached or the block is behind a wall. Raise the cap or turn on Through walls.

**Does it work with copper from other mods?** Yes, if the block ages through the same game mechanism (`ChangeOverTimeBlock`).

## Building from source

JDK 25 is required.

```powershell
git clone https://github.com/ServChan/OxidationLens.git
cd OxidationLens
.\gradlew.bat build
```

On Linux and macOS use `./gradlew` instead of `.\gradlew.bat`. The jar is `build/libs/oxidation-lens-1.0.0.jar`.
