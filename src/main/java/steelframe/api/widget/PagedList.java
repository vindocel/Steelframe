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

    private static final int BAR = 10, SQUARE = 6, SQUARE_GAP = 3;
    private int rowGap = 2;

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
    private Consumer<T> onRightClick;
    @Nullable
    private ToIntFunction<T> extraHeight;
    @Nullable
    private Function<T, List<Component>> rowTips;
    private int page, hoveredRow = -1, hoveredPage = -1;
    // the compact page bar: small squares and the page number under them for a moment after a change
    private boolean compactPages;
    private int shownPage = -1, shownPages = -1;
    private long pageChangedAt;
    private final RowButtons<T> rowButtons = new RowButtons<>();

    private PagedList(Supplier<List<T>> rows, int rowHeight) {
        super(160, 100);
        this.rows = rows;
        this.rowHeight = rowHeight;
        tooltip(() -> {
            var buttonTip = rowButtons.tooltip();
            if (buttonTip != null) return buttonTip;
            T row = rowAt(hoveredRow);
            if (row != null && rowTips != null) return rowTips.apply(row);
            if (hoveredPage >= 0 && !compactPages) return List.of(Component.literal((hoveredPage + 1) + " / " + pages()));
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

    /** Pixels between rows (2 by default). */
    /**
     * The compact page bar of Dimensional Flux: 4-pixel squares a pixel apart at the top of the bar, the current one in
     * the accent, the others small; the page number shows under them while a square is hovered and for a second after
     * the page changes.
     */
    public PagedList<T> compactPages() {
        compactPages = true;
        return this;
    }

    public PagedList<T> rowGap(int value) {
        rowGap = Math.max(0, value);
        return this;
    }

    /** What a right click on a row does (a secondary choice, such as a backup). */
    public PagedList<T> onRightClick(Consumer<T> value) {
        onRightClick = value;
        return this;
    }

    /**
     * Extra pixels a row takes below the standard row height (a row with a status line, for example); the rows after it
     * move down and the page holds fewer rows when it would not fit.
     */
    public PagedList<T> extraHeight(ToIntFunction<T> value) {
        extraHeight = value;
        return this;
    }

    /** The tooltip of each row. */
    public PagedList<T> rowTooltip(Function<T, List<Component>> value) {
        rowTips = value;
        return this;
    }

    /** Positioned buttons in each row's local coordinates. Return stable buttons for guarded actions. */
    public PagedList<T> rowButtons(Function<T, List<Button>> value) {
        rowButtons.provider = value;
        return this;
    }

    /** Rows on one page (with standard row heights). */
    public int perPage() {
        return Math.max(1, (height - BAR - 2 + rowGap) / (rowHeight + rowGap));
    }

    private int extra(@Nullable T row) {
        return row == null || extraHeight == null ? 0 : Math.max(0, extraHeight.applyAsInt(row));
    }

    /** The height of a row, its extra pixels included. */
    private int heightOf(@Nullable T row) {
        return rowHeight + extra(row);
    }

    /** Top of the row in slot {@code slot} of the page shown, from the list's top. */
    private int slotTop(int slot) {
        int top = 0;
        for (int i = 0; i < slot; i++) top += heightOf(rowAt(i)) + rowGap;
        return top;
    }

    /** Whether the slot fits on the page above the page bar. */
    private boolean fits(int slot) {
        return slot < perPage() && slotTop(slot) + heightOf(rowAt(slot)) <= height - BAR - 2;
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
        if (extraHeight == null) {
            int slot = (int) ((mouseY - y) / (rowHeight + rowGap));
            int inRow = (int) ((mouseY - y) % (rowHeight + rowGap));
            return slot < perPage() && inRow < rowHeight && rowAt(slot) != null ? slot : -1;
        }
        for (int slot = 0; slot < perPage() && rowAt(slot) != null; slot++) {
            int top = y + slotTop(slot);
            if (mouseY >= top && mouseY < top + heightOf(rowAt(slot))) return fits(slot) ? slot : -1;
        }
        return -1;
    }

    private int barTop() {
        return y + height - BAR;
    }

    private int square() {
        return compactPages ? 4 : SQUARE;
    }

    private int squareGap() {
        return compactPages ? 1 : SQUARE_GAP;
    }

    private int barLeft() {
        int n = pages();
        return x + (width - (n * square() + (n - 1) * squareGap())) / 2;
    }

    private int pageAt(double mouseX, double mouseY) {
        if (compactPages) {
            if (mouseY < barTop() || mouseY >= barTop() + square()) return -1;
            int i = Math.floorDiv((int) Math.floor(mouseX) - barLeft(), square() + squareGap());
            return i >= 0 && i < pages() ? i : -1;
        }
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
        rowButtons.beginPaint();
        hoveredRow = state.hovered() ? slotAt(mouseX, mouseY) : -1;
        hoveredPage = state.hovered() ? pageAt(mouseX, mouseY) : -1;
        int defaultColor = c.accentAt(x).hover() & 0xFFFFFF;
        for (int slot = 0; slot < perPage(); slot++) {
            T row = rowAt(slot);
            if (row == null || extraHeight != null && !fits(slot)) break;
            int ry = y + slotTop(slot), rh = heightOf(row);
            boolean over = slot == hoveredRow && !state.disabled();
            boolean chosen = selected != null && selected.test(row);
            WidgetState rowState = new WidgetState(over, over && state.pressed(), chosen, false, state.disabled());
            style.listRow(c, x, ry, width, rh, rowColor != null ? rowColor.applyAsInt(row) : defaultColor, rowState);
            painter.paint(c, row, x, ry, width, rh, over);
            rowButtons.paint(c, style, row, x, ry, width, rh, mouseX, mouseY, rowState);
        }
        if (compactPages) {
            paintCompactPages(c);
            style.focusRing(c, x, y, width, height, state);
            return;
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

    private void paintCompactPages(Canvas c) {
        int n = pages(), current = page(), size = square(), left = barLeft(), by = barTop();
        if (current != shownPage || n != shownPages) {
            shownPage = current;
            shownPages = n;
            pageChangedAt = System.currentTimeMillis();
        }
        if (n <= 1) return;
        int rgb = c.accentAt(x).rgb() & 0xFFFFFF, idle = 0xC0808080;
        for (int i = 0; i < n; i++) {
            int sx = left + i * (size + squareGap());
            if (i == current) {
                c.fill(sx, by, sx + size, by + size, rgb | 0xF0000000);
            } else if (i == hoveredPage) {
                c.fill(sx, by, sx + size, by + size, idle);
            } else {
                int inset = size / 4;
                c.fill(sx + inset, by + inset, sx + size - inset, by + size - inset, idle);
            }
        }
        int centerX = x + width / 2;
        if (hoveredPage >= 0) {
            centered(c, (hoveredPage + 1) + " / " + n, centerX, by + 6, 0xFF000000 | rgb);
        } else {
            float ticks = 20 - (System.currentTimeMillis() - pageChangedAt) / 50f;
            int alpha = (int) Math.min(255, ticks * 24);
            if (alpha > 3) centered(c, (current + 1) + " / " + n, centerX, by + 6, alpha << 24 | rgb);
        }
    }

    private static void centered(Canvas c, String text, int centerX, int y, int argb) {
        c.text(text, centerX - c.font().width(text) / 2, y, argb);
    }

    @Override
    protected boolean onPress(MouseButtonEvent event, boolean doubleClick) {
        int target = pageAt(event.x(), event.y());
        if (target >= 0) {
            if (target != page()) Sounds.click();
            showPage(target);
            return true;
        }
        int slot = slotAt(event.x(), event.y());
        T row = rowAt(slot);
        if (row != null && rowButtons.press(row, event.x() - x,
                event.y() - y - slotTop(slot), event, doubleClick)) return true;
        if (row != null && onClick != null && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            Sounds.click();
            onClick.accept(row);
            return true;
        }
        if (row != null && onRightClick != null && event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            Sounds.click();
            onRightClick.accept(row);
            return true;
        }
        return false;
    }

    @Override protected void onRelease(MouseButtonEvent event) { rowButtons.release(); }
    @Override protected boolean shiftPressed() { return !isDisabled() && rowButtons.shiftPressed(); }
    @Override protected void shiftReleased() { rowButtons.shiftReleased(); }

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
