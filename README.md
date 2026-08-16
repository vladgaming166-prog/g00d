# G00D Client

Premium Fabric **1.21.11** client-side mod with a blue Liquid Glass UI, modular PvP toolkit, and Super Bridging suite for private worlds, LAN, and explicitly permitted testing environments.

## Requirements

- Minecraft **1.21.11**
- Fabric Loader **≥ 0.19.3**
- Fabric API **0.141.6+1.21.11** (or newer for 1.21.11)
- Java **21**

## Build

```bash
./gradlew build
```

Output JAR:

```text
build/libs/g00d-client-1.0.0.jar
```

## Install

1. Install the Fabric Loader for Minecraft 1.21.11.
2. Install Fabric API into your `mods` folder.
3. Copy `g00d-client-1.0.0.jar` into `.minecraft/mods`.
4. Launch Minecraft 1.21.11 with the Fabric profile.
5. Join a world and press **Right Shift** to open the menu.

## Controls

| Key | Action |
| --- | --- |
| Right Shift | Open / close G00D Client menu |
| Per-module keybinds | Configurable in each module card |

The menu does **not** pause the game (`isPauseScreen = false`).

## Architecture

```text
dev.g00d.client
├── G00DClient
├── module/          # Module + managers + combat/movement/render/bridging
├── setting/         # Boolean, Number, Mode, Enum, Keybind, Color
├── config/          # JSON save/load/reset
├── gui/             # Liquid Glass screen, panels, cards, views
├── hud/             # Draggable HUD elements
├── keybind/
├── event/
├── friend/
├── target/
├── notify/
├── mixin/
└── util/
```

## Features

- **PvP God** — combat, movement, and visual/info modules with settings
- **Super Bridging** — bridge styles, timing, placement assist, bridging HUD
- **Liquid Glass UI** — frosted panels, rounded corners, animations
- **Config** — `config/g00d-client/config.json` (modules, keybinds, HUD, theme)
- **HUD** — FPS, CPS, ping, coords, keystrokes, target, armor, potions, modules, bridging
- **Friends** — local friend list with highlight support
- **Notifications** — bottom-right toast stack

## Intended use

Designed for singleplayer, LAN/private testing, and servers where the owner allows these mechanics. This client does **not** include anti-cheat bypasses, detection spoofing, or “undetectable” claims.

## License

MIT — see `LICENSE`.
