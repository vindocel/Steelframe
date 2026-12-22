package steelframe.api.style;

import steelframe.api.paint.Canvas;

/**
 * What fills a level gauge ({@link Style#levelGauge}): a color, a liquid, a mod's own art. It paints the whole
 * interior as if the gauge were full; the style shows only the part that is filled.
 */
@FunctionalInterface
public interface GaugeContent {

    /** Paints the full interior, the rectangle at (x, y), on {@code canvas}. */
    void paint(Canvas canvas, int x, int y, int width, int height);

    /** A content of one color. */
    static GaugeContent color(int argb) {
        return (canvas, x, y, width, height) -> canvas.fill(x, y, x + width, y + height, argb);
    }
}
