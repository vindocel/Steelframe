# Steelframe Lib

A screen library for NeoForge mods (Minecraft 26.1.2 and 26.3). Describe a screen — its panel, side tabs, floating
windows and components — and the library draws it, handles the mouse and keyboard, keeps recipe viewers out of the
way and follows the player's light or dark look and your accent color. Use the Steelframe look or a plain,
vanilla-like one.

![Components in the Steelframe style](docs/images/widgets-light.png)

- Ready components with every state built in: hover, pressed, active, keyboard focus, disabled with its reason.
- Side tabs on metal ears that open movable windows; several windows at once; positions kept; JEI and REI keep
  their lists clear of tabs and windows, even while a window is dragged.
- One accent color recolors the whole screen; light and dark looks; protection from recoloring mods and resource
  packs for the Steelframe look.
- A configuration screen built from your config specs, and a guide book builder with its 3D book item.
- In game samples of everything: run `/steelframe showcase` or press the library's button in the mod list; an
  example mod in `src/example` shows a real machine, its config screen and its guide.

Read the [documentation](docs/README.md) to get started.

Steelframe Lib is released under the [MIT license](LICENSE).
