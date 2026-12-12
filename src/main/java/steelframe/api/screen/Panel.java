package steelframe.api.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import steelframe.api.paint.Canvas;
import steelframe.api.widget.Widget;
import steelframe.api.widget.WidgetHost;

/**
 * The content area of a screen's home or of a window, in its own coordinates: (0, 0) is the top-left corner of the
 * area, wherever the window is dragged. Add widgets at a position, in a row or in a column; add painters for custom
 * drawing (a glass display, a picture) under the widgets.
 */
public final class Panel {

    private final int width, height;
    private final ScreenHost screen;
    private final WidgetHost host = new WidgetHost();
    private final List<Consumer<Canvas>> painters = new ArrayList<>();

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

    /** Adds a widget with its top-left corner at (x, y) of the area. */
    public <W extends Widget<?>> W add(W widget, int x, int y) {
        widget.at(x, y);
        return host.add(widget);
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
