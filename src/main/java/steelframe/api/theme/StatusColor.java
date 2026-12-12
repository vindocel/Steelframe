package steelframe.api.theme;

/**
 * Fixed colors for a lit switch block or selector cell whose meaning is a status rather than "selected": danger in
 * red, ready in green, and so on. {@link #SILVER} is the neutral lit cell of a default choice. Each holds the tones of
 * a lit switch block (top, fill, bottom) and of a lit selector cell (top, left, fill), all opaque.
 */
public enum StatusColor {
    /** Danger, off by fault. */
    RED(0xC4675C, 0xA33D36, 0x7A2E28, 0xC4675C, 0xBA5A51, 0xA33D36),
    /** The Steelframe teal. */
    CYAN(0x4D9BA3, 0x26858F, 0x1E6069, 0x4D9BA3, 0x41949D, 0x26858F),
    /** Ready, safe. */
    GREEN(0x5D9566, 0x397E45, 0x2B5B39, 0x5D9566, 0x528E5C, 0x397E45),
    /** Caution. */
    YELLOW(0xCDAB60, 0xBD902E, 0x8E6C22, 0xCDAB60, 0xC8A352, 0xBD902E),
    /** Cold, liquid. */
    BLUE(0x699CBC, 0x397DA7, 0x2B5E7D, 0x699CBC, 0x5B93B6, 0x397DA7),
    /** The neutral lit cell of a default choice. */
    SILVER(0xB5C1C7, 0x9EADB5, 0x768288, 0xB5C1C7, 0xAEBBC2, 0x9EADB5);

    /** Tones of a lit switch block: top line, fill, bottom line; of a lit selector cell: top line, left line, fill. */
    public final int switchTop, switchFill, switchBottom, cellTop, cellLeft, cellFill;

    StatusColor(int switchTop, int switchFill, int switchBottom, int cellTop, int cellLeft, int cellFill) {
        this.switchTop = 0xFF000000 | switchTop;
        this.switchFill = 0xFF000000 | switchFill;
        this.switchBottom = 0xFF000000 | switchBottom;
        this.cellTop = 0xFF000000 | cellTop;
        this.cellLeft = 0xFF000000 | cellLeft;
        this.cellFill = 0xFF000000 | cellFill;
    }
}
