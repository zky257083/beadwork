# Beadwork

[English](README.md) | [简体中文](README.zh_CN.md)

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-green?style=flat-square)
![Fabric](https://img.shields.io/badge/Fabric-0.15%2B-blue?style=flat-square)
![Forge](https://img.shields.io/badge/Forge-47.x-orange?style=flat-square)
![Java](https://img.shields.io/badge/Java-17-red?style=flat-square)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)](LICENSE)

Beadwork is a perler bead crafting mod for Minecraft 1.20.1, built with
Architectury and supporting both **Fabric** and **Forge**.

Paint pixel art on bead boards, iron the beads into artwork, then hang the
finished piece from a weapon, tool or armor piece and let it swing on a string.

## Contents

- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Build](#build)
- [Development](#development)
- [Project Structure](#project-structure)
- [Gameplay](#gameplay)
- [FAQ](#faq)
- [License](#license)
- [Author and Credits](#author-and-credits)

## Features

- **80 bead colors**: 16 base colors with 5 shades each
- **Unfired and fired beads**: color unfired beads in the Color Workshop, then
  smelt them into finished beads
- **Bead boards**: 16×16, 32×32, 48×48, 64×64 and 128×128
- **Bead workbench**: palette, tweezers, bead pen, reference-image import and an
  infinite bead bag
- **Color Workshop**: white dye lightens, black dye darkens; one dye per
  operation
- **Artwork charms**: attach artwork to weapons, tools or armor at a smithing
  table
- **Realistic string**: the artwork swings when the player moves, turns or
  walks, and collides with items, the player and world blocks
- **Charm editor**: drag axis handles in the smithing screen to adjust the
  start/artwork position, rotation and scale
- **Creative tab**: all items are available in the "Beadwork" creative tab

## Requirements

| Component | Requirement |
| --- | --- |
| Minecraft | 1.20.1 |
| Java | 17 |
| Fabric | Fabric Loader 0.15+ and Fabric API |
| Forge | Forge 47.x |
| Architectury API | Embedded; do not install separately |

## Installation

### Fabric

1. Install Minecraft 1.20.1 and Fabric Loader 0.15+.
2. Install **Fabric API**.
3. Put `beadwork-fabric-1.0.0.jar` into the `mods` folder.

### Forge

1. Install Minecraft 1.20.1 and Forge 47.x.
2. Put `beadwork-forge-1.0.0.jar` into the `mods` folder.

> **Do not install a separate Architectury API jar.** The mod jars already
> embed Architectury. A second `architectury-forge-*.jar` can make Forge fail
> to start because the API is loaded twice.

### Servers

- Forge server: install `beadwork-forge-1.0.0.jar`.
- Fabric server: install `beadwork-fabric-1.0.0.jar` **and Fabric API**.

## Build

JDK 17 is required.

```bash
# Windows
gradlew.bat clean build

# Linux / macOS
./gradlew clean build
```

Build output:

| Platform | File |
| --- | --- |
| Fabric | `fabric/build/libs/beadwork-fabric-1.0.0.jar` |
| Forge | `forge/build/libs/beadwork-forge-1.0.0.jar` |

Distribute only the two main jars above. The `-dev-shadow` and `-sources` jars
are not needed by players.

> When moving to another computer, change `org.gradle.java.home` in
> `gradle.properties` to a local JDK 17 path, or remove the setting.

## Development

```bash
# Development clients
run-fabric.bat
run-forge.bat

# Or with Gradle
./gradlew :fabric:runClient
./gradlew :forge:runClient
```

The Forge development client uses the username `Player1` by default. The Fabric
username is controlled by `minecraft_username` in `gradle.properties`.

## Project Structure

```text
common/  Shared code (blocks, items, menus, recipes, client rendering, charm physics)
fabric/  Fabric entrypoints and resources
forge/   Forge entrypoints and resources
```

## Gameplay

### 1. Making beads

- Craft unfired beads from clay balls and dyes.
- Smelt unfired beads into finished beads.

### 2. Beading

- Craft larger bead boards from sticks and the previous board tier.
- Put a bead board into the bead workbench, choose colors, and place beads with
  tweezers or the bead pen.
- The workbench can import png/jpg reference images from the `bead_images`
  folder. Images can be panned, scaled and stretched, with nearest-color codes
  shown on hover.
- Click "Finish" to create an artwork item.

### 3. Color Workshop

- 6 input slots, 6 output slots and 1 dye slot.
- White dye: lightens unfired beads by one shade.
- Black dye: darkens unfired beads by one shade.
- Each operation processes one group of beads and consumes one dye.

### 4. Artwork charms

- Smithing table recipe: **artwork + equipment + string / slime ball**.
- String: the artwork hangs and swings, colliding with the equipment, the
  player and world blocks.
- Slime ball: the artwork is fixed to the equipment.
- In the smithing screen, switch between "Start / Artwork" and
  "Position / Rotation / Scale", then drag the axis handles.
- Detach: put the decorated equipment alone into a crafting grid to get the
  equipment and the artwork back.

### 5. Creative mode

The creative inventory has a "Beadwork" tab containing all Beadwork items. You
can search directly inside that tab.

## FAQ

**I cannot find the items in creative search.**

Switch to the "Beadwork" creative tab. Minecraft 1.20.1 only indexes items that
have been added to a creative tab.

**Forge says `Can't get event bus for mod 'beadwork'`.**

Do not install a standalone Architectury API. Remove
`mods/architectury-forge-*.jar` and keep only the Beadwork Forge jar.

**The 128×128 board is hard to see.**

The 128 board is shown at 1.5 pixels per cell in the overview. Use the magnifier
button in the top-right corner of the workbench to open a 16×16 zoomed view.

**Content disappeared after upgrading.**

The mod id is `beadwork`. Back up your world before testing or upgrading. If
you used an earlier development build with a different id, test in a new world.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for
details.

## Author and Credits

- Author: **zky**
- Thanks to Architectury, Fabric, Forge and Minecraft for their platforms and
  APIs.
- The hanging-artwork physics and collision approach was inspired by
  Brainlayers.

---

This project is not affiliated with Mojang Studios or Microsoft.
