# API changelog

Changes to the public API (`steelframe.api`), newest first. Breaking changes come with a major version and a
migration note.

## Unreleased

- Fix: Dark Mode no longer recolors the buttons, switches, selectors, sliders and text fields of `Styles.PLAIN`. The
  plain style now draws its own copies of the game's control sprites, read from the resource packs, so packs still
  restyle them. `Canvas.sprite` still draws from the game's GUI atlas, which such mods rewrite. No signature changes.
- `Style.levelGauge(canvas, x, y, width, height, fraction, horizontal, content)` and `GaugeContent`: the look of a style
  for energy bars, tanks and a mod's own level gauges. The default paints nothing and returns false, so existing styles
  and the Steelframe look do not change.
- Behavior: with `Styles.PLAIN`, `EnergyGauge` and `FluidGauge` are sunken slots with level marks, at the same sizes.
- `LevelGauge`: the tank of `FluidGauge` with a `GaugeContent` your mod paints, complete in every style.
  `LevelGauge.of(fraction, content)` with `flat(content)`, `marks(boolean)` and `background(boolean)`, and the static
  `LevelGauge.draw(canvas, x, y, width, fraction, content)` and `draw(canvas, x, y, width, fraction, marks, background,
  content, flat)`.
- `ProgressArrow`: a 24×18 arrow that fills from the left. `ProgressArrow.of(fraction)` with `onClick(action)`, the
  static `ProgressArrow.draw(canvas, x, y, fraction)`, `Style.progressArrow(canvas, x, y, fraction, state)` (a default
  method) and `Metrics.PROGRESS_ARROW_WIDTH` and `PROGRESS_ARROW_HEIGHT`.
- `Theme.withFixedMetal(boolean)` and `Theme.fixedMetal()`: in the dark look, the metal band and the side-tab ears of a
  screen and its windows keep the exact colors of the `Metal` instead of darkening with the panel. Off by default, and
  nothing changes without it. `Theme` gained a fifth record component; the constructor `new Theme(dark, accent, split,
  metal)` stays, with the option off. Only code that takes a `Theme` apart with a record pattern has to add it.
- 3D structures in guides show working machines. `GuideStructure.Builder`: `walls(part, glassPart, glass)`,
  `wallChoice(GuideWalls)`, `shell(parts...)`, `arms(x, y, z, length, state, part)`, `rotor(axis, x, y, z, rpm,
  parts...)` (or a predicate), `liquid(fluid, x0, y0, z0, x1, y1, z1)`, `mark(x, y, z, argb)`, `look(Look)` and
  `id(String)`, with the matching accessors on `GuideStructure` and the `View`, `Look`, `Walls`, `Rotor`, `Liquid` and
  `Mark` types. `GuideWalls` holds which wall blocks are glass and tells the mod when it changes. `count(part)` follows
  it. `Guide.Chapter.structure(structure, height)`, `Guides.structureViewer(structure, height)` and
  `Guides.structureParts(structure)`. `GuideElement.scroll(...)` (a default method that does nothing) receives the wheel.
- `Guides.highlightPart(structure, part)`: shows one part in the viewer from a list the mod draws itself.
- `Canvas.hoverAt(int x)` and `Metal.hover()`. Behavior: with the default accent, metals other than `Metal.STEEL` color
  the hover and focus outline of the controls with the tone of the frame. Steel frames and chosen accents do not change.
- Behavior: over a 3D structure in a guide the wheel zooms instead of turning the page, the right button moves the
  structure, and models that connect to their neighbors connect in the whole view and stand alone in a single layer.
- `Icons.SETTINGS_LARGE` (`16/settings_large`) and `Icons.SIDE_CONFIG_LARGE` (`16/side_config_large`): optional
  16×16 variants of `Icons.SETTINGS` and `Icons.SIDE_CONFIG` whose drawing fills the 14×14 area of a 20×20 tab button.
  The existing icons do not change.
- Compact side tabs, opt-in: `TabSize` (`STANDARD`, the default, and `COMPACT`), `ScreenBuilder.tabSize(TabSize)`,
  `ScreenBuilder.compactTabs()`, `Window.tabSize(TabSize)`, `Window.compactTabs()`, `Window.tabSize()`, the
  `Metrics.COMPACT_EAR` (26), `COMPACT_TAB_BUTTON` (18) and `COMPACT_TAB_PITCH` (22) constants, and the width-taking
  `Canvas.ear(x, y, width, height, leftSide)`, `Canvas.steelframeEar(x, y, width, height, leftSide)` and
  `Style.ear(Canvas, x, y, width, height, leftSide)` (a default method that keeps a custom style's standard ears).
  Compact tab buttons keep a pixel of fill around the icon like every button, so they show at most 12×12 of it.
  Nothing changes for screens and windows that do not ask for compact tabs.
- `Icons.SETTINGS_COMPACT` (`16/settings_compact`, 12×12 drawing), `Icons.SIDE_CONFIG_COMPACT`
  (`16/side_config_compact`, 11×11) and `Icons.STATISTICS_COMPACT` (`16/statistics_compact`, 12×10): tab icons drawn
  for compact 18×18 tab buttons. The existing icons do not change.
- Level badges for small buttons: `Canvas.pixelText(String, x, y, argb)` and `Canvas.pixelTextWidth(String)` (a 3×5
  pixel font of the digits and `x`, `Canvas.PIXEL_TEXT_HEIGHT`), `Canvas.levelBar(x, y, width, fraction, argb)` (a
  2-pixel bar, `Canvas.LEVEL_BAR_HEIGHT`), `Canvas.levelBadge(x, y, width, height, label, fraction, barArgb, textArgb)`,
  and `Tab.levelBadge(Supplier<String>, DoubleSupplier, IntSupplier)` / `Tab.levelBadge(Supplier<String>,
  DoubleSupplier)` (bar in the accent).
- No other signature changes. Behavior: the position a dragged window keeps while the game runs is now kept per screen
  (the same scope as pinned windows), so windows of other screens or other mods that use the same key no longer
  share it.
- Behavior: `WidgetHost` lets a press through (returns false, leaves no widget pressed) when the widget under the
  mouse does not use it (`Widget.onPointerDown` returns false) and takes no focus, so passive widgets such as
  tooltip areas no longer block the menu slots under them.
- `Style.sliderKnob(Canvas, x, y, height, state)` (a default method) and `Style.SLIDER_KNOB_WIDTH`: the slider's knob
  alone, for tracks a component paints itself. The color picker's hue, saturation and brightness tracks now use it,
  so their knob matches the sliders in both styles.
- Fix: in the color picker, moving one track no longer moves the others. A `Field` no longer passes the value it
  copies from its binding back to it, and an edit its filter refuses never reaches the binding.
- Fix (1.21.1): the item on the cursor stays above items drawn by the home's widgets also when no window is open.
- Fix (26.x): a guide book with its own texture on the library's book no longer mixes in parts of the library's
  texture.
- Fix (1.21.1): a mod's guide book no longer shows at full block size and off the hand. Every `GuideBookItem` whose
  item model has no display transforms of its own (as in the documented 1.21.1 model) now takes the library's held,
  ground and frame transforms, the same as on 26.x.
- Internal painting work, with the same pixels on screen: side-tab ears and the hazard ring take far fewer rectangles,
  band tones are worked out once per accent, text that fits its cell skips the scissor, invisible or empty rectangles
  are skipped on 26.x, and on 1.21.1 the panel, ears and glass go out as one batch instead of one draw per rectangle.
  Container screens no longer allocate while the game checks each slot under the mouse.

## 0.1.0-beta.4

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
