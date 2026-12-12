package steelframe.api.widget;

/**
 * The state a widget is painted in, the same for every component of the library (API-DESIGN.md §B): hovered (mouse
 * over it, not covered by a window above), pressed (mouse button held on it), active (on, chosen, selected, its window
 * open), focused (keyboard focus, shown after keyboard navigation and always on text fields) and disabled (cannot be
 * used; its tooltip says why). When painting, disabled wins over pressed, pressed over hovered; active and focused
 * add their own marks.
 *
 * @param hovered  the mouse is over the widget
 * @param pressed  the mouse button went down on the widget and is still held over it
 * @param active   the widget is on, chosen or selected
 * @param focused  the widget has keyboard focus and the focus is shown
 * @param disabled the widget cannot be used
 */
public record WidgetState(boolean hovered, boolean pressed, boolean active, boolean focused, boolean disabled) {

    /** Idle. */
    public static final WidgetState NORMAL = new WidgetState(false, false, false, false, false);

    /** Hovered and not disabled: the look of the mouse over it. */
    public boolean showsHover() {
        return (hovered || pressed) && !disabled;
    }

    /** Pressed and not disabled. */
    public boolean showsPress() {
        return pressed && !disabled;
    }

    /** Focused and not disabled. */
    public boolean showsFocus() {
        return focused && !disabled;
    }

    /** This state with {@code active} changed. */
    public WidgetState withActive(boolean value) {
        return new WidgetState(hovered, pressed, value, focused, disabled);
    }
}
