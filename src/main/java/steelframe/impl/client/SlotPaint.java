package steelframe.impl.client;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import steelframe.api.paint.Canvas;

/**
 * Draws a real menu slot inside a floating window, in that window's layer: the well, the item with its count and bar
 * (or the faded item hinting what an empty slot accepts) and the hover highlight. Internal, client only.
 */
public final class SlotPaint {

    private static final int GHOST_VEIL = 0xA08B8B8B, HIGHLIGHT = 0x80FFFFFF;

    private SlotPaint() {
    }

    /**
     * @param x the left edge of the 18×18 well, in the canvas's coordinates (the item sits one pixel inside)
     * @param y the top edge of the well
     */
    public static void paint(Canvas c, Slot slot, int x, int y, ItemStack ghost, boolean hovered) {
        c.slot(x, y, 18, 18);
        ItemStack stack = slot.getItem();
        var g = c.graphics();
        if (!stack.isEmpty()) {
            //? if >=26.1 {
            g.item(stack, x + 1, y + 1);
            g.itemDecorations(c.font(), stack, x + 1, y + 1);
            //?} else {
            /*g.renderItem(stack, x + 1, y + 1);
            g.renderItemDecorations(c.font(), stack, x + 1, y + 1);
            *///?}
        } else if (!ghost.isEmpty()) {
            //? if >=26.1 {
            g.fakeItem(ghost, x + 1, y + 1);
            c.fill(x + 1, y + 1, x + 17, y + 17, GHOST_VEIL);
            //?} else {
            /*g.renderFakeItem(ghost, x + 1, y + 1);
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            c.fill(x + 1, y + 1, x + 17, y + 17, GHOST_VEIL);
            g.pose().popPose();
            *///?}
        }
        if (hovered) {
            //? if >=26.1 {
            c.fill(x + 1, y + 1, x + 17, y + 17, HIGHLIGHT);
            //?} else {
            /*g.pose().pushPose();
            g.pose().translate(0, 0, 210);
            c.fill(x + 1, y + 1, x + 17, y + 17, HIGHLIGHT);
            g.pose().popPose();
            *///?}
        }
    }
}
