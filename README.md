# Borya Minecraft 26.3 — McFriend Remake 26.3 Fabric Port

[![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3-5E8C31?logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Loader-Fabric-DB3E2A)](https://fabricmc.net/)
[![Beta](https://img.shields.io/badge/Release-Beta_1-8A63D2)](https://github.com/YPRus/mcfriend-remake-26.3-port/releases/tag/v1.5.17-26.3-beta.1)

[![Download Borya mod](https://img.shields.io/badge/Download-Borya_mod-2EA44F?style=for-the-badge)](https://github.com/YPRus/mcfriend-remake-26.3-port/releases/tag/v1.5.17-26.3-beta.1)

**Unofficial community port.** Borya is the McFriend Remake 1.5.17 port for Minecraft 26.3 using Fabric. This **Minecraft AI companion mod** is also a **Minecraft companion NPC mod**: Borya follows his owner, interacts with the world, and speaks using built-in dialogue. Remote AI replies are optional and require configuration supplied by the player. The original Borya mod was created by DoNila; this beta is not an official release by DoNila or Serj-Kir.

**Upstream project:** [Serj-Kir/mcfriend-remake](https://github.com/Serj-Kir/mcfriend-remake) — based on upstream release **v1.5.17**.

**Borya mod download:** [Get the Minecraft 26.3 Fabric beta](https://github.com/YPRus/mcfriend-remake-26.3-port/releases/tag/v1.5.17-26.3-beta.1).

Русская версия: [README.ru.md](README.ru.md)

## Compatibility

- Minecraft 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API 0.169.0+26.3 or newer
- Java 25 or newer

## What it adds

Borya is a companion who can follow his owner, speak Russian or English, interact with the world, and progress through combat, mining, and building skills. The port includes the companion, inventory and skill interfaces, dialogue, and the supported gameplay systems from McFriend Remake 1.5.17.

## Installation

1. Install Minecraft 26.3 with Fabric Loader and Fabric API.
2. Download the beta JAR from the project’s Releases page.
3. Put the JAR in the instance’s mods folder. Remove older McFriend/Borya JARs first to avoid loading duplicates.
4. Launch the game and use the in-game controls below.

## Controls

- **H** — view through Borya using the replacement full-screen vanilla camera.
- **K** — skills.
- **R** — interaction wheel.
- **B** — mark a location.

Some interactions also use right-click or Shift + right-click on Borya. The in-game prompts and controls may vary with the active screen.

## Multiplayer and testing

Manual testing has been reported in single-player, a modpack, and a two-player session. Multiplayer remains experimental; use backups and expect compatibility issues. Modpack testing has covered only a limited set of configurations.

## AI dialogue

No provider endpoint or API credential is bundled. To use remote AI-generated replies, configure MCFRIEND_LLM_URL and MCFRIEND_API_KEY in the Minecraft process environment. Built-in dialogue does not require a provider key.

## Known limitations

- The replacement camera uses vanilla rendering and requires Borya to be tracked by the client. It cannot show a companion beyond the server’s normal entity-tracking distance and does not request remote chunks.
- The camera is full-screen; the previous offscreen camera window is not part of this port.
- Compatibility with other mods has received limited testing. Rendering, entity-management, and optimization mods may affect behavior.
- Remote AI replies require a provider endpoint and a key supplied by the player; no credential ships with this beta.
- This beta has not been tested across every world, server setup, or mod combination.

## Build from source

Requirements: Git, Java 25, and internet access for the Gradle wrapper and dependencies. The build uses only the checked-out source, Git, and the Gradle wrapper.

From the repository root:

    .\gradlew.bat build

On macOS/Linux:

    ./gradlew build

The Fabric JAR is written to build/libs/. The build uses the Gradle wrapper and the Minecraft/Fabric versions declared in build.gradle.

## Bug reports

Open an issue in the [port repository](https://github.com/YPRus/mcfriend-remake-26.3-port/issues) and include:

- Minecraft, Java, Fabric Loader, Fabric API, and mod versions.
- A concise reproduction and whether the issue occurs in single-player or multiplayer.
- The relevant, recent log excerpt and the installed mod list.

Before attaching logs, remove access tokens, server addresses, player names/UUIDs, and unrelated private chat. Do not attach world saves unless specifically requested and sanitized.

## Credits and permissions

- **DoNila** — creator of the original Borya / McFriend mod.
- **Serj-Kir** — author of McFriend Remake 1.5.17 and the upstream source project.
- **Upstream contributors** — see the [original repository](https://github.com/Serj-Kir/mcfriend-remake) and its history.
- Fabric and Minecraft — platform and game APIs.

This repository preserves the original LICENSE and docs/AUTHOR_PERMISSION.md. Read both before redistribution. The port is unofficial and must not be sold or monetized. No different license is granted by this README.
