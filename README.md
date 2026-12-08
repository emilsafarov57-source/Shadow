# Shadow Client

A client-side visual HUD mod for Minecraft Java 1.21.11 (Fabric).

## Visual modules
- FPS counter
- XYZ coordinates
- Facing direction
- Health and armor
- Hunger
- Horizontal movement speed
- Block light level
- Multiplayer ping (when available)
- In-game clock
- Biome name
- Four accent color themes
- HUD visibility toggle

## Controls
- **Right Shift** — show/hide HUD
- **Right Control** — cycle accent color
- Both keybinds can be changed in Minecraft Options → Controls.

## Build
Requires Java 21 and Gradle 8.14 or newer.

```bash
gradle build
```

The installable mod is `build/libs/shadow-1.0.0.jar`. The sources JAR is not needed to play.

## Install
Install Fabric Loader for Minecraft 1.21.11 and Fabric API, then put only `shadow-1.0.0.jar` in the Minecraft `mods` folder.
