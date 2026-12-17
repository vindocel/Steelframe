# Painting and custom components

## Canvas

`Canvas` is the drawing surface of one frame, in GUI pixels, in the colors of a theme. It draws through the library's
own render pipelines (on Minecraft 26.x), which keep the exact colors: mods that recolor screens through the game's
`fill` and `text`, its GUI shaders or the color modulator do not reach it.

| Method | Draws |
| --- | --- |
| `fill(x0, y0, x1, y1, argb)`, `pixel`, `frame` | exact colors |
| `fillChrome(...)` | a neutral chrome color, darkened in the dark look |
| `text`, `panelText`, `scrollingText`, `scrollingPanelText`, `centeredPanelText` | native-size text without shadow; scrolling inside a cell when too wide |
| `panel`, `ear` | the panel with its frame, a tab ear (in the canvas style) |
| `glass`, `glassInOwnHue`, `displayText`, `displayLabel` | read-out wells and their text |
| `slot`, `field` | a slot well, a sunken field |
| `icon`, `iconCentered`, `texture`, `sprite` | icons, texture regions, game sprites |
| `clip(x, y, w, h, drawing)` | drawing cut to a rectangle |
| `graphics()` | the game's graphics, for items and entities (version-specific API) |

Colors are `0xAARRGGBB`; on Minecraft 26.x a color without alpha is invisible.

## A custom component

```java
public final class Radar extends Widget<Radar> {
    private final Supplier<List<Point>> points;

    public Radar(Supplier<List<Point>> points) {
        super(64, 64);
        this.points = points;
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        c.glass(x, y, width, height);
        for (Point p : points.get()) c.pixel(x + p.x(), y + p.y(), c.theme().accent().displayAccent());
        style.focusRing(c, x, y, width, height, state);
    }

    @Override
    protected boolean focusable() {
        return false;
    }
}
```

## Drawing in a hand-written screen

A hand-written screen overrides the game's own drawing method, whose name and graphics type differ between
Minecraft versions (`extractBackground(GuiGraphicsExtractor, ...)` on 26.x, `renderBackground(GuiGraphics, ...)` on
1.21.1). Extend `SteelframeScreen` or `SteelframeContainerScreen` to avoid that; everything you draw through the
`Canvas` is the same on every version.

```java
@Override
public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
    super.extractBackground(g, mouseX, mouseY, partialTick);
    Canvas c = Canvas.of(g, font, theme);
    c.panel(leftPos, topPos, imageWidth, imageHeight);
    c.glass(leftPos + 8, topPos + 18, 80, 30);
}
```

## Protected textures

`Steelframe.protectTextures("yourmod:textures/gui/fuel.png", ...)` reloads textures straight from the jars after every resource reload, so resource
packs and recoloring mods never change them. The library's icons and gauges are protected. `Icon.protect()` does the
same for one icon.
