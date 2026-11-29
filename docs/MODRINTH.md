# Modrinth Page Data — Weather Included

## 1. Project Settings & Multi-Version Upload Metadata

- **Mod Name**: `Weather Included`
- **Environments**: Client: `Required` | Server: `Optional` *(works 100% client-side on vanilla servers; server install unlocks live weather transition countdowns)*
- **Categories**: `Utility`, `HUD` *(optional: `Information`)*
- **License**: `MIT`
- **External Links**:
  - **Source**: `https://github.com/DustGalaxy/WeatherIncluded`
  - **Issues**: `https://github.com/DustGalaxy/WeatherIncluded/issues`

### Version Uploads (`1.0.0` — 3 Separate Modrinth Versions)

> Upload **one Modrinth Version per target Minecraft JAR** (never `-sources.jar` or `-dev.jar`). Do **NOT** add `minecraft`, `fabricloader`, or `java` to Dependencies.

1. **Minecraft `26.3`**
   - **Primary File**: `versions/26.3/build/libs/weather_included-1.0.0+26.3.jar`
   - **Channel**: `Release`
   - **Version Number**: `1.0.0+26.3`
   - **Mod Loaders**: `Fabric`
   - **Game Versions**: `26.3`
   - **Dependencies**: `Fabric API` -> **Required**, `Mod Menu` -> **Optional**

2. **Minecraft `1.21.11`**
   - **Primary File**: `versions/1.21.11/build/libs/weather_included-1.0.0+1.21.11.jar`
   - **Channel**: `Release`
   - **Version Number**: `1.0.0+1.21.11`
   - **Mod Loaders**: `Fabric`
   - **Game Versions**: `1.21.11`
   - **Dependencies**: `Fabric API` -> **Required**, `Mod Menu` -> **Optional**

3. **Minecraft `1.21.1`**
   - **Primary File**: `versions/1.21.1/build/libs/weather_included-1.0.0+1.21.1.jar`
   - **Channel**: `Release`
   - **Version Number**: `1.0.0+1.21.1`
   - **Mod Loaders**: `Fabric`
   - **Game Versions**: `1.21.1`
   - **Dependencies**: `Fabric API` -> **Required**, `Mod Menu` -> **Optional**

---

## 2. Summary (131 chars)

```text
Track weather forecasts, 65 biome icons, moon phases, and phantom timers with a customizable drag-and-drop HUD and split dashboard.
```

---

## 3. Project Description (Copy-Paste to Modrinth)

````markdown
<p align="center">
  <img src="https://raw.githubusercontent.com/DustGalaxy/WeatherIncluded/main/docs/banner.png" alt="Weather Included" width="760">
</p>

**Weather Included** adds a modular weather & survival HUD widget and an interactive Atmospheric Split dashboard with **65 pixel-art biome icons**, **8 moon phases**, phantom timer tracking, a drag-and-drop HUD layout editor, and **7 built-in UI themes**.

> **Vanilla Server Friendly**: Works **100% client-side** on vanilla and multiplayer servers (local weather, biome detection, moon phases, clock, and synced phantom rest timer). Installing **Weather Included** on a server (or playing singleplayer) unlocks live weather transition countdowns like `Rain in 4m 20s`.

Press **`H`** (rebindable in Controls), run **`/weatherhud`**, or open **Mod Menu → Weather Included** to open the dashboard and HUD editor.

---

## Features

### 5 HUD Presets + Drag-and-Drop HUD Editor
- **Instant Presets** — Switch between **Forecast Chips**, **Compact Badge**, **Hybrid Pill**, **Overlap Icon**, and **Detailed Card**, or build your own **Custom** layout.
- **Reorderable Modules** — Reorder and style **Weather**, **World Day**, **Moon / Bed / Phantoms**, **Clock**, and **Biome** modules independently.
- **Live Positioning & Appearance** — Drag the live HUD preview anywhere on screen with automatic edge snapping, scale (`0.5×–2.0×`), opacity, frameless mode, and auto-hide in `F3` Debug or Nether/End.

### Atmospheric Split Weather Dashboard
- **Dynamic Sky Card** — Adaptive sky gradient hero card showing current biome, world day, condition, time, sleep status, and moon phase.
- **6-Step Forecast Strip & Chart** — Visual timeline of upcoming weather transitions when forecast link is active (singleplayer or servers running Weather Included).
- **Day & Night Sun/Moon Arc** — Smooth 24-hour sun and moon progression curve.
- **Phantom Countdown Bar** — Tracks actual time since your last rest with status warnings (`Phantoms in 59m`, `Phantoms soon`, `Phantoms active!`).
- **8-Day Lunar Cycle** — Full 8-day moon phase strip with slime chunk spawn rate percentage.

### 65 Biome Icons + Modded Biome Support
- **Every Vanilla Biome** — Outlined `16×16` pixel-art sprites for all 65 Overworld, Nether, Cave, Ocean, Mountain, and End biomes (including Pale Garden).
- **Modded Biome Fallback** — Smart biome name, dimension, and climate matching so modded biomes automatically get fitting icons.
- **4 HUD Biome Styles** — Choose **Icon + Name**, **Icon Only**, **Name Only**, or **Hidden**.

