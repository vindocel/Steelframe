package steelframe.impl.paint;

import steelframe.api.paint.Canvas;
import steelframe.api.style.Metrics;

/** The progress arrow: 24×18 with a blank pixel around the drawing, where its outline goes. */
public final class ArrowArt {

    private static final int WIDTH = Metrics.PROGRESS_ARROW_WIDTH, HEIGHT = Metrics.PROGRESS_ARROW_HEIGHT;
    private static final String EMPTY = "steelframe:textures/gui/gauge/progress_empty.png";
    private static final String FILL = "steelframe:textures/gui/gauge/progress_fill.png";
    /** Textures of the arrow, protected from resource packs and recoloring mods by the library. */
    public static final String[] TEXTURES = {EMPTY, FILL};
    /** Columns of the area without drawing at each side. */
    private static final int MARGIN = 1, COLUMNS = WIDTH - 2 * MARGIN;

    private ArrowArt() {}

    /**
     * Paints the arrow with the columns up to {@code fraction} in {@code fill} over the empty art tinted with
     * {@code empty}, and a one-pixel outline in {@code outline} when it is not 0.
     */
    public static void draw(Canvas c, int x, int y, double fraction, int empty, int fill, int outline) {
        if (outline != 0) {
            // the white silhouette one pixel to each side; the arrow covers its middle
            c.texture(FILL, x - 1, y, WIDTH, HEIGHT, WIDTH, HEIGHT, outline);
            c.texture(FILL, x + 1, y, WIDTH, HEIGHT, WIDTH, HEIGHT, outline);
            c.texture(FILL, x, y - 1, WIDTH, HEIGHT, WIDTH, HEIGHT, outline);
            c.texture(FILL, x, y + 1, WIDTH, HEIGHT, WIDTH, HEIGHT, outline);
        }
        c.texture(EMPTY, x, y, WIDTH, HEIGHT, WIDTH, HEIGHT, empty);
        int columns = columns(fraction);
        if (columns > 0) {
            c.texture(FILL, x + MARGIN, y, columns, HEIGHT, MARGIN, 0, columns, HEIGHT, WIDTH, HEIGHT, fill);
        }
    }

    /** Filled columns: none at 0, at least one above it, all of them only at 1. */
    private static int columns(double fraction) {
        if (!(fraction > 0)) return 0;
        return Math.max(1, (int) (COLUMNS * Math.min(1, fraction)));
    }
}
