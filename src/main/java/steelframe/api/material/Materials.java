package steelframe.api.material;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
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
 * {@code NEVER} (or {@code ALWAYS}) in the library's server config. A mod with its own switch for the ore passes it
 * with {@link #requestGeneration(String, BooleanSupplier)}; it is read each time a vein is about to be placed.
 */
public final class Materials {

    /** The Dimensional Flux Shard, its stone and deepslate ores and its veins (from Dimensional Flux). */
    public static final String DIMENSIONAL_FLUX_SHARD = "dimensional_flux_shard";

    public static final DeferredItem<Item> SHARD = MaterialContent.SHARD;
    public static final DeferredBlock<Block> SHARD_ORE = MaterialContent.SHARD_ORE;
    public static final DeferredBlock<Block> DEEPSLATE_SHARD_ORE = MaterialContent.DEEPSLATE_SHARD_ORE;
    public static final DeferredItem<BlockItem> SHARD_ORE_ITEM = MaterialContent.SHARD_ORE_ITEM;
    public static final DeferredItem<BlockItem> DEEPSLATE_SHARD_ORE_ITEM = MaterialContent.DEEPSLATE_SHARD_ORE_ITEM;

    private static final BooleanSupplier ALWAYS = () -> true;
    private static final Map<String, List<BooleanSupplier>> REQUESTED = new ConcurrentHashMap<>();

    private Materials() {
    }

    /** Asks the library to generate {@code material} in new chunks. Call it from your mod's constructor. */
    public static void requestGeneration(String material) {
        requestGeneration(material, ALWAYS);
    }

    /**
     * Asks the library to generate {@code material} in new chunks while {@code when} is true, for a mod that lets the
     * player switch its ores off in its own config. {@code when} is read on the server thread each time a vein is
     * about to be placed, so it must be cheap (a config value). Call it from your mod's constructor.
     *
     * @param material the material, such as {@link #DIMENSIONAL_FLUX_SHARD}
     * @param when     whether this mod wants the material now
     */
    public static void requestGeneration(String material, BooleanSupplier when) {
        REQUESTED.computeIfAbsent(material, key -> new CopyOnWriteArrayList<>()).add(when);
    }

    /** Whether some installed mod asks for {@code material} now. */
    public static boolean requested(String material) {
        List<BooleanSupplier> requests = REQUESTED.get(material);
        if (requests == null) {
            return false;
        }
        for (BooleanSupplier request : requests) {
            if (request.getAsBoolean()) {
                return true;
            }
        }
        return false;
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
