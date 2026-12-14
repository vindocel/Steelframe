package steelframe.api.widget;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import steelframe.api.bind.Bind;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;
import steelframe.impl.style.Sounds;

/**
 * A slider over whole numbers from {@code min} to {@code max} in steps: drag the knob or click the track; the wheel
 * and the arrow keys move one step. The track is lit up to the knob in the accent.
 */
public final class Slider extends Widget<Slider> {

    private final Bind<Integer> value;
    private final int min, max;
    private int step = 1;

    private Slider(Bind<Integer> value, int min, int max) {
        super(100, Metrics.SLIDER_HEIGHT);
        this.value = value;
        this.min = min;
        this.max = Math.max(min + 1, max);
    }

    /** A slider of {@code value} between {@code min} and {@code max}. */
    public static Slider of(Bind<Integer> value, int min, int max) {
        return new Slider(value, min, max);
    }

    /** The step of the wheel and the arrow keys, and the grid the knob snaps to. */
    public Slider step(int value) {
        step = Math.max(1, value);
        return this;
    }

    @Override
    public Slider size(int width, int height) {
        return super.size(width, Metrics.SLIDER_HEIGHT);
    }

    private double fraction() {
        return (value.get() - min) / (double) (max - min);
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        style.slider(c, x, y, width, fraction(), state);
    }

    private void setFromMouse(double mouseX) {
        double f = Math.max(0, Math.min(1, (mouseX - x - 4) / (width - 8)));
        int raw = min + (int) Math.round(f * (max - min));
        int snapped = min + Math.round((raw - min) / (float) step) * step;
        value.set(Math.max(min, Math.min(max, snapped)));
    }

    private void move(int steps) {
        value.set(Math.max(min, Math.min(max, value.get() + steps * step)));
    }

    @Override
    protected boolean onPress(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        Sounds.click();
        setFromMouse(event.x());
        return true;
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        setFromMouse(event.x());
    }

    @Override
    protected boolean onScroll(double mouseX, double mouseY, double amount) {
        move(amount > 0 ? 1 : -1);
        return true;
    }

    @Override
    protected boolean onKey(KeyEvent event) {
        if (event.key() == InputConstants.KEY_LEFT || event.key() == InputConstants.KEY_DOWN) {
            move(-1);
            return true;
        }
        if (event.key() == InputConstants.KEY_RIGHT || event.key() == InputConstants.KEY_UP) {
            move(1);
            return true;
        }
        return false;
    }
}
