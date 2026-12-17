package steelframe.api.widget;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
//? if >=26.1 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;

/**
 * A component of a Steelframe screen. It comes styled, with every {@link WidgetState} and its sound built in; a mod
 * changes only what it wants different: position and size, tooltip, the condition that disables it (always with the
 * reason, shown in its tooltip) and, if it likes, its style. A {@link WidgetHost} works out the state and passes the
 * input.
 *
 * <p>Subclasses paint in {@link #paint} through the {@link Canvas} and the {@link Style}; they never touch the render
 * pipeline. Input arrives through {@link #onPointerDown}, {@link #onPointerUp}, {@link #onPointerDrag}, {@link #onScroll},
 * {@link #onKeyDown}, {@link #onKeyUp} and {@link #onCharInput}, which take the same plain values on every supported
 * Minecraft version. Coordinates are screen GUI pixels. Client only.
 *
 * @param <W> the widget's own type, so the setters chain
 */
public abstract class Widget<W extends Widget<W>> {

    /** Position and size, in screen GUI pixels (in its panel's coordinates inside a window or panel). */
    protected int x, y, width, height;
    private boolean visible = true;
    @Nullable private BooleanSupplier visibility;
    @Nullable
    private Style style;
    private final List<Component> tooltip = new ArrayList<>();
    @Nullable
    private Supplier<List<Component>> liveTooltip;
    @Nullable
    private BooleanSupplier disabledWhen;
    @Nullable
    private Supplier<Component> disabledReason;

    /** A widget of the given default size. */
    protected Widget(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /** This widget as its own type, for chained setters. */
    @SuppressWarnings("unchecked")
    protected final W self() {
        return (W) this;
    }

    /** Places the widget's top-left corner. */
    public W at(int x, int y) {
        this.x = x;
        this.y = y;
        return self();
    }

    /** Changes the size; the look adapts (frame, centered content, scrolling text). */
    public W size(int width, int height) {
        this.width = width;
        this.height = height;
        return self();
    }

    /** Changes the width only. */
    public W width(int width) {
        this.width = width;
        return self();
    }

    /** Tooltip lines shown while the mouse is over the widget. */
    public W tooltip(Component... lines) {
        tooltip.clear();
        tooltip.addAll(List.of(lines));
        return self();
    }

    /** Tooltip lines computed when shown, for values that change. */
    public W tooltip(Supplier<List<Component>> lines) {
        liveTooltip = lines;
        return self();
    }

    /**
     * Disables the widget while {@code condition} holds; its tooltip then adds {@code reason}. A disabled widget ignores
     * clicks and keys and shows no hover.
     */
    public W disabledWhen(BooleanSupplier condition, Component reason) {
        return disabledWhen(condition, () -> reason);
    }

    /** As {@link #disabledWhen(BooleanSupplier, Component)}, with a reason computed when shown. */
    public W disabledWhen(BooleanSupplier condition, Supplier<Component> reason) {
        disabledWhen = condition;
        disabledReason = reason;
        return self();
    }

    /** Shows or hides the widget; a hidden widget takes no input. */
    public W visible(boolean value) {
        visible = value;
        return self();
    }

    /** A live condition that must hold for this widget to be shown and accept input. */
    public W visibleWhen(BooleanSupplier condition) {
        visibility = condition;
        return self();
    }

    /** Paints this widget with another style than its host's. */
    public W style(Style value) {
        style = value;
        return self();
    }

    /** Left edge. */
    public int x() {
        return x;
    }

    /** Top edge. */
    public int y() {
        return y;
    }

    /** Width. */
    public int width() {
        return width;
    }

    /** Height. */
    public int height() {
        return height;
    }

    /** Whether the widget is shown. */
    public boolean isVisible() {
        return visible && (visibility == null || visibility.getAsBoolean());
    }

    /** Whether the widget is disabled now. */
    public boolean isDisabled() {
        return disabledWhen != null && disabledWhen.getAsBoolean();
    }

    /** The style the widget paints with, or null to use its host's. */
    @Nullable
    public Style ownStyle() {
        return style;
    }

    /** Whether the point is on the widget. */
    public boolean contains(double mouseX, double mouseY) {
        return isVisible() && mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
    }

    /** The tooltip lines now, with the disabled reason last when the widget is disabled. */
    public List<Component> tooltipLines() {
        List<Component> lines = new ArrayList<>(liveTooltip != null ? liveTooltip.get() : tooltip);
        if (isDisabled() && disabledReason != null) {
            Component reason = disabledReason.get();
            // an empty reason adds nothing, so a disabled widget without other lines shows no tooltip
            if (!reason.getString().isEmpty()) lines.add(reason.copy().withColor(0xFFD04A));
        }
        // only blank lines (an empty tooltip text) show no tooltip; blank spacer lines between others stay
        if (lines.stream().allMatch(line -> line.getString().isEmpty())) lines.clear();
        return lines;
    }

    // ---- for subclasses --------------------------------------------------------------------------------------------

    /** Paints the widget in {@code state} (worked out by the host). */
    protected abstract void paint(Canvas canvas, Style style, WidgetState state, int mouseX, int mouseY);

    /** Whether the widget is on, chosen or selected now. */
    protected boolean isActive() {
        return false;
    }

    /** Whether the widget takes keyboard focus. */
    protected boolean focusable() {
        return true;
    }

    /** Whether the widget edits text, so the keys of the game (inventory, Escape) go to it while it is focused. */
    protected boolean editsText() {
        return false;
    }

    /**
     * The mouse button went down on the widget; return true when the press was used. The same hook on every supported
     * Minecraft version.
     *
     * @param mouseX      pointer x, in the widget's coordinates
     * @param mouseY      pointer y, in the widget's coordinates
     * @param button      the button; compare with {@code InputConstants.MOUSE_BUTTON_LEFT}, {@code _RIGHT}, {@code _MIDDLE}
     * @param doubleClick whether this press completes a double click
     */
    protected boolean onPointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
        return false;
    }

