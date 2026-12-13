package steelframe.api.guide;

/**
 * The colors of a guide: the book's covers, corners, ribbon and paper on the screen, and the inks printed on the
 * pages. Take them from the mod's own book texture so the open book matches the book in the hand.
 *
 * @param paper      page paper
 * @param paperLight the page's outer edge
 * @param paperEdge  the stacked page edges under the open pages
 * @param paperEdgeDark the shadow of the page block
 * @param cover      the cover
 * @param coverLight the cover's lit bevel
 * @param coverDark  the cover's outline and the spine
 * @param corner     the metal corners and the spine bands
 * @param cornerDark the corners' outline
 * @param rivet      the rivet in each corner
 * @param ribbon     the ribbon back to the contents
 * @param ribbonLight the ribbon's highlight
 * @param body       ink of the text
 * @param heading    ink of headings and names
 * @param muted      ink of page numbers and secondary text
 * @param tip        ink of tips
 * @param warning    ink of warnings
 * @param arrow      the page arrows (their neutral texture is tinted with it)
 * @param arrowHover the page arrow under the mouse
 */
public record GuidePalette(int paper, int paperLight, int paperEdge, int paperEdgeDark, int cover, int coverLight,
                           int coverDark, int corner, int cornerDark, int rivet, int ribbon, int ribbonLight, int body,
                           int heading, int muted, int tip, int warning, int arrow, int arrowHover) {

    /** The Dimensional Flux Guide: dark steel covers, copper corners, cyan ribbon, cream pages. */
    public static final GuidePalette STEEL = new GuidePalette(0xFFE0DBC7, 0xFFEFEADA, 0xFFC9C4B2, 0xFFA09D91,
            0xFF20212C, 0xFF333444, 0xFF171820, 0xFFD58C50, 0xFF9C5834, 0xFF414255, 0xFF11C4CF, 0xFF7FF4EB,
            0xFF333444, 0xFF0B6F7D, 0xFF706A81, 0xFF6B44B5, 0xFFB0402A, 0xFFFDF6E5, 0xFFE58A62);

    /** The library's default book: brown leather, brass, a wine-colored ribbon and warm cream paper. */
    public static final GuidePalette LEATHER = new GuidePalette(0xFFF4E6C7, 0xFFEBD8AF, 0xFFDDC69A, 0xFFC6AA7D,
            0xFF794A37, 0xFFAA6D4C, 0xFF382623, 0xFFB49662, 0xFF68513C, 0xFFD4B680, 0xFF69353D, 0xFFA86B6E,
            0xFF3E2E25, 0xFF684131, 0xFF705A45, 0xFF705638, 0xFF8A3C39, 0xFF785B43, 0xFF8C454C);

    /** Thin rules under headings: the heading ink, translucent. */
    public int rule() {
        return 0x60000000 | heading & 0xFFFFFF;
    }

    /** Hover tint and table stripes: the heading ink, faint. */
    public int tint() {
        return 0x22000000 | heading & 0xFFFFFF;
    }

    /** The dotted underline of an item reference. */
    public int reference() {
        return 0xA0000000 | heading & 0xFFFFFF;
    }
}
