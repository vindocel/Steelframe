package steelframe.api.theme;

import steelframe.impl.paint.ColorMath;

/**
 * The accent of a screen: one color (a network color, a machine color, a color the player picked) from which every
 * colored part of the Steelframe look is derived, so changing it once recolors the whole screen. Selected buttons and
 * lit switches take a deep shade of it (dark enough for white icons), the hover outline a light shade, the metal band
 * a dark muted shade, and the glass displays and their text its hue. Grey, black and white colors keep the plain steel
 * and the navy glass. {@link #DEFAULT} is the teal of the Steelframe look.
 *
 * <p>Instances are immutable and cheap to keep; build them once per color, not every frame.
 */
public final class Accent {

    /** The Steelframe teal: plain steel band, navy glass, cyan text. */
    public static final Accent DEFAULT = new Accent(-1);

    private static final int FILL = 0xFF26858F, TOP = 0xFF4D9BA3, BOTTOM = 0xFF1E6069, HOVER = 0xFF4AABB9;
    private static final int GLASS_TOP = 0x14243A, GLASS_BOTTOM = 0x1F3852, GLASS_RIM = 0x0F1A2B;
    private static final int DISPLAY_TEXT = 0xFF52D9DB, DISPLAY_LABEL = 0xFF5E9CA8, DISPLAY_LINE = 0xFF3E6E7A;

    private final int rgb;
    private final int fill, top, bottom, hover, displayAccent;
    private final int glassTop, glassBottom, glassRim, displayText, displayLabel, displayLine;
    private final float hue;
    /** Hue and saturation of the source color, for the band shade; -1 for the default. */
    private final float ownHue, ownSaturation;
    /** Band tones already worked out for this accent (a screen asks for the same few tones every frame). */
    private final BandTone[] bandTones = new BandTone[16];

    /** One band tone; immutable, so it may be read from any thread once stored. */
    private record BandTone(int steel, int tone) {
    }

    private Accent(int rgb) {
        this.rgb = rgb;
        if (rgb < 0) {
            fill = FILL;
            top = TOP;
            bottom = BOTTOM;
            hover = HOVER;
            displayAccent = DISPLAY_TEXT;
        } else {
            fill = ColorMath.withLightness(rgb, 0.36f);
            top = ColorMath.withLightness(rgb, 0.50f);
            bottom = ColorMath.withLightness(rgb, 0.24f);
            hover = ColorMath.withLightness(rgb, 0.58f);
            displayAccent = ColorMath.withLightness(rgb, 0.66f);
        }
        float[] c = rgb < 0 ? null : ColorMath.hsl(rgb);
        ownHue = c == null ? -1 : c[0];
        ownSaturation = c == null ? -1 : c[1];
        if (c == null || c[1] < 0.15f) {
            hue = -1;
            glassTop = GLASS_TOP;
            glassBottom = GLASS_BOTTOM;
            glassRim = GLASS_RIM;
            displayText = DISPLAY_TEXT;
            displayLabel = DISPLAY_LABEL;
            displayLine = DISPLAY_LINE;
        } else {
            hue = c[0];
            glassTop = ColorMath.hued(GLASS_TOP, hue) & 0xFFFFFF;
            glassBottom = ColorMath.hued(GLASS_BOTTOM, hue) & 0xFFFFFF;
            glassRim = ColorMath.hued(GLASS_RIM, hue) & 0xFFFFFF;
            displayText = ColorMath.hued(DISPLAY_TEXT, hue);
            displayLabel = ColorMath.hued(DISPLAY_LABEL, hue);
            displayLine = ColorMath.hued(DISPLAY_LINE, hue);
        }
    }

    /**
     * The accent derived from a color.
     *
     * @param rgb the color as {@code 0xRRGGBB} (alpha ignored), or a negative value for {@link #DEFAULT}
     * @return the accent; grey, black and white colors give steel and navy glass with their own controls shade
     */
    public static Accent of(int rgb) {
        return rgb < 0 ? DEFAULT : new Accent(rgb & 0xFFFFFF);
    }

    /** The source color as {@code 0xRRGGBB}, or -1 for {@link #DEFAULT}. */
    public int rgb() {
        return rgb;
    }

    /** Whether the glass and the band keep their neutral navy and steel (the default and grey colors). */
    public boolean neutral() {
        return hue < 0;
    }

    /** Fill of a selected button and of the lit block of a switch (opaque). */
    public int fill() {
        return fill;
    }

    /** Top line of a lit block or cell (opaque). */
    public int litTop() {
        return top;
    }

    /** Bottom line of a lit block (opaque). */
    public int litBottom() {
        return bottom;
    }

    /** Outline of the component under the mouse, of a focused field and of a selected list row (opaque). */
    public int hover() {
        return hover;
    }

    /** Lines and highlights inside a glass display (opaque). */
    public int displayAccent() {
        return displayAccent;
    }

    /** Text of the glass displays (opaque). */
    public int displayText() {
        return displayText;
    }

    /** Labels of the glass displays (opaque). */
    public int displayLabel() {
        return displayLabel;
    }

    /** Axis and separator lines of the glass displays (opaque). */
    public int displayLine() {
        return displayLine;
    }

    /** Top of the glass gradient, {@code 0xRRGGBB}. */
    public int glassTop() {
        return glassTop;
    }

    /** Bottom of the glass gradient, {@code 0xRRGGBB}. */
    public int glassBottom() {
        return glassBottom;
    }

    /** Dark rim around the glass, {@code 0xRRGGBB}. */
    public int glassRim() {
        return glassRim;
    }

    /** Hue (0..1) the glass and its text take, or -1 when they keep the navy and cyan. */
    public float hue() {
        return hue;
    }

    /**
     * A color of the steel band in the shade of this accent: the accent hue with little saturation, at a lower
     * lightness than the steel, so the frame looks like dark tinted metal. The default keeps the steel; grey colors keep
     * it a little darker.
     *
     * @param steelArgb a tone of the steel band
     * @return the tone for this accent
     */
    public int band(int steelArgb) {
        if (rgb < 0) {
            return steelArgb;
        }
        int slot = (steelArgb ^ (steelArgb >>> 16)) & (bandTones.length - 1);
        BandTone known = bandTones[slot];
        if (known != null && known.steel() == steelArgb) {
            return known.tone();
        }
        int tone = bandTone(steelArgb);
        bandTones[slot] = new BandTone(steelArgb, tone);
        return tone;
    }

    private int bandTone(int steelArgb) {
        float[] steel = ColorMath.hsl(steelArgb);
        if (ownSaturation < 0.15f) {
            return (steelArgb & 0xFF000000) | (ColorMath.hslToRgb(steel[0], steel[1], steel[2] * 0.9f) & 0xFFFFFF);
        }
        float saturation = Math.min(0.42f, ownSaturation * 0.55f);
        return (steelArgb & 0xFF000000) | (ColorMath.hslToRgb(ownHue, saturation, steel[2] * 0.82f) & 0xFFFFFF);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Accent accent && accent.rgb == rgb;
    }

    @Override
    public int hashCode() {
        return rgb;
    }

    @Override
    public String toString() {
        return rgb < 0 ? "Accent[default]" : String.format("Accent[#%06X]", rgb);
    }
}
