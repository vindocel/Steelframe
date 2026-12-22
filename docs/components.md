# Components

Every component comes styled, with its states and the vanilla click sound built in. Change only what you want
different: `.at(x, y)`, `.size(w, h)`, `.tooltip(...)`, `.disabledWhen(condition, reason)`, `.visible(bool)`,
`.style(Style)`. Values come from a `Bind<T>` — a getter and a setter read every frame:

```java
Bind<Integer> level = Bind.of(menu::level, menu::setLevel);   // live value
Bind<Boolean> local = Bind.holder(false);                     // value held by the binding (screen-local state)
Bind<String> readOnly = Bind.of(() -> machine.name());        // read only
```

![Every component, light look](images/widgets-light.png)
![Every component, dark look](images/widgets-dark.png)

## States

| State | When | Steelframe look |
| --- | --- | --- |
| Normal | idle | slate fill, light border, dark outline |
| Hover | mouse over it, not covered by a window | outline in the accent |
| Pressed | mouse button held on it | top and left border shaded, fill one step darker, content 1 px lower |
| Active | on, chosen, selected, its window open | fill or lit block in the accent (or a status color) |
| Focus | keyboard focus (after Tab; always on text fields) | ring just outside it in the accent |
| Disabled | `disabledWhen` holds | grey border and fill, grey icon and label; the tooltip adds the reason |

A disabled component takes the click and does nothing; its reason shows as the last tooltip line.

## The components

| Component | Make it | Notes |
| --- | --- | --- |
| Text button | `Button.text(label, action)` | 80×20 by default; `.labelColor(red)` keeps a red label readable; `.withIcon(icon)` adds an icon left of the label; `.activeWhen(condition)` keeps it lit |
| Icon button | `Button.icon(icon, action)` | 20×20 for 16-pixel icons (tab size), 14×14 for 8-pixel ones (action size); the frame follows the accent and the icon stays white, unless `.iconColor(argb)` recolors it |
| Switch | `Toggle.of(Bind<Boolean>)` | 31×14; knob right after a lit block when on; `.status(StatusColor.RED)` |
| Selector | `Selector.of(Bind<Integer>, cells)` | any number of cells; the width follows the cells and `.height(h)` (cells `h - 6` tall); a click picks a cell; `.cellTips(...)`, `.cellColor(cell, rgb)` / `.cellColors(rgb...)` light each cell in its own color, `.cellStatus(cell, StatusColor)` |
| Cycle | `Cycle.of(Bind<Integer>, labels...)` | left click next, right click previous, one click sound; `.icons(...)` shows an icon per value with the label as tooltip |
| Slider | `Slider.of(Bind<Integer>, min, max)` | drag or click the track; wheel and arrows move one `.step(n)` |
| Text field | `Field.text(Bind<String>)` | one glass well holding `.label(...)` and the value; `.placeholder(...)`, `.maxLength(n)`, `.digits()`, `.hex()`, `.filter(predicate)`; editing, selection and clipboard come from the game's text box |
| Gauge | `Gauge.segmented(DoubleSupplier)` | ten segments, the last partial one at half strength; `.color(argb)`, `.idle(argb)` |
| Energy bar | `EnergyGauge.of(DoubleSupplier)` | the shimmering energy bar of the author's mods; `.inAccent()` fills it in the accent; `EnergyGauge.fraction(stored, capacity)`. `EnergyGauge.horizontal(fraction)` (or `.horizontal()`) lays it on its side: 14 tall, its width the length, filling from the left, the frame and shimmer repeated, never stretched |
| Liquid gauge | `FluidGauge.of(Supplier<FluidStack>, DoubleSupplier capacity)` | 64 tall, 18 to 30 wide (`.width(w)`); the liquid's own animated texture and color, a shimmering reflection over it, level marks on top; tooltip with the liquid and the amount |
| Level gauge | `LevelGauge.of(DoubleSupplier, GaugeContent)` | the tank of the liquid gauge (64 tall, 18 to 30 wide) with a content your mod paints; `.marks(false)` hides the level marks, `.background(false)` the dark inside, `.flat(content)` gives another content to the styles that paint level gauges themselves |
| Progress arrow | `ProgressArrow.of(DoubleSupplier)` | an arrow to the right, 24×18, filling from the left; `.onClick(action)` makes it a control, with hover, press, focus and the click sound, for example to open the recipes |
| Color palette | `ColorSwatches.of(Bind<Integer>)` | the 16 dye colors, 8 per row, by default (`.colors(rgb...)`, `.names(...)`, `.perRow(n)`); each swatch a sunken slot, the chosen one outlined in white, a hovered one in the accent; a right click picks the color and runs `.onRightClick(rgb -> ...)`, usually to open the picker; arrows move the choice |
| Color button | `ColorButton.of(IntSupplier, action)` / `ColorPicker.button(panel, key, Bind<Integer>)` | a button holding a sunken sample of a color, 22×22 alone or with `.label(...)` beside the sample; `.selectedWhen(...)` lights it and checks the sample; `ColorPicker.button` opens the picker for the color it shows |
| Color picker | `ColorPicker.window(key, Bind<Integer>)` | a window: the color code in a `#` field with Copy and a preview, hue, saturation and brightness tracks painted with the colors they reach, Cancel and Apply; it edits a draft and writes the color only on Apply. Open it with `panel.open(...)` |
| Label | `Label.of(Component)` / `Label.of(Supplier<Component>)` | panel text in its own cell, scrolling when wider; `.color(argb)`, `.centered()` |
| Paged list | `PagedList.of(Supplier<List<T>>, rowHeight)` | rows with a wash and outline in their color (`.rowColor`), `.selected(...)`, `.onClick(...)`, `.rowTooltip(...)`, `.rows(painter)`; page bar, wheel, Page Up/Down |
| Scrolling list | `ScrollingList.of(Supplier<List<T>>, rowHeight)` | continuously scrolls rows with the wheel or draggable scrollbar; same row painter, selection, click and tooltip options as `PagedList`; Up/Down, Page Up/Down and Home/End when focused |

