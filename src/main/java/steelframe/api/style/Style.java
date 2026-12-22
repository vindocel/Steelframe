package steelframe.api.style;

import org.jspecify.annotations.Nullable;
import steelframe.api.icon.Icon;
import steelframe.api.paint.Canvas;
import steelframe.api.theme.StatusColor;
import steelframe.api.widget.WidgetState;
import steelframe.impl.paint.ArrowArt;

/**
 * How the components are painted. Widgets, layout and input are shared; a style only decides the look of each
 * primitive in each {@link WidgetState}. {@link Styles#STEELFRAME} is the Steelframe look; a plain vanilla-like style
 * comes in a later version, and a mod may implement its own.
 *
 * <p>Every method paints inside the rectangle it receives, in GUI pixels, with the colors of the canvas theme.
 */
public interface Style {

    /** A panel with its frame, which lies {@link Metrics#BAND} pixels outside it. */
    default void panel(Canvas c, int x, int y, int width, int height) {
        c.steelframePanel(x, y, width, height);
    }

    /** An ear holding side tabs, {@link Metrics#EAR} wide, beside the panel. */
    default void ear(Canvas c, int x, int y, int height, boolean leftSide) {
        c.steelframeEar(x, y, height, leftSide);
    }

    /**
     * An ear holding side tabs, {@code width} wide ({@link TabSize#ear()}), beside the panel. By default the standard
     * width goes to {@link #ear(Canvas, int, int, int, boolean)}, so a style that only overrides that keeps its ears;
     * other widths get the Steelframe ear.
     */
    default void ear(Canvas c, int x, int y, int width, int height, boolean leftSide) {
        if (width == Metrics.EAR) {
            ear(c, x, y, height, leftSide);
        } else {
            c.steelframeEar(x, y, width, height, leftSide);
        }
    }

    /** A read-out well (the glass display in the Steelframe look). */
    default void display(Canvas c, int x, int y, int width, int height) {
        c.steelframeGlass(x, y, width, height);
    }

    /** Text color inside a read-out. */
    default int displayText(Canvas c) {
        return c.theme().accent().displayText();
    }

    /** Label color inside a read-out. */
    default int displayLabel(Canvas c) {
        return c.theme().accent().displayLabel();
    }

    /** Frame and fill of a button (text, icon, tab and action buttons). */
    void button(Canvas c, int x, int y, int width, int height, WidgetState state);

    /** Pixels the content of a button moves down while it is pressed. */
    default int pressOffset(WidgetState state) {
        return state.showsPress() ? 1 : 0;
    }

    /** Color of a button label. */
    int buttonLabel(Canvas c, WidgetState state, int requested);

    /** Tint of an icon on a button: white for library icons, their own colors for mod icons, grey when disabled. */
    int iconTint(Canvas c, WidgetState state, Icon icon);

    /** The keyboard focus ring around a component (only when {@code state.showsFocus()}). */
    void focusRing(Canvas c, int x, int y, int width, int height, WidgetState state);

    /**
     * An on/off switch; {@code state.active()} is on, lit in the accent or in {@code status} when it is not null. Size
     * from {@link Metrics#SWITCH_WIDTH}.
     */
    void toggle(Canvas c, int x, int y, WidgetState state, @Nullable StatusColor status);

    /**
     * A selector of cells in the switch frame, {@code height} tall and {@link Metrics#selectorWidth(int, int)} wide;
     * the cell {@code selected} is lit in {@code lit} ({top, left, fill}, opaque) or in the accent when it is null.
     *
     * @param hoveredCell the cell under the mouse, or -1
     */
    void selector(Canvas c, int x, int y, int cells, int height, int selected, int @Nullable [] lit, int hoveredCell,
                  WidgetState state);

    /** A slider: track {@code width} wide, lit up to {@code fraction} (0..1), with its knob. */
    void slider(Canvas c, int x, int y, int width, double fraction, WidgetState state);

    /**
     * The knob of a slider alone, {@value #SLIDER_KNOB_WIDTH} pixels wide (its outline included) and {@code height}
     * tall at (x, y), for tracks a component paints itself, such as the color picker's. By default the Steelframe
     * knob.
     */
    default void sliderKnob(Canvas c, int x, int y, int height, WidgetState state) {
        Styles.STEELFRAME.sliderKnob(c, x, y, height, state);
    }

    /** Width of {@link #sliderKnob}, its outline included. */
    int SLIDER_KNOB_WIDTH = 10;

    /** The well of a text field (glass in the Steelframe look); the text is drawn by the field. */
    void field(Canvas c, int x, int y, int width, int height, WidgetState state);

    /** A segmented gauge of {@link Metrics#GAUGE_SEGMENTS} segments, filled to {@code fraction} in {@code argb}. */
    void gauge(Canvas c, int x, int y, int width, int height, double fraction, int argb, int idleArgb);

    /**
     * A level gauge, such as an energy bar or a tank, with its frame inside the rectangle, filled to {@code fraction}
     * (0 to 1) with {@code content}: from the bottom, or from the left when {@code horizontal}.
     *
     * <p>A style without a look of its own for these gauges paints nothing and returns false, and the caller draws its
     * own art. This is the default, and what the Steelframe style does; {@link Styles#PLAIN} paints the gauge. A mod
     * with its own gauge art follows the style of the screen with:
     * <pre>{@code
     * if (!canvas.style().levelGauge(canvas, x, y, 18, 64, heat, false, GaugeContent.color(0xFFE0562B))) {
     *     drawHeatArt(canvas, x, y, heat);
     * }
     * }</pre>
     *
     * @return whether the style painted the gauge
     */
    default boolean levelGauge(Canvas c, int x, int y, int width, int height, double fraction, boolean horizontal,
                               GaugeContent content) {
        return false;
    }

    /**
     * The progress arrow, {@link Metrics#PROGRESS_ARROW_WIDTH}×{@link Metrics#PROGRESS_ARROW_HEIGHT} at (x, y), filled
     * from the left to {@code fraction} (0 to 1; other values count as the nearest, {@code NaN} as 0). {@code state} is
     * {@link WidgetState#NORMAL} for an arrow that cannot be clicked. By default the Steelframe arrow: the filled part
     * keeps bright in the dark look, and hover and focus outline the arrow with {@link Canvas#hoverAt}.
     */
    default void progressArrow(Canvas c, int x, int y, double fraction, WidgetState state) {
        ArrowArt.draw(c, x, y + pressOffset(state), fraction, c.theme().chrome(0xFFFFFFFF),
                c.theme().dark() ? c.theme().text() : 0xFFFFFFFF,
                state.showsHover() || state.showsFocus() ? c.hoverAt(x) : 0);
    }

    /** A row of a list: a wash and outline in {@code argb}; selected rows take the accent outline. */
    void listRow(Canvas c, int x, int y, int width, int height, int argb, WidgetState state);
}
