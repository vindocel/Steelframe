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
| `theme(Supplier<Theme>)` / `theme(Theme)` | colors, read every frame |
| `style(Style)` | `Styles.STEELFRAME` (default) or `Styles.PLAIN` |
| `home(Consumer<Panel>)` | the content of the panel |
| `tab(Tab)` | a side tab |
| `noTitle()` | leaves out the title written at the top of the panel |

## Panels

A `Panel` is a content area with its own coordinates: (0, 0) is its top-left corner, also inside a window that the
player drags.

```java
panel.add(widget, x, y);                 // one widget
panel.row(8, 20, 4, a, b, c);            // side by side, 4 px apart
panel.column(8, 20, 2, a, b, c);         // one under the other
panel.paint(canvas -> canvas.glass(8, 40, 100, 30)); // custom drawing under the widgets
panel.open(window); panel.toggle(window); panel.close("key"); panel.isOpen("key");
```

## Side tabs

```java
screen.tab(Tab.left(Icons.STATISTICS, Component.translatable("tab.stats")).opens(statsWindow));
screen.tab(Tab.right(Icons.SETTINGS, Component.translatable("tab.settings")).onClick(this::openSettings));
```

Tabs stack from the top of each side on metal ears, 24 px apart, with 20×20 buttons. A tab that opens a window closes
it on a second click and stays lit while it is open.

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
- Each key remembers where its window was left while the game runs.
- The screen below stays usable; slots and items under a window do not react to the mouse.
- Escape leaves a focused text field first, then closes the screen with all its windows.

### Pinning a window

Call `Window.pinnable()` on a window declared with `Tab.opens(window)` or `ScreenBuilder.window(window)`.
The title bar shows a 10×10 pin button beside the close button, using `Icons.PIN_SMALL` and `Icons.PINNED_SMALL`.
Use `Icons.PIN_8` and `Icons.PINNED` for larger buttons in your own layouts. Pinned windows can still be dragged, and the next time
the player opens that screen the window opens at its saved position. Closing the window with its close button
hides it until the player opens it again or reopens the screen. Clicking the pin again stops automatic reopening.

Pins and positions are saved on the client by screen class and window key. Use stable keys for recurring windows
such as side configuration. Register windows opened by a button with `ScreenBuilder.window(window)` and use
the same window when handling the button click.

![Two windows over the sample machine](images/sample-windows.png)

## Recipe viewers

Every `SteelframeContainerScreen` reports its tab ears and open windows (with their bands) every frame. The library's
own JEI and REI plugins pass them on, so the ingredient list moves aside when a window is dragged next to it and comes
back when it leaves. Nothing to write in your mod. A hand-written screen can implement `SteelframeAreas`.

EMI is not supported yet (no EMI build for Minecraft 26.x is used by the library).

## Keyboard

| Key | Effect |
| --- | --- |
| Tab / Shift+Tab | move the focus through the components of the top window (or the panel) |
| Space / Enter | press the focused component |
| Arrows | move sliders, selectors and cycles; turn list pages |
| Page Up / Page Down | turn list pages |
| Escape | leave a text field, then close the screen |

While a text field has the focus, the inventory key types its letter instead of closing the screen.
