# Beadwork

[English](README.md) | [简体中文](README.zh_CN.md)

A perler bead crafting mod for Minecraft 1.20.1, built for Fabric and Forge with Architectury.

## Features

- 80 bead colors: 16 base colors with 5 shades each
- Bead boards in 16, 32, 48, 64 and 128 sizes
- Bead workbench with palette, tweezers, bead pen, reference-image import and an infinite bead bag
- Color workshop that uses white dye to lighten and black dye to darken unfired beads
- Fired bead artwork
- Attach artwork to tools, weapons and armor, with a swinging string and collision against the player, items and world blocks
- Smithing-screen editor with start/artwork targets and position/rotation/scale gizmos

## Requirements

- Minecraft 1.20.1
- Java 17
- Fabric Loader 0.15+ and Fabric API, or Forge 47.x
- Architectury API is embedded in both jars; no separate install is needed

## Build

```bat
gradlew.bat clean build
```

Final jars:

- `fabric/build/libs/beadwork-fabric-1.0.0.jar`
- `forge/build/libs/beadwork-forge-1.0.0.jar`

Do not distribute the `-dev-shadow` or `-sources` jars.

## Install

- Fabric: install Fabric Loader and Fabric API, then put the Fabric jar in `mods`.
- Forge: install Forge 47.x for 1.20.1, then put the Forge jar in `mods`.
- Servers need the same platform jar; Fabric servers also need Fabric API.

## License

MIT
