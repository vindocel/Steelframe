package steelframe.api.screen;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import steelframe.api.style.Style;
import steelframe.api.style.Styles;
import steelframe.api.style.TabSize;
import steelframe.api.theme.Theme;

/**
 * Describes a Steelframe screen: the panel size, its theme and style, the home content and the side tabs. The library
 * draws the panel, the ears, the tabs and the windows, and routes the input; the mod only describes.
 */
public final class ScreenBuilder {

    int width = 172, height = 170;
    boolean autoWidth, autoHeight;
    int padRight = 8, padBottom = 8;
    int minWidth = 80, minHeight = 40;
    int maxWidth, maxHeight;
    Supplier<Theme> theme = () -> Theme.LIGHT;
    Style style = Styles.STEELFRAME;
    TabSize tabSize = TabSize.STANDARD;
    Consumer<Panel> home = panel -> { };
    final List<Tab> tabs = new ArrayList<>();
    final Map<String, Window> registeredWindows = new LinkedHashMap<>();
    boolean title = true;

    ScreenBuilder() {
    }

    /** Size of the panel inside the metal band (172×170 by default, the Dimensional Flux panel). */
    public ScreenBuilder panel(int width, int height) {
        this.width = width;
        this.height = height;
        this.autoWidth = false;
        this.autoHeight = false;
        return this;
    }

    /** Adjusts the panel width and height automatically to fit its home content (8 px padding on right and bottom). */
    public ScreenBuilder autoPanel() {
        return autoPanel(8, 8);
    }

    /** Adjusts the panel width and height automatically to fit its home content with the given right/bottom padding. */
    public ScreenBuilder autoPanel(int padRight, int padBottom) {
        if (padRight < 0 || padBottom < 0) throw new IllegalArgumentException("Panel padding cannot be negative");
        this.autoWidth = true;
        this.autoHeight = true;
        this.padRight = padRight;
        this.padBottom = padBottom;
        return this;
    }

    /** Keeps the panel {@code width} fixed and adjusts its height automatically to fit its home content. */
    public ScreenBuilder autoPanelHeight(int width) {
        return autoPanelHeight(width, 8);
    }

    /** Keeps the panel {@code width} fixed and adjusts its height automatically with the given bottom padding. */
    public ScreenBuilder autoPanelHeight(int width, int padBottom) {
        if (width <= 0 || padBottom < 0) throw new IllegalArgumentException("Invalid panel width or padding");
        this.width = width;
        this.autoWidth = false;
        this.autoHeight = true;
        this.padBottom = padBottom;
        return this;
    }

    /** Minimum panel dimensions when auto-sizing. */
    public ScreenBuilder minPanel(int minWidth, int minHeight) {
        if (minWidth < 0 || minHeight < 0) throw new IllegalArgumentException("Minimum panel size cannot be negative");
        this.minWidth = minWidth;
        this.minHeight = minHeight;
        return this;
    }

    /** Maximum panel dimensions when auto-sizing ({@code 0} means unbounded on that axis). */
    public ScreenBuilder maxPanel(int maxWidth, int maxHeight) {
        if (maxWidth < 0 || maxHeight < 0) throw new IllegalArgumentException("Maximum panel size cannot be negative");
        this.maxWidth = maxWidth;
        this.maxHeight = maxHeight;
        return this;
    }

    int resolveWidth(Panel home) {
        return autoWidth ? clampBound(home.contentWidth() + padRight, Math.max(1, minWidth), maxWidth) : width;
    }

    int resolveHeight(Panel home) {
        return autoHeight ? clampBound(home.contentHeight() + padBottom, Math.max(1, minHeight), maxHeight) : height;
    }

    private static int clampBound(int value, int min, int max) {
        int clamped = Math.max(min, value);
        return max > 0 ? Math.min(max, clamped) : clamped;
    }

    /** The theme, read every frame, so a setting the player changes shows at once. */
    public ScreenBuilder theme(Supplier<Theme> value) {
        theme = value;
        return this;
    }

    /** A fixed theme. */
    public ScreenBuilder theme(Theme value) {
        return theme(() -> value);
    }

    /** The style of the screen's widgets. */
    public ScreenBuilder style(Style value) {
        style = value;
        return this;
    }

    /**
     * The size of the panel's side tabs: {@link TabSize#STANDARD} (20×20 buttons on 28-pixel ears, the default) or
     * {@link TabSize#COMPACT} (18×18 on 26-pixel ears). Ears, rings, clicks and the recipe viewers' areas follow it.
     * Windows choose their own with {@link Window#tabSize(TabSize)}.
     */
    public ScreenBuilder tabSize(TabSize value) {
        tabSize = java.util.Objects.requireNonNull(value, "tabSize");
        return this;
    }

    /** {@link #tabSize(TabSize)} with {@link TabSize#COMPACT}: 18×18 tab buttons on 26-pixel ears. */
    public ScreenBuilder compactTabs() {
        return tabSize(TabSize.COMPACT);
    }

    /** The content of the panel. */
    public ScreenBuilder home(Consumer<Panel> content) {
        home = content;
        return this;
    }

    /** Adds a side tab. */
    public ScreenBuilder tab(Tab tab) {
        tabs.add(tab);
        return this;
    }

    /** Registers a window opened without a tab, so a {@link Window#pinnable pinned window} can reopen on its own. */
    public ScreenBuilder window(Window window) {
        registeredWindows.put(window.key(), window);
        return this;
    }

    /** Leaves out the title the library writes at the top of the panel. */
    public ScreenBuilder noTitle() {
        title = false;
        return this;
    }
}
