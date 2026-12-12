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
 * A list shown a page at a time (the Dimensional Flux lists of networks, connections and members): rows with a faint
 * wash and an outline in their color, the selected one in the accent; under them the page bar, one square per page,
 * the current one lit, the page number showing while the mouse is over the bar. The wheel and Page Up / Page Down turn
 * the pages. The rows are read every frame; the mod paints each row's content.
 *
 * @param <T> the type of a row
 */
public final class PagedList<T> extends Widget<PagedList<T>> {

    /** Paints the content of one row inside its rectangle. */
    @FunctionalInterface
    public interface RowPainter<T> {
        /** Paints {@code row} inside (x, y, width, height); {@code hovered} while the mouse is over it. */
        void paint(Canvas canvas, T row, int x, int y, int width, int height, boolean hovered);
    }

    private static final int BAR = 10, SQUARE = 6, SQUARE_GAP = 3, ROW_GAP = 2;

    private final Supplier<List<T>> rows;
    private final int rowHeight;
    private RowPainter<T> painter = (c, row, x, y, w, h, hovered) ->
            c.scrollingPanelText(String.valueOf(row), x + 4, y + (h - 8) / 2, w - 8, c.theme().text());
    @Nullable
    private ToIntFunction<T> rowColor;
    @Nullable
    private Predicate<T> selected;
    @Nullable
    private Consumer<T> onClick;
    @Nullable
    private Function<T, List<Component>> rowTips;
    private int page, hoveredRow = -1, hoveredPage = -1;

    private PagedList(Supplier<List<T>> rows, int rowHeight) {
        super(160, 100);
        this.rows = rows;
        this.rowHeight = rowHeight;
        tooltip(() -> {
            T row = rowAt(hoveredRow);
            if (row != null && rowTips != null) return rowTips.apply(row);
            if (hoveredPage >= 0) return List.of(Component.literal((hoveredPage + 1) + " / " + pages()));
            return List.of();
        });
    }

    /** A list of the rows {@code rows} returns, each {@code rowHeight} pixels tall. */
    public static <T> PagedList<T> of(Supplier<List<T>> rows, int rowHeight) {
        return new PagedList<>(rows, rowHeight);
    }

    /** Paints the content of each row. */
    public PagedList<T> rows(RowPainter<T> value) {
        painter = value;
        return this;
    }

    /** The color of each row's wash and outline ({@code 0xRRGGBB}); the accent by default. */
    public PagedList<T> rowColor(ToIntFunction<T> value) {
        rowColor = value;
        return this;
    }

    /** Which rows are selected (outlined in the accent). */
    public PagedList<T> selected(Predicate<T> value) {
        selected = value;
        return this;
    }

    /** What a click on a row does. */
    public PagedList<T> onClick(Consumer<T> value) {
        onClick = value;
        return this;
    }

    /** The tooltip of each row. */
    public PagedList<T> rowTooltip(Function<T, List<Component>> value) {
        rowTips = value;
        return this;
    }

    /** Rows on one page. */
    public int perPage() {
        return Math.max(1, (height - BAR - 2 + ROW_GAP) / (rowHeight + ROW_GAP));
    }

    /** Number of pages, at least one. */
    public int pages() {
        return Math.max(1, (rows.get().size() + perPage() - 1) / perPage());
    }

    /** The page shown, from 0. */
    public int page() {
        return Math.min(page, pages() - 1);
    }

    /** Shows a page (clamped). */
    public void showPage(int value) {
        page = Math.max(0, Math.min(pages() - 1, value));
    }

    @Nullable
    private T rowAt(int slot) {
        if (slot < 0) return null;
        List<T> all = rows.get();
        int index = page() * perPage() + slot;
        return index < all.size() ? all.get(index) : null;
    }

    private int slotAt(double mouseX, double mouseY) {
        if (mouseX < x || mouseX >= x + width || mouseY < y) return -1;
        int slot = (int) ((mouseY - y) / (rowHeight + ROW_GAP));
        int inRow = (int) ((mouseY - y) % (rowHeight + ROW_GAP));
        return slot < perPage() && inRow < rowHeight && rowAt(slot) != null ? slot : -1;
    }

    private int barTop() {
        return y + height - BAR;
    }

    private int barLeft() {
        int n = pages();
        return x + (width - (n * SQUARE + (n - 1) * SQUARE_GAP)) / 2;
    }

    private int pageAt(double mouseX, double mouseY) {
        if (mouseY < barTop() || mouseY >= barTop() + BAR) return -1;
        int n = pages(), left = barLeft();
        for (int i = 0; i < n; i++) {
            int sx = left + i * (SQUARE + SQUARE_GAP);
            if (mouseX >= sx - 1 && mouseX < sx + SQUARE + 1) return i;
        }
        return -1;
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        hoveredRow = state.hovered() ? slotAt(mouseX, mouseY) : -1;
        hoveredPage = state.hovered() ? pageAt(mouseX, mouseY) : -1;
        int defaultColor = c.accentAt(x).hover() & 0xFFFFFF;
        for (int slot = 0; slot < perPage(); slot++) {
            T row = rowAt(slot);
            if (row == null) break;
            int ry = y + slot * (rowHeight + ROW_GAP);
            boolean over = slot == hoveredRow && !state.disabled();
            boolean chosen = selected != null && selected.test(row);
            WidgetState rowState = new WidgetState(over, over && state.pressed(), chosen, false, state.disabled());
            style.listRow(c, x, ry, width, rowHeight, rowColor != null ? rowColor.applyAsInt(row) : defaultColor, rowState);
            painter.paint(c, row, x, ry, width, rowHeight, over);
        }
        int n = pages(), left = barLeft(), by = barTop() + (BAR - SQUARE) / 2, current = page();
        int lit = c.accentAt(x).hover();
        for (int i = 0; i < n; i++) {
            int sx = left + i * (SQUARE + SQUARE_GAP);
            if (i == current) {
                c.fill(sx, by, sx + SQUARE, by + SQUARE, lit);
            } else {
                c.fill(sx, by, sx + SQUARE, by + SQUARE, i == hoveredPage ? (lit & 0xFFFFFF) | 0x99000000 : 0xC0808080);
                c.fill(sx + 1, by + 1, sx + SQUARE - 1, by + SQUARE - 1, c.theme().chrome(0xFFA0A0A0));
            }
        }
        style.focusRing(c, x, y, width, height, state);
    }

    @Override
    protected boolean onPress(MouseButtonEvent event, boolean doubleClick) {
        int target = pageAt(event.x(), event.y());
        if (target >= 0) {
            if (target != page()) Sounds.click();
            showPage(target);
            return true;
        }
        T row = rowAt(slotAt(event.x(), event.y()));
        if (row != null && onClick != null && event.button() == 0) {
            Sounds.click();
            onClick.accept(row);
            return true;
        }
        return false;
    }

    @Override
    protected boolean onScroll(double mouseX, double mouseY, double amount) {
        int before = page();
        showPage(before + (amount < 0 ? 1 : -1));
        return true;
    }

    @Override
    protected boolean onKey(KeyEvent event) {
        if (event.key() == InputConstants.KEY_PAGEUP || event.key() == InputConstants.KEY_LEFT) {
            showPage(page() - 1);
            return true;
        }
        if (event.key() == InputConstants.KEY_PAGEDOWN || event.key() == InputConstants.KEY_RIGHT) {
            showPage(page() + 1);
            return true;
        }
        return false;
    }
}
