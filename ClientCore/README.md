# ClientCore
A lightweight client-side Fabric utility mod for Minecraft 26.3.

## Features
- Control Center (Right Shift)
- Configurable HUD: FPS, coordinates, biome and armor (F8 toggles the HUD)
- Save and manage local waypoints (F9 saves current position)
- Search and count items in the player's main inventory
- Local settings in config/clientcore.json

All keybinds can be changed under Options → Controls.

## Build
Requires Java 25. From this folder run:
`gradle build`
The JAR is generated in build/libs/.

Install Fabric Loader for Minecraft 26.3 and Fabric API 0.166.2+26.3, then put the JAR in the mods folder.

ClientCore does not automate combat, player movement, or server interactions.
