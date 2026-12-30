# Body Enhancements - Genetic Engineering

[Português](README.md)

A genetic engineering mod for **Minecraft 26.1.2 / NeoForge**, balanced around the **All the Mods 11** progression curve.
Extract amino acids from materials, sequence rare items, synthesize proteins and rewrite your own genome.

## Building

On Windows, double-click `build.bat`. The `.jar` lands in `dist/`. On other systems, run `./gradlew build`.
Gradle downloads Java 25 by itself. If the build fails, check `build-log.txt`.
To run the in-game tests, use `test.bat`.

To install, copy the `.jar` into the `mods` folder of your ATM11 instance. On a server, the mod is needed on the client **and** the server.

## Documentation

- [Player guide](docs/en/GUIDE.md): how to play, from day one to the endgame. With GuideME installed, there is also a book in the game
- [Balance](docs/en/BALANCE.md): curve, formulas and full tables
- [Integration](docs/en/INTEGRATION.md): ATM11 mods, automation and adding proteins with a datapack
- [Core features](docs/en/CORE_FEATURES.md): what every version must keep, and how to check it
- [Architecture](docs/en/ARCHITECTURE.md): how the code is organized

## Status

Version 0.1.1. It builds on NeoForge 26.1.2, passes the automated server tests and was tested on the client inside ATM11 1.0.0. Multiplayer **still needs testing**; see [the changelog](docs/en/CHANGELOG.md).

MIT license. Original code, textures and sounds, made with the help of an AI assistant (Claude).
