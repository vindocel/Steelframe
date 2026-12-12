package steelframe.api.screen;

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
