package steelframe.api.widget;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
//? if >=26.1 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?} else {
/*import net.minecraft.Util;
import net.minecraft.client.gui.screens.Screen;
*///?}
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;
import steelframe.api.style.Styles;
//? if >=26.1 {
import steelframe.impl.client.Inputs;
//?}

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
    //? if <26.1 {
    /*@Nullable
    private Widget<?> lastClickWidget;
    private int lastClickButton = -1;
    private long lastClickTime;
    private double lastClickX, lastClickY;
    *///?}

    /** Adds a widget; painted and hit-tested in the order added (later ones on top). */
    public <W extends Widget<?>> W add(W widget) {
        widgets.add(widget);
        return widget;
    }

    /** Removes every widget, as when the screen is laid out again. */
    public void clear() {
        widgets.clear();
        pressed = null;
        //? if <26.1 {
        /*lastClickWidget = null;
        *///?}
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
        Widget<?> hovered = paintWidgets(canvas, mouseX, mouseY);
        if (hovered != null && pressed == null) {
            List<Component> lines = hovered.tooltipLines();
            if (!lines.isEmpty()) {
                //? if >=26.1 {
                canvas.graphics().setComponentTooltipForNextFrame(canvas.font(), lines, screenX, screenY);
                //?} else {
                /*var pose = canvas.graphics().pose();
                pose.pushPose();
                pose.setIdentity();
                pose.translate(0, 0, 800);
                canvas.graphics().renderComponentTooltip(canvas.font(), lines, screenX, screenY);
                pose.popPose();
                *///?}
            }
        }
    }

    //? if <26.1 {
    /*public @Nullable List<Component> renderCollectTooltip(Canvas canvas, int mouseX, int mouseY) {
        Widget<?> hovered = paintWidgets(canvas, mouseX, mouseY);
        if (hovered == null || pressed != null) return null;
        List<Component> lines = hovered.tooltipLines();
        return lines.isEmpty() ? null : lines;
    }
    *///?}

    private @Nullable Widget<?> paintWidgets(Canvas canvas, int mouseX, int mouseY) {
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
        return hovered;
    }

    @Nullable
    private Widget<?> top(double mouseX, double mouseY) {
        for (int i = widgets.size() - 1; i >= 0; i--) {
            if (widgets.get(i).contains(mouseX, mouseY)) return widgets.get(i);
        }
        return null;
    }

    // ---- input -----------------------------------------------------------------------------------------------------

    //? if >=26.1 {
    /**
     * A mouse press; returns true when a widget took it (a disabled widget takes it and does nothing). A widget that
     * does not use the press ({@link Widget#onPointerDown} returns false) and takes no focus lets it through, so what
     * lies under it (such as a menu slot under a tooltip area) still gets the click.
     */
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
        if (!widget.onPress(event, doubleClick)) {
            pressed = null;
            return widget.focusable();
        }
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
        keyUp(event.key(), steelframe.impl.client.Inputs.scanCode(event), event.modifiers());
    }

    /** A typed character, for the focused widget. */
    public boolean charTyped(CharacterEvent event) {
        return focused != null && focused.isVisible() && !focused.isDisabled() && focused.onChar(event);
    }

    /**
     * A mouse press from plain values, for a screen of the mod's own; returns true when a widget took it. The same call
     * on every supported Minecraft version.
     */
    public boolean pointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
        return mouseClicked(Inputs.mouse(mouseX, mouseY, button), doubleClick);
    }

    /** A mouse release from plain values; ends the press of the pressed widget. The same call on every version. */
    public boolean pointerUp(double mouseX, double mouseY, int button) {
        return mouseReleased(Inputs.mouse(mouseX, mouseY, button));
    }

    /** A drag from plain values, for the pressed widget. The same call on every version. */
    public boolean pointerDrag(double mouseX, double mouseY, int button, double dx, double dy) {
        return mouseDragged(Inputs.mouse(mouseX, mouseY, button), dx, dy);
    }

    /**
     * A key from plain values ({@code InputConstants.KEY_*}, the scan code and the modifier bits); returns true when the
     * host or the focused widget used it. The same call on every version.
     */
    public boolean keyDown(int key, int scanCode, int modifiers) {
        return keyPressed(Inputs.key(key, scanCode, modifiers));
    }

    /** A typed character (a Unicode code point), for the focused widget. The same call on every version. */
    public boolean charInput(int codePoint) {
        return charTyped(Inputs.character(codePoint));
    }
    //?} else {
    /*/^* A mouse press; returns true when a widget took it (a disabled widget takes it and does nothing). ^/
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        Widget<?> widget = top(mouseX, mouseY);
        long now = Util.getMillis();
        boolean doubleClick = widget != null && widget == lastClickWidget && button == lastClickButton
                && now - lastClickTime < 250L && Math.abs(mouseX - lastClickX) < 4.0 && Math.abs(mouseY - lastClickY) < 4.0;
        return pointerDown(mouseX, mouseY, button, doubleClick);
    }

    public boolean pointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
        Widget<?> widget = top(mouseX, mouseY);
        focusVisible = false;
        if (widget == null) {
            lastClickWidget = null;
            setFocus(null, false);
            return false;
        }
        if (widget.isDisabled()) {
            lastClickWidget = null;
            setFocus(null, false);
            return true;
        }
        lastClickWidget = widget;
        lastClickButton = button;
        lastClickTime = Util.getMillis();
        lastClickX = mouseX;
        lastClickY = mouseY;
        setFocus(widget.focusable() ? widget : null, false);
        pressed = widget;
        if (!widget.onPress(mouseX, mouseY, button, doubleClick)) {
            // an unused press: no drag or release follows, and a widget without focus lets it through
            pressed = null;
            lastClickWidget = null;
            return widget.focusable();
        }
        return true;
    }

    public boolean pointerUp(double mouseX, double mouseY, int button) {
        return mouseReleased(mouseX, mouseY, button);
    }

    public boolean pointerDrag(double mouseX, double mouseY, int button, double dx, double dy) {
        return mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    public boolean keyDown(int key, int scanCode, int modifiers) {
        return keyPressed(key, scanCode, modifiers);
    }

    public boolean charInput(int codePoint) {
        return charTyped((char) codePoint, 0);
    }

    /^* A mouse release; ends the press of the pressed widget. ^/
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (pressed == null) return false;
        Widget<?> widget = pressed;
        pressed = null;
        widget.onRelease(mouseX, mouseY, button);
        return true;
    }

    /^* A drag with the button held; goes to the pressed widget. ^/
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (pressed == null) return false;
        pressed.onDrag(mouseX, mouseY, button, dx, dy);
        return true;
    }

    /^* The wheel over a widget. ^/
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        Widget<?> widget = top(mouseX, mouseY);
        return widget != null && !widget.isDisabled() && widget.onScroll(mouseX, mouseY, amount);
    }

    /^* A key; returns true when the host or the focused widget used it. ^/
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == InputConstants.KEY_LSHIFT || key == InputConstants.KEY_RSHIFT) {
            boolean handled = false;
            for (Widget<?> widget : widgets) {
                if (widget.isVisible()) handled |= widget.shiftPressed();
            }
            if (handled) return true;
        }
        if (key == KEY_TAB) {
            moveFocus(Screen.hasShiftDown() ? -1 : 1);
            return true;
        }
        if (focused == null || !focused.isVisible() || focused.isDisabled()) return false;
        if (key == KEY_ESCAPE && focused.editsText()) {
            setFocus(null, false);
            return true;
        }
        if (focused.onKey(key, scanCode, modifiers)) return true;
        if ((key == KEY_SPACE || key == KEY_ENTER || key == KEY_KP_ENTER) && !focused.editsText()) {
            return focused.onActivate();
        }
        return false;
    }

    /^* Releases Shift for guarded buttons so holding the key cannot arm an action through key repeat. ^/
    public void keyReleased(int key, int scanCode, int modifiers) {
        keyUp(key, scanCode, modifiers);
    }

    /^* A typed character, for the focused widget. ^/
    public boolean charTyped(char codePoint, int modifiers) {
        return focused != null && focused.isVisible() && !focused.isDisabled() && focused.onChar(codePoint, modifiers);
    }
    *///?}

    /**
     * A key went up: releases Shift for guarded buttons, so holding the key cannot arm an action through key repeat,
     * and tells the focused widget. The same call on every supported Minecraft version.
     */
    public void keyUp(int key, int scanCode, int modifiers) {
        if (key == InputConstants.KEY_LSHIFT || key == InputConstants.KEY_RSHIFT) {
            for (Widget<?> widget : widgets) {
                widget.shiftReleased();
            }
        }
        if (focused != null && focused.isVisible() && !focused.isDisabled()) focused.onKeyUp(key, scanCode, modifiers);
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
