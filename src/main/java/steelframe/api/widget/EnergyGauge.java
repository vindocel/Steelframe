package steelframe.api.widget;

import java.util.function.DoubleSupplier;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
*///?}
import steelframe.api.Steelframe;
import steelframe.api.paint.Canvas;
import steelframe.api.style.GaugeContent;
import steelframe.api.style.Style;

/**
 * The energy bar of the three mods: a framed vertical bar whose shimmering fill (42 frames, one every 100 ms) grows
 * from the bottom. The art is 14 pixels wide (3-pixel borders around an 8-pixel fill) and at most 72 tall; wider bars
 * keep the borders at their pixel size and widen only the middle, shorter ones keep the top border and the
 * bottom-aligned marks (origin: Bigger Reactors Rework {@code EnergyBar} and the energy art of the three mods, by the
 * same author). By default the fill keeps its blue; {@link #inAccent()} draws a neutral fill in the screen accent.
 *
 * <p>{@link #horizontal(DoubleSupplier)} lays the bar on its side: 14 pixels tall, as long as wanted (the frame's
 * middle and the shimmer repeat, never stretched), filling from the left. {@link #draw} and {@link #drawHorizontal}
 * paint the same bar straight on a {@link Canvas}, for drawing outside a widget host (a recipe viewer category).
 *
 * <p>In a style with its own level gauge ({@link Style#levelGauge}), such as the plain one, the bar takes that look, at
 * the same size, in one energy blue or in the accent.
 */
public final class EnergyGauge extends Widget<EnergyGauge> {

    //? if >=26.1 {
    private static final Identifier EMPTY = Steelframe.id("textures/gui/gauge/energy_empty.png");
    private static final Identifier SHIMMER = Steelframe.id("textures/gui/gauge/energy_shimmer_sheet.png");
    private static final Identifier SHIMMER_NEUTRAL = Steelframe.id("textures/gui/gauge/energy_shimmer_sheet_neutral.png");
    /** Textures of the gauge, protected from resource packs by the library. */
    public static final Identifier[] TEXTURES = {EMPTY, SHIMMER, SHIMMER_NEUTRAL};
    //?} else {
    /*private static final ResourceLocation EMPTY = Steelframe.id("textures/gui/gauge/energy_empty.png");
    private static final ResourceLocation SHIMMER = Steelframe.id("textures/gui/gauge/energy_shimmer_sheet.png");
    private static final ResourceLocation SHIMMER_NEUTRAL = Steelframe.id("textures/gui/gauge/energy_shimmer_sheet_neutral.png");
    /^* Textures of the gauge, protected from resource packs by the library. ^/
    public static final ResourceLocation[] TEXTURES = {EMPTY, SHIMMER, SHIMMER_NEUTRAL};
    *///?}

    private static final int TEXTURE_WIDTH = 14, FRAME_HEIGHT = 72, BORDER = 3, FILL_WIDTH = 8, FILL_HEIGHT = 66;
    private static final int FRAMES = 42;
    private static final long FRAME_MS = 100;
    /** Energy blue of the bar in a style that paints level gauges itself. */
    private static final int FLAT = 0xFF2FC4E8;

    private final DoubleSupplier fraction;
    private boolean accent, horizontal;

    private EnergyGauge(DoubleSupplier fraction) {
        super(TEXTURE_WIDTH, FRAME_HEIGHT);
        this.fraction = fraction;
    }

    /** A bar showing {@code fraction} (0..1) of its capacity. */
    public static EnergyGauge of(DoubleSupplier fraction) {
        return new EnergyGauge(fraction);
    }

    /** A bar laid on its side, 72 long by default (change it with {@link #width(int)}), filling from the left. */
    public static EnergyGauge horizontal(DoubleSupplier fraction) {
        return new EnergyGauge(fraction).horizontal();
    }

    /** Lays the bar on its side: 14 pixels tall, its width the length, filling from the left. */
    public EnergyGauge horizontal() {
        if (!horizontal) {
            horizontal = true;
            int length = Math.max(height, 2 * BORDER);
            this.width = length;
            this.height = TEXTURE_WIDTH;
        }
        return this;
    }

    /** Only the width counts on a horizontal bar (its length); the height stays 14. */
    @Override
    public EnergyGauge size(int width, int height) {
        return super.size(width, horizontal ? TEXTURE_WIDTH : height);
    }

    /** Fraction of a bar for any stored and capacity values (negative, zero or beyond an int). */
    public static double fraction(long stored, long capacity) {
        if (capacity <= 0 || stored <= 0) return 0;
        return stored >= capacity ? 1 : (double) stored / (double) capacity;
    }

    /** Draws the fill in the screen accent instead of the energy blue. */
    public EnergyGauge inAccent() {
        accent = true;
        return this;
    }

    @Override
    protected boolean focusable() {
        return false;
    }

    private static GaugeContent flat(Canvas c, int x, boolean inAccent) {
        return GaugeContent.color(inAccent ? c.accentAt(x).hover() : FLAT);
    }

