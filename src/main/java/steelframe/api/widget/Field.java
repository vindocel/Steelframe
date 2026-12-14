package steelframe.api.widget;

import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.bind.Bind;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;

/**
 * A text field drawn as one glass display holding its label and its value (the Dimensional Flux field). Editing,
 * selection, the clipboard and the cursor come from the game's own text box, so typing works as everywhere else.
 * While not focused, a value wider than the field scrolls inside it. Filters: {@link #digits()}, {@link #hex()},
 * {@link #filter}. The value is read from and written to its {@link Bind}.
 */
public final class Field extends Widget<Field> {

    private static final int MAX_LABEL_WIDTH = 90;

    private final Bind<String> value;
    @Nullable
    private Component label;
    @Nullable
    private Component placeholder;
    private boolean masked;
    private final Box box;
    private boolean focused;

    private Field(Bind<String> value) {
        super(120, Metrics.FIELD_HEIGHT);
        this.value = value;
        this.box = new Box();
        box.setBordered(false);
        box.setMaxLength(256);
        box.setValue(value.get());
        box.setResponder(value::set);
    }

    /** A text field bound to {@code value}. */
    public static Field text(Bind<String> value) {
        return new Field(value);
    }

    /** The label shown inside the glass, left of the value. */
    public Field label(Component text) {
        label = text;
        return this;
    }

    /** A grey hint where the value goes while the field is empty. */
    public Field placeholder(Component text) {
        placeholder = text;
        return this;
    }

    /** The longest value accepted. */
    public Field maxLength(int length) {
        box.setMaxLength(length);
        return this;
    }

    /** Shows the value as dots (a password); editing works as usual. */
    public Field masked() {
        masked = true;
        box.addFormatter((text, cursor) -> net.minecraft.util.FormattedCharSequence.forward("\u2022".repeat(text.length()),
                net.minecraft.network.chat.Style.EMPTY));
        return this;
    }

    /** Accepts digits only. */
    public Field digits() {
        return filter(s -> s.chars().allMatch(Character::isDigit));
    }

    /** Accepts hexadecimal digits only (a color code). */
    public Field hex() {
        return filter(s -> s.chars().allMatch(ch -> Character.digit(ch, 16) >= 0));
    }

    /** Accepts only values that pass {@code test}; an edit that would leave any other value is undone. */
    public Field filter(Predicate<String> test) {
        box.accepts = test;
        return this;
    }

    @Override
    protected boolean editsText() {
        return true;
    }

    private int labelWidth(Canvas c) {
        if (label == null) return 0;
        // the value starts right after the label, whose text ends in its own space ("Name: "), as in Dimensional Flux
        return Math.min(c.font().width(label), Math.min(MAX_LABEL_WIDTH, Math.max(0, width - 48)));
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        style.field(c, x, y, width, height, state);
        if (!focused && !box.getValue().equals(value.get())) {
            box.setValue(value.get());
        }
        int labelW = labelWidth(c);
        int textX = x + 4 + labelW, textY = y + (height - 8) / 2, inner = Math.max(0, width - 8 - labelW);
        if (label != null) {
            c.scrollingText(label.getString(), x + 4, textY, labelW, style.displayLabel(c));
        }
        int textColor = state.disabled() ? style.displayLabel(c) : style.displayText(c);
        box.setX(textX);
        box.setY(textY);
        box.setWidth(inner);
        box.setTextColor(textColor);
        box.setTextColorUneditable(style.displayLabel(c));
        if (focused && !state.disabled()) {
            c.clip(textX, y + 1, inner, height - 2,
                    () -> box.extractWidgetRenderState(c.graphics(), mouseX, mouseY, 0));
        } else if (box.getValue().isEmpty() && placeholder != null) {
            c.scrollingText(placeholder.getString(), textX, textY, inner, style.displayLabel(c));
        } else {
            c.scrollingText(masked ? "\u2022".repeat(box.getValue().length()) : box.getValue(), textX, textY, inner, textColor);
        }
    }

    @Override
    protected boolean onPress(MouseButtonEvent event, boolean doubleClick) {
        box.setFocused(true);
        if (box.isMouseOver(event.x(), event.y())) {
            box.mouseClicked(event, doubleClick);
        } else {
            box.moveCursorToEnd(false);
        }
        return true;
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        box.mouseDragged(event, dx, dy);
    }

    @Override
    protected boolean onKey(KeyEvent event) {
        return box.keyPressed(event);
    }

    @Override
    protected boolean onChar(CharacterEvent event) {
        return box.charTyped(event);
    }

    @Override
    protected void onFocus(boolean value) {
        focused = value;
        box.setFocused(value);
    }

    /**
     * The game's text box, edited without being a widget of the screen. It checks the filter itself, since not every
     * game version filters text.
     */
    private static final class Box extends EditBox {
        Predicate<String> accepts = value -> true;

        Box() {
            super(Minecraft.getInstance().font, 0, 0, 100, 9, CommonComponents.EMPTY);
        }

        @Override
        public void insertText(String text) {
            String before = getValue();
            int cursor = getCursorPosition();
            super.insertText(text);
            if (!accepts.test(getValue())) {
                super.setValue(before);
                setCursorPosition(cursor);
                setHighlightPos(cursor);
            }
        }
    }
}
