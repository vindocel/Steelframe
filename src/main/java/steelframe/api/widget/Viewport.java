package steelframe.api.widget;

import java.util.function.Consumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
//? if >=26.1 {
import net.minecraft.client.input.MouseButtonEvent;
//?} else {
/*import org.joml.Matrix4f;
import org.joml.Vector3f;
*///?}
import org.jspecify.annotations.Nullable;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;

/**
 * A clipped region for custom drawing and pointer input, including picture-in-picture rendering. Pointer handlers
 * ({@link #onPointerPress}, {@link #onPointerDragged}, {@link #onPointerRelease}) take plain values, so the same code
 * works on every supported Minecraft version:
 *
 * <pre>{@code
 * Viewport.of(frame -> drawScene(frame))
 *         .onPointerPress((x, y, button, doubleClick) -> { if (doubleClick) resetView(); })
 *         .onPointerDragged((x, y, button, dx, dy) -> {
 *             if (button == InputConstants.MOUSE_BUTTON_RIGHT) pan(dx, dy); else orbit(dx, dy);
 *         })
 *         .onScroll(amount -> zoom(amount));
 * }</pre>
 */
public final class Viewport extends Widget<Viewport> {
    /** The view's bounds and pointer, in panel coordinates; the pointer is outside while the view is covered. */
    public record Frame(Canvas canvas, int x, int y, int width, int height, int mouseX, int mouseY) {
        /** Bounds including the panel's translation, for raw render states that bypass the pose. */
        public ScreenRectangle screenBounds() {
            //? if >=26.1 {
            return new ScreenRectangle(x, y, width, height).transformAxisAligned(canvas.graphics().pose());
            //?} else {
            /*Matrix4f pose = canvas.graphics().pose().last().pose();
            Vector3f min = pose.transformPosition((float) x, (float) y, 0.0F, new Vector3f());
            Vector3f max = pose.transformPosition((float) (x + width), (float) (y + height), 0.0F, new Vector3f());
            return new ScreenRectangle(Math.round(min.x), Math.round(min.y),
                    Math.max(0, Math.round(max.x - min.x)), Math.max(0, Math.round(max.y - min.y)));
            *///?}
        }
    }

    /**
     * Handles the press that starts a drag, or a double click. The same interface on every supported Minecraft version.
     */
    @FunctionalInterface public interface PointerPress {
        /**
         * @param mouseX      pointer x, in panel coordinates
         * @param mouseY      pointer y, in panel coordinates
         * @param button      the button, as {@code InputConstants.MOUSE_BUTTON_LEFT}, {@code _RIGHT} or {@code _MIDDLE}
         * @param doubleClick whether this press completes a double click
         */
        void press(double mouseX, double mouseY, int button, boolean doubleClick);
    }

    /**
     * A drag from a press inside the view; {@code button} tells orbit from pan. The same interface on every supported
     * Minecraft version.
     */
    @FunctionalInterface public interface PointerDrag {
        /** Handles the current pointer, in panel coordinates, and its movement since the last call. */
        void drag(double mouseX, double mouseY, int button, double dx, double dy);
    }

    /** The release of a press that started inside the view. The same interface on every supported Minecraft version. */
    @FunctionalInterface public interface PointerRelease {
        /** Handles the pointer, in panel coordinates, and the released button. */
        void release(double mouseX, double mouseY, int button);
    }

    private final Consumer<Frame> painter;
    private PointerPress pointerPress = (mouseX, mouseY, button, doubleClick) -> {};
    private PointerDrag pointerDrag = (mouseX, mouseY, button, dx, dy) -> {};
    private PointerRelease pointerRelease = (mouseX, mouseY, button) -> {};
    private java.util.function.DoubleConsumer scroll = amount -> {};

    private Viewport(Consumer<Frame> painter) {
        super(120, 80);
        this.painter = painter;
    }

    /** Creates a custom view; drawing is clipped to its rectangle. */
    public static Viewport of(Consumer<Frame> painter) { return new Viewport(painter); }

    /** Receives presses starting inside the rectangle. The same call on every supported Minecraft version. */
    public Viewport onPointerPress(PointerPress handler) {
        pointerPress = handler;
        //? if >=26.1 {
        legacyPress = null;
        //?}
        return this;
    }

    /**
     * Receives drags that started inside the rectangle, even after the pointer leaves it. The same call on every
     * supported Minecraft version.
     */
    public Viewport onPointerDragged(PointerDrag handler) {
        pointerDrag = handler;
        //? if >=26.1 {
        legacyDrag = null;
        //?}
        return this;
    }

    /** Receives the release of a press that started inside the rectangle. The same call on every version. */
    public Viewport onPointerRelease(PointerRelease handler) {
        pointerRelease = handler;
        //? if >=26.1 {
        legacyRelease = null;
        //?}
        return this;
    }

