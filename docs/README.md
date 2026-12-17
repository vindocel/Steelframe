# Steelframe Lib documentation

1. [Getting started](getting-started.md): add the library and build a first screen.
2. [Screens, tabs and windows](screens.md): the screen builder, panels, side tabs, floating windows, recipe viewers,
   keyboard.
3. [Components](components.md): every component, its states and options.
4. [Themes and styles](themes-and-styles.md): light and dark, accent, split accent, metals, status colors, the
   Steelframe and plain styles, writing your own style.
5. [Icons](icons.md): the library icon set and your own icons.
6. [Painting and custom components](painting.md): the `Canvas`, custom widgets, protected textures.
7. [Migrating a hand-written screen](migration.md).
8. [Versions](versions.md): differences between Minecraft 1.21.1, 26.1.2 and 26.3.
9. [Configuration screen](config-screen.md): the configuration screen built from your config specs.
10. [Guide books](guide.md): the guide book builder and the book item.
11. [Shared materials](materials.md): the Dimensional Flux Shard and its ores, inert until a mod asks for them.
12. [The example mod](example-mod.md): a machine block with a menu synced with the server, built on the library.
13. [API changelog](api-changelog.md).
14. [Store description](store-description.md): the text of the CurseForge and Modrinth pages.

All the library's documentation lives here, in the repository; the library has no in-game guide book.

Use `steelframe.api` for integration. Pin the beta version you test. Code in `steelframe.impl` is internal.

**Try it in game:** `/steelframe showcase` (or the button of Steelframe Lib in the mod list) opens the Showcase: every
component in every state, the paint layer, both styles, light and dark looks, accent colors, and a sample machine
with tabs and windows.
