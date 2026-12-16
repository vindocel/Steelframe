package steelframe.api.screen;

import java.util.function.Consumer;
import java.util.function.BiFunction;
import java.util.function.Supplier;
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
    private boolean autoWidth, autoHeight, hasMinSize;
    private int padRight = 6, padBottom = 6;
    private int minWidth = 64, minHeight = 20;
    private int maxWidth, maxHeight;
    private Consumer<Panel> content = panel -> { };
    @Nullable private BiFunction<Integer, Integer, Size> sizing;
    @Nullable private Supplier<?> revision;
    private boolean pinnable;
    @Nullable private Integer left, top;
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

    /** A window whose width and height adjust automatically to fit its content (widgets and reserved areas). */
    public static Window auto(String key, Component title) {
        return new Window(key, title, 64, 20).autoSize();
    }

    /** A window with a fixed content {@code width} whose height adjusts automatically to fit its content. */
    public static Window autoHeight(String key, Component title, int width) {
        if (width <= 0) throw new IllegalArgumentException("Window width must be positive");
        return new Window(key, title, width, 20).autoHeight();
    }

    /** Adjusts both width and height automatically to fit the window's content. */
    public Window autoSize() {
        if (!hasMinSize) {
            if (width > 0) minWidth = width;
            if (height > 0) minHeight = height;
        }
        autoWidth = true;
        autoHeight = true;
        return this;
    }

    /** Keeps the configured width fixed and adjusts height automatically to fit the window's content. */
    public Window autoHeight() {
        if (!hasMinSize && height > 0) minHeight = height;
        autoHeight = true;
        return this;
    }

    /** Equal right and bottom padding added around measured content when auto-sizing (6 px by default). */
    public Window padding(int padding) {
        return padding(padding, padding);
    }

    /** Right and bottom padding added around measured content when auto-sizing (6 px each by default). */
    public Window padding(int right, int bottom) {
        if (right < 0 || bottom < 0) throw new IllegalArgumentException("Window padding cannot be negative");
        this.padRight = right;
        this.padBottom = bottom;
        return this;
    }

    /** Minimum content size when auto-sizing. */
    public Window minSize(int minWidth, int minHeight) {
        if (minWidth < 0 || minHeight < 0) throw new IllegalArgumentException("Window minimum size cannot be negative");
        this.minWidth = minWidth;
        this.minHeight = minHeight;
        this.hasMinSize = true;
        return this;
    }

    /** Maximum content size when auto-sizing ({@code 0} means unbounded on that axis). */
    public Window maxSize(int maxWidth, int maxHeight) {
        if (maxWidth < 0 || maxHeight < 0) throw new IllegalArgumentException("Window maximum size cannot be negative");
        this.maxWidth = maxWidth;
        this.maxHeight = maxHeight;
        return this;
    }

    boolean isAutoSized() {
        return autoWidth || autoHeight;
    }

    int initialWidth() {
        return autoWidth ? Math.max(1, minWidth) : width;
    }

    int initialHeight() {
        return autoHeight ? Math.max(1, minHeight) : height;
    }

    Size resolveAutoSize(Panel panel) {
        int w = autoWidth ? clampBound(panel.contentWidth() + padRight, Math.max(1, minWidth), maxWidth) : width;
        int h = autoHeight ? clampBound(panel.contentHeight() + padBottom, Math.max(1, minHeight), maxHeight) : height;
        return new Size(Math.max(1, w), Math.max(1, h));
    }

    private static int clampBound(int value, int min, int max) {
        int clamped = Math.max(min, value);
        return max > 0 ? Math.min(max, clamped) : clamped;
    }

    /** What the window holds, built each time it opens. */
    public Window content(Consumer<Panel> builder) {
        content = builder;
        return this;
    }

    /** Size of the content, below the title bar, in GUI pixels. */
    public record Size(int width, int height) {
        public Size {
            if (width <= 0 || height <= 0) throw new IllegalArgumentException("Window dimensions must be positive");
        }
    }

    /** Computes content size from the current screen's GUI width and height. Read while the window is open. */
    public Window sizeWhen(BiFunction<Integer, Integer, Size> size) {
        sizing = size;
        return this;
    }

    /** Rebuilds the content in place whenever the supplied revision changes. Reuse stateful controls with Panel.reuse. */
    public Window refreshWhen(Supplier<?> value) {
        revision = value;
        return this;
    }

    @Nullable Size sizeFor(int screenWidth, int screenHeight) {
        return sizing == null ? null : sizing.apply(screenWidth, screenHeight);
    }

    @Nullable Object revision() {
        return revision == null ? null : revision.get();
    }

    /**
     * Adds a pin button. Declare the window in a tab or with {@link ScreenBuilder#window} so it can reopen
     * automatically. Pinned windows remember their position per screen class and window key on this client.
     */
    public Window pinnable() {
        pinnable = true;
        return this;
    }

    /**
     * Where the window opens, from the panel's top-left corner to the window's (its top bar included), instead of
     * centered over the panel; a dragged window still opens where it was left. For screens moved to the library whose
     * windows players already know in a fixed place.
     */
    public Window opensAt(int x, int y) {
        left = x;
        top = y;
        return this;
    }

    /** Like {@link #opensAt}, keeping the window centered across the panel. */
    public Window opensAtTop(int y) {
        top = y;
        return this;
    }

    @Nullable Integer openLeft() {
        return left;
    }

    @Nullable Integer openTop() {
        return top;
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
