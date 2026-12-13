package steelframe.api.widget;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.icon.Icon;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;
import steelframe.api.bind.Bind;
import steelframe.impl.style.Sounds;

/**
 * A button that cycles through values: a left click moves forward, a right click back, each with one click sound
 * (the Steelframe rule). Shows the current value's label, or its icon when the values have icons.
 */
public final class Cycle extends Widget<Cycle> {

    private final Bind<Integer> value;
    private final List<Component> labels;
    @Nullable
    private List<Icon> icons;
    private int iconColor = -1;

    private Cycle(Bind<Integer> value, List<Component> labels) {
        super(80, Metrics.BUTTON_HEIGHT);
        this.value = value;
        this.labels = List.copyOf(labels);
    }

    /** A cycling button over {@code labels}; {@code value} is the index shown. */
    public static Cycle of(Bind<Integer> value, Component... labels) {
        return new Cycle(value, List.of(labels));
    }

    /** One icon per value: the button shows the icon and keeps the label as its tooltip. */
    public Cycle icons(Icon... values) {
        icons = List.of(values);
        Icon first = values[0];
        int side = first.width() <= 8 ? Metrics.ACTION_BUTTON : Metrics.TAB_BUTTON;
        size(side, side);
        tooltip(() -> List.of(labels.get(index())));
        return this;
    }

    /** Recolors the icons (white by default); a disabled cycle still greys them. */
    public Cycle iconColor(int argb) {
        iconColor = argb;
        return this;
    }

    private int index() {
        return Math.floorMod(value.get(), labels.size());
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        style.button(c, x, y, width, height, state);
        int dy = style.pressOffset(state);
        if (icons != null) {
            Icon icon = icons.get(Math.min(index(), icons.size() - 1));
            c.buttonIcon(icon, x, y + dy, width, height,
                    iconColor == -1 || state.disabled() ? style.iconTint(c, state, icon) : iconColor);
            return;
        }
        String text = labels.get(index()).getString();
        int textWidth = Math.min(c.font().width(text), width - 8);
        c.scrollingText(text, x + (width - textWidth) / 2, y + dy + (height - 8) / 2, textWidth,
                style.buttonLabel(c, state, 0xFFFFFFFF));
    }

    private void step(int direction) {
        Sounds.click();
        value.set(Math.floorMod(index() + direction, labels.size()));
    }

    @Override
    protected boolean onPress(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) step(1);
        else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) step(-1);
        else return false;
        return true;
    }

    @Override
    protected boolean onKey(KeyEvent event) {
        if (event.key() == InputConstants.KEY_LEFT) {
            step(-1);
            return true;
        }
        if (event.key() == InputConstants.KEY_RIGHT) {
            step(1);
            return true;
        }
        return false;
    }

    @Override
    protected boolean onActivate() {
        step(1);
        return true;
    }
}