    /** The mouse button that pressed the widget was released, anywhere. The same hook on every version. */
    protected void onPointerUp(double mouseX, double mouseY, int button) {
    }

    /**
     * The mouse moved while the button that pressed the widget is held; {@code dx, dy} is the movement since the last
     * call. The same hook on every version.
     */
    protected void onPointerDrag(double mouseX, double mouseY, int button, double dx, double dy) {
    }

    /** The wheel turned over the widget; return true when it was used. */
    protected boolean onScroll(double mouseX, double mouseY, double amount) {
        return false;
    }

    /**
     * A key went down while the widget is focused (Tab is handled by the host); return true when it was used. The same
     * hook on every supported Minecraft version. Compare {@code key} with {@code InputConstants.KEY_*}, never with
     * numbers: the codes differ between versions.
     *
     * @param key       the key, as {@code InputConstants.KEY_*}
     * @param scanCode  the platform's second key code, as the game reports it
     * @param modifiers the modifier keys held; test them with {@link steelframe.api.widget.KeyInput}
     */
    protected boolean onKeyDown(int key, int scanCode, int modifiers) {
        return false;
    }

    /** A key went up while the widget is focused. The same hook on every version. */
    protected void onKeyUp(int key, int scanCode, int modifiers) {
    }

    /** A typed character (a Unicode code point) while the widget is focused; return true when it was used. */
    protected boolean onCharInput(int codePoint) {
        return false;
    }

    //? if >=26.1 {
    /**
     * The press with the game's own event type, called by the host; by default it calls {@link #onPointerDown}.
     *
     * @deprecated override {@link #onPointerDown}, the same on every supported Minecraft version
     */
    @Deprecated(since = "0.1.0")
    protected boolean onPress(MouseButtonEvent event, boolean doubleClick) {
        return onPointerDown(event.x(), event.y(), event.button(), doubleClick);
    }

    /** @deprecated override {@link #onPointerUp}, the same on every supported Minecraft version */
    @Deprecated(since = "0.1.0")
    protected void onRelease(MouseButtonEvent event) {
        onPointerUp(event.x(), event.y(), event.button());
    }

    /** @deprecated override {@link #onPointerDrag}, the same on every supported Minecraft version */
    @Deprecated(since = "0.1.0")
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        onPointerDrag(event.x(), event.y(), event.button(), dx, dy);
    }

    /** @deprecated override {@link #onKeyDown}, the same on every supported Minecraft version */
    @Deprecated(since = "0.1.0")
    protected boolean onKey(KeyEvent event) {
        return onKeyDown(event.key(), steelframe.impl.client.Inputs.scanCode(event), event.modifiers());
    }

    /** @deprecated override {@link #onCharInput}, the same on every supported Minecraft version */
    @Deprecated(since = "0.1.0")
    protected boolean onChar(CharacterEvent event) {
        return onCharInput(event.codepoint());
    }
    //?} else {
    /*/^* @deprecated override {@link #onPointerDown}, the same on every supported Minecraft version ^/
    @Deprecated(since = "0.1.0")
    protected boolean onPress(double mouseX, double mouseY, int button, boolean doubleClick) {
        return onPointerDown(mouseX, mouseY, button, doubleClick);
    }

    /^* @deprecated override {@link #onPointerUp}, the same on every supported Minecraft version ^/
    @Deprecated(since = "0.1.0")
    protected void onRelease(double mouseX, double mouseY, int button) {
        onPointerUp(mouseX, mouseY, button);
    }

    /^* @deprecated override {@link #onPointerDrag}, the same on every supported Minecraft version ^/
    @Deprecated(since = "0.1.0")
    protected void onDrag(double mouseX, double mouseY, int button, double dx, double dy) {
        onPointerDrag(mouseX, mouseY, button, dx, dy);
    }

    /^* @deprecated override {@link #onKeyDown}, the same on every supported Minecraft version ^/
    @Deprecated(since = "0.1.0")
    protected boolean onKey(int keyCode, int scanCode, int modifiers) {
        return onKeyDown(keyCode, scanCode, modifiers);
    }

    /^* @deprecated override {@link #onCharInput}, the same on every supported Minecraft version ^/
    @Deprecated(since = "0.1.0")
    protected boolean onChar(char codePoint, int modifiers) {
        return onCharInput(codePoint);
    }
    *///?}

    /** Space or Enter while focused: the keyboard press. Return true when it was used. */
    protected boolean onActivate() {
        return false;
    }

    /** The widget gained or lost keyboard focus. */
    protected void onFocus(boolean focused) {
    }

    protected boolean shiftPressed() { return false; }

    protected void shiftReleased() {}
}
