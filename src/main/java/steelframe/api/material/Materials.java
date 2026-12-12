package steelframe.api.material;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import steelframe.impl.material.MaterialConfig;
import steelframe.impl.material.MaterialContent;

/**
 * Shared materials: blocks and items several mods use, registered once by the library. They are always registered
 * (so worlds and recipes keep them) but their ores are <b>inert</b>: nothing generates while only the library is
 * installed. A mod that uses a material turns its generation on by calling {@link #requestGeneration} in its
 * constructor; the ore generates when any installed mod asks for it, unless the player sets the material to
 * {@code NEVER} (or {@code ALWAYS}) in the library's server config.
 */
public final class Materials {

    /** The Dimensional Flux Shard, its stone and deepslate ores and its veins (from Dimensional Flux). */
    public static final String DIMENSIONAL_FLUX_SHARD = "dimensional_flux_shard";

    public static final DeferredItem<Item> SHARD = MaterialContent.SHARD;
    public static final DeferredBlock<Block> SHARD_ORE = MaterialContent.SHARD_ORE;
    public static final DeferredBlock<Block> DEEPSLATE_SHARD_ORE = MaterialContent.DEEPSLATE_SHARD_ORE;
    public static final DeferredItem<BlockItem> SHARD_ORE_ITEM = MaterialContent.SHARD_ORE_ITEM;
    public static final DeferredItem<BlockItem> DEEPSLATE_SHARD_ORE_ITEM = MaterialContent.DEEPSLATE_SHARD_ORE_ITEM;

    private static final Set<String> REQUESTED = Collections.synchronizedSet(new LinkedHashSet<>());

    private Materials() {
    }

    /** Asks the library to generate {@code material} in new chunks. Call it from your mod's constructor. */
    public static void requestGeneration(String material) {
        REQUESTED.add(material);
    }

    /** Whether some installed mod asked for {@code material}. */
    public static boolean requested(String material) {
        return REQUESTED.contains(material);
    }

    /** Whether {@code material} generates now: the player's setting, or (on {@code AUTO}) whether a mod asked for it. */
    public static boolean generates(String material) {
        return switch (MaterialConfig.mode(material)) {
            case ALWAYS -> true;
            case NEVER -> false;
            case AUTO -> requested(material);
        };
    }
}
