# Themes and styles

## Theme

A `Theme` is immutable: `Theme.LIGHT`, `Theme.DARK`, and `with...` copies.

```java
Theme theme = Theme.LIGHT
        .withDark(settings.dark())          // light or dark look
        .withAccent(0x73AE30)               // one color recolors the screen
        .withSplit(Accent.of(0x9366DE))     // optional: the right half of every window in a second color
        .withMetal(Metal.STEEL);            // the band metal
```

Pass a supplier to the screen (`screen.theme(() -> ...)`) and a changed setting shows at once.

### Accent

From one color (a network color, a machine color, a color the player picked) the library derives everything: the
fill of selected buttons and lit switches (deep enough for white icons), the hover outline, the band shade, the glass
hue and its text, chart lines. Grey, black and white colors keep the plain steel and the navy glass. `Accent.DEFAULT`
is the Steelframe teal.

### Light and dark

In the dark look neutral colors keep about a third of their brightness, while saturated ones (the accent) keep their
color, so the accent stays the same in both looks. The library does not store the player's choice: keep it where
your mod keeps its settings and pass it in the theme.

### Metals and status colors

`Metal.STEEL` (the default, the only metal that takes the accent shade), `DARK_GREY`, `LIGHT_BLUE_GREY`,
`REDDISH_BROWN`, `WARM_WHITE`, `MEDIUM_GREY`, or your own `new Metal(...)` with ten tones. `StatusColor` (`RED`,
`CYAN`, `GREEN`, `YELLOW`, `BLUE`, `SILVER`) lights a switch or a selector cell when the choice means a status
rather than "selected".

The frame darkens with the panel in the dark look. When it has the color of the block the screen belongs to, keep it
the same in both looks:

```java
screen.theme(() -> Theme.LIGHT.withDark(settings.dark()).withMetal(Metal.WARM_WHITE).withFixedMetal(true));
```

With `withFixedMetal(true)` the band, its rivets, the line next to the panel and the side-tab ears, on the screen and on
its windows, use the exact tones of the metal; the panel, text, controls and read-outs still darken. `Metal.STEEL` still
takes the accent shade. It is off by default, changes nothing in the light look, and does not apply to `Styles.PLAIN`.

With the default accent, a metal other than the steel also colors the outline of what is under the mouse or focused, so
the controls match the frame while buttons keep their slate fill. Choose an accent and the outline takes the accent.
`Canvas.hoverAt(x)` gives your own painting the same color.

### Readable text

`theme.readable(color)` keeps any color readable on the panel of the look; `theme.text()`, `textMuted()`,
`inputColor()` (green), `outputColor()` (red), `warningColor()`, `errorColor()`, `headingColor()`, `ink(rgb)`.

## Styles

A style only changes the painting: components, sizes, layout, tabs and windows are the same.

| Style | Look |
| --- | --- |
| `Styles.STEELFRAME` | light panel in a riveted metal band, metal ears, slate controls, sliding switch, navy glass read-outs; drawn through the library's own pipeline, so recoloring mods and resource packs do not reach it |
| `Styles.PLAIN` | the vanilla container bevel, the game's own button, slider and text field sprites (resource packs restyle them, recoloring mods do not), grey read-out wells, energy bars, tanks and level gauges as sunken slots with level marks, the game's flat progress arrow; the accent still marks active controls and focus |

Set it for a screen (`screen.style(Styles.PLAIN)`) or one component (`.style(...)`).

### Steelframe

![Steelframe style on the Showcase machine, with side tabs and the Statistics window](images/paint.png)

### Classic

![Plain vanilla-style Showcase machine with the same side tabs and Statistics window](images/plain-style.png)

### Your own style

Implement `Style`: `button`, `buttonLabel`, `iconTint`, `focusRing`, `toggle`, `selector`, `slider`, `field`,
`gauge`, `listRow`, and optionally `panel`, `ear`, `display`, `displayText`, `displayLabel`, `pressOffset`,
`levelGauge`, `progressArrow`. Sizes come
from `Metrics`, so screens laid out for one style fit yours.
