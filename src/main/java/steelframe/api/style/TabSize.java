package steelframe.api.style;

/**
 * The size of the side tabs of a screen or of a window: the button, the ear that holds it and the distance between
 * stacked tabs. {@link #STANDARD} is the Dimensional Flux size and the default; {@link #COMPACT} is the smaller tab of
 * the Dimensional Flux Miner machine screens. Both keep the button {@link Metrics#TAB_BUTTON_INSET} pixels from the
 * ear's outer edge and 3 pixels from the panel.
 */
public enum TabSize {

    /** 20×20 buttons on 28-pixel ears, stacked every 24 pixels. */
    STANDARD(Metrics.EAR, Metrics.TAB_BUTTON, Metrics.TAB_PITCH),
    /**
     * 18×18 buttons on 26-pixel ears, stacked every 22 pixels. As on every button, a pixel of fill stays around the
     * icon, so the drawing fits in 12×12: use the compact icons ({@code Icons.SETTINGS_COMPACT},
     * {@code Icons.SIDE_CONFIG_COMPACT}, {@code Icons.STATISTICS_COMPACT}) or any icon drawn that small.
     */
    COMPACT(Metrics.COMPACT_EAR, Metrics.COMPACT_TAB_BUTTON, Metrics.COMPACT_TAB_PITCH);

    private final int ear, button, pitch;

    TabSize(int ear, int button, int pitch) {
        this.ear = ear;
        this.button = button;
        this.pitch = pitch;
    }

    /** Width of the ear, band included. */
    public int ear() {
        return ear;
    }

    /** Side of the tab button. */
    public int button() {
        return button;
    }

    /** Distance between stacked tab buttons (the button and a 4-pixel gap). */
    public int pitch() {
        return pitch;
    }

    /** Left edge of a left tab button inside its ear (a right tab mirrors it). */
    public int inset() {
        return Metrics.TAB_BUTTON_INSET;
    }

    /** Height of an ear holding {@code count} stacked tabs. */
    public int stackedEarHeight(int count) {
        return 8 + count * pitch - 4;
    }

    /** Height of the ear of a tab placed on its own (at a given height rather than stacked). */
    public int singleEarHeight() {
        return pitch + 4;
    }
}
