package steelframe.impl.style;

import org.jspecify.annotations.Nullable;
import steelframe.api.icon.Icon;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;
import steelframe.api.theme.Accent;
import steelframe.api.theme.StatusColor;
import steelframe.api.widget.WidgetState;
import steelframe.impl.paint.ColorMath;

/**
 * The Steelframe look of every component (origin: Dimensional Flux {@code DfStyle}, by the same author), with the
 * pressed and focused states of the library standard (API-DESIGN.md §B.3). Neutral parts follow the dark look through
 * {@link Canvas#fillChrome}; accent parts keep their color in both looks.
 */
public final class SteelframeStyle implements Style {

    private static final int OUTLINE = 0xFF1A242B;
    private static final int BORDER = 0xFFE8EDEB, BORDER_DISABLED = 0xFF879399, BORDER_PRESSED = 0xFF879399;
    private static final int FILL = 0xFF69767E, FILL_DISABLED = 0xFF506066;
    private static final int TOGGLE_OUTLINE = 0xFF303B42, TOGGLE_INSET = 0xFF182229, TOGGLE_TRACK = 0xFF29363D;
    private static final int KNOB_EDGE = 0xFF3E4A50, KNOB_SHINE = 0xFFD3DDE0, KNOB_TOP = 0xFFF2F5F4, KNOB_FILL = 0xFFB2BFC5;
    private static final int KNOB_TOP_DISABLED = 0xFFA3ADB1, KNOB_FILL_DISABLED = 0xFF829097;
    private static final int LIT_TOP_DISABLED = 0xFF69777B, LIT_FILL_DISABLED = 0xFF506066;
    private static final int CELL_FRAME = 0xFF111B22, CELL_TOP = 0xFF465259, CELL_LEFT = 0xFF404C54, CELL_FILL = 0xFF36434B;
    private static final int CELL_LIT_TOP_DISABLED = 0xFF889298, CELL_LIT_LEFT_DISABLED = 0xFF7D888F,
            CELL_LIT_FILL_DISABLED = 0xFF627078;
    private static final int ICON_DISABLED = 0xFF8A9499, LABEL_DISABLED = 0xFFA8B0B4;

    // ---- buttons ---------------------------------------------------------------------------------------------------

    @Override
    public void button(Canvas c, int x, int y, int width, int height, WidgetState state) {
        Accent accent = c.accentAt(x);
        boolean over = state.showsHover();
        int outline = over ? c.hoverAt(x) : OUTLINE;
        edge(c, x, y, x + width, y + 1, outline, over);
        edge(c, x, y + height - 1, x + width, y + height, outline, over);
        edge(c, x, y + 1, x + 1, y + height - 1, outline, over);
        edge(c, x + width - 1, y + 1, x + width, y + height - 1, outline, over);
        int border = state.disabled() ? BORDER_DISABLED : BORDER;
        int lit = state.showsPress() ? BORDER_PRESSED : border;
        c.fillChrome(x + 1, y + 1, x + width - 1, y + 2, lit);
        c.fillChrome(x + 1, y + 2, x + 2, y + height - 2, lit);
        c.fillChrome(x + 1, y + height - 2, x + width - 1, y + height - 1, border);
        c.fillChrome(x + width - 2, y + 2, x + width - 1, y + height - 2, border);
        int fill = state.disabled() ? FILL_DISABLED : state.active() ? accent.fill() : FILL;
        if (state.showsPress()) {
            fill = darker(fill);
        }
        c.fillChrome(x + 2, y + 2, x + width - 2, y + height - 2, fill);
        focusRing(c, x, y, width, height, state);
    }

    @Override
    public int buttonLabel(Canvas c, WidgetState state, int requested) {
        if (state.disabled()) {
            return LABEL_DISABLED;
        }
        int r = requested >> 16 & 0xFF, g = requested >> 8 & 0xFF, b = requested & 0xFF;
        // a reddish label (Delete) stays red but light enough for the slate
        return r > 200 && g < 120 && b < 120 ? 0xFFFF8A80 : requested;
    }

    @Override
    public int iconTint(Canvas c, WidgetState state, Icon icon) {
        return state.disabled() ? ICON_DISABLED : 0xFFFFFFFF;
    }

    @Override
    public void focusRing(Canvas c, int x, int y, int width, int height, WidgetState state) {
        if (!state.showsFocus()) {
            return;
        }
        int ring = (c.hoverAt(x) & 0x00FFFFFF) | 0x99000000;
        c.fill(x - 1, y - 1, x + width + 1, y, ring);
        c.fill(x - 1, y + height, x + width + 1, y + height + 1, ring);
        c.fill(x - 1, y, x, y + height, ring);
        c.fill(x + width, y, x + width + 1, y + height, ring);
    }

    // ---- switch and selectors --------------------------------------------------------------------------------------