The energy bar and the liquid gauge can also be painted straight on a `Canvas`, without a widget host, for example in a recipe viewer
category: `EnergyGauge.draw(canvas, x, y, width, height, fraction, inAccent)`,
`EnergyGauge.drawHorizontal(canvas, x, y, length, fraction, inAccent)` and
`FluidGauge.draw(canvas, x, y, width, fluidStack, capacity)`.

With `Styles.PLAIN` both gauges become sunken slots with level marks, at the same sizes.

For heat, fuel or any other level of your mod, `LevelGauge` draws the whole gauge in every style; you only paint what
fills it. `GaugeContent` paints the whole interior as if the gauge were full (one color, a gradient, your own texture),
and only the filled part shows. Follow the size it receives: at a width of 18 the interior is 12×58 in the Steelframe
tank and 16×62 in the plain style.

```java
panel.add(LevelGauge.of(menu::heat, this::paintHeat)       // your animated art in the Steelframe tank
        .flat(GaugeContent.color(0xFFE0562B))              // one color in the plain style
        .marks(false), 90, 20);

// the same on a canvas: x, y, width, fraction, marks, background, content, flat content (or null)
LevelGauge.draw(canvas, 90, 20, 18, heat, false, true, this::paintHeat, GaugeContent.color(0xFFE0562B));
```

`marks` and `background` belong to the Steelframe tank; the plain style always draws its slot and its marks.

The progress arrow works the same way, with `ProgressArrow.draw(canvas, x, y, fraction)` for recipe viewer categories:

```java
panel.add(ProgressArrow.of(menu::progress).onClick(this::openRecipes).tooltip(RECIPES), 80, 30);
```

A gauge of another size or with a frame of its own can follow the style too: ask the style first, and draw your art when
it has no look of its own.

```java
panel.paint(c -> {
    if (!c.style().levelGauge(c, 90, 20, 18, 64, menu.heat(), false, GaugeContent.color(0xFFE0562B))) {
        drawHeatArt(c, 90, 20, menu.heat());
    }
});
```

Pass `true` for `horizontal` to fill from the left.

The color pieces work alone or together: a palette of the colors the mod chooses, a color button that opens the
picker for any color, or both:

