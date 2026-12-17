package steelframe.api.widget;

import java.util.List;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;

/** Routes the row-local buttons of a list without giving clipped rows a separate screen hit area. */
final class RowButtons<T> {
    @Nullable Function<T, List<Button>> provider;
    @Nullable private Button hovered, pressed, heldShift;

    void beginPaint() { hovered = null; }

    void paint(Canvas canvas, Style style, T row, int x, int y, int w, int h, int mx, int my, WidgetState state) {
        if (provider == null) return;
        List<Button> buttons = provider.apply(row);
        if (buttons.isEmpty()) return;
        int localX = mx - x, localY = my - y;
        Button over = state.hovered() ? hit(buttons, localX, localY) : null;
        if (over != null) hovered = over;
        var pose = canvas.graphics().pose();
        canvas.clip(x, y, w, h, () -> {
            //? if >=26.1 {
            pose.pushMatrix();
            pose.translate(x, y);
            //?} else {
            /*pose.pushPose();
            pose.translate(x, y, 0);
            *///?}
            try {
                for (Button button : buttons) {
                    if (!button.isVisible()) continue;
                    Canvas buttonsCanvas = Canvas.of(canvas.graphics(), canvas.font(),
                            canvas.theme().withAccent(canvas.accentAt(x + button.x()))).withStyle(style);
                    button.paint(buttonsCanvas, button.ownStyle() == null ? style : button.ownStyle(),
                            new WidgetState(button == over, button == pressed && button == over, button.isActive(),
                                    false, state.disabled() || button.isDisabled()), localX, localY);
                }
            } finally {
                //? if >=26.1 {
                pose.popMatrix();
                //?} else {
                /*pose.popPose();
                *///?}
            }
        });
    }

    private static @Nullable Button hit(List<Button> buttons, double x, double y) {
        for (int i = buttons.size() - 1; i >= 0; i--) {
            Button button = buttons.get(i);
            if (button.contains(x, y)) return button;
        }
        return null;
    }

    boolean press(T row, double x, double y, int button, boolean doubleClick) {
        pressed = provider == null ? null : hit(provider.apply(row), x, y);
        if (pressed == null) return false;
        // through the game's own hook, so a row widget that still overrides it keeps working
        //? if >=26.1 {
        if (!pressed.isDisabled()) pressed.onPress(steelframe.impl.client.Inputs.mouse(x, y, button), doubleClick);
        //?} else {
        /*if (!pressed.isDisabled()) pressed.onPress(x, y, button, doubleClick);
        *///?}
        return true;
    }

    void release() { pressed = null; }

    @Nullable List<Component> tooltip() { return hovered == null ? null : hovered.tooltipLines(); }

    boolean shiftPressed() {
        if (hovered == null || !hovered.shiftPressed()) return false;
        heldShift = hovered;
        return true;
    }

    void shiftReleased() {
        if (heldShift != null) heldShift.shiftReleased();
        heldShift = null;
    }
}
