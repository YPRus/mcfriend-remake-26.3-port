# Borya — McFriend Remake 1.5.17 for Minecraft 26.3 (Fabric)

[![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3-5E8C31?logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Loader-Fabric-DB3E2A)](https://fabricmc.net/)
[![Beta release](https://img.shields.io/badge/Release-Beta_1-8A63D2)](https://github.com/YPRus/mcfriend-remake-26.3-port/releases/tag/v1.5.17-26.3-beta.1)

[![Download the beta](https://img.shields.io/badge/Download-Borya_mod-2EA44F?style=for-the-badge)](https://github.com/YPRus/mcfriend-remake-26.3-port/releases/tag/v1.5.17-26.3-beta.1)

**Unofficial community port.** This Fabric port adapts McFriend Remake 1.5.17 for Minecraft 26.3. Borya is a companion who follows his owner, interacts with the world, and develops combat, mining, and building skills. Built-in dialogue is included; remote AI replies are optional. The original mod was created by DoNila. This is not an official release by DoNila or Serj-Kir.

**Upstream project:** [Serj-Kir/mcfriend-remake](https://github.com/Serj-Kir/mcfriend-remake), release **v1.5.17**.

[Русская версия](README.ru.md)

## Compatibility

- Minecraft 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API 0.169.0+26.3 or newer
- Java 25 or newer

## Installation

1. Install Minecraft 26.3 with Fabric Loader and Fabric API.
2. [Download the beta JAR](https://github.com/YPRus/mcfriend-remake-26.3-port/releases/tag/v1.5.17-26.3-beta.1).
3. Put the JAR in the instance's `mods` folder. Remove older McFriend/Borya JARs to avoid loading duplicates.
4. Launch the game.

## Controls

- **H** — view through Borya with the full-screen vanilla camera.
- **K** — skills.
- **R** — interaction wheel.
- **B** — mark a location.

Some interactions use right-click or Shift + right-click on Borya. Available actions may depend on the open screen.

## Multiplayer and testing

The mod has been manually tested in single-player, in a two-player session, and with a limited number of modpack configurations. Multiplayer is experimental, and compatibility with other mods has not been extensively tested.

## Optional AI dialogue

Remote AI replies are optional. Configure `MCFRIEND_LLM_URL` and `MCFRIEND_API_KEY` in the Minecraft process environment to use a provider. No API credential is included in the mod; built-in dialogue works without one.

## Known limitations

- The camera uses vanilla rendering and requires Borya to be within the server's normal entity-tracking distance. It does not request remote chunks or entities.
- The camera occupies the full screen; the original off-screen camera window is not part of this port.
- Modpack compatibility is based on limited testing. Rendering, optimization, or entity-management mods may affect behavior.
- Remote AI replies require a provider endpoint and a key supplied by the player.

## Build from source

Requirements: Git, Java 25, and internet access for the Gradle wrapper and dependencies.

Windows:

    .\gradlew.bat --no-daemon compileJava jar

macOS/Linux:

    ./gradlew --no-daemon compileJava jar

The JAR is written to `build/libs/mcfriend-1.5.17.jar`.

## Bug reports

Open an [issue](https://github.com/YPRus/mcfriend-remake-26.3-port/issues) with the Minecraft, Java, Fabric Loader, Fabric API, and mod versions; steps to reproduce; whether it happens in single-player or multiplayer; and a relevant log excerpt plus mod list. Remove access tokens, server addresses, player names/UUIDs, and private chat before attaching logs. Do not attach world saves unless requested and sanitized.

## Credits and permissions

- **DoNila** — creator of the original Borya / McFriend mod.
- **Serj-Kir** — author of McFriend Remake 1.5.17 and the upstream project.
- **Upstream contributors** — see the [original repository](https://github.com/Serj-Kir/mcfriend-remake).
- Fabric and Minecraft — platform and game APIs.

This repository preserves the original [LICENSE](LICENSE) and [author permission document](docs/AUTHOR_PERMISSION.md). Read both before redistribution. The port is unofficial and must not be sold or monetized. This README does not grant a different license.
