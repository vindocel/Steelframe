package steelframe.api.screen;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
//? if >=26.1 {
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
*///?}
import org.jspecify.annotations.Nullable;
import steelframe.api.paint.Canvas;

/** An in-panel warning that wraps to its available width and expires after six seconds. */
public final class Notice {
    private static final int LINE = 10;
    @Nullable private Component message;
    private long expires;

    /** Starts with no message. */
    public Notice() {}

    /** Shows a warning and restarts the six-second timer. */
    public void show(Component text) {
        message = Component.literal("⚠ ").append(text);
        expires = Util.getMillis() + 6000;
    }

    /** Clears the warning, for example when the player submits another action. */
    public void clear() { message = null; }

    private List<FormattedCharSequence> lines(Font font, int width) {
        if (message == null || Util.getMillis() >= expires) return List.of();
        return font.split(message, width);
    }

    /** Height consumed by the visible warning, or zero when clear or expired. */
    public int height(Font font, int width) { return lines(font, width).size() * LINE; }

    /** Draws the centered warning in the current theme's error color. */
    public void draw(Canvas canvas, int x, int y, int width) {
        for (var line : lines(canvas.font(), width)) {
            canvas.text(line, x + (width - canvas.font().width(line)) / 2, y, canvas.theme().errorColor());
            y += LINE;
        }
    }
}
