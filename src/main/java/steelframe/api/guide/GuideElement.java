package steelframe.api.guide;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * One block of a guide chapter, laid out top to bottom on the pages. Coordinates are absolute; the mouse position is
 * -1 whenever the pointer is not over the element's page. Make your own for content the library does not have.
 */
public interface GuideElement {

    /** Height for the page width {@code width}. */
    int height(GuideContext guide, int width);

    /** Draws the element with its top-left corner at (x, y). */
    void render(GuideContext guide, GuiGraphicsExtractor g, int x, int y, int width, int mouseX, int mouseY);

    /** A click on the element (x, y: its top-left corner); true when handled. */
    default boolean click(GuideContext guide, double mouseX, double mouseY, int x, int y, int width, int button) {
        return false;
    }

    /** The mouse moved with the button held after a click this element handled; true when used. */
    default boolean drag(GuideContext guide, double dragX, double dragY) {
        return false;
    }

    /** The button of a click this element handled was released. */
    default void release() {
    }
}
