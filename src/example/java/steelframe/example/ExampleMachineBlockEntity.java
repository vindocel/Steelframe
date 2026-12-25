package steelframe.example;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=26.1 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else {
/*import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
*///?}

/**
 * The example machine's state, kept on the server and saved with the world: whether it runs, the energy it holds,
 * its working mode and its color. The menu syncs these to the screen; the screen changes them with menu buttons.
 */
public final class ExampleMachineBlockEntity extends BlockEntity implements MenuProvider {

    /** Menu button ids; a color is sent as {@code COLOR_BUTTON | rgb}. */
    public static final int TOGGLE = 0, DRAIN = 1, MODE = 2, COLOR_BUTTON = 0x1000000;

    private boolean running = true;
    private int energy, mode, color = 0x3FA7D6;

    /** What the menu syncs: running, energy, mode, the color in two halves, capacity and gain (each fits a short). */
    final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> running ? 1 : 0;
                case 1 -> energy;
                case 2 -> mode;
                case 3 -> color >> 12 & 0xFFF;
                case 4 -> color & 0xFFF;
                case 5 -> ExampleConfig.CAPACITY.get();
                default -> gain();
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 7;
        }
    };

    public ExampleMachineBlockEntity(BlockPos pos, BlockState state) {
        super(SteelframeExample.MACHINE_ENTITY.get(), pos, state);
    }

    static void serverTick(Level level, BlockPos pos, BlockState state, ExampleMachineBlockEntity machine) {
        int capacity = ExampleConfig.CAPACITY.get();
        if (machine.running && machine.energy < capacity) {
            machine.energy = Math.min(capacity, machine.energy + machine.gain());
            machine.setChanged();
        }
    }

    /** Energy gained per tick in the current mode (from the server config). */
    private int gain() {
        return ExampleConfig.GAIN.get() * (mode + 1);
    }

    /** A menu button pressed by a player with the screen open. */
    boolean press(int id) {
        if (id >= COLOR_BUTTON) {
            color = id & 0xFFFFFF;
        } else if (id == TOGGLE) {
            running = !running;
        } else if (id == DRAIN) {
            energy = 0;
        } else if (id >= MODE && id < MODE + 3) {
            mode = id - MODE;
        } else {
            return false;
        }
        setChanged();
        return true;
    }

    //? if >=26.1 {
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("running", running);
        output.putInt("energy", energy);
        output.putInt("mode", mode);
        output.putInt("color", color);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        running = input.getBooleanOr("running", true);
        energy = input.getIntOr("energy", 0);
        mode = input.getIntOr("mode", 0);
        color = input.getIntOr("color", 0x3FA7D6);
    }
    //?} else {
    /*@Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("running", running);
        tag.putInt("energy", energy);
        tag.putInt("mode", mode);
        tag.putInt("color", color);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        running = !tag.contains("running") || tag.getBoolean("running");
        energy = tag.getInt("energy");
        mode = tag.getInt("mode");
        color = tag.contains("color") ? tag.getInt("color") : 0x3FA7D6;
    }
    *///?}

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.steelframe_example.example_machine");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new ExampleMachineMenu(containerId, inventory, this);
    }

    //? if >=26.4 {
    /*@Override
    public void writeClientSideData(AbstractContainerMenu menu, net.minecraft.network.RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(worldPosition);
    }
    *///?}
}
