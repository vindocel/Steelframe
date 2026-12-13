package steelframe.api.widget;

import java.util.function.Consumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.MouseButtonEvent;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;

/** A clipped region for custom drawing and pointer input, including picture-in-picture rendering. */
public final class Viewport extends Widget<Viewport> {
    /** The view's bounds and pointer, in panel coordinates; the pointer is outside while the view is covered. */
    public record Frame(Canvas canvas, int x, int y, int width, int height, int mouseX, int mouseY) {
        /** Bounds including the panel's translation, for raw render states that bypass the pose. */
        public ScreenRectangle screenBounds() {
            return new ScreenRectangle(x, y, width, height).transformAxisAligned(canvas.graphics().pose());
        }
    }

    /** A drag from a press inside the view. The event carries the native button to distinguish orbit from pan. */
    @FunctionalInterface public interface Drag {
        /** Handles the current pointer and its movement in panel coordinates. */
        void move(MouseButtonEvent event, double dx, double dy);
    }

    /** Handles the press that starts a drag, or a double click. */
    @FunctionalInterface public interface Press {
        /** Receives the pointer and the platform mouse button. */
        void press(MouseButtonEvent event, boolean doubleClick);
    }

    private final Consumer<Frame> painter;
    private Press press = (event, doubleClick) -> {};
    private Drag drag = (event, dx, dy) -> {};
    private Consumer<MouseButtonEvent> release = event -> {};
    private java.util.function.DoubleConsumer scroll = amount -> {};

    private Viewport(Consumer<Frame> painter) {
        super(120, 80);
        this.painter = painter;
    }

    /** Creates a custom view; drawing is clipped to its rectangle. */
    public static Viewport of(Consumer<Frame> painter) { return new Viewport(painter); }
    /** Receives presses starting inside the rectangle. */
    public Viewport onPress(Press handler) { press = handler; return this; }
    /** Receives drags that started inside the rectangle, even after the pointer leaves it. */
    public Viewport onDrag(Drag handler) { drag = handler; return this; }
    /** Receives the release of a press that started inside the rectangle. */
    public Viewport onRelease(Consumer<MouseButtonEvent> handler) { release = handler; return this; }
    /** Receives wheel input over the rectangle. */
    public Viewport onScroll(java.util.function.DoubleConsumer handler) { scroll = handler; return this; }

    @Override
    protected void paint(Canvas canvas, Style style, WidgetState state, int mouseX, int mouseY) {
        canvas.clip(x, y, width, height, () -> painter.accept(new Frame(canvas, x, y, width, height,
                state.hovered() ? mouseX : Integer.MIN_VALUE, state.hovered() ? mouseY : Integer.MIN_VALUE)));
        style.focusRing(canvas, x, y, width, height, state);
    }

    @Override protected boolean onPress(MouseButtonEvent event, boolean doubleClick) { press.press(event, doubleClick); return true; }
    @Override protected void onDrag(MouseButtonEvent event, double dx, double dy) { drag.move(event, dx, dy); }
    @Override protected void onRelease(MouseButtonEvent event) { release.accept(event); }
    @Override protected boolean onScroll(double x, double y, double amount) { scroll.accept(amount); return true; }
}
