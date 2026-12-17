package steelframe.api.screen;

import com.mojang.blaze3d.platform.InputConstants;
import java.awt.Color;
import java.util.Locale;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import steelframe.api.bind.Bind;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;
import steelframe.api.theme.Theme;
import steelframe.api.widget.Button;
import steelframe.api.widget.ColorButton;
import steelframe.api.widget.Field;
import steelframe.api.widget.Widget;
import steelframe.api.widget.WidgetState;
import steelframe.impl.style.Sounds;

/**
 * The custom color picker of Dimensional Flux, as a floating window: the color code in a field (with a button that
 * copies it) beside a preview, three tracks for hue, saturation and brightness, each painted with the colors it
 * reaches, and Cancel and Apply. The picker works on a draft: the color the mod gave changes only on Apply. Open it
 * with {@link Panel#open} or {@link SteelframeScreen#openWindow}, usually from a "Customize" button or a right click
 * on a {@link steelframe.api.widget.ColorSwatches} palette:
 *
 * <pre>{@code
 * Bind<Integer> color = Bind.of(machine::color, machine::setColor);
 * p.add(ColorSwatches.of(color).onRightClick(rgb -> p.open(ColorPicker.window("machine.color", color))), 6, 20);
 * p.add(Button.text(Component.translatable("steelframe.color.customize"),
 *         () -> p.open(ColorPicker.window("machine.color", color))), 140, 20);
 * }</pre>
 */
public final class ColorPicker {

    /** Size of the picker's content area. */
    public static final int WIDTH = 172, HEIGHT = 144;
    private static final int INSET = 12, TRACK_HEIGHT = 9, FIRST_TRACK = 45, TRACK_PITCH = 26;
    private static final String[] TRACKS = {"hue", "saturation", "brightness"};

    private ColorPicker() {
    }

    /**
     * A picker window for {@code color} ({@code 0xRRGGBB}): it starts from the current value each time it opens and
     * writes the value on Apply.
     *
     * @param key   the window's key (one key per color the screen edits)
     * @param color the color edited
     */
    public static Window window(String key, Bind<Integer> color) {
        return window(key, color::get, color::set);
    }

    /**
     * A picker window starting from what {@code initial} returns when it opens, giving the chosen color to
     * {@code onApply}.
     */
    public static Window window(String key, java.util.function.IntSupplier initial, IntConsumer onApply) {
        return Window.of(key, t("title"), WIDTH, HEIGHT).content(p -> build(p, key, initial.getAsInt(), onApply));
    }

    /**
     * A {@link ColorButton} showing {@code color} that opens the picker for it, the ready-made "custom color" button;
     * give it a name with {@link ColorButton#label} and add it to the panel.
     *
     * @param panel the panel the button goes in, which opens the picker window
     * @param key   the picker window's key
     * @param color the color shown and edited
     */
    public static ColorButton button(Panel panel, String key, Bind<Integer> color) {
        return ColorButton.of(() -> color.get(), () -> panel.open(window(key, color)));
    }

    private static Component t(String key) {
        return Component.translatable("steelframe.color." + key);
    }

    private static void build(Panel p, String key, int start, IntConsumer onApply) {
        Draft draft = new Draft(start);
        int trackWidth = WIDTH - 2 * INSET;
        Field code = Field.text(draft.hex).label(Component.literal("#")).maxLength(6).hex().size(73, 15);
        p.add(code, INSET, 10);
        p.add(Button.text(t("copy"), () -> Minecraft.getInstance().keyboardHandler.setClipboard("#" + draft.hex.get()))
                .disabledWhen(() -> !draft.valid(), t("invalid")).size(39, 15), INSET + 79, 10);
        p.paint(c -> {
            int previewX = INSET + 124;
            c.glass(previewX, 10, trackWidth - 124, 15);
            c.fill(previewX + 3, 13, INSET + trackWidth - 3, 22, 0xFF000000 | draft.rgb);
            for (int i = 0; i < TRACKS.length; i++) {
                c.scrollingPanelText(t(TRACKS[i]).getString(), INSET, FIRST_TRACK + i * TRACK_PITCH - 11, trackWidth,
                        Theme.TEXT);
            }
        });
        for (int i = 0; i < TRACKS.length; i++) {
            p.add(new Track(draft, i).size(trackWidth, TRACK_HEIGHT + 4).tooltip(t(TRACKS[i])),
                    INSET, FIRST_TRACK + i * TRACK_PITCH - 2);
        }
        p.add(Button.text(t("cancel"), () -> p.close(key)).size(66, 16), INSET, 116);
        p.add(Button.text(t("apply"), () -> {
            onApply.accept(draft.rgb);
            p.close(key);
        }).disabledWhen(() -> !draft.valid(), t("invalid")).size(66, 16), WIDTH - INSET - 66, 116);
    }

