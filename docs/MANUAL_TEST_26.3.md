# Manual test checklist: Minecraft 26.3

Jar: `dist/jars/shieldstatus-1.0.0+mc26.3.jar`. Needs Java 25, Fabric Loader 0.15+ and Fabric API for 26.3.

Automated checks already done for 26.3: builds, unit tests of the shared logic, dev-environment client launch with the config screen opened and closed. Nothing below has been checked by hand yet.

## Setup
1. Put the jar and Fabric API in `mods`, start the game, open a creative singleplayer world (cheats on).
2. Run `/give @s shield` and `/give @s diamond_axe`.

## HUD states
- [ ] No shield in hands: HUD hidden (default setting).
- [ ] Shield in main hand: green crosshair brackets, green hotbar slot outline, shield icon.
- [ ] Hold right click: yellow (blocking).
- [ ] Shield in offhand (`F`): highlight moves to the offhand slot.
- [ ] Release: back to green.

## Cooldown
- [ ] Get a second player (or a second client) to hit your blocking shield with an axe: red, countdown starts near 5.0s and runs down smoothly.
- [ ] When it hits 0 the shield goes green again at the same moment you can block again.
- [ ] Enable "Sound when ready" in settings: a chime plays on that moment.
- [ ] Swap the shield away during the cooldown: HUD hides, no chime.

## Durability
- [ ] Durability text shows under the icon (`336/336` for a new shield).
- [ ] Take some hits while blocking: the number drops.
- [ ] `/item replace entity @s weapon.offhand with shield[damage=300]`: text turns red with `!`.
- [ ] Toggle "Durability as %": shows percent.

## Opponent timer (needs a second player)
- [ ] Hit them with an axe while they block: `Name ~5.0s` appears and counts down, then disappears.
- [ ] Hit them with a sword while they block: no timer.
- [ ] Two opponents: both lines appear, shortest first.

## Settings screen
- [ ] Press K: settings open over the live HUD. Change style, colors, scale, opacity, offsets: HUD updates immediately.
- [ ] Reset to defaults works. Close, restart the game: settings persisted.
- [ ] Rebind the key in Controls (category ShieldStatus).
- [ ] GUI scale 1, 2, 3, 4 and auto: HUD and settings screen stay readable and on screen. Try fullscreen and windowed.

## Lifecycle
- [ ] Die and respawn: HUD resets, no stale countdown.
- [ ] Change dimension (nether portal or `/execute in minecraft:the_nether run tp @s 0 100 0`): no stale timers.
- [ ] Leave and rejoin: clean state.
- [ ] Join a server that has no ShieldStatus installed: everything above still works.
- [ ] Check `logs/latest.log`: no ShieldStatus warnings or errors.
