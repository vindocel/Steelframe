# API changelog

Changes to the public API (`steelframe.api`), newest first. Breaking changes come with a major version and a
migration note.

## Unreleased

Additions for screens with richer windows and machine tabs; every signature is the same on Minecraft 1.21.1, 26.1.2
and 26.3, and nothing of 0.1.0-beta.3 changes.

- `Window.tab(Tab)`: side tabs on the window's own ears, moving with it, counted in its area and in the recipe viewers'
  exclusion areas. `Window.titleWhen(Supplier<Component>)`: a title read every frame.
  `Window.headerButton(Button)`: 10×10 buttons in the top bar, left of the pin; the title keeps the room left.
- `Window.slot(Slot, x, y)` (also with a hint `ItemStack` or `Supplier<ItemStack>`): a real slot of the menu inside a
  window of a `SteelframeContainerScreen`, moved with it, hidden while it is closed, drawn in its layer, with clicks,
  Shift clicks, drags and tooltips; windows block the slots under them and the carried item and tooltips stay above
  every window. The library declares an access transformer that makes `Slot.x` and `Slot.y` writable.
- `SteelframeContainerScreen` draws no well for inactive slots or slots held by windows, and keeps clicks on its tab
  ears and windows from counting as clicks outside the screen.
- `Tab.selectedWhen`, `Tab.ring`, `Tab.ringWhen`, `Tab.warningWhen`, `Tab.glass`, `Tab.paintContent` (with
  `Tab.ContentPainter`), on the panel and on windows.
- `ConfigScreen.Builder.choice`, `.string`, `.preview(String, Function<Object, String>, int, int)` and `.previewWhen`.
- `EnergyGauge.horizontal(...)`, `EnergyGauge.horizontal()`, `EnergyGauge.draw`, `EnergyGauge.drawHorizontal`,
  `FluidGauge.draw`.

## 0.1.0-beta.1

First public beta.

### One API for every Minecraft version

The public API now has the same signatures on Minecraft 1.21.1, 26.1.2 and 26.3, so mods write the same Java code for
every version (see [versions](versions.md#write-once-for-every-version)). Everything below is additive; the earlier
signatures keep working.

- Ids as `"namespace:path"` strings: `Guide.builder(String)`, `Guide.Builder#icon(String, int)`, `#book(String)`,
  `#book(String, String)`, `Guide.PageArrows.of(String...)`, `Guide.Chapter#crafting(String)`,
  `#cooking(String, String...)` (a bare path uses the guide's namespace), `Guides.model(String)`, `get(String)`,
  `open(String)`, `GuideBookItem(Properties, String)` and `GuideBookItem.guideId()`,
  `GuideStructure.Builder#formed(String, ...)`, `ConfigScreen.Builder#preview(String, String, int, int)` and
  `#previewFor(String, String, String, int, int)`, `Steelframe.protectTextures(String...)`,
  `Canvas.texture(String, ...)` (whole and region) and `Canvas.sprite(String, ...)`. A malformed id throws
  `IllegalArgumentException`.
- Drawing through `Canvas`: `GuideElement.render(GuideContext, Canvas, ...)`, `GuideContext.fittedText(Canvas, ...)`,
  `GuideContext.itemSlot(Canvas, ...)`, `GuideContext.hoverReference(String)`, `Canvas.item(ItemStack, x, y)`.
- Plain-value input: `Widget.onPointerDown`, `onPointerUp`, `onPointerDrag`, `onKeyDown`, `onKeyUp`, `onCharInput`;
  `WidgetHost.pointerDown`, `pointerUp`, `pointerDrag`, `keyDown`, `keyUp`, `charInput`; `Viewport.PointerPress`,
  `PointerDrag`, `PointerRelease` with `onPointerPress`, `onPointerDragged`, `onPointerRelease`; `KeyInput` for
  modifiers and clipboard shortcuts. The focused widget now also receives key releases (`onKeyUp`).
- Deprecated (still working): `GuideElement.render` and `GuideContext.fittedText`/`itemSlot` with the game's
  graphics type; `Widget.onPress`, `onRelease`, `onDrag`, `onKey`, `onChar` with the game's event types;
  `Viewport.onPress`, `onDrag`, `onRelease` with `Viewport.Press`, `Drag`, `Release`.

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
- `Guide.Builder#book(texture)` inherits Steelframe's 3D book model and animations automatically while applying a
  mod's custom block texture (custom 3D part folders remain opt-in via `book(texture, modelFolder)`).
- `Window.auto`, `Window.autoHeight`, `ScreenBuilder.autoPanel`, `ScreenBuilder.autoPanelHeight`, `Panel.reserve`, and
  `Panel.paint(x, y, width, height, painter)` add automatic content-driven sizing for windows and screens.
- Added Minecraft **1.21.1** (NeoForge 21.1.264, Java 21) target. Its version-specific signatures (`ResourceLocation`,
  `GuiGraphics`, `Viewport.Release`) remain beside the version-neutral API above. GLSL 150 paint
  shaders, BEWLR + retextured `BakedModel` guide book rendering, and EMI exclusion-area compatibility alongside JEI/REI.
