package steelframe.api.widget;

import java.util.function.DoubleSupplier;
import org.jspecify.annotations.Nullable;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;

/**
 * A segmented gauge of ten segments: a segment lights once its tenth is reached, the last partial one at half
 * strength. Not focusable; give it a tooltip with the exact value.
 */
public final class Gauge extends Widget<Gauge> {

    private final DoubleSupplier fraction;
    private int color = -1;
    @Nullable
    private Integer idle;

    private Gauge(DoubleSupplier fraction) {
        super(100, 6);
        this.fraction = fraction;
    }

    /** A gauge showing {@code fraction} (0..1). */
    public static Gauge segmented(DoubleSupplier fraction) {
        return new Gauge(fraction);
    }

    /** Fill color; the accent by default. */
    public Gauge color(int argb) {
        color = argb;
        return this;
    }

    /** Color of the unlit segments. */
    public Gauge idle(int argb) {
        idle = argb;
        return this;
    }

    @Override
    protected boolean focusable() {
        return false;
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        int fill = color == -1 ? c.accentAt(x).fill() : color;
        int unlit = idle != null ? idle : c.theme().dark() ? 0x33FFFFFF : 0x33000000;
        style.gauge(c, x, y, width, height, fraction.getAsDouble(), fill, unlit);
    }
}
