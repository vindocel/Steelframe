package steelframe.impl.config;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
*///?}
import steelframe.api.paint.Canvas;
import steelframe.api.theme.Theme;
import steelframe.impl.paint.SteelframePaint;

/**
 * The controls of the configuration screen (the Dimensional Flux configuration look): flat dark buttons with an accent
 * line under the selected one, and an on/off switch with a short sliding knob. Both are the game's own buttons, so
 * the keyboard and narration work as on any vanilla screen.
 */
public final class ConfigWidgets {

    /** Colors of the configuration screen. */
    public static final int TEXT = 0xFFE0E0E0, MUTED = 0xFF9A9A9A, ERROR = 0xFFFF7777;

    private ConfigWidgets() {
    }

    /** A flat button; {@code selected} keeps it lit with an accent line (a chosen tab). */
    public static Button button(Component label, int x, int y, int width, int height, Button.OnPress action,
                                BooleanSupplier selected, int accent) {
        return new FlatButton(Button.builder(label, action).bounds(x, y, width, height), selected, accent);
    }

    /** A flat button showing a library icon; {@code label} is read by the narrator. */
    public static Button iconButton(steelframe.api.icon.Icon icon, Component label, int x, int y, int width, int height,
                                    Button.OnPress action, int accent) {
        FlatButton button = new FlatButton(Button.builder(label, action).bounds(x, y, width, height), () -> false, accent);
        button.icon = icon;
        return button;
    }

    /** A flat button. */
    public static Button button(Component label, int x, int y, int width, int height, Button.OnPress action, int accent) {
        return button(label, x, y, width, height, action, () -> false, accent);
    }

    private static final class FlatButton extends Button {
        private final BooleanSupplier selected;
        private final int accent;
        private steelframe.api.icon.@org.jspecify.annotations.Nullable Icon icon;

        FlatButton(Builder builder, BooleanSupplier selected, int accent) {
            super(builder);
            this.selected = selected;
            this.accent = accent;
        }

        @Override
        //? if >=26.4 {
        /*protected void extractContents(GuiGraphicsExtractor g) {
        *///?} else if >=26.1 {
        protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        //?} else {
        /*protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        *///?}
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            SteelframePaint.fill(g, x, y, x + w, y + h, 0xFF000000);
            //? if >=26.4 {
            /*SteelframePaint.fill(g, x + 1, y + 1, x + w - 1, y + h - 1, !active ? 0x88303030
                    : selected.getAsBoolean() ? 0xE02A2A32 : (isHovered() || isFocused()) ? 0xD038383E : 0xB0202026);
            *///?} else {
            SteelframePaint.fill(g, x + 1, y + 1, x + w - 1, y + h - 1, !active ? 0x88303030
                    : selected.getAsBoolean() ? 0xE02A2A32 : isHoveredOrFocused() ? 0xD038383E : 0xB0202026);
            //?}
            if (selected.getAsBoolean()) SteelframePaint.fill(g, x + 1, y + h - 1, x + w - 1, y + h, accent);
            var font = Minecraft.getInstance().font;
            if (icon != null) {
                Canvas.of(g, font, Theme.DARK).buttonIcon(icon, x, y, w, h, active ? 0xFFFFFFFF : MUTED);
                return;
            }
            int textWidth = Math.min(font.width(getMessage()), w - 8);
            Canvas.of(g, font, Theme.DARK).scrollingText(getMessage().getString(), x + (w - textWidth) / 2,
                    y + (h - 8) / 2, textWidth, active ? TEXT : MUTED);
        }
    }

    /** An on/off switch whose knob slides in 140 ms; Space or Enter flips it like a click. */
    public static final class Toggle extends Button {
        private final BooleanSupplier value;
        private boolean last;
        private float from;
        private long changed;

        public Toggle(int x, int y, Component label, BooleanSupplier value, Runnable flip) {
            super(Button.builder(label, button -> flip.run()).bounds(x, y, 28, 14));
            this.value = value;
            last = value.getAsBoolean();
            from = last ? 1 : 0;
        }

        @Override
        //? if >=26.4 {
        /*protected void extractContents(GuiGraphicsExtractor g) {
        *///?} else if >=26.1 {
        protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        //?} else {
        /*protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        *///?}
            boolean current = value.getAsBoolean();
            long now = Util.getMillis();
            float progress = Math.min(1, (now - changed) / 140F);
            float position = from + ((last ? 1 : 0) - from) * progress;
            if (current != last) {
                from = position;
                last = current;
                changed = now;
            }
            int x = getX(), y = getY();
            SteelframePaint.fill(g, x, y, x + 28, y + 14, 0xFF000000);
            SteelframePaint.fill(g, x + 1, y + 1, x + 27, y + 13, !active ? 0xFF3A3A3A : current ? 0xFF3FA34D : 0xFF5A5A5A);
            int knob = x + 1 + Math.round(16 * position);
            //? if >=26.4 {
            /*SteelframePaint.fill(g, knob, y + 2, knob + 10, y + 12,
                    !active ? 0xFF8A8A8A : (isHovered() || isFocused()) ? 0xFFFFFFFF : 0xFFE6E6E6);
            *///?} else {
            SteelframePaint.fill(g, knob, y + 2, knob + 10, y + 12,
                    !active ? 0xFF8A8A8A : isHoveredOrFocused() ? 0xFFFFFFFF : 0xFFE6E6E6);
            //?}
        }

        @Override
        public Component getMessage() {
            return Component.empty().append(super.getMessage()).append(": ")
                    .append(Component.translatable(value != null && value.getAsBoolean() ? "options.on" : "options.off"));
        }
    }
}
