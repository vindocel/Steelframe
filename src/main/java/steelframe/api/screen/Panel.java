package steelframe.api.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import steelframe.api.paint.Canvas;
import steelframe.api.widget.Widget;
import steelframe.api.widget.WidgetHost;

/**
 * The content area of a screen's home or of a window, in its own coordinates: (0, 0) is the top-left corner of the
 * area, wherever the window is dragged. Add widgets at a position, in a row or in a column; add painters for custom
 * drawing (a glass display, a picture) under the widgets.
 */
public final class Panel {

    private int width, height;
    private int reservedRight, reservedBottom;
    private final ScreenHost screen;
    private final WidgetHost host = new WidgetHost();
    private final List<Consumer<Canvas>> painters = new ArrayList<>();
    private final Map<String, Widget<?>> reused = new HashMap<>();
    private Map<String, Widget<?>> previous = Map.of();
    /** The window's own controls (close, pin, header buttons, side tabs): not content, so never measured. */
    private final java.util.Set<Widget<?>> chrome = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

    Panel(ScreenHost screen, int width, int height) {
        this.screen = screen;
        this.width = width;
        this.height = height;
    }

    /** Opens a window of this screen, or brings it to the front when it is open. */
    public void open(Window window) {
        screen.open(window);
    }

    /** Opens the window, or closes it when it is open. */
    public void toggle(Window window) {
        screen.toggle(window);
    }

    /** Closes the window with this key, if it is open. */
    public void close(String windowKey) {
        screen.close(windowKey);
    }

    /** Whether the window with this key is open. */
    public boolean isOpen(String windowKey) {
        return screen.isOpen(windowKey);
    }

    /** Width of the content area. */
    public int width() {
        return width;
    }

    /** Height of the content area. */
    public int height() {
        return height;
    }

    void resize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Declares a custom-drawn region in panel coordinates so auto-sized screens and windows expand to include it.
     */
    public Panel reserve(int x, int y, int width, int height) {
        if (width > 0) reservedRight = Math.max(reservedRight, x + width);
        if (height > 0) reservedBottom = Math.max(reservedBottom, y + height);
        return this;
    }

    /** Custom drawing with declared bounds in the area's coordinates, included in auto-sizing calculations. */
    public Panel paint(int x, int y, int width, int height, Consumer<Canvas> painter) {
        reserve(x, y, width, height);
        paint(painter);
        return this;
    }

    /** Rightmost edge of visible widgets (with {@code y >= 0}) and {@link #reserve reserved} regions. */
    public int contentWidth() {
        int max = reservedRight;
        for (Widget<?> widget : host.widgets()) {
            if (widget.isVisible() && widget.y() >= 0 && !chrome.contains(widget)) {
                max = Math.max(max, widget.x() + widget.width());
            }
        }
        return max;
    }

    /** Bottommost edge of visible widgets (with {@code y >= 0}) and {@link #reserve reserved} regions. */
    public int contentHeight() {
        int max = reservedBottom;
        for (Widget<?> widget : host.widgets()) {
            if (widget.isVisible() && widget.y() >= 0 && !chrome.contains(widget)) {
                max = Math.max(max, widget.y() + widget.height());
            }
        }
        return max;
    }

    /** Adds a widget with its top-left corner at (x, y) of the area. */
    public <W extends Widget<?>> W add(W widget, int x, int y) {
        widget.at(x, y);
        return host.add(widget);
    }

    /** Adds one of the window's own controls, which content measurement leaves out. */
    <W extends Widget<?>> W addChrome(W widget, int x, int y) {
        chrome.add(widget);
        return add(widget, x, y);
    }

    /**
     * Places a widget by stable key, retaining its instance on an in-place rebuild. The factory runs on first use.
     * Use the same widget type and live data bindings for a given key so focus, drafts and scrolling can be retained.
     */
    @SuppressWarnings("unchecked")
    public <W extends Widget<?>> W reuse(String key, Supplier<W> factory, int x, int y) {
        if (reused.containsKey(key)) throw new IllegalArgumentException("Duplicate widget key: " + key);
        Widget<?> retained = previous.get(key);
        W widget = retained == null ? factory.get() : (W) retained;
        reused.put(key, widget);
        return add(widget, x, y);
    }

    Panel rebuild(int width, int height, Consumer<Panel> builder) {
        Panel next = new Panel(screen, width, height);
        next.previous = reused;
        builder.accept(next);
        next.previous = Map.of();
        Widget<?> focused = host.focused();
        if (focused != null && next.host.widgets().contains(focused)) {
            next.host.setFocus(focused, host.focusVisible());
        } else {
            host.setFocus(null, false);
        }
        return next;
    }

    /** Adds widgets side by side from (x, y), {@code gap} pixels apart. */
    public void row(int x, int y, int gap, Widget<?>... widgets) {
        for (Widget<?> widget : widgets) {
            add(widget, x, y);
            x += widget.width() + gap;
        }
    }

    /** Adds widgets one under the other from (x, y), {@code gap} pixels apart. */
    public void column(int x, int y, int gap, Widget<?>... widgets) {
        for (Widget<?> widget : widgets) {
            add(widget, x, y);
            y += widget.height() + gap;
        }
    }

    /** Custom drawing in the area's coordinates, painted under the widgets every frame. */
    public void paint(Consumer<Canvas> painter) {
        painters.add(painter);
    }

    WidgetHost host() {
        return host;
    }

    void paintAll(Canvas canvas) {
        for (Consumer<Canvas> painter : painters) {
            painter.accept(canvas);
        }
    }
}