    /** Receives wheel input over the rectangle. */
    public Viewport onScroll(java.util.function.DoubleConsumer handler) { scroll = handler; return this; }

    @Override
    protected void paint(Canvas canvas, Style style, WidgetState state, int mouseX, int mouseY) {
        canvas.clip(x, y, width, height, () -> painter.accept(new Frame(canvas, x, y, width, height,
                state.hovered() ? mouseX : Integer.MIN_VALUE, state.hovered() ? mouseY : Integer.MIN_VALUE)));
        style.focusRing(canvas, x, y, width, height, state);
    }

    @Override protected boolean onPointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
        pointerPress.press(mouseX, mouseY, button, doubleClick);
        return true;
    }

    @Override protected void onPointerDrag(double mouseX, double mouseY, int button, double dx, double dy) {
        pointerDrag.drag(mouseX, mouseY, button, dx, dy);
    }

    @Override protected void onPointerUp(double mouseX, double mouseY, int button) {
        pointerRelease.release(mouseX, mouseY, button);
    }

    @Override protected boolean onScroll(double x, double y, double amount) { scroll.accept(amount); return true; }

    //? if >=26.1 {
    /**
     * A drag with the game's own event type.
     *
     * @deprecated use {@link PointerDrag} with {@link #onPointerDragged}, the same on every supported version
     */
    @Deprecated(since = "0.1.0")
    @FunctionalInterface public interface Drag {
        /** Handles the current pointer and its movement in panel coordinates. */
        void move(MouseButtonEvent event, double dx, double dy);
    }

    /**
     * A press with the game's own event type.
     *
     * @deprecated use {@link PointerPress} with {@link #onPointerPress}, the same on every supported version
     */
    @Deprecated(since = "0.1.0")
    @FunctionalInterface public interface Press {
        /** Receives the pointer and the platform mouse button. */
        void press(MouseButtonEvent event, boolean doubleClick);
    }

    @Nullable private Press legacyPress;
    @Nullable private Drag legacyDrag;
    @Nullable private Consumer<MouseButtonEvent> legacyRelease;

    /** @deprecated use {@link #onPointerPress}, the same on every supported Minecraft version */
    @Deprecated(since = "0.1.0")
    public Viewport onPress(Press handler) { legacyPress = handler; return this; }

    /** @deprecated use {@link #onPointerDragged}, the same on every supported Minecraft version */
    @Deprecated(since = "0.1.0")
    public Viewport onDrag(Drag handler) { legacyDrag = handler; return this; }

    /** @deprecated use {@link #onPointerRelease}, the same on every supported Minecraft version */
    @Deprecated(since = "0.1.0")
    public Viewport onRelease(Consumer<MouseButtonEvent> handler) { legacyRelease = handler; return this; }

    // the game's own events still reach handlers registered with the deprecated methods, modifier keys included
    @Override protected boolean onPress(MouseButtonEvent event, boolean doubleClick) {
        if (legacyPress == null) return super.onPress(event, doubleClick);
        legacyPress.press(event, doubleClick);
        return true;
    }

    @Override protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        if (legacyDrag == null) super.onDrag(event, dx, dy);
        else legacyDrag.move(event, dx, dy);
    }

    @Override protected void onRelease(MouseButtonEvent event) {
        if (legacyRelease == null) super.onRelease(event);
        else legacyRelease.accept(event);
    }
    //?} else {
    /*/^* @deprecated use {@link PointerDrag} with {@link #onPointerDragged}, the same on every supported version ^/
    @Deprecated(since = "0.1.0")
    @FunctionalInterface public interface Drag {
        void move(double mouseX, double mouseY, int button, double dx, double dy);
    }

    /^* @deprecated use {@link PointerPress} with {@link #onPointerPress}, the same on every supported version ^/
    @Deprecated(since = "0.1.0")
    @FunctionalInterface public interface Press {
        void press(double mouseX, double mouseY, int button, boolean doubleClick);
    }

    /^* @deprecated use {@link PointerRelease} with {@link #onPointerRelease}, the same on every supported version ^/
    @Deprecated(since = "0.1.0")
    @FunctionalInterface public interface Release {
        void release(double mouseX, double mouseY, int button);
    }

    /^* @deprecated use {@link #onPointerPress}, the same on every supported Minecraft version ^/
    @Deprecated(since = "0.1.0")
    public Viewport onPress(Press handler) { return onPointerPress(handler::press); }

    /^* @deprecated use {@link #onPointerDragged}, the same on every supported Minecraft version ^/
    @Deprecated(since = "0.1.0")
    public Viewport onDrag(Drag handler) { return onPointerDragged(handler::move); }

    /^* @deprecated use {@link #onPointerRelease}, the same on every supported Minecraft version ^/
    @Deprecated(since = "0.1.0")
    public Viewport onRelease(Release handler) { return onPointerRelease(handler::release); }
    *///?}
}
