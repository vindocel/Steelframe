# Migrating a hand-written screen

Move in steps; the screen keeps working after each one.

1. **Paint with the library.** Keep your screen class and replace your own drawing with a `Canvas`:
   `Canvas.of(g, font, theme)` then `panel`, `ear`, `glass`, `slot`, `scrollingText`. Your screen gets the
   Steelframe look, the light and dark looks and the anti-recolor protection.
2. **Replace hand-drawn controls with components.** Keep a `WidgetHost` in your screen, add components to it, call
   `host.render(canvas, mouseX, mouseY)` after your drawing, and forward `mouseClicked`, `mouseReleased`,
   `mouseDragged`, `mouseScrolled`, `keyPressed`, `keyReleased` and `charTyped` to it first.
3. **Move to the screen builder.** Extend `SteelframeContainerScreen` (or `SteelframeScreen`), move your content to
   `build(...)`: the home content, the tabs and the windows. Remove your own window code, tab code and recipe-viewer
   plugins: the library does it.

Keep your existing menu, packet routing, and server synchronization. To match your old layout, use
`panelOffsetX()` and `panelOffsetY()` in container screens and `Window.opensAt(x, y)` for initial window placement.
Use stable window keys to preserve each window's position. For the other parts of a mod's UI, see
[configuration screens](config-screen.md) and [guide books](guide.md).

## What replaces what

| Hand-written | Library |
| --- | --- |
| `fill` / `drawString` of panel, band, rivets | `Canvas.panel` |
| ears and tab buttons | `Tab.left/right(icon, tooltip).opens(window)` |
| popup or floating window classes, drag code, z-order | `Window.of(key, title, w, h).content(...)` |
| JEI `getGuiExtraAreas`, REI exclusion zones | nothing: the library's plugins |
| slate button drawing | `Button.text` / `Button.icon` |
| on/off switch drawing | `Toggle.of(bind)` |
| two- and three-cell selectors | `Selector.of(bind, cells)` |
| cycling button (left next, right previous) | `Cycle.of(bind, labels...)` |
| slider track and knob | `Slider.of(bind, min, max)` |
| `EditBox` in a glass well | `Field.text(bind).label(...)` |
| segmented gauge | `Gauge.segmented(...)` |
| energy bar with shimmer | `EnergyGauge.of(...)` |
| paged list with page bar | `PagedList.of(rows, rowHeight)` |
| continuously scrolling list | `ScrollingList.of(rows, rowHeight)` |
| custom chart and sample tooltips | `BarChart.of(capacity, seriesSupplier)` |
| static accent and dark-look state | an immutable `Theme` passed to the screen |
| dark mode mod guards | `Steelframe.protectScreens(package)` |
| texture reload guards | `Steelframe.protectTextures(...)` |
| tabs drawn on a window's edge, page switching | `Window.tab(Tab...)` with `Tab.selectedWhen(...)` |
| title that follows a page, switches in the title bar | `Window.titleWhen(...)`, `Window.headerButton(Button)` |
| a real slot moved into a popup (access transformer, `isHovering` and Z-order code) | `Window.slot(slot, x, y, ghost)` |
| colored rings, hazard stripes, glass warning tabs, drawn tab contents | `Tab.ring`, `warningWhen`, `glass`, `paintContent` |
| energy bar on its side, gauges in recipe viewer categories | `EnergyGauge.horizontal`, `EnergyGauge.draw*`, `FluidGauge.draw` |
| config options outside the spec (choice, text), pictures that follow the value | `ConfigScreen.Builder.choice`, `string`, `preview(key, value -> ...)` |

## Input

Use `InputConstants.KEY_*` and `InputConstants.MOUSE_BUTTON_*` when you handle raw input.
The codes differ between [Minecraft versions](versions.md).
