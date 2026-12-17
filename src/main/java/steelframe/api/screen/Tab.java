package steelframe.api.screen;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.icon.Icon;
import steelframe.api.paint.Canvas;
import steelframe.api.widget.WidgetState;

/**
 * A side tab: a button with an icon on a metal ear beside the panel. A tab opens its window (and closes it on a second
 * click, staying lit while it is open) or runs an action. Tabs stack from the top on each side, 24 pixels apart.
 * The same tabs work on the screen's panel ({@link ScreenBuilder#tab}) and on a floating window ({@link Window#tab}),
 * where they ride along on the window's own ears.
 *
 * <p>Besides opening a window, a tab may show a state: {@link #selectedWhen} keeps it pressed in (a mode or page that
 * is chosen), {@link #ring}/{@link #ringWhen} light a thin colored ring around its button, {@link #warningWhen} turns the
 * ring into yellow and black hazard stripes, {@link #glass} makes it a read-only glass display, and
 * {@link #paintContent} draws the inside of the button in place of the icon.
 */
public final class Tab {

    private final Icon icon;
    private final Component tooltip;
    private final boolean left;
    @Nullable
    private Window window;
    @Nullable
    private Runnable action;
    @Nullable Runnable rightClick;
    @Nullable Supplier<Icon> liveIcon;
    @Nullable IntUnaryOperator offset;
    @Nullable Supplier<List<Component>> liveTooltip;
    @Nullable BooleanSupplier selected;
    @Nullable IntSupplier ring;
    @Nullable BooleanSupplier warning;
    boolean glass;
    @Nullable ContentPainter content;
    BooleanSupplier visible = () -> true;
    BooleanSupplier disabled = () -> false;
    Supplier<Component> disabledReason = Component::empty;

    private Tab(Icon icon, Component tooltip, boolean left) {
        this.icon = icon;
        this.tooltip = tooltip;
        this.left = left;
    }

    /** A tab on the left side. */
    public static Tab left(Icon icon, Component tooltip) {
        return new Tab(icon, tooltip, true);
    }

    /** A tab on the right side. */
    public static Tab right(Icon icon, Component tooltip) {
        return new Tab(icon, tooltip, false);
    }

    /** The window this tab opens and closes. */
    public Tab opens(Window value) {
        window = value;
        return this;
    }

    /** An action instead of a window. */
    public Tab onClick(Runnable value) {
        action = value;
        return this;
    }

    /** Runs an action when the tab is right-clicked. */
    public Tab onRightClick(Runnable value) {
        rightClick = value;
        return this;
    }

    /** Supplies the current icon. */
    public Tab iconWhen(Supplier<Icon> value) {
        liveIcon = value;
        return this;
    }

    /** Supplies the current tooltip lines (a mode the tab cycles through, for example). */
    public Tab tooltipWhen(Supplier<List<Component>> value) {
        liveTooltip = value;
        return this;
    }

    /** Places the tab on its own ear at the given offset from the panel top, computed from the panel height. */
    public Tab atY(IntUnaryOperator panelOffset) {
        offset = panelOffset;
        return this;
    }

    /** Shows the tab while the condition holds. */
    public Tab visibleWhen(BooleanSupplier value) {
        visible = value;
        return this;
    }

    /** Disables the tab while the condition holds and shows the supplied reason. */
    public Tab disabledWhen(BooleanSupplier value, Supplier<Component> reason) {
        disabled = value;
        disabledReason = reason;
        return this;
    }

    /**
     * Keeps the tab pressed in and lit while {@code condition} holds, without opening a window: the chosen page of a
     * window's side tabs, or a mode tab on the panel. A tab that opens a window is also lit while its window is open.
     */
    public Tab selectedWhen(BooleanSupplier condition) {
        selected = condition;
        return this;
    }

    /** A thin ring of {@code rgb} ({@code 0xRRGGBB}) around the tab's button, such as the color of what the tab controls. */
    public Tab ring(int rgb) {
        int color = rgb & 0xFFFFFF;
        ring = () -> color;
        return this;
    }

    /** A ring whose color ({@code 0xRRGGBB}) is read every frame; a negative value draws no ring. */
    public Tab ringWhen(IntSupplier rgb) {
        ring = rgb;
        return this;
    }

    /**
     * Draws the ring as yellow and black hazard stripes while {@code condition} holds, such as while redstone keeps the
     * machine the tab controls stopped. It replaces the colored ring while shown.
     */
    public Tab warningWhen(BooleanSupplier condition) {
        warning = condition;
        return this;
    }

    /**
     * Makes the tab a read-only display: a glass well in place of the button, with the icon centered and the tooltip
     * shown on hover. It cannot be clicked or focused, such as a tab listing the problems of a machine.
     */
    public Tab glass() {
        glass = true;
        return this;
    }

    /**
     * Draws the inside of the tab's button in place of the icon, every frame, such as bars showing a rate. The frame,
     * the ear, the pressed look, the clicks and the tooltip stay the library's.
     */
    public Tab paintContent(ContentPainter painter) {
        content = painter;
        return this;
    }

    /**
     * Shows a level in the button instead of the icon, such as a speed: {@code label} (for example {@code "10x"}) in
     * the 3×5 pixel font over a 10-pixel bar filled with {@code fraction} (0 to 1) in {@code barArgb}
     * (see {@link Canvas#levelBadge}). It fits standard and compact tabs; the label greys out while the tab is
     * disabled, and the bar dims. Read every frame.
     */
    public Tab levelBadge(Supplier<String> label, DoubleSupplier fraction, IntSupplier barArgb) {
        return paintContent((canvas, x, y, width, height, state) -> {
            int text = canvas.style().buttonLabel(canvas, state, 0xFFFFFFFF);
            int bar = state.disabled() ? 0xFF5A6066 : barArgb.getAsInt();
            canvas.levelBadge(x, y, width, height, label.get(), fraction.getAsDouble(), bar, text);
        });
    }

    /** {@link #levelBadge(Supplier, DoubleSupplier, IntSupplier)} with the bar in the screen's accent. */
    public Tab levelBadge(Supplier<String> label, DoubleSupplier fraction) {
        return paintContent((canvas, x, y, width, height, state) -> {
            int text = canvas.style().buttonLabel(canvas, state, 0xFFFFFFFF);
            int bar = state.disabled() ? 0xFF5A6066 : canvas.accentAt(x).fill();
            canvas.levelBadge(x, y, width, height, label.get(), fraction.getAsDouble(), bar, text);
        });
    }

    /** Draws the inside of a tab's button. */
    @FunctionalInterface
    public interface ContentPainter {
        /**
         * @param canvas the drawing surface
         * @param x      left edge of the area inside the button's frame
         * @param y      top edge of that area (already moved down while the button is pressed)
         * @param width  width of that area
         * @param height height of that area
         * @param state  the button's state (hovered, pressed, active, disabled)
         */
        void paint(Canvas canvas, int x, int y, int width, int height, WidgetState state);
    }

    /** The icon on the tab button. */
    public Icon icon() {
        return icon;
    }

    /** The tooltip of the tab button. */
    public Component tooltip() {
        return tooltip;
    }

    /** Whether the tab sits on the left side. */
    public boolean isLeft() {
        return left;
    }

    @Nullable
    Window window() {
        return window;
    }

    @Nullable
    Runnable action() {
        return action;
    }
}
