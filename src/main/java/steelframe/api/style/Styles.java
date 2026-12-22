package steelframe.api.style;

import steelframe.impl.style.PlainStyle;
import steelframe.impl.style.SteelframeStyle;

/** The styles the library offers. */
public final class Styles {

    /** The Steelframe look: slate controls, sliding switch, glass fields, metal band. */
    public static final Style STEELFRAME = new SteelframeStyle();
    /**
     * A plain style close to vanilla: the container panel bevel and the game's own button, slider and text field
     * sprites (resource packs restyle them, recoloring mods do not), with the same sizes and layout as
     * {@link #STEELFRAME}.
     */
    public static final Style PLAIN = new PlainStyle();

    private Styles() {
    }
}
