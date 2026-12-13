package steelframe.api.screen;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * A floating window: dragged by its top bar, closed by the button in its top-left corner, brought to the front by a
 * click; several can be open at once and the screen below stays usable. Each window remembers where it was left, by
 * its key, while the game runs. Its content is built each time it opens. Recipe viewers (JEI, REI) keep their lists
 * clear of it, also while it is dragged.
 */
public final class Window {

    private final String key;
    private final Component title;
    private final int width, height;
    private Consumer<Panel> content = panel -> { };
    private boolean pinnable;
    @Nullable
    private Runnable onClose;

    private Window(String key, Component title, int width, int height) {
        this.key = key;
        this.title = title;
        this.width = width;
        this.height = height;
    }

    /**
     * A window.
     *
     * @param key    identifies the window: its kept position and whether it is open; use one key per instance for
     *               windows that may be open several times at once (one editor per row: {@code "rod." + id})
     * @param title  shown in the top bar
     * @param width  width of the content area
     * @param height height of the content area, under the top bar
     */
    public static Window of(String key, Component title, int width, int height) {
        return new Window(key, title, width, height);
    }

    /** What the window holds, built each time it opens. */
    public Window content(Consumer<Panel> builder) {
        content = builder;
        return this;
    }

    /**
     * Adds a pin button. Declare the window in a tab or with {@link ScreenBuilder#window} so it can reopen
     * automatically. Pinned windows remember their position per screen class and window key on this client.
     */
    public Window pinnable() {
        pinnable = true;
        return this;
    }

    /** Runs after the window closed. */
    public Window onClose(Runnable action) {
        onClose = action;
        return this;
    }

    /** The key: kept position and open state. */
    public String key() {
        return key;
    }

    /** The title in the top bar. */
    public Component title() {
        return title;
    }

    /** Width of the content area. */
    public int width() {
        return width;
    }

    /** Height of the content area, under the top bar. */
    public int height() {
        return height;
    }

    Consumer<Panel> content() {
        return content;
    }

    boolean canPin() {
        return pinnable;
    }

    @Nullable
    Runnable closeAction() {
        return onClose;
    }
}
