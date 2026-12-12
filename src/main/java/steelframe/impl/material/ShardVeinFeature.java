package steelframe.impl.material;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
//? if >=26.3 {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.chunk.ChunkGenerator;
*///?} else {
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
//?}

/**
 * Places a small Dimensional Flux Shard vein of 2 to 8 blocks. The host rock selects the stone or deepslate variant.
 */
//? if >=26.3 {
/*public final class ShardVeinFeature implements Feature {
    // The feature takes no settings, so one instance serves every placement.
    public static final ShardVeinFeature INSTANCE = new ShardVeinFeature();
    public static final MapCodec<ShardVeinFeature> CODEC = MapCodec.unit(INSTANCE);

    private ShardVeinFeature() {
    }

    @Override
    public MapCodec<ShardVeinFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        // inert unless a mod asked for the shard (or the player forces it): an inactive vein never touches the world
        if (!steelframe.api.material.Materials.generates(steelframe.api.material.Materials.DIMENSIONAL_FLUX_SHARD)) return false;
        return placeVein(level, random, origin.immutable());
    }
*///?} else {
public final class ShardVeinFeature extends Feature<NoneFeatureConfiguration> {
    public ShardVeinFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        // inert unless a mod asked for the shard (or the player forces it): an inactive vein never touches the world
        if (!steelframe.api.material.Materials.generates(steelframe.api.material.Materials.DIMENSIONAL_FLUX_SHARD)) return false;
        return placeVein(context.level(), context.random(), context.origin().immutable());
    }
//?}

    private boolean placeVein(WorldGenLevel level, RandomSource random, BlockPos origin) {
        BlockState ore = oreAt(level, origin);
        if (ore == null) {
            return false;
        }

        int size = 2 + random.nextInt(7);
        List<BlockPos> vein = new ArrayList<>(size);
        List<BlockPos> candidates = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        candidates.add(origin);
        visited.add(origin);

        while (vein.size() < size && !candidates.isEmpty()) {
            BlockPos pos = candidates.remove(random.nextInt(candidates.size()));
            if (oreAt(level, pos) != ore) {
                continue;
            }
            vein.add(pos);
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = pos.relative(direction);
                if (visited.add(neighbor)) {
                    candidates.add(neighbor);
                }
            }
        }

        if (vein.size() < 2) {
            return false;
        }
        for (BlockPos pos : vein) {
            setBlock(level, pos, ore);
        }
        return true;
    }

    private static BlockState oreAt(WorldGenLevel level, BlockPos pos) {
        int y = pos.getY();
        if (y < -64 || y > 16 || !level.ensureCanWrite(pos)) {
            return null;
        }
        BlockState host = level.getBlockState(pos);
        if (y <= 0 && host.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)) {
            return MaterialContent.DEEPSLATE_SHARD_ORE.get().defaultBlockState();
        }
        if (y >= -16 && host.is(BlockTags.STONE_ORE_REPLACEABLES)) {
            return MaterialContent.SHARD_ORE.get().defaultBlockState();
        }
        return null;
    }
}