    @Override
    public void toggle(Canvas c, int x, int y, WidgetState state, @Nullable StatusColor status) {
        Accent accent = c.accentAt(x);
        int w = Metrics.SWITCH_WIDTH, h = Metrics.SWITCH_HEIGHT;
        track(c, x, y, w, h, state);
        if (state.active()) {
            int top = status != null ? status.switchTop : accent.litTop();
            int fill = status != null ? status.switchFill : accent.fill();
            int bottom = status != null ? status.switchBottom : accent.litBottom();
            c.fillChrome(x + 12, y + 3, x + 20, y + 4, state.disabled() ? LIT_TOP_DISABLED : top);
            c.fillChrome(x + 12, y + 4, x + 20, y + 10, state.disabled() ? LIT_FILL_DISABLED : fill);
            c.fillChrome(x + 12, y + 10, x + 20, y + 11, bottom);
        }
        knob(c, x + (state.active() ? 20 : 3), y + 3 + (state.showsPress() ? 1 : 0), state);
        focusRing(c, x, y, w, h, state);
    }

    @Override
    public void selector(Canvas c, int x, int y, int cells, int height, int selected, int @Nullable [] lit,
                         int hoveredCell, WidgetState state) {
        Accent accent = c.accentAt(x);
        int width = Metrics.selectorWidth(cells, height), pitch = Metrics.selectorPitch(height), cellW = pitch - 2;
        track(c, x, y, width, height, state);
        for (int i = 0; i < cells; i++) {
            int cx = x + 3 + pitch * i;
            int dy = state.showsPress() && i == hoveredCell ? 1 : 0;
            c.fillChrome(cx, y + 3, cx + cellW, y + height - 3, CELL_FRAME);
            int top, left, fill;
            if (i != selected) {
                top = CELL_TOP;
                left = CELL_LEFT;
                fill = CELL_FILL;
            } else if (state.disabled()) {
                top = CELL_LIT_TOP_DISABLED;
                left = CELL_LIT_LEFT_DISABLED;
                fill = CELL_LIT_FILL_DISABLED;
            } else if (lit != null) {
                top = lit[0];
                left = lit[1];
                fill = lit[2];
            } else {
                top = accent.litTop();
                fill = accent.fill();
                left = 0xFF000000 | ColorMath.mix(top, fill, 0.5f);
            }
            boolean over = i == hoveredCell && state.showsHover() && i != selected;
            if (over) {
                top = c.hoverAt(x);
            }
            c.fillChrome(cx + 1, y + 4 + dy, cx + cellW - 1, y + height - 4 + dy, fill);
            edge(c, cx + 1, y + 4 + dy, cx + cellW - 1, y + 5 + dy, top, over);
            c.fillChrome(cx + 1, y + 5 + dy, cx + 2, y + height - 5 + dy, left);
        }
        focusRing(c, x, y, width, height, state);
    }

    private void track(Canvas c, int x, int y, int width, int height, WidgetState state) {
        edge(c, x, y, x + width, y + height, state.showsHover() ? c.hoverAt(x) : TOGGLE_OUTLINE, state.showsHover());
        c.fillChrome(x + 1, y + 1, x + width - 1, y + height - 1, state.disabled() ? BORDER_DISABLED : BORDER);
        c.fillChrome(x + 2, y + 2, x + width - 2, y + height - 2, TOGGLE_INSET);
        c.fillChrome(x + 3, y + 3, x + width - 3, y + height - 3, TOGGLE_TRACK);
    }

    private void knob(Canvas c, int x, int y, WidgetState state) {
        boolean off = state.disabled();
        c.fillChrome(x, y, x + 8, y + 8, off ? KNOB_FILL_DISABLED : KNOB_FILL);
        c.fillChrome(x + 1, y, x + 7, y + 1, off ? KNOB_TOP_DISABLED : KNOB_TOP);
        if (!state.showsPress()) {
            c.fillChrome(x + 1, y + 1, x + 2, y + 6, KNOB_SHINE);
            c.fillChrome(x + 3, y + 2, x + 6, y + 3, KNOB_SHINE);
        }
        c.fillChrome(x, y, x + 1, y + 8, KNOB_EDGE);
        c.fillChrome(x, y + 7, x + 8, y + 8, KNOB_EDGE);
    }

    // ---- slider ----------------------------------------------------------------------------------------------------

