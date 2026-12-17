package steelframe.api.screen;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import org.jspecify.annotations.Nullable;
import steelframe.api.icon.Icon;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;
import steelframe.api.widget.Widget;
import steelframe.api.widget.WidgetState;
import steelframe.impl.style.Sounds;

/**
 * The button of a {@link Tab} on its ear, on the panel or on a window: the style's button (or a glass well for a
 * read-only tab), the icon or the tab's own content, and the optional ring or hazard stripes around it.
 */
final class TabButton extends Widget<TabButton> {

    private static final int HAZARD_YELLOW = 0xFFF2C21B, HAZARD_BLACK = 0xFF16181C, HAZARD_DASH = 3;

    private final Tab tab;
    private final Runnable action;
    private final BooleanSupplier active;

    TabButton(Tab tab, Runnable action, BooleanSupplier active) {
        super(Metrics.TAB_BUTTON, Metrics.TAB_BUTTON);
        this.tab = tab;
        this.action = action;
        this.active = active;
        tooltip(() -> tab.liveTooltip != null ? tab.liveTooltip.get() : java.util.List.of(tab.tooltip()));
        visibleWhen(tab.visible);
        disabledWhen(tab.disabled, tab.disabledReason);
    }

    Tab tab() {
        return tab;
    }

    @Override
    protected boolean isActive() {
        return active.getAsBoolean() || tab.selected != null && tab.selected.getAsBoolean();
    }

    @Override
    protected boolean focusable() {
        return !tab.glass;
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        Icon icon = tab.liveIcon != null ? tab.liveIcon.get() : tab.icon();
        if (tab.glass) {
            style.display(c, x, y, width, height);
            c.iconCentered(icon, x, y, width, height, 0xFFFFFFFF);
            return;
        }
        boolean hazard = tab.warning != null && tab.warning.getAsBoolean();
        int ring = tab.ring != null ? tab.ring.getAsInt() : -1;
        if (hazard) hazardRing(c, x, y, width, height);
        else if (ring >= 0) colorRing(c, x, y, width, height, 0xFF000000 | ring);
        style.button(c, x, y, width, height, state);
        int dy = style.pressOffset(state);
        if (tab.content != null) {
            c.clip(x + 2, y + 2 + dy, width - 4, height - 4,
                    () -> tab.content.paint(c, x + 2, y + 2 + dy, width - 4, height - 4, state));
        } else {
            c.buttonIcon(icon, x, y + dy, width, height, style.iconTint(c, state, icon));
        }
    }

    private static void colorRing(Canvas c, int x, int y, int width, int height, int argb) {
        c.frame(x - 1, y - 1, width + 2, height + 2, argb);
    }

    /** Dashes of three pixels running around the button, one pixel outside it. */
    private static void hazardRing(Canvas c, int x, int y, int width, int height) {
        int x0 = x - 1, y0 = y - 1, w = width + 2, h = height + 2;
        int perimeter = 2 * (w - 1) + 2 * (h - 1);
        for (int i = 0; i < perimeter; i++) {
            int px, py;
            if (i < w - 1) {
                px = x0 + i;
                py = y0;
            } else if (i < (w - 1) + (h - 1)) {
                px = x0 + w - 1;
                py = y0 + i - (w - 1);
            } else if (i < 2 * (w - 1) + (h - 1)) {
                px = x0 + w - 1 - (i - (w - 1) - (h - 1));
                py = y0 + h - 1;
            } else {
                px = x0;
                py = y0 + h - 1 - (i - 2 * (w - 1) - (h - 1));
            }
            c.pixel(px, py, (i / HAZARD_DASH) % 2 == 0 ? HAZARD_YELLOW : HAZARD_BLACK);
        }
    }

    @Override
    protected boolean onPointerDown(double mouseX, double mouseY, int button, boolean doubleClick) {
        if (tab.glass) return false;
        if (button == InputConstants.MOUSE_BUTTON_RIGHT && tab.rightClick != null) {
            Sounds.click();
            tab.rightClick.run();
            return true;
        }
        return button == InputConstants.MOUSE_BUTTON_LEFT && onActivate();
    }

    @Override
    protected boolean onActivate() {
        if (tab.glass || isDisabled()) return false;
        Sounds.click();
        action.run();
        return true;
    }

    @Nullable
    Window window() {
        return tab.window();
    }
}
