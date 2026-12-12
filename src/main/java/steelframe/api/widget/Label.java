package steelframe.api.widget;

import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;

/** Panel text at native size in its own cell; wider text scrolls inside the cell. Not focusable. */
public final class Label extends Widget<Label> {

    private final Supplier<Component> text;
    private int color = -1;
    private boolean centered;

    private Label(Supplier<Component> text) {
        super(80, 9);
        this.text = text;
    }

    /** A label with fixed text. */
    public static Label of(Component text) {
        return new Label(() -> text);
    }

    /** A label whose text is read every frame. */
    public static Label of(Supplier<Component> text) {
        return new Label(text);
    }

    /** Text color (kept readable on the panel); the panel text color by default. */
    public Label color(int argb) {
        color = argb;
        return this;
    }

    /** Centers the text in the cell. */
    public Label centered() {
        centered = true;
        return this;
    }

    @Override
    protected boolean focusable() {
        return false;
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        int argb = color == -1 ? c.theme().text() : color;
        String s = text.get().getString();
        if (centered) c.centeredPanelText(s, x, y + (height - 8) / 2, width, argb);
        else c.scrollingPanelText(s, x, y + (height - 8) / 2, width, argb);
    }
}
