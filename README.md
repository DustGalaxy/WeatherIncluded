<p align="center">
  <img src="docs/banner.png" alt="Weather Included" width="760">
</p>

# Weather Included

Modular Minecraft Fabric mod (**`1.21.1`**, **`1.21.11`**, **`26.3`**) adding a customizable weather & survival HUD widget and an Atmospheric Split dashboard with **65 custom pixel-art biome icons**, **8 moon phases**, phantom timer tracking, drag-and-drop HUD layout editing, **7 INCLUDED themes**, and optional server forecast sync.

> **Vanilla Server Friendly**: Works completely **client-side** on vanilla and multiplayer servers (real-time local weather, biome detection, moon phase, clock, and synced phantom rest timer). Installing `Weather Included` on a server (or playing singleplayer) unlocks live weather transition countdowns (`Rain in 4m 20s`).

## Gallery

| Atmospheric Dashboard (Dark Slate) | Modular HUD Chips | Light Paper Capsule HUD | Drag & Drop HUD Editor |
| :---: | :---: | :---: | :---: |
| ![Dashboard](docs/screenshots/04-dashboard-dark-slate.png) | ![Forecast Chips HUD](docs/screenshots/01-hud-forecast-chips.png) | ![Hybrid Pill Light HUD](docs/screenshots/03-hud-hybrid-pill-light.png) | ![HUD Editor](docs/screenshots/06-hud-editor-parts.png) |

## Features

- **5 Preset HUD Modes + Custom Reorderable Builder**: Switch instantly between `Forecast Chips`, `Compact Badge`, `Hybrid Pill`, `Overlap Icon`, and `Detailed Card`, or reorder modules freely (`Weather`, `World Day`, `Moon / Bed / Phantoms`, `Clock`, `Biome`) with per-part visual styles, drag-and-drop positioning, edge snapping, scale (`0.5×–2.0×`), opacity, and frameless mode.
- **Atmospheric Split Weather Dashboard (`H` / `/weatherhud`)**:
  - Dynamic sky-gradient hero card reflecting clear day/night, rain, snow, storm, Nether, or End.
  - **6-step Forecast Chart** (when server forecast is available in singleplayer or on servers running `Weather Included`).
  - **Day & Night Sun/Moon Arc**, **Phantom Spawn Countdown Gauge** (`TIME_SINCE_REST`), and **8-Day Lunar Cycle** with slime spawn chance.
- **65 Biome Pixel-Art Icons + Modded Biome Fallback**: Every vanilla Overworld, Nether, Cave, Ocean, Mountain, and End biome (including `Pale Garden`) has its own outlined `16×16` pixel-art sprite, plus smart ID/dimension/climate matching for modded biomes and 4 HUD biome modes (`Icon + Name`, `Icon Only`, `Name Only`, `Hidden`).
- **7 Unified INCLUDED UI Themes**: `Dark Slate`, `Obsidian`, `Light Paper`, `Vanilla MC`, `Classic MC`, `Forest Emerald`, and `Amethyst Dusk`.
- **Full Localization & Config**: Full English (`en_us`) and Russian (`ru_ru`) translations persisted in `config/weather_included.json`.

## Controls

- Press **`H`** (rebindable in Key Binds), run **`/weatherhud`**, or open **Mod Menu → Weather Included**.
- Drag the live HUD preview directly inside **HUD Editor** to position it anywhere on screen.

## Requirements

- **Minecraft**: `1.21.1`, `1.21.11`, or `26.3`
- **Fabric Loader**: `>= 0.18.0`
- **Fabric API**
- **Java**: `>= 21` (for `1.21.1` / `1.21.11`) or `>= 25` (for `26.3`)
- *Optional*: Mod Menu

## Build & Test

```powershell
.\gradlew.bat chiseledTest chiseledBuild
```

Built JARs are written to `versions/<mc_version>/build/libs/weather_included-<mod_version>+<mc_version>.jar`.

## Credits

- Promotional icon and 3D render textures use the **[Trailers Vision](https://modrinth.com/resourcepack/trailers-vision)** resource pack by **DiamondIsntHere** & **Roxtro**, licensed under [CC-BY-4.0](https://creativecommons.org/licenses/by/4.0/).

## License

[MIT](LICENSE)
