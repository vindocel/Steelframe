package steelframe.api.screen;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.icon.Icon;

/**
 * A side tab: a button with an icon on a metal ear beside the panel. A tab opens its window (and closes it on a second
 * click, staying lit while it is open) or runs an action. Tabs stack from the top on each side, 24 pixels apart.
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
