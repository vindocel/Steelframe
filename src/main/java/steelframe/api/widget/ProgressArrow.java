package steelframe.api.widget;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.DoubleSupplier;
import org.jspecify.annotations.Nullable;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;
import steelframe.impl.style.Sounds;

/**
 * The progress of a machine that works on items: an arrow to the right, 24×18, that fills from the left. The filled
 * part stays bright in the dark look, where the empty one darkens with the panel. With {@link #onClick} it is a control
 * too, for example to open the recipes: it is outlined under the mouse, moves while pressed, takes the keyboard focus
 * and plays the button click. {@link #draw} paints the same arrow straight on a {@link Canvas}, for drawing outside a
 * widget host (a recipe viewer category).
 */
public final class ProgressArrow extends Widget<ProgressArrow> {

    /** Size of the arrow; it does not change. */
    public static final int WIDTH = Metrics.PROGRESS_ARROW_WIDTH, HEIGHT = Metrics.PROGRESS_ARROW_HEIGHT;

    private final DoubleSupplier fraction;
    @Nullable
    private Runnable action;

    private ProgressArrow(DoubleSupplier fraction) {
        super(WIDTH, HEIGHT);
        this.fraction = fraction;
    }

    /** An arrow showing {@code fraction} (0..1) of the work done. */
    public static ProgressArrow of(DoubleSupplier fraction) {
        return new ProgressArrow(fraction);
    }

    /** Runs {@code action} on a left click, Space or Enter, with the button click sound. */
    public ProgressArrow onClick(Runnable action) {
        this.action = action;
        return this;
    }

    /** The arrow is always 24×18. */
    @Override
    public ProgressArrow size(int width, int height) {
        return super.size(WIDTH, HEIGHT);
    }

    @Override
    public ProgressArrow width(int width) {
        return size(width, HEIGHT);
    }

    /**
     * Paints the arrow at (x, y) on {@code canvas}, in its style, filled to {@code fraction}. Values below 0 and
     * {@code NaN} count as 0, values above 1 as 1.
     */
    public static void draw(Canvas c, int x, int y, double fraction) {
        c.style().progressArrow(c, x, y, fraction, WidgetState.NORMAL);
    }

    @Override
    protected boolean focusable() {
        return action != null;
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        style.progressArrow(c, x, y, fraction.getAsDouble(), action != null ? state : WidgetState.NORMAL);
    }

    @Override
    protected boolean onPointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
        return button == InputConstants.MOUSE_BUTTON_LEFT && onActivate();
    }

    @Override
    protected boolean onActivate() {
        if (action == null || isDisabled()) return false;
        Sounds.click();
        action.run();
        return true;
    }
}
