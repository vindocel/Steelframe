package steelframe.api.widget;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import java.util.function.LongFunction;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;

/** An autoscaled chart with one lane per series. Histories are ordered oldest to newest. */
public final class BarChart extends Widget<BarChart> {
    /** A labeled, colored history. The supplied samples are read synchronously and are never modified. */
    public record Series(Component label, int color, long[] samples) {}

    private final Supplier<List<Series>> series;
    private final int capacity;
    private LongFunction<Component> format = value -> Component.literal(Long.toString(value));
    private IntFunction<Component> time = age -> Component.literal(Integer.toString(age));
    private boolean compact;
    @org.jspecify.annotations.Nullable
    private LongFunction<Component> scaleLabel;
    private List<Component> sampleTip = List.of();

    private BarChart(int capacity, Supplier<List<Series>> series) {
        super(156, 77);
        if (capacity <= 0) throw new IllegalArgumentException("Chart capacity must be positive");
        this.capacity = capacity;
        this.series = series;
        tooltip(() -> sampleTip);
    }

    /** A chart with space for {@code capacity} samples per lane. New samples enter at the right. */
    public static BarChart of(int capacity, Supplier<List<Series>> series) {
        return new BarChart(capacity, series);
    }

    /** Formats axis and tooltip values, including the caller's units. */
    public BarChart values(LongFunction<Component> formatter) { format = formatter; return this; }

    /** Formats the horizontal axis and the age of a sample, in sample intervals. */
    public BarChart age(IntFunction<Component> formatter) { time = formatter; return this; }

    /** Writes the line under the legend from the chart's scale (the default is the scale value alone). */
    public BarChart scaleLabel(LongFunction<Component> formatter) { scaleLabel = formatter; return this; }

    /** Hides the legend and axes for a small history chart; the sample tooltip is still available. */
    public BarChart compact() { compact = true; return this; }

    @Override
    protected boolean focusable() { return false; }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        sampleTip = List.of();
        if (width < 4 || height < 4) return;
        style.display(c, x, y, width, height);
        List<Series> lanes = series.get();
        int inset = compact ? 2 : 6;
        int left = x + inset, plotWidth = width - inset * 2;
        int top = y + (compact ? 2 : 25);
        int plotHeight = y + height - (compact ? 2 : 12) - top;
        if (lanes.isEmpty() || plotWidth <= 0 || plotHeight < lanes.size()) return;

        long scale = 1;
        for (Series lane : lanes) {
            long[] values = lane.samples();
            for (int i = Math.max(0, values.length - capacity); i < values.length; i++) {
                scale = Math.max(scale, values[i]);
            }
        }
        int count = lanes.size();
        if (compact) {
            for (int lane = 0; lane < count; lane++) {
                Series data = lanes.get(lane);
                int laneTop = top + plotHeight * lane / count;
                int bottom = top + plotHeight * (lane + 1) / count;
                c.fill(left, laneTop, left + plotWidth, bottom, 0x22000000);
                c.fill(left, bottom - 1, left + plotWidth, bottom, style.displayLabel(c));
                drawHistory(c, data.samples(), capacity, left, bottom - 1, plotWidth, bottom - laneTop - 1, scale, data.color());
            }
        } else {
            // the Dimensional Flux transfer chart: legend, scale, lanes a 2-pixel gap apart, each on its baseline
            int legendWidth = (width - 12) / count;
            for (int lane = 0; lane < count; lane++) {
                Series data = lanes.get(lane);
                long[] history = data.samples();
                int lx = x + 6 + lane * (legendWidth + 2);
                c.fill(lx, y + 5, lx + 4, y + 9, data.color());
                Component latest = format.apply(history.length == 0 ? 0 : history[history.length - 1]);
                c.scrollingText(data.label().getString() + ": " + latest.getString(), lx + 7, y + 3, legendWidth - 9,
                        data.color());
            }
            int laneGap = count > 1 && height > 42 ? 2 : 0;
            int laneHeight = Math.max(1, (height - 38 - laneGap) / count);
            for (int lane = 0; lane < count; lane++) {
                Series data = lanes.get(lane);
                int baseline = top + (lane + 1) * laneHeight + lane * laneGap;
                c.fill(left, baseline - laneHeight, left + plotWidth, baseline, 0x18000000);
                c.fill(left, baseline, left + plotWidth, baseline + 1, c.theme().accent().displayLine());
                drawHistory(c, data.samples(), capacity, left, baseline, plotWidth, laneHeight - 1, scale, data.color());
            }
        }
        if (!compact) {
            c.scrollingText((scaleLabel != null ? scaleLabel : format).apply(scale).getString(), left, y + 15, plotWidth,
                    style.displayLabel(c));
            // the span of the chart, as the Dimensional Flux history drew it (60 samples read "60 s")
            c.scrollingText(time.apply(capacity).getString(), left, y + height - 10, 40, style.displayLabel(c));
            c.scrollingText(time.apply(0).getString(), x + width - 24, y + height - 10, 20, style.displayLabel(c));
        }
        if (state.showsHover() && mouseX >= left && mouseX < left + plotWidth
                && mouseY >= top && mouseY < top + plotHeight) {
            int slot = (int) ((((long) mouseX - left + 1) * capacity - 1) / plotWidth);
            int age = capacity - 1 - slot;
            List<Component> lines = new ArrayList<>();
            for (Series lane : lanes) {
                int index = lane.samples().length - 1 - age;
                if (index >= 0) {
                    lines.add(lane.label().copy().append(": ").append(format.apply(lane.samples()[index])));
                }
            }
            if (!lines.isEmpty()) {
                lines.addFirst(time.apply(age));
                sampleTip = lines;
            }
        }
    }

    /** Draws a compact per-row history with its own scale, without creating a widget per row. */
    public static void history(Canvas canvas, long[] samples, int capacity, int x, int y, int width, int height, int rgb) {
        if (capacity <= 0) return;
        long max = 1;
        for (int i = Math.max(0, samples.length - capacity); i < samples.length; i++) max = Math.max(max, samples[i]);
        drawHistory(canvas, samples, capacity, x, y + height, width, height, max, 0xFF000000 | rgb);
    }

    private static void drawHistory(Canvas c, long[] samples, int capacity, int x, int bottom,
                                    int width, int height, long scale, int argb) {
        if (width <= 0 || height <= 0) return;
        int count = Math.min(capacity, samples.length);
        for (int i = 0; i < count; i++) {
            int slot = capacity - count + i;
            int bx = x + (int) ((long) slot * width / capacity);
            int end = x + (int) ((slot + 1L) * width / capacity);
            long value = samples[samples.length - count + i];
            if (end <= bx || value <= 0) continue;
            int h = Math.max(1, (int) Math.round((double) value / scale * height));
            c.fill(bx, bottom - h, Math.max(bx + 1, end - 1), bottom, argb);
        }
    }
}