### Customization & Localization
- **7 Built-In UI Themes** — Switch anytime between **Dark Slate**, **Obsidian**, **Light Paper**, **Vanilla MC**, **Classic MC**, **Forest Emerald**, and **Amethyst Dusk** (saved automatically).
- **Languages** — Full **English** and **Russian** translations included.

---

## Compatibility & Requirements
- **Client**: Required | **Server**: Optional (unlocks live weather forecast countdowns in multiplayer).
- Available for **Minecraft `1.21.1`**, **`1.21.11`**, and **`26.3`** on **Fabric** (`0.18.0+`).
- Requires **Fabric API** (*Mod Menu* is optional).

---

## Credits
- Promotional icon and 3D render textures use the **[Trailers Vision](https://modrinth.com/resourcepack/trailers-vision)** resource pack by **DiamondIsntHere** & **Roxtro**, licensed under **[CC-BY-4.0](https://creativecommons.org/licenses/by/4.0/)**.
````

---

## 4. Latest Release Changelog (`1.0.0` — All MC Targets)

```markdown
**Initial release of Weather Included!**

Press **`H`**, run **`/weatherhud`**, or open **Mod Menu** to customize the live HUD widget and inspect upcoming weather forecasts, lunar cycles, and phantom timers.

### Highlights
- **Modular HUD Widget & 5 Presets**: Choose **Forecast Chips**, **Compact Badge**, **Hybrid Pill**, **Overlap Icon**, or **Detailed Card**, or customize everything in the drag-and-drop **HUD Editor** (reorderable modules, Stacked / Single Row / Split Icon layouts, scale `0.5×–2.0×`, opacity, frameless mode, and auto-hide in `F3` or Nether/End).
- **Atmospheric Split Dashboard**: Dynamic sky-gradient hero card, 6-step Forecast strip & curve chart, Day & Night sun/moon arc, Phantom Spawn countdown bar, and 8-day Lunar Cycle slime chart.
- **65 Vanilla Biome Icons + Modded Fallback**: Outlined `16×16` pixel-art sprites for every vanilla biome (including Pale Garden) with smart matching for modded biomes and 4 HUD biome display styles.
- **Custom Weather & Survival Icons**: Outlined sprites across both dark and light themes for sun, all 8 moon phases, rain/snow/thunder/dry-storm, Nether/End, sleeping bed, eye-colored phantom status, pocket-watch clock, and world-day calendar.
- **7 Built-In UI Themes**: Live-switchable **Dark Slate**, **Obsidian**, **Light Paper**, **Vanilla MC**, **Classic MC**, **Forest Emerald**, and **Amethyst Dusk** themes saved automatically between sessions.

### Compatibility & Languages
- Built for **Fabric** on **Minecraft `1.21.1`**, **`1.21.11`**, and **`26.3`** (requires **Fabric API**; **Mod Menu** optional).
- Works 100% client-side on vanilla servers; optional server install unlocks live weather transition countdowns.
- Full **English** and **Russian** translations included.
```

---

## 5. Gallery Screenshots & Captions (`docs/screenshots/`)

1. **`docs/screenshots/04-dashboard-dark-slate.png`** *(Featured)*
   - **Title**: `Atmospheric Split Weather Dashboard`
   - **Caption**: `Inspect biome, 6-step weather forecast chart, Day & Night arc, Phantom rest countdown, and 8-day Lunar Cycle (Dark Slate theme).`

2. **`docs/screenshots/01-hud-forecast-chips.png`**
   - **Title**: `Forecast Chips HUD Preset`
   - **Caption**: `Compact top-left HUD widget showing world day, moon phase, sleep & phantom icons, and upcoming weather forecast chips.`

3. **`docs/screenshots/02-hud-compact-badge.png`**
   - **Title**: `Compact Badge HUD with Live Countdown`
   - **Caption**: `Minimalist Compact Badge preset with live weather transition timer and survival status icons.`

4. **`docs/screenshots/03-hud-hybrid-pill-light.png`**
   - **Title**: `Hybrid Pill HUD on Light Paper Theme`
   - **Caption**: `Clean horizontal Hybrid Pill layout with dark-outlined icons for sharp contrast on Light Paper.`

5. **`docs/screenshots/05-dashboard-classic-mc.png`**
   - **Title**: `Classic MC Light Theme Dashboard`
   - **Caption**: `Switch the entire Weather Dashboard and HUD to the classic vanilla-grey light theme anytime.`

6. **`docs/screenshots/06-hud-editor-parts.png`**
   - **Title**: `Reorderable HUD Modules & Styles`
   - **Caption**: `Reorder World Day, Status Icons, Weather, Clock, and Biome modules and choose individual styles for every part.`

7. **`docs/screenshots/07-hud-editor-presets-light.png`**
   - **Title**: `Drag-and-Drop HUD Presets & Appearance`
   - **Caption**: `Pick presets, switch layout flows, toggle frameless mode, adjust opacity & scale, or drag the live HUD anywhere on screen.`
