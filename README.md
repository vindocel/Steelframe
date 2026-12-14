<picture>
  <source media="(prefers-color-scheme: dark)" srcset="src/main/resources/logo.png">
  <img alt="Steelframe Lib" src="src/main/resources/icon.png">
</picture>

# Steelframe Lib

A UI library for NeoForge mods on **Minecraft 26.1.2 and 26.3**. Build screens with reusable widgets, side tabs,
and floating windows. Choose the Steelframe style or a plain, vanilla-like style.

## Install

Use the JAR for your exact Minecraft version when a mod requires Steelframe Lib. Install it on the client and
server. The first release is a beta.

## Build with Steelframe Lib

- [Add the dependency and build your first screen](docs/getting-started.md).
- [Browse the documentation](docs/README.md) for pinnable windows, scrolling lists, charts, config screens,
  guide books, and other components.
- [Migrate an existing screen](docs/migration.md) in stages while keeping your menu and server synchronization.

Run `/steelframe showcase` in game to see the widgets and sample screens. The
[example mod](docs/example-mod.md) demonstrates a server-synced machine, configuration screen, and guide book.

## Styles in game

The same Showcase machine uses the same tabs and floating window in both styles.

| Steelframe | Classic (`Styles.PLAIN`) |
| --- | --- |
| [![Metal-framed sample machine with side tabs and a statistics window](docs/images/paint.png)](docs/images/paint.png) | [![Vanilla-style sample machine with side tabs and a statistics window](docs/images/plain-style.png)](docs/images/plain-style.png) |

See [themes and styles](docs/themes-and-styles.md) for setup.

Licensed under [MIT](LICENSE).
