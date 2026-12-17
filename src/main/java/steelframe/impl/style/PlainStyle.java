package steelframe.impl.style;

//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import org.jspecify.annotations.Nullable;
import steelframe.api.icon.Icon;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;
import steelframe.api.theme.Accent;
import steelframe.api.theme.StatusColor;
import steelframe.api.theme.Theme;
import steelframe.api.widget.WidgetState;

/**
 * The plain style, close to vanilla, for mods that want the easy screen building without the Steelframe look: the
 * container panel with its white and grey bevel, the game's own button, slider and text field sprites (so resource
 * packs restyle them like any vanilla screen), grey read-out wells with dark text. Sizes and layout are the same as
 * the Steelframe style; the accent still marks active controls and the focus. In the dark look the sprites and the
 * panel are darkened like the Steelframe chrome.
 */
public final class PlainStyle implements Style {

    //? if >=26.1 {
    private static final Identifier BUTTON = Identifier.withDefaultNamespace("widget/button");
    private static final Identifier BUTTON_HIGHLIGHTED = Identifier.withDefaultNamespace("widget/button_highlighted");
    private static final Identifier BUTTON_DISABLED = Identifier.withDefaultNamespace("widget/button_disabled");
    private static final Identifier SLIDER = Identifier.withDefaultNamespace("widget/slider");
    private static final Identifier SLIDER_HANDLE = Identifier.withDefaultNamespace("widget/slider_handle");
    private static final Identifier SLIDER_HANDLE_HIGHLIGHTED = Identifier.withDefaultNamespace("widget/slider_handle_highlighted");
    private static final Identifier TEXT_FIELD = Identifier.withDefaultNamespace("widget/text_field");
    private static final Identifier TEXT_FIELD_HIGHLIGHTED = Identifier.withDefaultNamespace("widget/text_field_highlighted");
    //?} else {
    /*private static final ResourceLocation BUTTON = ResourceLocation.withDefaultNamespace("widget/button");
    private static final ResourceLocation BUTTON_HIGHLIGHTED = ResourceLocation.withDefaultNamespace("widget/button_highlighted");
    private static final ResourceLocation BUTTON_DISABLED = ResourceLocation.withDefaultNamespace("widget/button_disabled");
    private static final ResourceLocation SLIDER = ResourceLocation.withDefaultNamespace("widget/slider");
    private static final ResourceLocation SLIDER_HANDLE = ResourceLocation.withDefaultNamespace("widget/slider_handle");
    private static final ResourceLocation SLIDER_HANDLE_HIGHLIGHTED = ResourceLocation.withDefaultNamespace("widget/slider_handle_highlighted");
    private static final ResourceLocation TEXT_FIELD = ResourceLocation.withDefaultNamespace("widget/text_field");
    private static final ResourceLocation TEXT_FIELD_HIGHLIGHTED = ResourceLocation.withDefaultNamespace("widget/text_field_highlighted");
    *///?}

    private static final int OUTLINE = 0xFF000000, LIGHT = 0xFFFFFFFF, SHADOW = 0xFF555555, FILL = Theme.PANEL;
    private static final int WELL = 0xFF8B8B8B, WELL_SHADOW = 0xFF373737;

    // ---- panel, ears, read-outs ------------------------------------------------------------------------------------

    @Override
    public void panel(Canvas c, int x, int y, int width, int height) {
        bevel(c, x - Metrics.BAND, y - Metrics.BAND, width + 2 * Metrics.BAND, height + 2 * Metrics.BAND);
    }

    @Override
    public void ear(Canvas c, int x, int y, int height, boolean leftSide) {
        ear(c, x, y, Metrics.EAR, height, leftSide);
    }

    @Override
    public void ear(Canvas c, int x, int y, int width, int height, boolean leftSide) {
        // the ear is one bevelled block with the panel: drawn over the panel's band, then the band is opened where they
        // meet, so the ear's edges run into the panel's edges as in a vanilla screen
        int w = width, h = height;
        bevel(c, x, y, w, h);
        if (leftSide) {
            int b = x + w - Metrics.BAND; // the panel's outline column
            c.fillChrome(b, y + 3, b + 4, y + h - 3, FILL);
            // top: the panel's outline and highlight bend into the ear's top edge
            c.fillChrome(b, y, b + 1, y + 1, OUTLINE);
            c.fillChrome(b + 1, y, b + 3, y + 3, LIGHT);
            c.fillChrome(b, y + 1, b + 1, y + 3, LIGHT);
            c.fillChrome(b + 3, y, b + 4, y + 3, FILL);
            // bottom: the ear's shadow meets the panel's highlight going on below
            c.fillChrome(b, y + h - 3, b + 1, y + h - 1, SHADOW);
            c.fillChrome(b, y + h - 1, b + 1, y + h, OUTLINE);
            c.fillChrome(b + 1, y + h - 3, b + 3, y + h, LIGHT);
            c.fillChrome(b + 3, y + h - 3, b + 4, y + h, FILL);
        } else {
            int b = x; // the panel's last fill column; its shadow and outline follow
            c.fillChrome(b, y + 3, b + 4, y + h - 3, FILL);
            // top: the panel's shadow stops at the ear, whose highlight starts at the panel's outline column
            c.fillChrome(b, y, b + 1, y + 3, FILL);
            c.fillChrome(b + 1, y, b + 3, y + 1, SHADOW);
            c.fillChrome(b + 3, y, b + 4, y + 1, OUTLINE);
            c.fillChrome(b + 1, y + 1, b + 3, y + 3, FILL);
            c.fillChrome(b + 3, y + 1, b + 4, y + 3, LIGHT);
            // bottom: the ear's shadow runs into the panel's shadow going on below
            c.fillChrome(b, y + h - 3, b + 1, y + h, FILL);
            c.fillChrome(b + 1, y + h - 3, b + 4, y + h, SHADOW);
            c.fillChrome(b + 3, y + h - 1, b + 4, y + h, OUTLINE);
        }
    }

