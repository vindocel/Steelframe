package steelframe.api.widget;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;
import org.jspecify.annotations.Nullable;
import steelframe.api.bind.Bind;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;
import steelframe.api.theme.StatusColor;
import steelframe.impl.style.Sounds;

/** The on/off switch with a sliding knob, lit in the accent (or a {@link StatusColor}) while on. */
public final class Toggle extends Widget<Toggle> {

    private final Bind<Boolean> value;
    @Nullable
    private StatusColor status;

    private Toggle(Bind<Boolean> value) {
        super(Metrics.SWITCH_WIDTH, Metrics.SWITCH_HEIGHT);
        this.value = value;
    }

    /** A switch showing and changing {@code value}. */
    public static Toggle of(Bind<Boolean> value) {
        return new Toggle(value);
    }

    /** Lights the switch in a status color instead of the accent. */
    public Toggle status(StatusColor color) {
        status = color;
        return this;
    }

    @Override
    protected boolean isActive() {
        return Boolean.TRUE.equals(value.get());
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        style.toggle(c, x, y, state, status);
    }

    @Override
    protected boolean onPress(MouseButtonEvent event, boolean doubleClick) {
        return event.button() == InputConstants.MOUSE_BUTTON_LEFT && onActivate();
    }

    @Override
    protected boolean onActivate() {
        Sounds.click();
        value.set(!isActive());
        return true;
    }
}
