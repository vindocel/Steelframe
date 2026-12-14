package steelframe.api.widget;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;
import steelframe.api.style.Styles;

/**
 * Holds the widgets of a screen (or of a window): works out each widget's {@link WidgetState}, paints them, shows
 * tooltips with the disabled reason, and routes mouse and keyboard input. A screen forwards its events here and
 * paints with {@link #render}. Keyboard: Tab and Shift+Tab move the focus, Space or Enter press the focused widget,
 * other keys go to it; Escape leaves a focused text field.
 */
public final class WidgetHost {

    // InputConstants values differ between game versions (GLFW codes on 26.1, SDL codes on 26.3): never hard-code them
    private static final int KEY_TAB = InputConstants.KEY_TAB, KEY_ENTER = InputConstants.KEY_RETURN,
            KEY_KP_ENTER = InputConstants.KEY_NUMPADENTER, KEY_SPACE = InputConstants.KEY_SPACE,
            KEY_ESCAPE = InputConstants.KEY_ESCAPE;

    /** An empty host with the Steelframe style. */
    public WidgetHost() {
    }

    private final List<Widget<?>> widgets = new ArrayList<>();
    private Style style = Styles.STEELFRAME;
    @Nullable
    private Widget<?> pressed, focused;
    private boolean focusVisible;
    private Predicate<int[]> hoverAllowed = point -> true;

    /** Adds a widget; painted and hit-tested in the order added (later ones on top). */
    public <W extends Widget<?>> W add(W widget) {
        widgets.add(widget);
        return widget;
    }

    /** Removes every widget, as when the screen is laid out again. */
    public void clear() {
        widgets.clear();
        pressed = null;
        setFocus(null, false);
    }

    /** The style for widgets without their own. */
    public WidgetHost style(Style value) {
        style = value;
        return this;
    }

    /** Hover is only shown where this test passes, such as outside a window that covers the widgets. */
    public WidgetHost hoverWhere(Predicate<int[]> test) {
        hoverAllowed = test;
        return this;
    }

    /** The widgets, in order. */
    public List<Widget<?>> widgets() {
        return List.copyOf(widgets);
    }

    /** The widget with keyboard focus, or null. */
    @Nullable
    public Widget<?> focused() {
        return focused;
    }

    /** Whether keyboard navigation is showing the focus indicator. */
    public boolean focusVisible() {
        return focusVisible;
    }

    /** Whether a text field has the focus, so the screen should leave typing keys to it. */
    public boolean editingText() {
        return focused != null && focused.isVisible() && !focused.isDisabled() && focused.editsText();
    }

    /** Paints every visible widget and the tooltip of the one under the mouse. */
    public void render(Canvas canvas, int mouseX, int mouseY) {
        render(canvas, mouseX, mouseY, mouseX, mouseY);
    }

    /**
     * Paints every visible widget and the tooltip of the one under the mouse, for widgets drawn with an offset (inside
     * a window): {@code mouseX, mouseY} are in the widgets' coordinates, {@code screenX, screenY} where the mouse really
     * is, for the tooltip.
     */
    public void render(Canvas canvas, int mouseX, int mouseY, int screenX, int screenY) {
        Widget<?> hovered = top(mouseX, mouseY);
        if (hovered != null && !hoverAllowed.test(new int[]{mouseX, mouseY})) {
            hovered = null;
        }
        for (Widget<?> widget : widgets) {
            if (!widget.isVisible()) continue;
            boolean over = widget == hovered;
            boolean down = widget == pressed && widget.contains(mouseX, mouseY);
            boolean showFocus = widget == focused && (focusVisible || widget.editsText());
            WidgetState state = new WidgetState(over, down, widget.isActive(), showFocus, widget.isDisabled());
            Style own = widget.ownStyle();
            widget.paint(canvas, own != null ? own : style, state, mouseX, mouseY);
        }
        if (hovered != null && pressed == null) {
            List<Component> lines = hovered.tooltipLines();
            if (!lines.isEmpty()) {
                canvas.graphics().setComponentTooltipForNextFrame(canvas.font(), lines, screenX, screenY);
            }
        }
    }

