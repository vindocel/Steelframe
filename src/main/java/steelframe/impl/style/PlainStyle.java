package steelframe.impl.style;

import org.jspecify.annotations.Nullable;
import steelframe.api.icon.Icon;
import steelframe.api.paint.Canvas;
import steelframe.api.style.GaugeContent;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;
import steelframe.api.theme.Accent;
import steelframe.api.theme.StatusColor;
import steelframe.api.theme.Theme;
import steelframe.api.widget.WidgetState;
import steelframe.impl.paint.ArrowArt;
import steelframe.impl.paint.PlainSprite;

/**
 * The plain style, close to vanilla, for mods that want the easy screen building without the Steelframe look: the
 * container panel with its white and grey bevel, the game's own button, slider and text field sprites (so resource
 * packs restyle them like any vanilla screen, while mods that recolor screens do not reach them; see
 * {@link PlainSprite}), grey read-out wells, and energy bars and tanks as sunken slots with
 * level marks. Sizes and layout are the same as the Steelframe style; the
 * accent still marks active controls and the focus. In the dark look the sprites and the panel are darkened like the
 * Steelframe chrome.
 */
public final class PlainStyle implements Style {

    private static final int OUTLINE = 0xFF000000, LIGHT = 0xFFFFFFFF, SHADOW = 0xFF555555, FILL = Theme.PANEL;
    private static final int WELL = 0xFF8B8B8B, WELL_SHADOW = 0xFF373737;

    /** Over the content of a level gauge: its lit side, its shaded side and the edge at its level. */
    private static final int LEVEL_LIGHT = 0x46FFFFFF, LEVEL_SHADE = 0x3C000000, LEVEL_EDGE = 0x5AFFFFFF;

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
        PlainSprite sprite = state.disabled() ? PlainSprite.BUTTON_DISABLED : state.showsHover() || state.active() ? PlainSprite.BUTTON_HIGHLIGHTED : PlainSprite.BUTTON;
        sprite.draw(c, x, y, width, height, tint(c));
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
        PlainSprite.SLIDER.draw(c, x, y, width, h, tint(c));
        int knobX = x + (int) Math.round(f * (width - 8));
        PlainSprite handle = state.showsHover() && !state.disabled() ? PlainSprite.SLIDER_HANDLE_HIGHLIGHTED : PlainSprite.SLIDER_HANDLE;
        handle.draw(c, knobX, y, 8, h, state.disabled() ? c.theme().chrome(0xFFA0A0A0) : tint(c));
        focusRing(c, x, y, width, h, state);
    }

    @Override
    public void sliderKnob(Canvas c, int x, int y, int height, WidgetState state) {
        PlainSprite handle = state.showsHover() && !state.disabled() ? PlainSprite.SLIDER_HANDLE_HIGHLIGHTED : PlainSprite.SLIDER_HANDLE;
        handle.draw(c, x + 1, y, 8, height, state.disabled() ? c.theme().chrome(0xFFA0A0A0) : tint(c));
    }

    @Override
    public void field(Canvas c, int x, int y, int width, int height, WidgetState state) {
        PlainSprite box = state.focused() || state.showsHover() ? PlainSprite.TEXT_FIELD_HIGHLIGHTED : PlainSprite.TEXT_FIELD;
        box.draw(c, x, y, width, height, tint(c));
        if (state.disabled()) c.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0x66000000);
    }

    @Override
    public void gauge(Canvas c, int x, int y, int width, int height, double fraction, int argb, int idleArgb) {
        display(c, x - 1, y - 1, width + 2, height + 2);
        int filled = (int) Math.round(Math.max(0, Math.min(1, fraction)) * width);
        if (filled > 0) c.fill(x, y, x + filled, y + height, argb);
    }

    /**
     * A sunken slot whose content has a lit and a shaded side and a bright edge at its level, with the marks of the
     * eighths over it: long at the half, medium at the quarters, short between them.
     */
    @Override
    public boolean levelGauge(Canvas c, int x, int y, int width, int height, double fraction, boolean horizontal,
                              GaugeContent content) {
        display(c, x, y, width, height);
        int left = x + 1, top = y + 1, w = width - 2, h = height - 2;
        if (w <= 0 || h <= 0) return true;
        int right = left + w, bottom = top + h, length = horizontal ? w : h, across = horizontal ? h : w;
        double safe = Double.isNaN(fraction) ? 0 : Math.max(0, Math.min(1, fraction));
        int filled = safe > 0 ? Math.max(1, (int) Math.rint(length * safe)) : 0;
        if (filled > 0) {
            int fromY = horizontal ? top : bottom - filled, toX = horizontal ? left + filled : right;
            if (filled == length) content.paint(c, left, top, w, h);
            else c.clip(left, fromY, toX - left, bottom - fromY, () -> content.paint(c, left, top, w, h));
            if (horizontal) {
                c.fill(left, top, toX, top + 1, LEVEL_LIGHT);
                c.fill(left, bottom - 1, toX, bottom, LEVEL_SHADE);
                c.fill(toX - 1, top, toX, bottom, LEVEL_EDGE);
            } else {
                c.fill(left, fromY, left + 1, bottom, LEVEL_LIGHT);
                c.fill(right - 1, fromY, right, bottom, LEVEL_SHADE);
                c.fill(left, fromY, right, fromY + 1, LEVEL_EDGE);
            }
        }
        int step = length >= 32 ? 1 : length >= 16 ? 2 : 4; // short gauges keep room between their marks
        for (int i = step; i < 8; i += step) {
            int at = (int) Math.rint(length * i / 8.0);
            int mark = i == 4 ? across / 2 : i % 2 == 0 ? across / 3 : Math.min(3, across / 3);
            if (horizontal) c.fillChrome(right - at - 1, top, right - at, top + mark, WELL_SHADOW);
            else c.fillChrome(left, top + at, left + mark, top + at + 1, WELL_SHADOW);
        }
        return true;
    }

    /** The game's flat arrow; under the mouse it takes the white edge and the pale yellow of a highlighted button. */
    @Override
    public void progressArrow(Canvas c, int x, int y, double fraction, WidgetState state) {
        int fill = state.showsHover() ? 0xFFFFFFA0 : c.theme().dark() ? c.theme().text() : 0xFFFFFFFF;
        ArrowArt.draw(c, x, y + pressOffset(state), fraction, tint(c), fill,
                state.showsHover() || state.showsFocus() ? 0xFFFFFFFF : 0);
    }

    @Override
    public void listRow(Canvas c, int x, int y, int width, int height, int argb, WidgetState state) {
        c.fillChrome(x, y, x + width, y + height, state.showsHover() ? 0xFFA8A8A8 : 0xFF9A9A9A);
        c.frame(x, y, width, height, state.active() ? c.accentAt(x).hover() : c.theme().chrome(0xFF5A5A5A));
        focusRing(c, x, y, width, height, state);
    }
}
