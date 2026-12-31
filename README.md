<picture>
  <source media="(prefers-color-scheme: dark)" srcset="src/main/resources/logo.png">
  <img alt="Steelframe Lib" src="src/main/resources/icon.png">
</picture>

# Steelframe Lib

A UI library for NeoForge mods on **Minecraft 1.21.1, 26.1.2, 26.3, and 26.4.1**. Describe a screen, and the library handles
drawing, input, layout, sounds and localization: side tabs, floating windows, ready-made widgets, configuration screens
and in-game guide books, in the Steelframe style or a plain, vanilla-like style.

## Install

When a mod requires Steelframe Lib, install the JAR for your exact Minecraft version on both the client and the server.
The library is in **beta**.

| Minecraft | NeoForge | Java |
| --- | --- | --- |
| 1.21.1 | 21.1.264 or later | 21 |
| 26.1.2 | 26.1.2.126 or later | 25 |
| 26.3 | 26.3.0.115 or later | 25 |
| 26.4.1 | 26.4.1.7-beta or later | 25 |

## What it gives a mod

- **Screens** for menus (machines with an inventory) or plain screens, described with `ScreenBuilder`. Panels can size
  themselves to their content.
- **Side tabs** on metal ears, at standard (20×20) or compact (18×18) size. Tabs can open windows, run actions, show a
  live icon, a level badge such as `10x`, a colored ring, hazard stripes or a read-only glass display, or draw their
  own content.
- **Floating windows** the player can drag, stack and pin. A window can have its own side tabs, buttons in its top bar,
  a title that follows the page, and real inventory slots. Windows keep their place while the game runs, and pinned
  windows also keep it across restarts.
- **Recipe viewers:** JEI and REI move their lists clear of tabs and windows, also while a window is dragged. EMI does
  the same on 1.21.1.
- **Widgets** with every state built in (hover, pressed, selected, focused, disabled with a reason): text and icon
  buttons, switches, selectors, cycle buttons, sliders, text fields, segmented gauges, energy and liquid gauges, level
  gauges your mod fills with its own art, a progress arrow, bar charts, paged and scrolling lists, labels that scroll
  when they do not fit, color palettes, color buttons and a color picker.
- **Looks:** the Steelframe style and a plain style that follows resource packs. Light and dark looks, one accent
  color that recolors the whole screen, a split accent, and metals for the frame. Steelframe screens draw through the
  library's own shaders, so dark-mode and recoloring mods leave them alone.
- **Icons:** 126 flat, white pixel-art button icons on 16, 8 and 6-pixel grids. A mod can use its own icons too.
- **Configuration screens** built from your `ModConfigSpec`s, with validation, previews, read-only options and
  options your mod stores itself.
- **Guide books** with the 3D book, opening and page-turn animations, crafting and cooking cards, expandable notes,
  item flow diagrams and a 3D structure viewer. A mod supplies only its content, colors and optionally its own cover
  texture.
- **One API for every version:** ids are `"namespace:path"` strings, drawing goes through `Canvas`, and input arrives as
  plain values, so the same code compiles for 1.21.1, 26.1.2, 26.3 and 26.4.1.

## Build with Steelframe Lib

Mod developers can get the library from the Modrinth Maven, with no login. Add this to your `build.gradle.kts`:

```kotlin
repositories {
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    // v<Steelframe version>+<Minecraft version>
    implementation("maven.modrinth:XFvjc8tt:v0.1.0-beta.8+26.1.2")
}
```

The version is `v`, the Steelframe version, `+`, and the Minecraft version. To target another Minecraft version, change
the part after `+` to `1.21.1`, `26.3` or `26.4.1`. Minecraft 1.21.1 uses Java 21; the others use Java 25.
See [getting started](docs/getting-started.md) for the full setup.

Then describe your screen:

```java
public final class MachineScreen extends SteelframeContainerScreen<MachineMenu> {

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166); // panel size; menu slots are placed in panel coordinates
    }

    @Override
    protected void build(ScreenBuilder screen) {
        screen.theme(() -> Theme.LIGHT.withAccent(0x3A7BD5))  // one color recolors the whole screen
              .home(panel -> panel.add(EnergyGauge.of(menu::energyFraction).size(14, 64), 8, 18))
              .tab(Tab.left(Icons.STATISTICS, Component.translatable("tab.yourmod.stats"))
                      .opens(Window.of("stats", Component.translatable("tab.yourmod.stats"), 150, 60)
                              .pinnable()
                              .content(panel -> panel.paint(c -> c.glass(6, 4, 138, 30)))));
    }
}
```

- [Add the dependency and build your first screen](docs/getting-started.md).
- [Browse the documentation](docs/README.md): screens, tabs and windows, every component, themes and styles, icons,
  painting, configuration screens, guide books, and the differences between versions.
- [Migrate an existing screen](docs/migration.md) in stages while keeping your menu and server synchronization.
- [API changelog](docs/api-changelog.md).

Run `/steelframe showcase` in game, or use the library's button in the mod list, to see every widget in every state,
both styles, the light and dark looks, accent colors, the icon set, and a sample machine with tabs and windows. The
[example mod](docs/example-mod.md) shows a server-synced machine, a configuration screen and a guide book.

## Styles in game

The same Showcase machine with the same tabs and floating window in both styles.

| Steelframe | Classic (`Styles.PLAIN`) |
| --- | --- |
| [![Metal-framed sample machine with side tabs and a statistics window](docs/images/paint.png)](docs/images/paint.png) | [![Vanilla-style sample machine with side tabs and a statistics window](docs/images/plain-style.png)](docs/images/plain-style.png) |

See [themes and styles](docs/themes-and-styles.md) for setup.

Licensed under [MIT](LICENSE).
