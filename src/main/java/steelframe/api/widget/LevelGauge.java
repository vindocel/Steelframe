package steelframe.api.widget;

import java.util.function.DoubleSupplier;
import org.jspecify.annotations.Nullable;
import steelframe.api.paint.Canvas;
import steelframe.api.style.GaugeContent;
import steelframe.api.style.Style;

/**
 * A level gauge whose content the mod paints: the tank of {@link FluidGauge}, 64 pixels tall and 18 to 30 wide,
 * filling from the bottom with a {@link GaugeContent} (a color, a gradient, an animated texture). The content paints the
 * whole interior as if the gauge were full, and only the filled part shows.
 *
 * <p>The gauge is complete in every style. In a style that paints level gauges itself ({@link Style#levelGauge}), such
 * as the plain one, it takes that look, with the content of {@link #flat} when there is one; {@link #marks} and
 * {@link #background} belong to the library's own tank and do not change that look. The interior is 6 pixels narrower
 * and shorter than the gauge in the library's tank (12×58 at a width of 18) and 2 in the plain style (16×62), so a
 * content should follow the size it receives.
 *
 * <p>{@link #draw} paints the same gauge straight on a {@link Canvas}, for drawing outside a widget host (a recipe
 * viewer category).
 */
public final class LevelGauge extends Widget<LevelGauge> {

    /** Widest gauge and narrowest one. */
    public static final int MAX_WIDTH = FluidGauge.MAX_WIDTH, MIN_WIDTH = FluidGauge.MIN_WIDTH;
    /** Height of the gauge. */
    public static final int HEIGHT = FluidGauge.HEIGHT;
    private static final int FRAME = FluidGauge.FRAME, INTERIOR = HEIGHT - 2 * FRAME;
    /** Keeps a fraction such as 7/58 on its row after rounding. */
    private static final double ROUNDING = 1e-12;

    private final DoubleSupplier fraction;
    private final GaugeContent content;
    @Nullable
    private GaugeContent flat;
    private boolean marks = true, background = true;

    private LevelGauge(DoubleSupplier fraction, GaugeContent content) {
        super(MIN_WIDTH, HEIGHT);
        this.fraction = fraction;
        this.content = content;
    }

    /** A gauge 18 wide showing {@code fraction} (0..1) of {@code content}, with level marks and the tank behind it. */
    public static LevelGauge of(DoubleSupplier fraction, GaugeContent content) {
        return new LevelGauge(fraction, content);
    }

    /** The content in the styles that paint level gauges themselves, such as flat colors in the plain style. */
    public LevelGauge flat(GaugeContent content) {
        flat = content;
        return this;
    }

    /** Whether the library's tank shows its level marks, over the content; on by default. */
    public LevelGauge marks(boolean value) {
        marks = value;
        return this;
    }

    /**
     * Whether the library's tank shows its dark inside behind the content; on by default. Turn it off for a content that
     * covers the whole gauge: without it, the panel shows through the parts left empty.
     */
    public LevelGauge background(boolean value) {
        background = value;
        return this;
    }

    /** Only the width counts (18 to 30); the height is always 64. */
    @Override
    public LevelGauge size(int width, int height) {
        return super.size(Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, width)), HEIGHT);
    }

    @Override
    public LevelGauge width(int width) {
        return size(width, HEIGHT);
    }

    @Override
    protected boolean focusable() {
        return false;
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        paint(c, style, x, y, width, fraction.getAsDouble(), marks, background, content, flat);
    }

    /** Paints a gauge with level marks and the tank behind its content, as the other {@code draw}. */
    public static void draw(Canvas c, int x, int y, int width, double fraction, GaugeContent content) {
        draw(c, x, y, width, fraction, true, true, content, null);
    }

    /**
     * Paints a gauge at (x, y) on {@code canvas}, in its style, as the widget does.
     *
     * @param width      from 18 to 30; the gauge is 64 tall
     * @param fraction   from 0 to 1; {@code NaN} counts as 0
     * @param marks      whether the library's tank shows its level marks
     * @param background whether the library's tank shows its dark inside
     * @param content    paints the whole interior
     * @param flat       the content in the styles that paint level gauges themselves, or null to use {@code content}
     */
    public static void draw(Canvas c, int x, int y, int width, double fraction, boolean marks, boolean background,
                            GaugeContent content, @Nullable GaugeContent flat) {
        paint(c, c.style(), x, y, width, fraction, marks, background, content, flat);
    }

    private static void paint(Canvas c, Style style, int x, int y, int width, double fraction, boolean marks,
                              boolean background, GaugeContent content, @Nullable GaugeContent flat) {
        int w = Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, width));
        double level = fraction > 0 ? Math.min(1, fraction) : 0;
        GaugeContent own = flat != null ? flat : content;
        if (style.levelGauge(c, x, y, w, HEIGHT, level, false, (canvas, left, top, inner, tall) ->
                canvas.clip(left, top, inner, tall, () -> own.paint(canvas, left, top, inner, tall)))) {
            return;
        }
        FluidGauge.tank(c, x, y, w, background, false);
        int filled = (int) (INTERIOR * level + ROUNDING);
        if (filled > 0) {
            int inner = w - 2 * FRAME;
            c.clip(x + FRAME, y + FRAME + INTERIOR - filled, inner, filled,
                    () -> content.paint(c, x + FRAME, y + FRAME, inner, INTERIOR));
        }
        if (marks) FluidGauge.tank(c, x, y, w, false, true);
    }
}
