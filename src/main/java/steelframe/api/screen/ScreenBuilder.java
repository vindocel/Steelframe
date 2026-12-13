package steelframe.api.screen;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import steelframe.api.style.Style;
import steelframe.api.style.Styles;
import steelframe.api.theme.Theme;

/**
 * Describes a Steelframe screen: the panel size, its theme and style, the home content and the side tabs. The library
 * draws the panel, the ears, the tabs and the windows, and routes the input; the mod only describes.
 */
public final class ScreenBuilder {

    int width = 172, height = 170;
    Supplier<Theme> theme = () -> Theme.LIGHT;
    Style style = Styles.STEELFRAME;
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
        return this;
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
