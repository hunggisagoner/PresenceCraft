<p align="center"><img src="src/main/resources/assets/presencecraft/icon.png" width="160" alt="PresenceCraft logo"></p>

# PresenceCraft

PresenceCraft is a client-side Fabric mod that shares Minecraft activity through Discord Rich Presence. It builds activity details from the current game state and provides extensive controls for customizing the information and its presentation.

## Features

- Activity for menus and gameplay, including singleplayer and multiplayer sessions.
- Configurable activity type, status display, elapsed timer, and update interval.
- Optional display of the game mode, server, dimension, biome, survival day, health, held item, coordinates, weather, in-game time, ping, XP level, and mod count.
- Separate customizable details and state templates for menus, singleplayer, and multiplayer, with rotating state text and support for up to two link buttons.
- Optional player avatar and custom image URLs for the Overworld, Nether, and End.
- AFK detection and configurable text for menus, paused gameplay, and privacy mode.
- Privacy mode, server blacklist, and controls for sharing server addresses and coordinates.
- In-game Discord activity card preview generated from the current game state and settings.
- Automatic reconnection to Discord when the IPC connection is unavailable.

## Configuration

The settings interface is built with YetAnotherConfigLib (YACL) and integrates with Mod Menu. Settings are organized into Main, Privacy, Display, Templates, Texts, and Advanced categories. The interface and presence text are localized in 16 languages, including English and Vietnamese.

## Compatibility

- Minecraft 1.21.10
- Java 21 or newer
- Fabric Loader, Fabric API, and Fabric Language Kotlin
- YetAnotherConfigLib 3.8.2 or newer
- Mod Menu integration for access to the settings screen

## Project information

- Current mod version: 1.1.0
- License: MIT
- Source code: [GitHub](https://github.com/hunggisagoner/PresenceCraft)
- Third-party acknowledgements and notices: [CREDITS.md](CREDITS.md)

PresenceCraft is not affiliated with Mojang, Microsoft, or Discord.
