# Screens, tabs and windows

## The two screen types

| Type | For | Panel |
| --- | --- | --- |
| `SteelframeContainerScreen<M>` | a menu with slots | size given to the constructor; slot wells drawn for every menu slot; slots work as usual |
| `SteelframeScreen` | anything else | size from `ScreenBuilder.panel(w, h)`; centered; Escape returns to the parent |

Both describe themselves in `build(ScreenBuilder)`:

| Builder method | What it does |
| --- | --- |
| `panel(width, height)` | panel size (plain screens; 172×170 by default) |
| `autoPanel()` / `autoPanel(padR, padB)` | grows the panel automatically to fit home widgets and reserved regions |
| `autoPanelHeight(width)` / `autoPanelHeight(width, padB)` | fixed panel width with automatic height |
| `minPanel(w, h)` / `maxPanel(w, h)` | bounds for auto-sized panels (`0` = unbounded) |
| `theme(Supplier<Theme>)` / `theme(Theme)` | colors, read every frame |
| `style(Style)` | `Styles.STEELFRAME` (default) or `Styles.PLAIN` |
| `home(Consumer<Panel>)` | the content of the panel |
| `tab(Tab)` | a side tab |
| `noTitle()` | leaves out the title written at the top of the panel |

`build(ScreenBuilder)`, panels, tabs, windows and widgets use only Steelframe types and plain values, so a screen
built this way is the same Java code on Minecraft 1.21.1, 26.1.2 and 26.3 (the example's `ExampleMachineScreen` has no
version conditionals). Draw custom content through the `Canvas` of `panel.paint(...)` and pass textures as
`"namespace:path"` strings (`canvas.texture("yourmod:textures/gui/x.png", ...)`); see
[versions](versions.md#write-once-for-every-version).

Container screens keep the mod's menu and the usual game synchronization. The example sends its own action ID
with `menu.containerId` using the normal inventory button packet. Mods can also use their own menu protocol.
Override `panelOffsetX()` and `panelOffsetY()` to move a container panel from its centered position, in GUI pixels.

## Panels

A `Panel` is a content area with its own coordinates: (0, 0) is its top-left corner, also inside a window that the
player drags.

```java
panel.add(widget, x, y);                 // one widget
panel.row(8, 20, 4, a, b, c);            // side by side, 4 px apart
panel.column(8, 20, 2, a, b, c);         // one under the other
panel.paint(canvas -> canvas.glass(8, 40, 100, 30)); // custom drawing under the widgets
panel.paint(8, 40, 100, 30, canvas -> canvas.glass(8, 40, 100, 30)); // custom drawing included in auto-sizing
panel.reserve(8, 40, 100, 30);           // declares custom-drawn bounds for auto-sizing
panel.open(window); panel.toggle(window); panel.close("key"); panel.isOpen("key");
```

## Side tabs

```java
screen.tab(Tab.left(Icons.STATISTICS, Component.translatable("tab.stats")).opens(statsWindow));
screen.tab(Tab.right(Icons.SETTINGS, Component.translatable("tab.settings")).onClick(this::openSettings));
```

Tabs stack from the top of each side on metal ears, 24 px apart, with 20×20 buttons. A tab that opens a window closes
it on a second click and stays lit while it is open.
For a separate ear, use `.atY(panelHeight -> panelHeight - 33)`. Use `.iconWhen(...)` for a live icon,
`.onRightClick(...)` for the reverse action, and `.visibleWhen(...)` or `.disabledWhen(...)` for device-specific
availability. A completed tab click plays the standard button sound.

A tab can also show a state, on the panel and on a window alike:

```java
screen.tab(Tab.right(Icons.REDSTONE_IGNORE, redstoneTip)        // a mode tab: no window
        .iconWhen(() -> redstoneIcon(mode()))
        .onClick(this::nextMode).onRightClick(this::previousMode)
        .ring(0xE53935)                                         // thin ring in a color of your choice
        .warningWhen(() -> haltedByRedstone()));                // yellow and black hazard stripes instead
screen.tab(Tab.left(Icons.WARNING_16, problemsTitle).atY(h -> h - 29)
        .glass()                                                // a read-only glass display, not a button
        .visibleWhen(() -> !problems().isEmpty())
        .tooltipWhen(this::problemLines));
screen.tab(Tab.right(Icons.CLOCK, speedTip)
        .paintContent((canvas, x, y, width, height, state) -> drawRateBars(canvas, x, y, width, height)));
```

- `.selectedWhen(condition)` keeps a tab pressed in and lit without opening a window: the chosen page or mode.
- `.ring(rgb)` / `.ringWhen(() -> rgbOrNegative)` draw a one-pixel ring around the button; `.warningWhen(...)` draws
  hazard stripes in its place while the condition holds.
- `.glass()` shows a glass well with the icon centered; it shows its tooltip but takes no click or focus.
- `.paintContent(...)` draws the inside of the button (the area inside its frame, moved down while pressed) in
  place of the icon. The library keeps the frame, ear, states, clicks, tooltip and recipe-viewer areas.

### Compact tabs

```java
screen.compactTabs();                                   // or screen.tabSize(TabSize.COMPACT)
Window sides = Window.of("machine.sides", title, 150, 84)
        .tabSize(TabSize.STANDARD);                     // each window chooses its own; standard is the default
```

| | `TabSize.STANDARD` (default) | `TabSize.COMPACT` |
| --- | --- | --- |
| Tab button | 20×20 | 18×18 |
| Ear width, band included | 28 px | 26 px |
| Stacked tabs | every 24 px | every 22 px |
| Stacked ear height | `8 + count × 24 − 4` | `8 + count × 22 − 4` |
| Ear of a tab placed with `atY` | 28 px | 26 px |

Both sizes keep the button 5 px from the ear's outer edge and 3 px from the panel. The library sizes the ears, rings,
hazard stripes, glass tabs and `paintContent` area (the button minus its 2-pixel frame, 14×14 when compact),
the clicks, the room a window keeps from the screen edge for its ears, and the recipe-viewer areas to match. Every
button keeps a pixel of fill around its icon, so a compact button shows at most 12×12 of the drawing: use
`Icons.STATISTICS_COMPACT`, `Icons.SETTINGS_COMPACT` and `Icons.SIDE_CONFIG_COMPACT` (or icons of your own drawn in
12×12) on compact tabs. A larger drawing is cut at that margin. For a number such as a speed, `Tab.levelBadge(...)`
draws `"10x"` in a 3×5 pixel font over a small level bar, which fits both sizes:

```java
screen.tab(Tab.right(Icons.CLOCK, speedTip)
        .levelBadge(() -> speed() + "x", () -> speed() / 10.0, () -> speedColor()));
```

The sizes are also in `Metrics` (`COMPACT_EAR`, `COMPACT_TAB_BUTTON`, `COMPACT_TAB_PITCH`) and
`TabSize`. A custom `Style` that overrides only `ear(Canvas, x, y, height, leftSide)` keeps its standard ears. Compact
ears use the Steelframe ear unless it also overrides `ear(Canvas, x, y, width, height, leftSide)`.

A live theme such as `screen.theme(() -> base.withSplit(secondaryAccent))` applies the secondary accent to the
right half of the home and each window, their controls, and the right ears.

## Floating windows

```java
Window editor = Window.of("rod." + rod.id(), Component.translatable("edit.rod"), 150, 56)
        .content(panel -> {
            panel.add(Field.text(rod.name()).label(Component.translatable("edit.name")).size(138, 14), 6, 4);
            panel.add(Slider.of(rod.insertion(), 0, 100).step(5).size(138, 12), 6, 24);
        })
        .onClose(rod::save);
```

- Dragged by the 16 px top bar; closed by the button at its top left; a click brings it to the front.
- Several windows can be open at once. The **key** identifies a window: one key per instance gives one window per
  row (`"rod." + id`); windows that would sit on top of each other cascade.
- Each key remembers where its window was left while the game runs, per screen (the same scope as pinned windows),
  so windows of other screens or mods with the same key keep their own place.
- Use `opensAt(x, y)` to place a new window relative to the panel's top-left corner, counting the title bar as
  part of the window. `opensAtTop(y)` keeps it horizontally centered. Saved positions take precedence.
- The screen below stays usable; slots and items under a window do not react to the mouse.

### Side tabs, title and top-bar buttons of a window

```java
Window sides = Window.of("machine.sides", Component.translatable("sides.items"), 150, 84).pinnable()
        .titleWhen(() -> Component.translatable("sides." + PAGES[page]))  // a title read every frame
        .refreshWhen(() -> page)                                          // rebuild the content on a page change
        .headerButton(Button.icon(Icons.AUTO_EJECT, this::toggleEject).activeWhen(this::ejecting)
                .tooltip(() -> List.of(ejectTip())))                     // 10×10, left of the pin
        .tab(Tab.left(Icons.ITEMS, itemsTip).selectedWhen(() -> page == 0).onClick(() -> page = 0))
        .tab(Tab.left(Icons.ENERGY, energyTip).selectedWhen(() -> page == 1).onClick(() -> page = 1))
        .content(panel -> buildPage(panel, page));
```

A window's tabs sit on ears at its edges, stacked like the panel's, and move with it while it is dragged. Their ears
count as part of the window: a click on them brings it to the front, they block the screen below, and recipe viewers
keep their lists clear of them. Header buttons line up from the right end of the top bar, left of the pin; the title
uses the room between the close button and them and scrolls when longer. Use 6-pixel icons (`Icons.AUTO_EJECT`,
`Icons.AUTO_INPUT`, `Icons.CHECK_6`...) on them.

### Real menu slots in a window

In a `SteelframeContainerScreen`, a window may hold real slots of the menu:

```java
screen.tab(Tab.right(Icons.UPGRADE, upgradesTip).opens(
        Window.of("machine.upgrades", upgradesTitle, 120, 30)
                .slot(menu.upgradeSlot(), 6, 6, new ItemStack(MyItems.SPEED_UPGRADE.get()))  // the well at (6, 6)
                .content(panel -> panel.add(Label.of(hint).size(84, 9), 30, 11))));
```

The menu adds the slot as usual (any position; the library moves it). The library moves the slot with the window,
keeps it out of reach while the window is closed, and draws it in the window's layer: the well, the item with its
count or the faded hint item while empty, and the hover highlight. Clicks, Shift clicks, item drags and tooltips
reach the slot while its window is the one under the mouse; a window above it, or above a slot of the panel, blocks
that slot. The item on the cursor and the tooltips are drawn above every window. Slots held by a window, and
inactive slots, get no well under the panel. Declare such windows in a tab or with `ScreenBuilder.window(...)` so their
slots stay hidden until they open. The slot works on the server as any slot of the menu, including `quickMoveStack`.
- Escape leaves a focused text field first, then closes the screen with all its windows.

### Changing an open window

`Window.auto(key, title)` and `Window.autoHeight(key, title, width)` (or `.autoSize()` / `.autoHeight()` on an
existing `Window`) automatically measure visible widgets and `Panel.reserve(...)` / `Panel.paint(x, y, w, h, ...)`
regions so the window border wraps its content without hardcoding dimensions. Use `.padding(r, b)`,
`.minSize(w, h)` and `.maxSize(w, h)` to constrain auto-sizing.

`sizeWhen((guiWidth, guiHeight) -> new Window.Size(contentWidth, contentHeight))` calculates the open window's
dimensions each frame. Reserve space for the title bar when sizing for a short screen. A change relays out the
content and retains the top-left position where there is room.

`refreshWhen(() -> serverSnapshot.revision())` rebuilds the contents on a new revision. Use
`panel.reuse("members", () -> ScrollingList.of(this::members, 20), 6, 6)` for stateful controls that must
keep their instance. A retained control preserves its focus, cursor or scroll offset. Use live suppliers for its
data and retain the same widget type for a key.

Use `Notice.show(Component)` for a red, wrapped warning inside the window. Include
`notice.height(font, width)` when sizing, call `notice.draw(canvas, x, y, width)` in a painter, and call
`notice.clear()` when the next action supersedes the warning. It expires automatically after six seconds.

### Pinning a window

Call `Window.pinnable()` on a window declared with `Tab.opens(window)` or `ScreenBuilder.window(window)`.
The title bar shows a 10×10 pin button on the right, using `Icons.PIN_SMALL` and `Icons.PINNED_SMALL`.
Use `Icons.PIN_8` and `Icons.PINNED` for larger buttons in your own layouts. Pinned windows can still be dragged, and the next time
the player opens that screen the window opens at its saved position. Closing the window with its close button
hides it until the player opens it again or reopens the screen. Clicking the pin again stops automatic reopening.

Pins and positions are saved on the client by screen class and window key. Use stable keys for recurring windows
such as side configuration. Register windows opened by a button with `ScreenBuilder.window(window)` and use
the same window when handling the button click.

![Two windows over the sample machine](images/sample-windows.png)

## Recipe viewers

Every `SteelframeContainerScreen` reports its tab ears and open windows (with their bands) every frame. The library's
own JEI and REI plugins pass them on across all supported versions (and its EMI plugin covers **1.21.1**, reporting
both `SteelframeScreen` and `SteelframeContainerScreen`), so ingredient lists move aside when a window is dragged
next to them and come back when it leaves. Nothing to write in your mod. A hand-written screen can implement `SteelframeAreas`.

EMI is not wired on Minecraft 26.x yet (no EMI build for Minecraft 26.x is used by the library).

## Keyboard

| Key | Effect |
| --- | --- |
| Tab / Shift+Tab | move the focus through the components of the top window (or the panel) |
| Space / Enter | press the focused component |
| Arrows | move sliders, selectors and cycles; turn list pages |
| Page Up / Page Down | turn list pages |
| Escape | leave a text field, then close the screen |

While a text field has the focus, the inventory key types its letter instead of closing the screen.
