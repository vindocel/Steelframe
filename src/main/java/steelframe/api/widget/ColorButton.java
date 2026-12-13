package steelframe.api.widget;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.icon.Icons;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;
import steelframe.impl.style.Sounds;

/**
 * A button showing a color (the Dimensional Flux Miner color choice): the button frame with a sunken color sample on
 * its left and, if given, a name beside it; a chosen one is lit and its sample carries a check. Alone it is a square
 * button holding only the sample. Its click usually opens the color picker
 * ({@link steelframe.api.screen.ColorPicker#button}) or chooses a preset color; the tooltip shows the name and the
 * color code.
 */
public final class ColorButton extends Widget<ColorButton> {

    /** Side of the button without a name. */
    public static final int SIDE = 22;

    private final IntSupplier color;
    private final Runnable action;
    @Nullable
    private Supplier<Component> label;
    @Nullable
    private BooleanSupplier selectedWhen;

    private ColorButton(IntSupplier color, Runnable action) {
        super(SIDE, SIDE);
        this.color = color;
        this.action = action;
        tooltip(() -> {
            Component code = Component.literal(String.format(Locale.ROOT, "#%06X", color.getAsInt() & 0xFFFFFF));
            return label == null ? List.of(code) : List.of(label.get(), code.copy().withColor(0xA0A0A0));
        });
    }

    /** A button showing the color {@code color} returns ({@code 0xRRGGBB}, read every frame), running {@code action}. */
    public static ColorButton of(IntSupplier color, Runnable action) {
        return new ColorButton(color, action);
    }

    /** A name beside the sample; the button becomes 80 wide unless sized. */
    public ColorButton label(Component text) {
        return label(() -> text);
    }

    /** A name beside the sample, read every frame. */
    public ColorButton label(Supplier<Component> text) {
        if (label == null && width == SIDE) super.size(80, SIDE);
        label = text;
        return this;
    }

    /** Lights the button and checks its sample while {@code condition} holds (the color in use). */
    public ColorButton selectedWhen(BooleanSupplier condition) {
        selectedWhen = condition;
        return this;
    }

    @Override
    protected boolean isActive() {
        return selectedWhen != null && selectedWhen.getAsBoolean();
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        style.button(c, x, y, width, height, state);
        int dy = style.pressOffset(state);
        int side = Math.max(6, height - 6);
        int sx = label == null ? x + (width - side) / 2 : x + 3, sy = y + (height - side) / 2 + dy;
        int rgb = color.getAsInt() & 0xFFFFFF;
        c.fill(sx, sy, sx + side, sy + side, 0xFF1A1A1A);
        c.fill(sx + 1, sy + 1, sx + side - 1, sy + side - 1, state.disabled() ? 0xFF000000 | dim(rgb) : 0xFF000000 | rgb);
        if (isActive()) {
            // a check that reads on light and dark colors alike
            int luminance = (rgb >> 16 & 255) * 299 + (rgb >> 8 & 255) * 587 + (rgb & 255) * 114;
            c.iconCentered(Icons.CHECK_6, sx + 1, sy + 1, side - 2, side - 2, luminance > 150_000 ? 0xFF1A1A1A : 0xFFFFFFFF);
        }
        if (label != null) {
            int left = sx + side + 4, room = x + width - 4 - left;
            c.scrollingText(label.get().getString(), left, y + dy + (height - 8) / 2, room,
                    style.buttonLabel(c, state, 0xFFFFFFFF));
        }
    }

    private static int dim(int rgb) {
        return (rgb >> 17 & 0x7F) << 16 | (rgb >> 9 & 0x7F) << 8 | (rgb >> 1 & 0x7F);
    }

    @Override
    protected boolean onPress(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        return onActivate();
    }

    @Override
    protected boolean onActivate() {
        Sounds.click();
        action.run();
        return true;
    }
}