    private static void frameBand(Canvas c, int x, int y, int width, int v, int h, int tint) {
        int middle = width - 2 * BORDER;
        c.texture(EMPTY, x, y, BORDER, h, 0, v, BORDER, h, TEXTURE_WIDTH, FRAME_HEIGHT, tint);
        c.texture(EMPTY, x + BORDER, y, middle, h, BORDER, v, FILL_WIDTH, h, TEXTURE_WIDTH, FRAME_HEIGHT, tint);
        c.texture(EMPTY, x + width - BORDER, y, BORDER, h, TEXTURE_WIDTH - BORDER, v, BORDER, h, TEXTURE_WIDTH,
                FRAME_HEIGHT, tint);
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        if (horizontal) drawHorizontal(c, x, y, width, fraction.getAsDouble(), accent);
        else draw(c, x, y, width, height, fraction.getAsDouble(), accent);
    }

    /**
     * Paints a vertical bar on {@code canvas}, as the widget does: {@code width} at least 14, {@code height} at most 72,
     * {@code fraction} from 0 to 1, in the screen accent when {@code inAccent}.
     */
    public static void draw(Canvas c, int x, int y, int width, int height, double fraction, boolean inAccent) {
        int w = Math.max(TEXTURE_WIDTH, width);
        int h = Math.max(2 * BORDER, Math.min(FRAME_HEIGHT, height));
        if (c.style().levelGauge(c, x, y, w, h, fraction, false, flat(c, x, inAccent))) return;
        int tint = c.theme().chrome(0xFFFFFFFF);
        boolean accent = inAccent;
        frameBand(c, x, y, w, 0, BORDER, tint);
        frameBand(c, x, y + BORDER, w, FRAME_HEIGHT - (h - BORDER), h - BORDER, tint);
        int area = h - 2 * BORDER;
        double f = fraction;
        double safe = Double.isNaN(f) ? 0 : Math.max(0, Math.min(1, f));
        int filled = (int) Math.round(area * safe);
        if (filled > 0) {
            int frame = (int) ((Util.getMillis() / FRAME_MS) % FRAMES);
            //? if >=26.1 {
            Identifier sheet = accent ? SHIMMER_NEUTRAL : SHIMMER;
            //?} else {
            /*ResourceLocation sheet = accent ? SHIMMER_NEUTRAL : SHIMMER;
            *///?}
            int fillTint = accent ? c.accentAt(x).hover() : 0xFFFFFFFF;
            c.texture(sheet, x + BORDER, y + BORDER + area - filled, w - 2 * BORDER, filled,
                    0, frame * FILL_HEIGHT + FILL_HEIGHT - filled, FILL_WIDTH, filled, FILL_WIDTH, FILL_HEIGHT * FRAMES,
                    fillTint);
        }
    }

    /**
     * Paints the bar laid on its side on {@code canvas}: {@code length} pixels long (at least 6) and 14 tall, filling
     * from the left with {@code fraction} (0 to 1), in the screen accent when {@code inAccent}. The frame's middle and
     * the shimmer repeat along the length; no pixel is stretched.
     */
    public static void drawHorizontal(Canvas c, int x, int y, int length, double fraction, boolean inAccent) {
        int len = Math.max(2 * BORDER, length);
        if (c.style().levelGauge(c, x, y, len, TEXTURE_WIDTH, fraction, true, flat(c, x, inAccent))) return;
        int tint = c.theme().chrome(0xFFFFFFFF);
        int area = len - 2 * BORDER;
        double safe = Double.isNaN(fraction) ? 0 : Math.max(0, Math.min(1, fraction));
        int filled = (int) Math.round(area * safe);
        int frame = (int) ((Util.getMillis() / FRAME_MS) % FRAMES);
        int fillTint = inAccent ? c.accentAt(x).hover() : 0xFFFFFFFF;
        // the vertical bar turned a quarter: its bottom, where the fill starts, lands on the left
        steelframe.impl.paint.Turn.quarter(c, x + len, y, () -> {
            c.texture(EMPTY, 0, 0, TEXTURE_WIDTH, BORDER, 0, 0, TEXTURE_WIDTH, BORDER, TEXTURE_WIDTH, FRAME_HEIGHT, tint);
            for (int pos = BORDER; pos < len - BORDER; pos += FILL_HEIGHT) {
                int piece = Math.min(FILL_HEIGHT, len - BORDER - pos);
                c.texture(EMPTY, 0, pos, TEXTURE_WIDTH, piece, 0, BORDER, TEXTURE_WIDTH, piece, TEXTURE_WIDTH,
                        FRAME_HEIGHT, tint);
            }
            c.texture(EMPTY, 0, len - BORDER, TEXTURE_WIDTH, BORDER, 0, FRAME_HEIGHT - BORDER, TEXTURE_WIDTH, BORDER,
                    TEXTURE_WIDTH, FRAME_HEIGHT, tint);
            for (int drawn = 0; drawn < filled; drawn += FILL_HEIGHT) {
                int piece = Math.min(FILL_HEIGHT, filled - drawn);
                c.texture(inAccent ? SHIMMER_NEUTRAL : SHIMMER, BORDER, BORDER + area - drawn - piece, FILL_WIDTH, piece,
                        0, frame * FILL_HEIGHT + FILL_HEIGHT - piece, FILL_WIDTH, piece, FILL_WIDTH,
                        FILL_HEIGHT * FRAMES, fillTint);
            }
        });
    }
}
