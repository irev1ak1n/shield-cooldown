# ShieldStatus

A small client-side Fabric mod that colors your shield by its current state. That is all it does.

| Color | Meaning |
|---|---|
| Green | The shield is ready and can block |
| Yellow | The shield is being raised but can't block yet (the short start-up delay) |
| Red | The shield is disabled and on cooldown |

The color is applied to the shield you hold, in the first-person view and in third person. It is also applied to the shield icon in the hotbar and inventory. The vanilla texture, shape, shading and animations stay as they are. The color changes immediately, with no fading. Main hand and offhand both work.

Only your own shields are affected. Other players' shields look the same as in vanilla.

## Lower shield

In first person the shield rests low at the bottom of the screen, so it takes up much less of your view. When you raise it to block, it moves up a little (still well below the vanilla position, with the normal blocking animation), then drops back down when you let go. This works for the main hand and the offhand, and is on by default. Third-person view, the hotbar and inventory icons, and shield mechanics are not changed.

There are no menus, HUD elements, sounds or settings.

## Requirements

- Minecraft 1.20 to 1.21.11, or 26.3
- Fabric Loader 0.15 or newer
- [Fabric API](https://modrinth.com/mod/fabric-api)
- Java 17 for 1.20 to 1.20.4, Java 21 for 1.20.5 to 1.21.11, Java 25 for 26.3

The mod is client-side only. It works on any server and does not need to be installed on the server.

## Install

1. Install Fabric Loader and Fabric API for your Minecraft version.
2. Put the matching `shieldstatus-<version>+mc<minecraft>.jar` into your `mods` folder.

Each jar is built for exactly one Minecraft version. Use the jar that matches your game.

## Compatibility

<!-- COMPAT_TABLE -->
| Minecraft | Java | Jar | Built | Tested in game |
|---|---|---|---|---|
| 1.20 | 17 | `shieldstatus-1.0.0+mc1.20.jar` | yes | not done |
| 1.20.1 | 17 | `shieldstatus-1.0.0+mc1.20.1.jar` | yes | not done |
| 1.20.2 | 17 | `shieldstatus-1.0.0+mc1.20.2.jar` | yes | not done |
| 1.20.3 | 17 | `shieldstatus-1.0.0+mc1.20.3.jar` | yes | not done |
| 1.20.4 | 17 | `shieldstatus-1.0.0+mc1.20.4.jar` | yes | not done |
| 1.20.5 | 21 | `shieldstatus-1.0.0+mc1.20.5.jar` | yes | not done |
| 1.20.6 | 21 | `shieldstatus-1.0.0+mc1.20.6.jar` | yes | not done |
| 1.21 | 21 | `shieldstatus-1.0.0+mc1.21.jar` | yes | not done |
| 1.21.1 | 21 | `shieldstatus-1.0.0+mc1.21.1.jar` | yes | not done |
| 1.21.2 | 21 | `shieldstatus-1.0.0+mc1.21.2.jar` | yes | not done |
| 1.21.3 | 21 | `shieldstatus-1.0.0+mc1.21.3.jar` | yes | not done |
| 1.21.4 | 21 | `shieldstatus-1.0.0+mc1.21.4.jar` | yes | not done |
| 1.21.5 | 21 | `shieldstatus-1.0.0+mc1.21.5.jar` | yes | not done |
| 1.21.6 | 21 | `shieldstatus-1.0.0+mc1.21.6.jar` | yes | not done |
| 1.21.7 | 21 | `shieldstatus-1.0.0+mc1.21.7.jar` | yes | not done |
| 1.21.8 | 21 | `shieldstatus-1.0.0+mc1.21.8.jar` | yes | not done |
| 1.21.9 | 21 | `shieldstatus-1.0.0+mc1.21.9.jar` | yes | not done |
| 1.21.10 | 21 | `shieldstatus-1.0.0+mc1.21.10.jar` | yes | not done |
| 1.21.11 | 21 | `shieldstatus-1.0.0+mc1.21.11.jar` | yes | not done |
| 26.3 | 25 | `shieldstatus-1.0.0+mc26.3.jar` | yes | not done |
<!-- /COMPAT_TABLE -->






## Known limitations

- The tint is a color multiplier on the vanilla texture, so the result depends on the shield's own colors. Shields with banner patterns are tinted too, but on 1.21.9 and newer the pattern layer keeps its own colors.
- Cooldown is vanilla's own item cooldown, so every shield you carry turns red together.
- On 1.21.6 and newer, shield icons are redrawn every frame so the color can change at once. That costs a little rendering time per visible shield icon.
- Not combined with other mods that replace the shield renderer.

## Building

Needs JDK 25 and Gradle 9.9 or newer. Pick the Minecraft version with `-Pmc`:

```
gradle build -Pmc=1.21.1
```

The jar ends up in `build/libs`. Per-version settings are in `versions.json`.

## License

MIT, see [LICENSE](LICENSE).