    /**
     * The vanilla container frame, pixel for pixel as the game's chest screen: black outline with rounded corners, a
     * white bevel top-left, a grey one bottom-right.
     */
    private static void bevel(Canvas c, int x, int y, int w, int h) {
        c.fillChrome(x + 1, y + 2, x + w - 1, y + h - 2, FILL); // rows 1 and h-2 are all edge, two corners stay open
        // outline
        c.fillChrome(x + 2, y, x + w - 3, y + 1, OUTLINE);
        px(c, x + 1, y + 1, OUTLINE);
        px(c, x + w - 3, y + 1, OUTLINE);
        px(c, x + w - 2, y + 2, OUTLINE);
        c.fillChrome(x, y + 2, x + 1, y + h - 3, OUTLINE);
        c.fillChrome(x + w - 1, y + 3, x + w, y + h - 2, OUTLINE);
        px(c, x + 1, y + h - 3, OUTLINE);
        px(c, x + 2, y + h - 2, OUTLINE);
        px(c, x + w - 2, y + h - 2, OUTLINE);
        c.fillChrome(x + 3, y + h - 1, x + w - 2, y + h, OUTLINE);
        // light bevel
        c.fillChrome(x + 2, y + 1, x + w - 3, y + 2, LIGHT);
        c.fillChrome(x + 1, y + 2, x + w - 3, y + 3, LIGHT);
        c.fillChrome(x + 1, y + 3, x + 4, y + 4, LIGHT);
        c.fillChrome(x + 1, y + 4, x + 3, y + h - 3, LIGHT);
        // shadow
        c.fillChrome(x + w - 3, y + 3, x + w - 1, y + h - 3, SHADOW);
        px(c, x + w - 4, y + h - 4, SHADOW);
        c.fillChrome(x + 3, y + h - 3, x + w - 1, y + h - 2, SHADOW);
        c.fillChrome(x + 3, y + h - 2, x + w - 2, y + h - 1, SHADOW);
    }

    private static void px(Canvas c, int x, int y, int argb) {
        c.fillChrome(x, y, x + 1, y + 1, argb);
    }

    @Override
    public void display(Canvas c, int x, int y, int width, int height) {
        c.fillChrome(x, y, x + width, y + height, WELL);
        c.fillChrome(x, y, x + width - 1, y + 1, WELL_SHADOW);
        c.fillChrome(x, y, x + 1, y + height - 1, WELL_SHADOW);
        c.fillChrome(x + 1, y + height - 1, x + width, y + height, LIGHT);
        c.fillChrome(x + width - 1, y + 1, x + width, y + height, LIGHT);
    }

    @Override
    public int displayText(Canvas c) {
        return c.theme().dark() ? 0xFFF0F0F0 : 0xFFFFFFFF;
    }

    @Override
    public int displayLabel(Canvas c) {
        return c.theme().dark() ? 0xFFB0B0B0 : 0xFFE0E0E0;
    }

    // ---- buttons ---------------------------------------------------------------------------------------------------

    private static int tint(Canvas c) {
        return c.theme().chrome(0xFFFFFFFF);
    }

    @Override
    public void button(Canvas c, int x, int y, int width, int height, WidgetState state) {
        //? if >=26.1 {
        Identifier sprite = state.disabled() ? BUTTON_DISABLED : state.showsHover() || state.active() ? BUTTON_HIGHLIGHTED : BUTTON;
        //?} else {
        /*ResourceLocation sprite = state.disabled() ? BUTTON_DISABLED : state.showsHover() || state.active() ? BUTTON_HIGHLIGHTED : BUTTON;
        *///?}
        c.sprite(sprite, x, y, width, height, tint(c));
        if (state.active() && !state.disabled()) {
            c.fill(x + 2, y + height - 3, x + width - 2, y + height - 2, c.accentAt(x).hover());
        }
        focusRing(c, x, y, width, height, state);
    }

