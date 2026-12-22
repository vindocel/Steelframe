package steelframe.api.style;

/**
 * Standard sizes, in GUI pixels, shared by every style so a screen laid out once fits any of them (the Dimensional
 * Flux standard).
 */
public final class Metrics {

    /** Width of the metal band outside a panel. */
    public static final int BAND = 4;
    /** Width of a side-tab ear, band included. */
    public static final int EAR = 28;
    /** Side of a tab button. */
    public static final int TAB_BUTTON = 20;
    /** Left edge of a left tab button inside its ear (a right tab mirrors it). */
    public static final int TAB_BUTTON_INSET = 5;
    /** Distance between stacked tab buttons. */
    public static final int TAB_PITCH = 24;
    /** Width of a compact side-tab ear, band included ({@link TabSize#COMPACT}). */
    public static final int COMPACT_EAR = 26;
    /** Side of a compact tab button ({@link TabSize#COMPACT}). */
    public static final int COMPACT_TAB_BUTTON = 18;
    /** Distance between stacked compact tab buttons ({@link TabSize#COMPACT}). */
    public static final int COMPACT_TAB_PITCH = 22;
    /** Height of a floating window's top bar. */
    public static final int WINDOW_BAR = 16;
    /** Side of a window's close button. */
    public static final int CLOSE_BUTTON = 10;
    /** Side of an action button (edit, highlight, delete in rows). */
    public static final int ACTION_BUTTON = 14;
    /** Side of the icon on an action button. */
    public static final int ACTION_ICON = 8;
    /** Height of a text button. */
    public static final int BUTTON_HEIGHT = 20;
    /** Size of an on/off switch. */
    public static final int SWITCH_WIDTH = 31, SWITCH_HEIGHT = 14;
    /** Segments of a gauge. */
    public static final int GAUGE_SEGMENTS = 10;
    /** Height of a slider knob. */
    public static final int SLIDER_HEIGHT = 12;
    /** Size of the progress arrow. */
    public static final int PROGRESS_ARROW_WIDTH = 24, PROGRESS_ARROW_HEIGHT = 18;
    /** Height of a text field. */
    public static final int FIELD_HEIGHT = 14;

    private Metrics() {
    }

    /** Width of a selector of {@code cells} cells at the switch height (2 cells are as wide as a switch). */
    public static int selectorWidth(int cells) {
        return selectorWidth(cells, SWITCH_HEIGHT);
    }

    /**
     * Width of a selector of {@code cells} cells {@code height} tall: each cell is {@code height - 6} tall and 4 wider
     * than tall, 2 pixels apart, inside a 3-pixel frame, so the selector grows with its cells and its height.
     */
    public static int selectorWidth(int cells, int height) {
        return 6 + selectorPitch(height) * cells - 2;
    }

    /** Width of one selector cell plus the gap to the next, for a selector {@code height} tall. */
    public static int selectorPitch(int height) {
        return Math.max(6, height - 6) + 4 + 2;
    }
}
