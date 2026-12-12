package steelframe.impl.paint;

/**
 * Color arithmetic shared by the theme and the painters (origin: Dimensional Flux {@code DfStyle}, by the same author).
 * Colors are {@code 0xAARRGGBB} unless a method says {@code rgb}.
 */
public final class ColorMath {

    /** Brightness kept by neutral colors in the dark look. */
    public static final float DARKNESS = 0.32F;

    private ColorMath() {
    }

    /** {hue 0..1, saturation, lightness} of a color. */
    public static float[] hsl(int rgb) {
        float r = (rgb >> 16 & 0xFF) / 255f, g = (rgb >> 8 & 0xFF) / 255f, b = (rgb & 0xFF) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        float delta = max - min;
        float l = (max + min) / 2;
        float s = delta == 0 ? 0 : delta / (1 - Math.abs(2 * l - 1));
        float h = 0;
        if (delta != 0) {
            if (max == r) h = ((g - b) / delta) % 6;
            else if (max == g) h = (b - r) / delta + 2;
            else h = (r - g) / delta + 4;
            h /= 6;
            if (h < 0) h += 1;
        }
        return new float[]{h, s, l};
    }

    /** An opaque color from hue (0..1), saturation and lightness. */
    public static int hslToRgb(float h, float s, float l) {
        float c = (1 - Math.abs(2 * l - 1)) * s;
        float hh = h * 6, x = c * (1 - Math.abs(hh % 2 - 1));
        float rr, gg, bb;
        if (hh < 1) { rr = c; gg = x; bb = 0; }
        else if (hh < 2) { rr = x; gg = c; bb = 0; }
        else if (hh < 3) { rr = 0; gg = c; bb = x; }
        else if (hh < 4) { rr = 0; gg = x; bb = c; }
        else if (hh < 5) { rr = x; gg = 0; bb = c; }
        else { rr = c; gg = 0; bb = x; }
        float m = l - c / 2;
        return 0xFF000000 | channel(rr + m) << 16 | channel(gg + m) << 8 | channel(bb + m);
    }

    /** {@code rgb} with its hue and saturation (at most 0.75, never neon) at the given HSL lightness; opaque. */
    public static int withLightness(int rgb, float lightness) {
        float[] c = hsl(rgb);
        return hslToRgb(c[0], Math.min(0.75f, c[1]), lightness);
    }

    /** {@code color} with the hue {@code h}, keeping its saturation and lightness; opaque. */
    public static int hued(int color, float h) {
        float[] c = hsl(color);
        return 0xFF000000 | (hslToRgb(h, c[1], c[2]) & 0xFFFFFF);
    }

    /** {@code a} to {@code b} at {@code t} (0..1), as {@code 0xRRGGBB}. */
    public static int mix(int a, int b, float t) {
        int r = Math.round((a >> 16 & 0xFF) + ((b >> 16 & 0xFF) - (a >> 16 & 0xFF)) * t);
        int g = Math.round((a >> 8 & 0xFF) + ((b >> 8 & 0xFF) - (a >> 8 & 0xFF)) * t);
        int bb = Math.round((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t);
        return r << 16 | g << 8 | bb;
    }

    /** Channel-wise sum, clamped, as {@code 0xRRGGBB}. */
    public static int add(int a, int b) {
        int r = Math.min(255, (a >> 16 & 0xFF) + (b >> 16 & 0xFF));
        int g = Math.min(255, (a >> 8 & 0xFF) + (b >> 8 & 0xFF));
        int bb = Math.min(255, (a & 0xFF) + (b & 0xFF));
        return r << 16 | g << 8 | bb;
    }

    /**
     * A chrome color in the dark look: neutral colors keep {@link #DARKNESS} of their brightness, while saturated
     * ones keep their color, the more saturated the less they darken.
     */
    public static int darkChrome(int argb) {
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        float chroma = (Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b))) / 255.0F;
        float t = Math.max(0, Math.min(1, (chroma - 0.12F) / (0.35F - 0.12F)));
        float factor = DARKNESS + (1 - DARKNESS) * t * t * (3 - 2 * t);
        return (argb & 0xFF000000) | Math.round(r * factor) << 16 | Math.round(g * factor) << 8 | Math.round(b * factor);
    }

    private static int channel(float v) {
        return Math.round(Math.max(0, Math.min(1, v)) * 255);
    }
}
