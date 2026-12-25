# Store description

The text of the Steelframe Lib pages on CurseForge and Modrinth. Keep it in step with the library. When a release adds
something players or mod authors will notice, update it here and copy it to both stores. Both stores accept the
Markdown below as is.

## Summary

Paste into the summary field of each store (under 250 characters, within both stores' limits):

```text
A NeoForge UI library for mod screens: side tabs, movable and pinnable windows, ready-made widgets, configuration screens and 3D guide books, in a steel-framed or vanilla-like style.
```

## Description

Paste everything below the line into the description field of each store.

---

# Steelframe Lib

**Steelframe Lib** is a library that helps NeoForge mods build their screens. On its own it adds nothing to your
world. Install it when a mod you play requires it.

## For players

- Install the JAR for your exact Minecraft version on **both the client and the server**.
- Supports **Minecraft 1.21.1** (Java 21) and **Minecraft 26.1.2, 26.3 and 26.4.1** (Java 25), on NeoForge.
- Mods built on it get screens with side tabs, windows you can drag and pin, and JEI and REI lists that move out of
  the way of those windows. On 1.21.1, EMI does the same.
- Their screens keep their intended look with dark-mode and recoloring mods installed.
- Type `/steelframe showcase` in game to try every component.

This is a **beta**. Please report problems on the issue tracker linked below.

## For mod developers

Describe a screen in a few lines, and the library handles drawing, input, layout, sounds and localization.

- **Screens and side tabs:** screens for menus or plain screens, panels that can size themselves to their content,
  and tabs at standard (20×20) or compact (18×18) size. Tabs open windows, run actions, show live icons, level
  badges such as `10x`, colored rings, hazard stripes or read-only glass displays, or draw their own content.
- **Floating windows:** windows can be dragged, stacked and pinned, and they keep their place while the game runs.
  Pinned windows also keep it across restarts. A window can have its own side tabs, buttons in its top bar, a title
  that follows the page, and real inventory slots.
- **Widgets with every state built in:** buttons, switches, selectors, cycle buttons, sliders, text fields, gauges,
  energy and liquid gauges, level gauges with a mod's own art, a progress arrow, bar charts, paged and scrolling lists,
  color palettes and a color picker. Each widget has hover, pressed, selected, focused and disabled states, with
  tooltips and click sounds.
- **Looks:** the Steelframe style or a plain, vanilla-like style that follows resource packs. Screens come in light and
  dark looks, one accent color recolors the whole screen, and a metal frame can keep its color in the dark look.
- **126 button icons** in flat pixel art, and support for your own icons.
- **Configuration screens** built from your config specs, with validation, previews and read-only options.
- **Guide books** with a 3D book and page-turn animations, crafting and cooking cards, expandable notes, item flow
  diagrams and a 3D structure viewer.
- **One API for every version:** the same code compiles for Minecraft 1.21.1, 26.1.2 and 26.3.

Released under the MIT license.

[Documentation](https://github.com/vindocel/Steelframe/tree/production/docs) ·
[Source code](https://github.com/vindocel/Steelframe) ·
[Report an issue](https://github.com/vindocel/Steelframe/issues)