    @Override
    public int buttonLabel(Canvas c, WidgetState state, int requested) {
        if (state.disabled()) return 0xFFA0A0A0;
        return state.showsHover() ? 0xFFFFFFA0 : requested;
    }

    @Override
    public int iconTint(Canvas c, WidgetState state, Icon icon) {
        return state.disabled() ? 0xFFA0A0A0 : 0xFFFFFFFF;
    }

    @Override
    public void focusRing(Canvas c, int x, int y, int width, int height, WidgetState state) {
        if (state.showsFocus()) c.frame(x - 1, y - 1, width + 2, height + 2, 0xFFFFFFFF);
    }

    // ---- switch and selectors --------------------------------------------------------------------------------------

    @Override
    public void toggle(Canvas c, int x, int y, WidgetState state, @Nullable StatusColor status) {
        int w = Metrics.SWITCH_WIDTH, h = Metrics.SWITCH_HEIGHT;
        display(c, x, y, w, h);
        Accent accent = c.accentAt(x);
        if (state.active()) {
            int fill = state.disabled() ? 0xFF707070 : status != null ? status.switchFill : accent.fill();
            c.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
        }
        int knobX = state.active() ? x + w - 13 : x + 1;
        WidgetState knob = new WidgetState(state.hovered(), state.pressed(), false, false, state.disabled());
        button(c, knobX, y + (state.showsPress() ? 1 : 0), 12, h - (state.showsPress() ? 1 : 0), knob);
        focusRing(c, x, y, w, h, state);
    }

    @Override
    public void selector(Canvas c, int x, int y, int cells, int height, int selected, int @Nullable [] lit,
                         int hoveredCell, WidgetState state) {
        int pitch = Metrics.selectorPitch(height);
        for (int i = 0; i < cells; i++) {
            boolean chosen = i == selected;
            WidgetState cell = new WidgetState(i == hoveredCell && state.hovered(), i == hoveredCell && state.pressed(),
                    chosen && lit == null, false, state.disabled());
            int cx = x + pitch * i;
            button(c, cx, y, pitch, height, cell);
            if (chosen && lit != null && !state.disabled()) {
                c.fill(cx + 3, y + 3, cx + pitch - 3, y + height - 3, lit[2]);
            }
        }
        focusRing(c, x, y, Metrics.selectorWidth(cells, height), height, state);
    }

    // ---- slider, field, gauge, rows ----------------------------------------------------------------------------------

    @Override
    public void slider(Canvas c, int x, int y, int width, double fraction, WidgetState state) {
        double f = Math.max(0, Math.min(1, fraction));
        int h = Metrics.SLIDER_HEIGHT;
        c.sprite(SLIDER, x, y, width, h, tint(c));
        int knobX = x + (int) Math.round(f * (width - 8));
        //? if >=26.1 {
        Identifier handle = state.showsHover() && !state.disabled() ? SLIDER_HANDLE_HIGHLIGHTED : SLIDER_HANDLE;
        //?} else {
        /*ResourceLocation handle = state.showsHover() && !state.disabled() ? SLIDER_HANDLE_HIGHLIGHTED : SLIDER_HANDLE;
        *///?}
        c.sprite(handle, knobX, y, 8, h, state.disabled() ? c.theme().chrome(0xFFA0A0A0) : tint(c));
        focusRing(c, x, y, width, h, state);
    }

    @Override
    public void sliderKnob(Canvas c, int x, int y, int height, WidgetState state) {
        //? if >=26.1 {
        Identifier handle = state.showsHover() && !state.disabled() ? SLIDER_HANDLE_HIGHLIGHTED : SLIDER_HANDLE;
        //?} else {
        /*ResourceLocation handle = state.showsHover() && !state.disabled() ? SLIDER_HANDLE_HIGHLIGHTED : SLIDER_HANDLE;
        *///?}
        c.sprite(handle, x + 1, y, 8, height, state.disabled() ? c.theme().chrome(0xFFA0A0A0) : tint(c));
    }

    @Override
    public void field(Canvas c, int x, int y, int width, int height, WidgetState state) {
        c.sprite(state.focused() || state.showsHover() ? TEXT_FIELD_HIGHLIGHTED : TEXT_FIELD, x, y, width, height, tint(c));
        if (state.disabled()) c.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0x66000000);
    }

    @Override
    public void gauge(Canvas c, int x, int y, int width, int height, double fraction, int argb, int idleArgb) {
        display(c, x - 1, y - 1, width + 2, height + 2);
        int filled = (int) Math.round(Math.max(0, Math.min(1, fraction)) * width);
        if (filled > 0) c.fill(x, y, x + filled, y + height, argb);
    }

    @Override
    public void listRow(Canvas c, int x, int y, int width, int height, int argb, WidgetState state) {
        c.fillChrome(x, y, x + width, y + height, state.showsHover() ? 0xFFA8A8A8 : 0xFF9A9A9A);
        c.frame(x, y, width, height, state.active() ? c.accentAt(x).hover() : c.theme().chrome(0xFF5A5A5A));
        focusRing(c, x, y, width, height, state);
    }
}
