# ShieldStatus

A small client-side Fabric mod that shows your shield status, cooldown and durability on the HUD.

- **Green**: shield equipped and ready.
- **Yellow**: you are blocking.
- **Red**: shield disabled, with a countdown taken from the game's own item cooldown.
- **Hidden**: no shield equipped (configurable).

It works with the shield in the main hand or the offhand, needs nothing on the server, sends no packets and has no telemetry.

## Features

- Crosshair indicator and hotbar / offhand slot highlight
- Three styles: minimal colored dot, cooldown progress bar, colored shield icon with countdown
- Shield durability as numbers (`36/336`) or percent, with a configurable low-durability warning
- Estimated shield cooldown of opponents you disable (marked with `~`, shown for up to 3 opponents)
- Optional sound when your shield is ready again
- In-game settings screen (default key: **K**, rebindable in Controls) with colors, position, scale, opacity, every component toggle and reset to defaults
- Settings are saved to `config/shieldstatus.properties`

The opponent timer is an estimate. It starts only when you hit a player and the game then announces that their shield was disabled. The length is a setting (default 5 s, the vanilla axe value) because the client cannot see enchantment-based changes to it.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for your Minecraft version.
2. Install [Fabric API](https://modrinth.com/mod/fabric-api).
3. Put the `shieldstatus-<version>+mc<minecraft version>.jar` that matches your game into your `mods` folder.

Client only. Do not install it on a server.

## Compatibility

Each Minecraft version has its own jar. Java requirements: 17 for 1.20 - 1.20.4, 21 for 1.20.5 - 1.21.11, 25 for 26.3.

<!-- COMPAT_TABLE -->

## Known limitations

- Opponent cooldowns are estimates and use the configured duration, not the real one.
- Opponents are only tracked while their entity is loaded on your client.
- The settings screen uses the vanilla screen background of each version, so it may look dimmed or blurred on newer versions.
- Mod Menu integration is not included; use the keybinding.
- The countdown starts counting from the first tick the client sees the cooldown, so it can lag the server by a tick.

## Building

Requires JDK 25 to run Gradle 9.9+. Pick the Minecraft version with a property:

```
gradle build -Pmc=1.21.1
```

The version table is in `versions.json`; the shared logic and its unit tests are in `core/`.

## License

MIT, see [LICENSE](LICENSE).
