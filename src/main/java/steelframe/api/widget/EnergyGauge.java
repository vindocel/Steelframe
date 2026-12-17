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
import steelframe.api.style.Style;

/**
 * The energy bar of the three mods: a framed vertical bar whose shimmering fill (42 frames, one every 100 ms) grows
 * from the bottom. The art is 14 pixels wide (3-pixel borders around an 8-pixel fill) and at most 72 tall; wider bars
 * keep the borders at their pixel size and widen only the middle, shorter ones keep the top border and the
 * bottom-aligned marks (origin: Bigger Reactors Rework {@code EnergyBar} and the energy art of the three mods, by the
 * same author). By default the fill keeps its blue; {@link #inAccent()} draws a neutral fill in the screen accent.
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

    private final DoubleSupplier fraction;
    private boolean accent;

    private EnergyGauge(DoubleSupplier fraction) {
        super(TEXTURE_WIDTH, FRAME_HEIGHT);
        this.fraction = fraction;
    }

    /** A bar showing {@code fraction} (0..1) of its capacity. */
    public static EnergyGauge of(DoubleSupplier fraction) {
        return new EnergyGauge(fraction);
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

    private void frameBand(Canvas c, int x, int y, int width, int v, int h, int tint) {
        int middle = width - 2 * BORDER;
        c.texture(EMPTY, x, y, BORDER, h, 0, v, BORDER, h, TEXTURE_WIDTH, FRAME_HEIGHT, tint);
        c.texture(EMPTY, x + BORDER, y, middle, h, BORDER, v, FILL_WIDTH, h, TEXTURE_WIDTH, FRAME_HEIGHT, tint);
        c.texture(EMPTY, x + width - BORDER, y, BORDER, h, TEXTURE_WIDTH - BORDER, v, BORDER, h, TEXTURE_WIDTH,
                FRAME_HEIGHT, tint);
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        int w = Math.max(TEXTURE_WIDTH, width);
        int h = Math.max(2 * BORDER, Math.min(FRAME_HEIGHT, height));
        int tint = c.theme().chrome(0xFFFFFFFF);
        frameBand(c, x, y, w, 0, BORDER, tint);
        frameBand(c, x, y + BORDER, w, FRAME_HEIGHT - (h - BORDER), h - BORDER, tint);
        int area = h - 2 * BORDER;
        double f = fraction.getAsDouble();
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
}