    @Override
    public void slider(Canvas c, int x, int y, int width, double fraction, WidgetState state) {
        Accent accent = c.accentAt(x);
        double f = Math.max(0, Math.min(1, fraction));
        int trackY = y + (Metrics.SLIDER_HEIGHT - 6) / 2;
        int knobCenter = x + 4 + (int) Math.round(f * (width - 8));
        c.fillChrome(x, trackY, x + width, trackY + 6, TOGGLE_OUTLINE);
        c.fillChrome(x + 1, trackY + 1, x + width - 1, trackY + 5, TOGGLE_TRACK);
        if (knobCenter > x + 1) {
            int end = Math.min(knobCenter, x + width - 1);
            c.fillChrome(x + 1, trackY + 1, end, trackY + 5, state.disabled() ? LIT_FILL_DISABLED : accent.fill());
            c.fillChrome(x + 1, trackY + 1, end, trackY + 2, state.disabled() ? LIT_TOP_DISABLED : accent.litTop());
        }
        int kx = knobCenter - 4, ky = y + (state.showsPress() ? 1 : 0), kh = Metrics.SLIDER_HEIGHT;
        sliderKnob(c, kx - 1, ky - 1, kh + 2, state);
        focusRing(c, x, y - 1, width, Metrics.SLIDER_HEIGHT + 2, state);
    }

    @Override
    public void sliderKnob(Canvas c, int x, int y, int height, WidgetState state) {
        // the outline, then the 8-wide knob inside it, as on the slider
        int kx = x + 1, ky = y + 1, kh = height - 2;
        boolean off = state.disabled();
        edge(c, x, y, x + SLIDER_KNOB_WIDTH, y + height,
                state.showsHover() ? c.hoverAt(x) : TOGGLE_OUTLINE, state.showsHover());
        c.fillChrome(kx, ky, kx + 8, ky + kh, off ? KNOB_FILL_DISABLED : KNOB_FILL);
        c.fillChrome(kx + 1, ky, kx + 7, ky + 1, off ? KNOB_TOP_DISABLED : KNOB_TOP);
        if (!state.showsPress()) {
            c.fillChrome(kx + 1, ky + 1, kx + 2, ky + kh - 2, KNOB_SHINE);
        }
        c.fillChrome(kx, ky, kx + 1, ky + kh, KNOB_EDGE);
        c.fillChrome(kx, ky + kh - 1, kx + 8, ky + kh, KNOB_EDGE);
    }

    // ---- field, gauge, rows ----------------------------------------------------------------------------------------

    @Override
    public void field(Canvas c, int x, int y, int width, int height, WidgetState state) {
        c.steelframeGlass(x, y, width, height);
        if (state.disabled()) {
            c.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0x55000000);
        } else if (state.focused()) {
            c.frame(x, y, width, height, c.hoverAt(x));
        } else if (state.hovered()) {
            int half = (c.hoverAt(x) & 0x00FFFFFF) | 0x80000000;
            c.fill(x + 1, y + height - 1, x + width - 1, y + height, half);
            c.fill(x + width - 1, y + 1, x + width, y + height - 1, half);
        }
    }

    @Override
    public void gauge(Canvas c, int x, int y, int width, int height, double fraction, int argb, int idleArgb) {
        int segments = Metrics.GAUGE_SEGMENTS;
        double filled = Math.max(0, Math.min(1, fraction)) * segments;
        int full = (int) Math.floor(filled);
        boolean partial = filled > full && full < segments;
        int span = width - (segments - 1);
        int left = x;
        for (int i = 0; i < segments; i++) {
            int right = x + (i + 1) * span / segments + i;
            int fill = i < full ? argb : i == full && partial ? (argb & 0x00FFFFFF) | ((argb >>> 25) << 24) : idleArgb;
            c.fill(left, y, right, y + height, fill);
            left = right + 1;
        }
    }

    @Override
    public void listRow(Canvas c, int x, int y, int width, int height, int argb, WidgetState state) {
        int rgb = argb & 0xFFFFFF;
        int wash = state.showsPress() ? 0x55000000 | (c.hoverAt(x) & 0xFFFFFF)
                : (state.showsHover() ? 0x55000000 : 0x33000000) | rgb;
        c.fill(x, y, x + width, y + height, wash);
        c.frame(x, y, width, height, state.active() ? c.hoverAt(x) : 0xFF000000 | rgb);
        focusRing(c, x, y, width, height, state);
    }

    /**
     * Part of an outline. While hovered in the color of a metal it is painted as it is: the dark look darkens neutral
     * colors, and a grey outline would disappear into the button.
     */
    private static void edge(Canvas c, int x0, int y0, int x1, int y1, int argb, boolean hover) {
        if (hover && argb != c.accentAt(x0).hover()) c.fill(x0, y0, x1, y1, argb);
        else c.fillChrome(x0, y0, x1, y1, argb);
    }

    /** One step darker (HSL lightness - 0.06), for pressed fills. */
    private static int darker(int argb) {
        float[] c = ColorMath.hsl(argb);
        return (argb & 0xFF000000) | (ColorMath.hslToRgb(c[0], c[1], Math.max(0, c[2] - 0.06f)) & 0xFFFFFF);
    }
}
