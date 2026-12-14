package steelframe.api.widget;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;
import steelframe.impl.style.Sounds;

/**
 * A list that scrolls by pixels, with a draggable scrollbar when the rows exceed the viewport.
 * The supplier may change while the list is open. Only the visible rows are drawn, including
 * partial rows at the top and bottom.
 *
 * @param <T> the type of a row
 */
public final class ScrollingList<T> extends Widget<ScrollingList<T>> {
    private static final int ROW_GAP = 2;
    private static final int BAR_WIDTH = 8, BAR_GAP = 2, MIN_THUMB = 8;
    private static final int WHEEL_PIXELS = 18;

    private final Supplier<List<T>> rows;
    private final int rowHeight;
    private final long pitch;
    private PagedList.RowPainter<T> painter = (c, row, x, y, w, h, hovered) ->
            c.scrollingPanelText(String.valueOf(row), x + 4, y + (h - 8) / 2, w - 8, c.theme().text());
    @Nullable
    private ToIntFunction<T> rowColor;
    @Nullable
    private Predicate<T> selected;
    @Nullable
    private Consumer<T> onClick;
    @Nullable
    private Function<T, List<Component>> rowTooltip;
    @Nullable
    private T hoveredRow;
    private double offset;
    private double thumbGrab = -1;
    private final RowButtons<T> rowButtons = new RowButtons<>();

    private ScrollingList(Supplier<List<T>> rows, int rowHeight) {
        super(160, 100);
        if (rowHeight < 1) throw new IllegalArgumentException("Row height must be positive");
        this.rows = rows;
        this.rowHeight = rowHeight;
        this.pitch = (long) rowHeight + ROW_GAP;
        tooltip(() -> {
            var buttonTip = rowButtons.tooltip();
            if (buttonTip != null) return buttonTip;
            T row = hoveredRow;
            return row == null || rowTooltip == null ? List.of() : rowTooltip.apply(row);
        });
    }

    /** A list whose rows are each {@code rowHeight} pixels tall. */
    public static <T> ScrollingList<T> of(Supplier<List<T>> rows, int rowHeight) {
        return new ScrollingList<>(rows, rowHeight);
    }

    /** Paints the content of each row, using the same painter interface as {@link PagedList}. */
    public ScrollingList<T> rows(PagedList.RowPainter<T> value) {
        painter = value;
        return this;
    }

    /** The color of the row wash and outline, in RGB. By default it uses the accent. */
    public ScrollingList<T> rowColor(ToIntFunction<T> value) {
        rowColor = value;
        return this;
    }

    /** Which rows show the selected outline. */
    public ScrollingList<T> selected(Predicate<T> value) {
        selected = value;
        return this;
    }

    /** What a left click on a visible row does. */
    public ScrollingList<T> onClick(Consumer<T> value) {
        onClick = value;
        return this;
    }

    /** Tooltip lines for the visible row under the pointer. */
    public ScrollingList<T> rowTooltip(Function<T, List<Component>> value) {
        rowTooltip = value;
        return this;
    }

    /** Positioned buttons in each row's local coordinates. Return stable buttons for guarded actions. */
    public ScrollingList<T> rowButtons(Function<T, List<Button>> value) {
        rowButtons.provider = value;
        return this;
    }

    /** The vertical offset in GUI pixels, clamped to the current rows and viewport. */
    public double scrollOffset() {
        return clampOffset(rows.get().size());
    }

    /** Scrolls to the requested offset in GUI pixels, clamped to the current rows and viewport. */
    public void scrollTo(double pixels) {
        if (!Double.isNaN(pixels)) offset = pixels;
        clampOffset(rows.get().size());
    }

    private long maxOffset(int count) {
        if (height <= 0) return 0;
        return Math.max(0L, count * pitch - ROW_GAP - height);
    }

    private double clampOffset(int count) {
        offset = Math.max(0, Math.min(offset, maxOffset(count)));
        return offset;
    }

    private boolean hasScrollbar(long max) {
        return max > 0 && height > MIN_THUMB && width > BAR_WIDTH + BAR_GAP;
    }

    private int rowWidth(long max) {
        return hasScrollbar(max) ? width - BAR_WIDTH - BAR_GAP : width;
    }

    private int thumbHeight(long max) {
        int proportional = (int) (height * (double) height / (height + max));
        return Math.min(height - 1, Math.max(MIN_THUMB, proportional));
    }

    private int thumbTop(long max, int thumbHeight) {
        return y + (int) Math.round(offset / max * (height - thumbHeight));
    }

