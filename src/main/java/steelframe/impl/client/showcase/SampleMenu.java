package steelframe.impl.client.showcase;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
//? if <26.1 {
/*import net.minecraft.world.inventory.Slot;
*///?}
import net.minecraft.world.item.ItemStack;

/**
 * The menu of the Showcase sample machine: client only, never sent to a server, holding only the player's inventory
 * slots so the sample screen shows them in their wells. Its screen ignores slot clicks.
 */
final class SampleMenu extends AbstractContainerMenu {

    /** Panel coordinates of the player inventory. */
    static final int INVENTORY_X = 8, INVENTORY_Y = 112;

    SampleMenu(Inventory inventory) {
        super(null, -100);
        //? if >=26.1 {
        addStandardInventorySlots(inventory, INVENTORY_X, INVENTORY_Y);
        //?} else {
        /*for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, INVENTORY_X + col * 18, INVENTORY_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, INVENTORY_X + col * 18, INVENTORY_Y + 58));
        }
        *///?}
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
