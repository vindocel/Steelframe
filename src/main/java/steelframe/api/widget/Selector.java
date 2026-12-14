package steelframe.api.widget;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.bind.Bind;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;
import steelframe.api.theme.Accent;
import steelframe.api.theme.StatusColor;
import steelframe.impl.style.Sounds;

/**
 * A selector of any number of cells in the switch frame; the chosen cell is lit. The mod gives only the number of cells
 * and, if it likes, the height: the selector sizes itself (cells {@code height - 6} tall, 4 wider than tall, 2 pixels
 * apart). A click on a cell chooses it; the arrow keys move the choice. Each cell may have its own tooltip line and
 * its own lit color (any color, or a {@link StatusColor}); without one it lights in the accent.
 */
public final class Selector extends Widget<Selector> {

    private final Bind<Integer> value;
    private final int cells;
    private final List<Component> cellTips = new ArrayList<>();
    private final int[][] lit;
    private int hoveredCell = -1;

    private Selector(Bind<Integer> value, int cells) {
        super(Metrics.selectorWidth(cells), Metrics.SWITCH_HEIGHT);
        this.value = value;
        this.cells = cells;
        this.lit = new int[cells][];
        tooltip(() -> {
            List<Component> lines = new ArrayList<>();
            int cell = hoveredCell >= 0 ? hoveredCell : value.get();
            if (cell >= 0 && cell < cellTips.size()) lines.add(cellTips.get(cell));
            return lines;
        });
    }

    /** A selector of {@code cells} cells showing and changing the chosen index (0-based). */
    public static Selector of(Bind<Integer> value, int cells) {
        return new Selector(value, cells);
    }

    /** One tooltip line per cell, left to right. */
    public Selector cellTips(Component... tips) {
        cellTips.clear();
        cellTips.addAll(List.of(tips));
        return this;
    }

    /** Lights a cell in a status color instead of the accent (null keeps the accent). */
    public Selector cellStatus(int cell, @Nullable StatusColor color) {
        lit[cell] = color == null ? null : new int[]{color.cellTop, color.cellLeft, color.cellFill};
        return this;
    }

    /** Lights a cell in any color ({@code 0xRRGGBB}), shaded like the accent; a negative value keeps the accent. */
    public Selector cellColor(int cell, int rgb) {
        if (rgb < 0) {
            lit[cell] = null;
        } else {
            Accent a = Accent.of(rgb);
            lit[cell] = new int[]{a.litTop(), 0xFF000000 | steelframe.impl.paint.ColorMath.mix(a.litTop(), a.fill(), 0.5f), a.fill()};
        }
        return this;
    }

    /** Lit colors of every cell, left to right ({@code 0xRRGGBB}; negative keeps the accent). */
    public Selector cellColors(int... rgb) {
        for (int i = 0; i < Math.min(cells, rgb.length); i++) cellColor(i, rgb[i]);
        return this;
    }

    /** The height of the selector (14 by default, at least 12); the width follows the cells. */
    public Selector height(int value) {
        int h = Math.max(12, value);
        super.size(Metrics.selectorWidth(cells, h), h);
        return this;
    }

    /** Only the height counts: the width always follows the number of cells. */
    @Override
    public Selector size(int width, int height) {
        return height(height);
    }

    private int cellAt(double mouseX) {
        int cell = (int) Math.floor((mouseX - x - 3) / Metrics.selectorPitch(height));
        return cell >= 0 && cell < cells ? cell : -1;
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        hoveredCell = contains(mouseX, mouseY) ? cellAt(mouseX) : -1;
        int selected = value.get();
        style.selector(c, x, y, cells, height, selected, selected >= 0 && selected < cells ? lit[selected] : null,
                state.hovered() || state.pressed() ? hoveredCell : -1, state);
    }

    @Override
    protected boolean onPress(MouseButtonEvent event, boolean doubleClick) {
        int cell = cellAt(event.x());
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || cell < 0) return false;
        choose(cell);
        return true;
    }

    private void choose(int cell) {
        Sounds.click();
        value.set(cell);
    }

    @Override
    protected boolean onKey(KeyEvent event) {
        int key = event.key();
        if (key == InputConstants.KEY_LEFT || key == InputConstants.KEY_RIGHT) {
            int next = Math.floorMod(value.get() + (key == InputConstants.KEY_RIGHT ? 1 : -1), cells);
            choose(next);
            return true;
        }
        return false;
    }

    @Override
    protected boolean onActivate() {
        choose(Math.floorMod(value.get() + 1, cells));
        return true;
    }
}
