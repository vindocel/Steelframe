# API changelog

Changes to the public API (`steelframe.api`), newest first. Breaking changes come with a major version and a
migration note.

## 0.1.0 (unreleased)

First version.

- `Steelframe`: mod id, `id`, `protectTextures`, `protectScreens`.
- `theme`: `Theme`, `Accent`, `Metal`, `StatusColor`.
- `paint`: `Canvas`.
- `style`: `Style`, `Styles.STEELFRAME`, `Styles.PLAIN`, `Metrics`.
- `widget`: `Widget`, `WidgetHost`, `WidgetState`, `Button`, `Toggle`, `Selector`, `Cycle`, `Slider`, `Field`,
  `Gauge`, `EnergyGauge`, `FluidGauge`, `ColorSwatches`, `ColorButton`, `Label`, `PagedList`, `ScrollingList`.
- `config`: `ConfigScreen`.
- `guide`: `Guide`, `Guides`, `GuidePalette`, `GuideElement`, `GuideContext`, `GuideSpread`, `GuideStructure`, `GuideBookItem`.
  `Guide.Chapter` also provides expandable notes, synced cooking cards and item flow diagrams.
- `material`: `Materials` (the Dimensional Flux Shard and its ores, inert until requested).
- `bind`: `Bind`.
- `icon`: `Icon`, `Icons`, including compact `PIN_SMALL` and `PINNED_SMALL` variants for title bars.
- `screen`: `SteelframeContainerScreen`, `SteelframeScreen`, `ScreenBuilder`, `Panel`, `Window`, `Tab`,
  `SteelframeAreas`, `ColorPicker`.
  `Window.pinnable()` and `ScreenBuilder.window(window)` support reopening pinned windows at their saved positions.