    /** The color being picked: the code in the field and the three track values follow one another. */
    private static final class Draft {
        final float[] hsb = new float[3];
        int rgb;
        private boolean writing;
        final Bind<String> hex;

        Draft(int start) {
            String[] text = {""};
            hex = Bind.of(() -> text[0], value -> {
                text[0] = value;
                if (writing || value.length() != 6) return;
                int parsed = Integer.parseInt(value, 16);
                // the code of the color already picked changes nothing: the tracks keep their exact place
                if (parsed != rgb) read(parsed);
            });
            read(start);
            writeHex();
        }

        boolean valid() {
            return hex.get().length() == 6;
        }

        void read(int color) {
            rgb = color & 0xFFFFFF;
            float hue = hsb[0], saturation = hsb[1];
            Color.RGBtoHSB(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, hsb);
            if (hsb[1] == 0) hsb[0] = hue; // grey keeps the hue the player had
            if (hsb[2] == 0) hsb[1] = saturation; // and black keeps the saturation too
        }

        void set(int track, float value) {
            hsb[track] = Math.max(0, Math.min(1, value));
            rgb = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]) & 0xFFFFFF;
            writeHex();
        }

        private void writeHex() {
            writing = true;
            hex.set(String.format(Locale.ROOT, "%06X", rgb));
            writing = false;
        }

        int colorAt(int track, float value) {
            return switch (track) {
                case 0 -> Color.HSBtoRGB(value, 1, 1);
                case 1 -> Color.HSBtoRGB(hsb[0], value, hsb[2]);
                default -> Color.HSBtoRGB(hsb[0], hsb[1], value);
            };
        }
    }

    /** One track: a sunken well painted with the colors it reaches, and the sliders' knob; drag, click, wheel or arrows. */
    private static final class Track extends Widget<Track> {
        private final Draft draft;
        private final int track;

        Track(Draft draft, int track) {
            super(100, TRACK_HEIGHT + 4);
            this.draft = draft;
            this.track = track;
        }

        @Override
        protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
            int top = y + 2, inner = width - 3;
            c.slot(x, top, width, TRACK_HEIGHT);
            for (int column = 0; column < width - 2; column++) {
                c.fill(x + 1 + column, top + 1, x + 2 + column, top + TRACK_HEIGHT - 1,
                        0xFF000000 | draft.colorAt(track, column / (float) inner));
            }
            // the same knob as the sliders, centered on the value; lit in the accent while hovered or focused
            int knob = x + 1 + Math.round(draft.hsb[track] * inner);
            int knobX = Math.max(x, Math.min(x + width - Style.SLIDER_KNOB_WIDTH, knob - Style.SLIDER_KNOB_WIDTH / 2));
            WidgetState look = new WidgetState(state.showsHover() || state.showsFocus(), state.pressed(), false, false,
                    state.disabled());
            style.sliderKnob(c, knobX, y, height, look);
        }

        private void setFromMouse(double mouseX) {
            draft.set(track, (float) ((mouseX - x - 1) / (width - 3)));
        }

        @Override
        //? if >=26.1 {
        protected boolean onPress(MouseButtonEvent event, boolean doubleClick) {
            if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
            Sounds.click();
            setFromMouse(event.x());
            return true;
        }

        @Override
        protected void onDrag(MouseButtonEvent event, double dx, double dy) {
            setFromMouse(event.x());
        }

        @Override
        protected boolean onScroll(double mouseX, double mouseY, double amount) {
            draft.set(track, draft.hsb[track] + (amount > 0 ? 0.01F : -0.01F));
            return true;
        }

        @Override
        protected boolean onKey(KeyEvent event) {
            int key = event.key();
        //?} else {
        /*protected boolean onPress(double mouseX, double mouseY, int button, boolean doubleClick) {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return false;
            Sounds.click();
            setFromMouse(mouseX);
            return true;
        }

        @Override
        protected void onDrag(double mouseX, double mouseY, int button, double dx, double dy) {
            setFromMouse(mouseX);
        }

        @Override
        protected boolean onScroll(double mouseX, double mouseY, double amount) {
            draft.set(track, draft.hsb[track] + (amount > 0 ? 0.01F : -0.01F));
            return true;
        }

        @Override
        protected boolean onKey(int key, int scanCode, int modifiers) {
        *///?}
            if (key == InputConstants.KEY_LEFT || key == InputConstants.KEY_DOWN) {
                draft.set(track, draft.hsb[track] - 0.01F);
                return true;
            }
            if (key == InputConstants.KEY_RIGHT || key == InputConstants.KEY_UP) {
                draft.set(track, draft.hsb[track] + 0.01F);
                return true;
            }
            return false;
        }
    }
}