    @Nullable
    private Widget<?> top(double mouseX, double mouseY) {
        for (int i = widgets.size() - 1; i >= 0; i--) {
            if (widgets.get(i).contains(mouseX, mouseY)) return widgets.get(i);
        }
        return null;
    }

    // ---- input -----------------------------------------------------------------------------------------------------

    /** A mouse press; returns true when a widget took it (a disabled widget takes it and does nothing). */
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Widget<?> widget = top(event.x(), event.y());
        focusVisible = false;
        if (widget == null) {
            setFocus(null, false);
            return false;
        }
        if (widget.isDisabled()) {
            setFocus(null, false);
            return true;
        }
        setFocus(widget.focusable() ? widget : null, false);
        pressed = widget;
        widget.onPress(event, doubleClick);
        return true;
    }

    /** A mouse release; ends the press of the pressed widget. */
    public boolean mouseReleased(MouseButtonEvent event) {
        if (pressed == null) return false;
        Widget<?> widget = pressed;
        pressed = null;
        widget.onRelease(event);
        return true;
    }

    /** A drag with the button held; goes to the pressed widget. */
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (pressed == null) return false;
        pressed.onDrag(event, dx, dy);
        return true;
    }

    /** The wheel over a widget. */
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        Widget<?> widget = top(mouseX, mouseY);
        return widget != null && !widget.isDisabled() && widget.onScroll(mouseX, mouseY, amount);
    }

    /** A key; returns true when the host or the focused widget used it. */
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == InputConstants.KEY_LSHIFT || key == InputConstants.KEY_RSHIFT) {
            boolean handled = false;
            for (Widget<?> widget : widgets) {
                if (widget.isVisible()) handled |= widget.shiftPressed();
            }
            if (handled) return true;
        }
        if (key == KEY_TAB) {
            moveFocus(event.hasShiftDown() ? -1 : 1);
            return true;
        }
        if (focused == null || !focused.isVisible() || focused.isDisabled()) return false;
        if (key == KEY_ESCAPE && focused.editsText()) {
            setFocus(null, false);
            return true;
        }
        if (focused.onKey(event)) return true;
        if ((key == KEY_SPACE || key == KEY_ENTER || key == KEY_KP_ENTER) && !focused.editsText()) {
            return focused.onActivate();
        }
        return false;
    }

    /** Releases Shift for guarded buttons so holding the key cannot arm an action through key repeat. */
    public void keyReleased(KeyEvent event) {
        if (event.key() != InputConstants.KEY_LSHIFT && event.key() != InputConstants.KEY_RSHIFT) return;
        for (Widget<?> widget : widgets) {
            widget.shiftReleased();
        }
    }

    /** A typed character, for the focused widget. */
    public boolean charTyped(CharacterEvent event) {
        return focused != null && focused.isVisible() && !focused.isDisabled() && focused.onChar(event);
    }

    /** Moves the keyboard focus to the next (1) or previous (-1) focusable, enabled, visible widget. */
    public void moveFocus(int direction) {
        List<Widget<?>> candidates = widgets.stream()
                .filter(w -> w.isVisible() && w.focusable() && !w.isDisabled()).toList();
        if (candidates.isEmpty()) return;
        int index = focused == null ? (direction > 0 ? -1 : 0) : candidates.indexOf(focused);
        int next = Math.floorMod(index + direction, candidates.size());
        setFocus(candidates.get(next), true);
    }

    /** Gives the focus to a widget (null for none); {@code visible} shows the focus ring. */
    public void setFocus(@Nullable Widget<?> widget, boolean visible) {
        if (focused != widget) {
            if (focused != null) focused.onFocus(false);
            focused = widget;
            if (widget != null) widget.onFocus(true);
        }
        focusVisible = visible && widget != null;
    }
}
