package steelframe.api.widget;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.icon.Icon;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;
import steelframe.impl.style.Sounds;

/**
 * A button with a label, an icon, or both. It plays the vanilla click, shows hover, press, focus and disabled, and can
 * stay lit while something is on ({@link #activeWhen}). {@link #text} makes a text button; {@link #icon} an icon button
 * whose size follows the icon grid: 20×20 for 16-pixel icons (tab size), 14×14 for 8-pixel ones (action size).
 */
public final class Button extends Widget<Button> {

    @Nullable
    private Supplier<Component> label;
    @Nullable
    private Icon icon;
    private final Runnable action;
    private int labelColor = 0xFFFFFFFF;
    private int iconColor = -1;
    @Nullable
    private BooleanSupplier activeWhen;
    @Nullable
    private Icon activeIcon;

    private Button(int width, int height, Runnable action) {
        super(width, height);
        this.action = action;
    }

    /** A text button 80 wide and {@link Metrics#BUTTON_HEIGHT} tall. */
    public static Button text(Component label, Runnable action) {
        Button button = new Button(80, Metrics.BUTTON_HEIGHT, action);
        button.label = () -> label;
        return button;
    }

    /** A text button whose label is read every frame. */
    public static Button text(Supplier<Component> label, Runnable action) {
        Button button = new Button(80, Metrics.BUTTON_HEIGHT, action);
        button.label = label;
        return button;
    }

    /** An icon button sized for the icon's grid. */
    public static Button icon(Icon icon, Runnable action) {
        int side = icon.width() <= 8 && icon.height() <= 8 ? Metrics.ACTION_BUTTON : Metrics.TAB_BUTTON;
        Button button = new Button(side, side, action);
        button.icon = icon;
        return button;
    }

    /** Adds or changes the icon (shown left of the label on a text button). */
    public Button withIcon(Icon value) {
        icon = value;
        return this;
    }

    /**
     * Recolors the icon (library icons are white, so the color shows as it is); by default library icons stay white
     * and the frame takes the accent. A disabled button still greys its icon.
     */
    public Button iconColor(int argb) {
        iconColor = argb;
        return this;
    }

    private int tint(Canvas c, Style style, WidgetState state, Icon icon) {
        int base = style.iconTint(c, state, icon);
        return iconColor == -1 || state.disabled() ? base : iconColor;
    }

    /** Label color; a red one stays red on the slate. White by default. */
    public Button labelColor(int argb) {
        labelColor = argb;
        return this;
    }

    /** Keeps the button lit while {@code condition} holds (a toggled option, a tab whose window is open). */
    public Button activeWhen(BooleanSupplier condition) {
        activeWhen = condition;
        return this;
    }

    /**
     * The icon shown while the button is active ({@link #activeWhen}), in place of its own: a pin that shows
     * {@link steelframe.api.icon.Icons#PINNED} while pinned, for instance.
     */
    public Button activeIcon(Icon value) {
        activeIcon = value;
        return this;
    }

    @Override
    protected boolean isActive() {
        return activeWhen != null && activeWhen.getAsBoolean();
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        style.button(c, x, y, width, height, state);
        int dy = style.pressOffset(state);
        String text = label == null ? null : label.get().getString();
        Icon icon = activeIcon != null && isActive() ? activeIcon : this.icon;
        if (icon != null && text == null) {
            c.buttonIcon(icon, x, y + dy, width, height, tint(c, style, state, icon));
            return;
        }
        int left = x + 4, room = width - 8;
        if (icon != null) {
            c.icon(icon, left, y + dy + (height - icon.height()) / 2, tint(c, style, state, icon));
            left += icon.width() + 3;
            room -= icon.width() + 3;
        }
        if (text != null) {
            int textWidth = Math.min(c.font().width(text), room);
            int tx = icon != null ? left : x + (width - textWidth) / 2;
            c.scrollingText(text, tx, y + dy + (height - 8) / 2, textWidth, style.buttonLabel(c, state, labelColor));
        }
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
