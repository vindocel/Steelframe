package steelframe.api.widget;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import org.jspecify.annotations.Nullable;
import steelframe.api.bind.Bind;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;
import steelframe.impl.style.Sounds;

/**
 * A palette of color swatches, each a sunken slot holding its color (the Dimensional Flux network palette): the chosen
 * swatch is outlined in white, a hovered one in the accent. A left click chooses a color; a right click chooses it too
 * and runs {@link #onRightClick}, where a mod usually opens a {@link steelframe.api.screen.ColorPicker} starting from
 * that color. The arrow keys move the choice. By default the palette holds the 16 dye colors of the game, 8 per row,
 * with their names as tooltips; {@link #colors} gives any other set.
 */
public final class ColorSwatches extends Widget<ColorSwatches> {

    /** Side of a swatch, and the distance from one swatch to the next across and down. */
    public static final int SWATCH = 15, STEP_X = 16, STEP_Y = 18;
    private static final int INSET = 2;

    private final Bind<Integer> value;
    private int[] colors;
    private final List<Component> names = new ArrayList<>();
    private int perRow = 8;
    private int hovered = -1;
    @Nullable
    private IntConsumer onRightClick;

    private ColorSwatches(Bind<Integer> value) {
        super(0, 0);
        this.value = value;
        DyeColor[] dyes = DyeColor.values();
        int[] dyeColors = new int[dyes.length];
        //? if >=26.4 {
        /*int[] vanillaRgb = {
                0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA,
                0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
                0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA,
                0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21
        };
        *///?}
        for (int i = 0; i < dyes.length; i++) {
            //? if >=26.4 {
            /*dyeColors[i] = vanillaRgb[dyes[i].getId()];
            *///?} else {
            dyeColors[i] = dyes[i].getTextureDiffuseColor() & 0xFFFFFF;
            //?}
            names.add(Component.translatable("color.minecraft." + dyes[i].getName()));
        }
        this.colors = dyeColors;
        resize();
        tooltip(() -> {
            if (hovered < 0) return List.of();
            Component hex = Component.literal(String.format(Locale.ROOT, "#%06X", colors[hovered]));
            return hovered < names.size() ? List.of(names.get(hovered), hex.copy().withColor(0xA0A0A0)) : List.of(hex);
        });
    }

    /** A palette showing and changing {@code value}, a color {@code 0xRRGGBB}; a value not in the palette marks none. */
    public static ColorSwatches of(Bind<Integer> value) {
        return new ColorSwatches(value);
    }

    /** The colors of the palette ({@code 0xRRGGBB}), in order; their tooltips show the color code. */
    public ColorSwatches colors(int... rgb) {
        colors = new int[rgb.length];
        for (int i = 0; i < rgb.length; i++) colors[i] = rgb[i] & 0xFFFFFF;
        names.clear();
        resize();
        return this;
    }

    /** Names for the colors, in order, shown above the color code in their tooltips. */
    public ColorSwatches names(Component... colorNames) {
        names.clear();
        names.addAll(List.of(colorNames));
        return this;
    }

    /** Swatches per row (8 by default); the palette sizes itself. */
    public ColorSwatches perRow(int count) {
        perRow = Math.max(1, count);
        resize();
        return this;
    }

    /** Runs with the color after a right click chose it: usually opens the color picker from that color. */
    public ColorSwatches onRightClick(IntConsumer action) {
        onRightClick = action;
        return this;
    }

    /** The palette sizes itself from its colors and {@link #perRow}. */
    @Override
    public ColorSwatches size(int width, int height) {
        return self();
    }

    private void resize() {
        int columns = Math.min(perRow, Math.max(1, colors.length));
        int rows = Math.max(1, (colors.length + perRow - 1) / perRow);
        super.size((columns - 1) * STEP_X + SWATCH, (rows - 1) * STEP_Y + SWATCH);
    }

    private int swatchAt(double mouseX, double mouseY) {
        int column = (int) Math.floor((mouseX - x) / STEP_X), row = (int) Math.floor((mouseY - y) / STEP_Y);
        if (column < 0 || column >= perRow || row < 0) return -1;
        if (mouseX - x - column * STEP_X >= SWATCH || mouseY - y - row * STEP_Y >= SWATCH) return -1;
        int index = row * perRow + column;
        return index < colors.length ? index : -1;
    }

    private int selected() {
        int current = value.get() & 0xFFFFFF;
        if (value.get() < 0) return -1;
        for (int i = 0; i < colors.length; i++) {
            if (colors[i] == current) return i;
        }
        return -1;
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        hovered = contains(mouseX, mouseY) ? swatchAt(mouseX, mouseY) : -1;
        int chosen = selected();
        for (int i = 0; i < colors.length; i++) {
            int sx = x + i % perRow * STEP_X, sy = y + i / perRow * STEP_Y;
            c.slot(sx, sy, SWATCH, SWATCH);
            c.fill(sx + INSET, sy + INSET, sx + SWATCH - INSET, sy + SWATCH - INSET, 0xFF000000 | colors[i]);
            if (state.disabled()) {
                c.fill(sx + INSET, sy + INSET, sx + SWATCH - INSET, sy + SWATCH - INSET, 0x88000000);
            } else if (i == chosen) {
                c.frame(sx - 1, sy - 1, SWATCH + 2, SWATCH + 2, 0xFFFFFFFF);
            } else if (i == hovered) {
                c.frame(sx - 1, sy - 1, SWATCH + 2, SWATCH + 2, c.hoverAt(sx));
            }
        }
        if (state.showsFocus() && chosen < 0) style.focusRing(c, x, y, width, height, state);
        if (state.showsFocus() && chosen >= 0) {
            int sx = x + chosen % perRow * STEP_X, sy = y + chosen / perRow * STEP_Y;
            c.frame(sx - 2, sy - 2, SWATCH + 4, SWATCH + 4, c.hoverAt(sx));
        }
    }

    @Override
    protected boolean onPointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
        int swatch = swatchAt(mouseX, mouseY);
        if (swatch < 0 || (button != InputConstants.MOUSE_BUTTON_LEFT && button != InputConstants.MOUSE_BUTTON_RIGHT)) return false;
        choose(swatch);
        if (button == InputConstants.MOUSE_BUTTON_RIGHT && onRightClick != null) onRightClick.accept(colors[swatch]);
        return true;
    }

    private void choose(int swatch) {
        Sounds.click();
        value.set(colors[swatch]);
    }

    @Override
    protected boolean onKeyDown(int key, int scanCode, int modifiers) {
        int move;
        if (key == InputConstants.KEY_LEFT) move = -1;
        else if (key == InputConstants.KEY_RIGHT) move = 1;
        else if (key == InputConstants.KEY_UP) move = -perRow;
        else if (key == InputConstants.KEY_DOWN) move = perRow;
        else return false;
        int from = selected();
        choose(from < 0 ? 0 : Math.floorMod(from + move, colors.length));
        return true;
    }

    @Override
    protected boolean onActivate() {
        int from = selected();
        if (onRightClick != null) {
            onRightClick.accept(from < 0 ? value.get() & 0xFFFFFF : colors[from]);
            return true;
        }
        return false;
    }
}
