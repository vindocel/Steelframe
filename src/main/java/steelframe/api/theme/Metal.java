package steelframe.api.theme;

import steelframe.impl.paint.ColorMath;

/**
 * The metal of the band around a Steelframe panel and of its side-tab ears: ten tones, from the dark outline to the
 * rivets. {@link #STEEL} is the blue-grey steel and is the only metal that takes the shade of the screen's
 * {@link Accent}; the other presets keep their own tones (the casing metals of Bigger Reactors Rework, so a screen can
 * match the block it belongs to). Mods may build their own with the constructor.
 *
 * @param outline    outer outline, with chamfered corners
 * @param lightTop   light bevel along the top
 * @param lightSide  light bevel along the left
 * @param shade      shade along the bottom and right
 * @param body       the band itself
 * @param inner      line between band and panel on the top and left
 * @param innerLight line between band and panel on the bottom and right
 * @param rivetLight lit pixel of a rivet
 * @param rivetMid   middle pixels of a rivet
 * @param rivetDark  shaded pixel of a rivet
 */
public record Metal(int outline, int lightTop, int lightSide, int shade, int body, int inner, int innerLight,
                    int rivetLight, int rivetMid, int rivetDark) {

    /** The blue-grey steel of the Steelframe look; tinted by the screen accent. */
    public static final Metal STEEL = new Metal(0xFF0E141F, 0xFFB6CCDB, 0xFF7D90A3, 0xFF2E3644, 0xFF4E5A6B,
            0xFF2A323D, 0xFF6D7C8E, 0xFFC9D6E0, 0xFF6D7C8E, 0xFF1E2631);
    /** Dark grey, as a reactor casing. */
    public static final Metal DARK_GREY = new Metal(0xFF0D0D0D, 0xFF8A8A8A, 0xFF5E5E5E, 0xFF2A2A2A, 0xFF444444,
            0xFF222222, 0xFF585858, 0xFF979797, 0xFF6D6D6D, 0xFF1A1A1A);
    /** Light blue-grey, as a turbine casing. */
    public static final Metal LIGHT_BLUE_GREY = new Metal(0xFF1D2529, 0xFFE2E6E8, 0xFFC3C9CC, 0xFF5F6F77, 0xFF9BA5AA,
            0xFF4A575E, 0xFF7D8A90, 0xFFF2F4F5, 0xFF7D8A90, 0xFF3C474D);
    /** Reddish brown, as a heat exchanger casing. */
    public static final Metal REDDISH_BROWN = new Metal(0xFF170F0B, 0xFFA57B64, 0xFF7A5240, 0xFF3A271E, 0xFF5E4032,
            0xFF2E1F17, 0xFF684637, 0xFFB0A39C, 0xFF6D6D6D, 0xFF241812);
    /** Warm off-white, as a battery casing. */
    public static final Metal WARM_WHITE = new Metal(0xFF25241F, 0xFFF0EEE6, 0xFFE1DED2, 0xFF7F7D74, 0xFFC9C6BA,
            0xFF6E6C64, 0xFF9B998F, 0xFFFAF9F4, 0xFF9B998F, 0xFF55534C);
    /** Medium grey, as a processing machine. */
    public static final Metal MEDIUM_GREY = new Metal(0xFF111111, 0xFFA6A6A6, 0xFF7C7C7C, 0xFF393939, 0xFF5A5A5A,
            0xFF2D2D2D, 0xFF6D6D6D, 0xFFB4B4B4, 0xFF7C7C7C, 0xFF262626);

    /** Whether the band takes the shade of the screen accent (only {@link #STEEL}). */
    public boolean followsAccent() {
        return this.equals(STEEL);
    }

    /**
     * Outline of the component under the mouse on a screen of this metal: the tone of the band in the light shade an
     * accent uses for it (opaque). {@link steelframe.api.paint.Canvas#hoverAt} says when it applies.
     */
    public int hover() {
        return ColorMath.withLightness(body, 0.58f);
    }
}