```java
Bind<Integer> color = Bind.of(machine::color, machine::setColor);
// the palette only, with the mod's own colors
p.add(ColorSwatches.of(color).colors(0x3A7BD5, 0x4CAF50, 0xE53935, 0xF2C21B), 6, 20);
// the color button only: a click opens the picker
p.add(ColorPicker.button(p, "machine.color", color).label(Component.translatable("steelframe.color.customize"))
        .size(95, 22), 80, 20);
```

## Text that does not fit

Text is drawn at native size only. When it is wider than its cell it slides back and forth inside the cell and never
covers its neighbors; labels and values sit in separate cells.

`Field.label(Component)` displays a label inside the glass and scrolls long labels. Include punctuation such as
the colon in the localized label. `Field.placeholder(Component)` uses the label ink while the value is empty.
Click the label or the value to focus the same field.
Use `Field.masked()` to hide the displayed characters of a sensitive field.

## Rich lists and charts

With `.rows(...)` on either list, use the row coordinates and width to paint items, player faces, multiple text
lines, colored stripes, or tinted icons. Use `.rowButtons(row -> List<Button>)` for independent actions with their
own tooltips. Position buttons in row-local coordinates and return the same button instances for a stable row.
Paged lists also support `.rowGap(...)`, `.extraHeight(...)`, and `.onRightClick(...)`.
An 8-pixel icon uses the standard 14×14 action button. `Button.armWithShift()` gives a gray button an arming
tooltip. Two distinct Shift presses arm it and turn it red. List actions use the row button under the pointer.
Use `Button.whileShiftHeld()` when an action should be available while Shift is physically held.

`BarChart.of(capacity, seriesSupplier)` draws one lane per series with a common nonnegative scale. Supply
histories oldest to newest and set `.values(...)` for exact `long` values and units in the tooltip and axis.
`BarChart.history(...)` draws a small per-row history with its own scale. Use `.compact()` to hide axes.
Use `.scaleLabel(...)` to format the scale line independently of individual values.

## Custom viewport

`Viewport.of(frame -> ...)` clips the drawing to its own bounds. It provides the `Canvas`, bounds and pointer in
panel coordinates. Pointer handlers take plain values and are the same on every Minecraft version:

```java
Viewport.of(frame -> drawScene(frame.canvas(), frame))
        .onPointerPress((x, y, button, doubleClick) -> { if (doubleClick) resetView(); })
        .onPointerDragged((x, y, button, dx, dy) -> {
            if (button == InputConstants.MOUSE_BUTTON_RIGHT) pan(dx, dy); else orbit(dx, dy);
        })
        .onPointerRelease((x, y, button) -> stopDragging())
        .onScroll(amount -> zoom(amount));
```

A drag started inside the rectangle continues when the pointer leaves it. For picture-in-picture rendering, the
game's graphics are in `frame.canvas().graphics()` and `frame.screenBounds()` gives the translated bounds; that part
uses the game's own rendering API, which differs between versions, and its renderer registration belongs to the mod.
The earlier `onPress`, `onDrag` and `onRelease` with the game's event types are deprecated.

## Your own component

Extend `Widget<YourType>`, paint in `paint(Canvas, Style, WidgetState, mouseX, mouseY)` and react in
`onPointerDown(x, y, button, doubleClick)`, `onPointerUp`, `onPointerDrag`, `onScroll`, `onKeyDown(key, scanCode,
modifiers)`, `onKeyUp`, `onCharInput(codePoint)` and `onActivate`. These hooks take plain values and are the same on
every Minecraft version; compare keys and buttons with `InputConstants.KEY_*` and `MOUSE_BUTTON_*`, and read modifiers
and shortcuts with `KeyInput` (`shiftDown`, `controlDown`, `isCopy`, `isPaste`...). See [painting](painting.md).

```java
@Override
protected boolean onPointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
    if (button != InputConstants.MOUSE_BUTTON_LEFT) return false;
    select(mouseX, mouseY);
    return true;
}

@Override
protected boolean onKeyDown(int key, int scanCode, int modifiers) {
    if (key == InputConstants.KEY_LEFT) { step(KeyInput.shiftDown(modifiers) ? -10 : -1); return true; }
    return false;
}
```

The older `onPress`, `onRelease`, `onDrag`, `onKey` and `onChar` with the game's event types still work and are
deprecated.
