package steelframe.api.theme;

import org.jspecify.annotations.Nullable;
import steelframe.impl.paint.ColorMath;

/**
 * How a screen is colored: the light or dark look, the {@link Accent}, an optional second accent for the right half of
 * the screen ({@code split}), and the {@link Metal} of the band. A theme is immutable; the {@code with...} methods
 * return a changed copy, so a mod keeps one theme per screen and swaps it when the player changes a setting.
 *
 * @param dark   the dark look: neutral chrome darkens, saturated accents keep their color, panel text turns light
 * @param accent the accent of the screen
 * @param split  a second accent for the right half of every window (its band, right ears and the controls drawn
 *               there), or null; Dimensional Flux uses it while a backup network feeds a device
 * @param metal  the metal of the band and ears
 * @param fixedMetal whether the band and ears keep the colors of the metal in the dark look instead of darkening with
 *               the panel; off unless you ask for it ({@link #withFixedMetal})
 */
public record Theme(boolean dark, Accent accent, @Nullable Accent split, Metal metal, boolean fixedMetal) {

    /** Light look, default accent, steel. */
    public static final Theme LIGHT = new Theme(false, Accent.DEFAULT, null, Metal.STEEL);
    /** Dark look, default accent, steel. */
    public static final Theme DARK = new Theme(true, Accent.DEFAULT, null, Metal.STEEL);

    /** Panel of the light look; the dark panel is {@code chrome(PANEL)}. */
    public static final int PANEL = 0xFFC6C6C6;
    /** Panel text in the light look. */
    public static final int TEXT = 0xFF404040;
    /** Secondary panel text in the light look. */
    public static final int TEXT_MUTED = 0xFF6B6B6B;
    /** Panel text in the dark look. */
    public static final int TEXT_DARK = 0xFFD0D0D0;

    /** Fills in the default accent and metal when null. */
    public Theme {
        if (accent == null) accent = Accent.DEFAULT;
        if (metal == null) metal = Metal.STEEL;
    }

    /** A theme whose band and ears darken with the panel in the dark look. */
    public Theme(boolean dark, Accent accent, @Nullable Accent split, Metal metal) {
        this(dark, accent, split, metal, false);
    }

    /** This theme in the light or dark look. */
    public Theme withDark(boolean value) {
        return new Theme(value, accent, split, metal, fixedMetal);
    }

    /** This theme with another accent. */
    public Theme withAccent(Accent value) {
        return new Theme(dark, value, split, metal, fixedMetal);
    }

    /** This theme with the accent of {@code rgb} ({@code 0xRRGGBB}, negative for the default). */
    public Theme withAccent(int rgb) {
        return withAccent(Accent.of(rgb));
    }

    /** This theme with a second accent on the right half of each window, or none with null. */
    public Theme withSplit(@Nullable Accent value) {
        return new Theme(dark, accent, value, metal, fixedMetal);
    }

    /** This theme with another metal. */
    public Theme withMetal(Metal value) {
        return new Theme(dark, accent, split, value, fixedMetal);
    }

    /**
     * This theme with a frame that looks the same in both looks: with true, the metal band around the panel (rivets and
     * the line next to the panel included) and the side-tab ears of the screen and its windows keep the exact colors of
     * the {@link Metal} in the dark look, while the panel and everything on it still darken. Use it when the frame has
     * the color of the block the screen belongs to. {@link Metal#STEEL} still takes the shade of the accent. Off by
     * default; it changes nothing in the light look or in {@link steelframe.api.style.Styles#PLAIN}.
     */
    public Theme withFixedMetal(boolean value) {
        return new Theme(dark, accent, split, metal, value);
    }

    /** A neutral chrome color in this look: unchanged in the light look, darkened in the dark one. */
    public int chrome(int argb) {
        return dark ? ColorMath.darkChrome(argb) : argb;
    }

    /** The panel color. */
    public int panel() {
        return chrome(PANEL);
    }

    /** Panel text. */
    public int text() {
        return dark ? TEXT_DARK : TEXT;
    }

    /** Secondary panel text. */
    public int textMuted() {
        return dark ? 0xFF8A8A8A : TEXT_MUTED;
    }

    /**
     * A text color that stays readable on the panel: greys snap to the panel text color, saturated colors are darkened
     * on the light panel and brightened on the dark one.
     */
    public int readable(int color) {
        int r = color >> 16 & 0xFF, g = color >> 8 & 0xFF, b = color & 0xFF;
        float luminance = (0.299f * r + 0.587f * g + 0.114f * b) / 255f;
        int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        if (dark) {
            if (max - min < 40) {
                return luminance < 0.55f ? TEXT_DARK : 0xFF000000 | (color & 0xFFFFFF);
            }
            if (luminance < 0.55f) {
                float k = 0.55f / Math.max(luminance, 0.05f);
                r = Math.min(255, (int) (r * k));
                g = Math.min(255, (int) (g * k));
                b = Math.min(255, (int) (b * k));
            }
            return 0xFF000000 | r << 16 | g << 8 | b;
        }
        if (max - min < 40) {
            return luminance > 0.55f ? TEXT : (0xFF000000 | (color & 0xFFFFFF));
        }
        if (luminance > 0.45f) {
            float k = 0.45f / luminance;
            r = (int) (r * k);
            g = (int) (g * k);
            b = (int) (b * k);
        }
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** Text whose light formatting codes ({@code §a}, {@code §e}, ...) are swapped for darker ones on the light panel. */
    public String readable(@Nullable String text) {
        if (dark || text == null || text.indexOf('§') < 0) {
            return text;
        }
        return text.replace("§a", "§2").replace("§b", "§3").replace("§e", "§6")
                .replace("§f", "§8").replace("§7", "§8").replace("§d", "§5")
                .replace("§9", "§1");
    }

    /** Section headings of statistics lists, in the accent hue. */
    public int headingColor() {
        int base = dark ? 0xFF7CC4CC : 0xFF2A6E78;
        return accent.hue() < 0 ? base : ColorMath.hued(base, accent.hue());
    }

    /** Input and generation figures (green), readable on the panel. */
    public int inputColor() {
        return dark ? 0xFF69D18A : 0xFF2E8B47;
    }

    /** Output and consumption figures (red), readable on the panel. */
    public int outputColor() {
        return dark ? 0xFFE77B70 : 0xFFB8463C;
    }

    /** A warning on the panel (amber), readable in both looks. */
    public int warningColor() {
        return dark ? 0xFFFFD04A : 0xFFA8601C;
    }

    /** An error or refusal on the panel (red), readable in both looks. */
    public int errorColor() {
        return readable(0xFFA82020);
    }

    /**
     * Ink in the color {@code rgb} for text drawn over a gauge on the panel: a deep shade in the light look, a bright one
     * in the dark look; grey colors keep the panel text color.
     */
    public int ink(int rgb) {
        float[] c = ColorMath.hsl(rgb);
        if (c[1] < 0.15f) {
            return chrome(TEXT);
        }
        return ColorMath.withLightness(rgb, dark ? 0.82f : 0.18f);
    }
}
