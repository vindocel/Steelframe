package steelframe.example;

//? if <26.3 {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** The example machine block: a right click opens its menu. */
public final class ExampleMachineBlock extends BaseEntityBlock {
    //? if <26.3 {
    private static final MapCodec<ExampleMachineBlock> CODEC = simpleCodec(ExampleMachineBlock::new);
    //?}

    public ExampleMachineBlock(Properties properties) {
        super(properties);
    }

    //? if <26.3 {
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
    //?}

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExampleMachineBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != SteelframeExample.MACHINE_ENTITY.get()) return null;
        return (BlockEntityTicker<T>) (BlockEntityTicker<ExampleMachineBlockEntity>) ExampleMachineBlockEntity::serverTick;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof ExampleMachineBlockEntity machine) {
            //? if >=26.4 {
            /*serverPlayer.openMenu(machine);
            *///?} else {
            serverPlayer.openMenu(machine, pos);
            //?}
        }
        return InteractionResult.SUCCESS;
    }
}
