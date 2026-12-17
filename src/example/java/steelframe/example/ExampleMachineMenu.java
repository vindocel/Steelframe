package steelframe.example;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** The example machine's menu: the player's inventory and the machine's synced values. */
public final class ExampleMachineMenu extends AbstractContainerMenu {

    /** Panel coordinates of the player inventory. */
    public static final int INVENTORY_X = 8, INVENTORY_Y = 112;

    @Nullable
    private final ExampleMachineBlockEntity machine;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    /** Client side: opened from the server's packet, which carries the block position. */
    public ExampleMachineMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readBlockPos(), null, new SimpleContainerData(7));
    }

    /** Server side. */
    ExampleMachineMenu(int containerId, Inventory inventory, ExampleMachineBlockEntity machine) {
        this(containerId, inventory, machine.getBlockPos(), machine, machine.data);
    }

    private ExampleMachineMenu(int containerId, Inventory inventory, BlockPos pos,
                               @Nullable ExampleMachineBlockEntity machine, ContainerData data) {
        super(SteelframeExample.MACHINE_MENU.get(), containerId);
        this.machine = machine;
        this.data = data;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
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
        addDataSlots(data);
    }

    public boolean running() {
        return data.get(0) != 0;
    }

    public int energy() {
        return data.get(1);
    }

    public int mode() {
        return data.get(2);
    }

    public int color() {
        return data.get(3) << 12 | data.get(4);
    }

    public int capacity() {
        return Math.max(1, data.get(5));
    }

    public int gain() {
        return data.get(6);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return machine != null && machine.press(id);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        // only the player's own slots: shift-click moves between the inventory and the hotbar
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        boolean inInventory = slotIndex < 27;
        if (!moveItemStackTo(stack, inInventory ? 27 : 0, inInventory ? 36 : 27, false)) return ItemStack.EMPTY;
        slot.setChanged();
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, SteelframeExample.MACHINE.get());
    }
}