    private int rowAt(double mouseX, double mouseY, int count, int rowWidth, long pixels) {
        if (mouseX < x || mouseX >= x + rowWidth || mouseY < y || mouseY >= y + height) return -1;
        long inList = pixels + (long) (mouseY - y);
        long index = inList / pitch;
        return index < count && inList % pitch < rowHeight ? (int) index : -1;
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        rowButtons.beginPaint();
        if (width <= 0 || height <= 0) return;
        List<T> data = rows.get();
        int count = data.size();
        long pixels = (long) clampOffset(count);
        long max = maxOffset(count);
        int rowWidth = rowWidth(max);
        int hover = state.showsHover() ? rowAt(mouseX, mouseY, count, rowWidth, pixels) : -1;
        hoveredRow = hover < 0 ? null : data.get(hover);
        if (!data.isEmpty()) {
            c.clip(x, y, rowWidth, height, () -> {
                int first = (int) (pixels / pitch);
                long top = -(pixels % pitch);
                int defaultColor = c.accentAt(x).hover() & 0xFFFFFF;
                for (int index = first; index < count && top < height; index++, top += pitch) {
                    if (top + rowHeight <= 0) continue;
                    T row = data.get(index);
                    boolean over = index == hover;
                    WidgetState rowState = new WidgetState(over, over && state.pressed(),
                            selected != null && selected.test(row), false, state.disabled());
                    int ry = y + (int) top;
                    style.listRow(c, x, ry, rowWidth, rowHeight,
                            rowColor == null ? defaultColor : rowColor.applyAsInt(row), rowState);
                    painter.paint(c, row, x, ry, rowWidth, rowHeight, over);
                    rowButtons.paint(c, style, row, x, ry, rowWidth, rowHeight, mouseX, mouseY, rowState);
                }
            });
        }
        if (hasScrollbar(max)) {
            int barX = x + width - BAR_WIDTH;
            int thumbHeight = thumbHeight(max), thumbTop = thumbTop(max, thumbHeight);
            boolean overThumb = state.showsHover() && mouseX >= barX && mouseY >= thumbTop
                    && mouseY < thumbTop + thumbHeight;
            style.display(c, barX, y, BAR_WIDTH, height);
            style.button(c, barX, thumbTop, BAR_WIDTH, thumbHeight,
                    new WidgetState(overThumb, thumbGrab >= 0, false, false, state.disabled()));
        }
        style.focusRing(c, x, y, width, height, state);
    }

    @Override
    protected boolean onPress(MouseButtonEvent event, boolean doubleClick) {
        thumbGrab = -1;
        if (!contains(event.x(), event.y())) return false;
        List<T> data = rows.get();
        long pixels = (long) clampOffset(data.size());
        long max = maxOffset(data.size());
        if (hasScrollbar(max) && event.x() >= x + width - BAR_WIDTH) {
            if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
            int thumbHeight = thumbHeight(max), top = thumbTop(max, thumbHeight);
            boolean inThumb = event.y() >= top && event.y() < top + thumbHeight;
            thumbGrab = inThumb ? event.y() - top : thumbHeight / 2.0;
            if (!inThumb) dragThumb(event.y(), max, thumbHeight);
            return true;
        }
        int index = rowAt(event.x(), event.y(), data.size(), rowWidth(max), pixels);
        if (index < 0) return false;
        T row = data.get(index);
        double rowY = y + (long) index * pitch - pixels;
        if (rowButtons.press(row, event.x() - x, event.y() - rowY, event, doubleClick)) return true;
        if (onClick == null || event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        Sounds.click();
        onClick.accept(row);
        return true;
    }

    private void dragThumb(double mouseY, long max, int thumbHeight) {
        double fraction = (mouseY - y - thumbGrab) / (height - thumbHeight);
        offset = Math.max(0, Math.min(1, fraction)) * max;
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        if (thumbGrab < 0 || isDisabled()) return;
        long max = maxOffset(rows.get().size());
        if (hasScrollbar(max)) dragThumb(event.y(), max, thumbHeight(max));
    }

    @Override
    protected void onRelease(MouseButtonEvent event) {
        thumbGrab = -1;
        rowButtons.release();
    }

    @Override protected boolean shiftPressed() { return !isDisabled() && rowButtons.shiftPressed(); }
    @Override protected void shiftReleased() { rowButtons.shiftReleased(); }

    @Override
    protected boolean onScroll(double mouseX, double mouseY, double amount) {
        if (!Double.isFinite(amount) || amount == 0) return false;
        int count = rows.get().size();
        double before = clampOffset(count);
        offset -= amount * WHEEL_PIXELS;
        return clampOffset(count) != before;
    }

    @Override
    protected boolean onKey(KeyEvent event) {
        int count = rows.get().size();
        double before = clampOffset(count);
        int key = event.key();
        if (key == InputConstants.KEY_UP) offset = before - pitch;
        else if (key == InputConstants.KEY_DOWN) offset = before + pitch;
        else if (key == InputConstants.KEY_PAGEUP) offset = before - height;
        else if (key == InputConstants.KEY_PAGEDOWN) offset = before + height;
        else if (key == InputConstants.KEY_HOME) offset = 0;
        else if (key == InputConstants.KEY_END) offset = maxOffset(count);
        else return false;
        clampOffset(count);
        return true;
    }
}
