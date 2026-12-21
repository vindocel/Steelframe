package steelframe.api.guide;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import steelframe.api.paint.Canvas;
import steelframe.api.theme.Theme;

/**
 * One block of a guide chapter, laid out top to bottom on the pages. Coordinates are absolute; the mouse position is
 * -1 whenever the pointer is not over the element's page. Make your own for content the library does not have.
 *
 * <p>Implement {@link #height} and {@link #render(GuideContext, Canvas, int, int, int, int, int)}: they have the same
 * signature on every supported Minecraft version, so the element's code is the same everywhere. Draw through the
 * {@link Canvas} and the {@link GuideContext} ({@link GuideContext#fittedText(Canvas, net.minecraft.network.chat.Component, int, int, int, int, boolean)},
 * {@link GuideContext#itemSlot(Canvas, net.minecraft.world.item.ItemStack, int, int, int, int)}).
 *
 * <pre>{@code
 * public final class Diagram implements GuideElement {
 *     public int height(GuideContext guide, int width) { return 40; }
 *
 *     public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
 *         canvas.frame(x, y, width, 40, guide.palette().rule());
 *         canvas.texture("mymod:textures/gui/diagram.png", x + 2, y + 2, 64, 36, 64, 36, 0xFFFFFFFF);
 *     }
 * }
 * }</pre>
 */
public interface GuideElement {

    /** Height for the page width {@code width}. */
    int height(GuideContext guide, int width);

    /**
     * Draws the element with its top-left corner at (x, y) through {@code canvas}. Implement this method: it has the
     * same signature on every supported Minecraft version.
     *
     * @param guide  the open guide
     * @param canvas the drawing surface of this frame
     * @param x      left edge
     * @param y      top edge
     * @param width  page content width
     * @param mouseX pointer x, or -1 when the pointer is not over the element's page
     * @param mouseY pointer y, or -1 when the pointer is not over the element's page
     */
    default void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
    }

    /**
     * Draws the element with the game's own graphics type, which differs between Minecraft versions. The library calls
     * this method; by default it hands a {@link Canvas} to
     * {@link #render(GuideContext, Canvas, int, int, int, int, int)}.
     *
     * @deprecated implement {@link #render(GuideContext, Canvas, int, int, int, int, int)} instead, which is the same
     *             on every supported Minecraft version. Elements that still override this method keep working.
     */
    @Deprecated(since = "0.1.0")
    //? if >=26.1 {
    default void render(GuideContext guide, GuiGraphicsExtractor g, int x, int y, int width, int mouseX, int mouseY) {
    //?} else {
    /*default void render(GuideContext guide, GuiGraphics g, int x, int y, int width, int mouseX, int mouseY) {
    *///?}
        render(guide, Canvas.of(g, guide.font(), Theme.LIGHT), x, y, width, mouseX, mouseY);
    }

    /** A click on the element (x, y: its top-left corner); true when handled. */
    default boolean click(GuideContext guide, double mouseX, double mouseY, int x, int y, int width, int button) {
        return false;
    }

    /** The mouse moved with the button held after a click this element handled; true when used. */
    default boolean drag(GuideContext guide, double dragX, double dragY) {
        return false;
    }

    /**
     * The wheel turned over the element (x, y: its top-left corner), {@code amount} above 0 away from the reader; true
     * when used. Otherwise the wheel turns the page.
     */
    default boolean scroll(GuideContext guide, double mouseX, double mouseY, int x, int y, int width, double amount) {
        return false;
    }

    /** The button of a click this element handled was released. */
    default void release() {
    }
}
