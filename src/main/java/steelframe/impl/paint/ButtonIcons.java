package steelframe.impl.paint;

import steelframe.api.icon.Icon;
import steelframe.api.paint.Canvas;

/** Places an icon on a button: its drawn part centered, cut only where it would come closer than {@code room} to the edge. */
public final class ButtonIcons {

    private ButtonIcons() {
    }

    /**
     * Where an icon goes on a button.
     *
     * @param x       left edge of the icon file on screen
     * @param y       top edge of the icon file on screen
     * @param clipped whether the drawing must be cut to the button's inside (x + room … x + width - room)
     */
    public record Placement(int x, int y, boolean clipped) {
    }

    /**
     * The placement of an icon whose drawn part is {@code bounds} ({x, y, width, height} inside its file) on the button
     * (x, y, width, height), staying {@code room} pixels from the button's edge.
     */
    public static Placement place(int[] bounds, int x, int y, int width, int height, int room) {
        int ix = x + (width - bounds[2]) / 2 - bounds[0], iy = y + (height - bounds[3]) / 2 - bounds[1];
        boolean fits = bounds[2] <= width - 2 * room && bounds[3] <= height - 2 * room;
        return new Placement(ix, iy, !fits);
    }

    /**
     * Draws {@code icon} centered on the button (x, y, width, height). {@code room} is how far the drawing stays from
     * the button's edge: 3 for the library's buttons (the 2-pixel frame and one pixel of fill), 2 for the compact tab
     * buttons, where the icon may fill everything inside the frame.
     */
    public static void paint(Canvas c, Icon icon, int x, int y, int width, int height, int argb, int room) {
        Placement p = place(IconBounds.of(icon), x, y, width, height, room);
        if (!p.clipped()) {
            c.icon(icon, p.x(), p.y(), argb);
        } else {
            c.clip(x + room, y + room, Math.max(0, width - 2 * room), Math.max(0, height - 2 * room),
                    () -> c.icon(icon, p.x(), p.y(), argb));
        }
    }
}
