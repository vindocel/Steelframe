# API changelog

Changes to the public API (`steelframe.api`), newest first. Breaking changes come with a major version and a
migration note.

## 0.1.0-beta.1

First public beta.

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
- `ConfigScreen.Builder` adds per-key validators, custom side-aware saves, effective values, live option locks,
  localized previews and catch-all tabs. `Guide.PageArrows` supplies custom navigation textures.
- `Window.sizeWhen`, `Window.refreshWhen` and `Panel.reuse` let open windows change layout while retaining
  stateful controls. `Notice` provides temporary warnings in a panel.
- `Tab` supports individual ears, live icons, secondary clicks and availability. Split themes reach the home
  and window widgets, including list actions.
- `BarChart`, `Viewport`, `Button.armWithShift`, `Widget.visibleWhen` and list `rowButtons` support live controls.
- Controls and the color picker use the game's mouse button constants on both supported versions.
- Container panels can provide positional offsets. `Window.opensAt` and `opensAtTop` set initial window placement.
- `BarChart.scaleLabel` customizes the line under the legend. `Field.masked` masks its displayed value.
- `ConfigScreen.Builder.listValidator` validates list drafts. `PagedList` supports row spacing, variable extra
  height, and a separate right-click action.
- `Canvas` accepts formatted and shadowed text. `Materials.requestGeneration` accepts live conditions.
  `WindowPinning` exposes the shared pin store for screens with their own window host.
- `Guide.Builder#book(Identifier)` inherits Steelframe's 3D book model and animations automatically while applying a
  mod's custom block texture (custom 3D part folders remain opt-in via `book(texture, modelFolder)`).
- `Window.auto`, `Window.autoHeight`, `ScreenBuilder.autoPanel`, `ScreenBuilder.autoPanelHeight`, `Panel.reserve`, and
  `Panel.paint(x, y, width, height, painter)` add automatic content-driven sizing for windows and screens.
