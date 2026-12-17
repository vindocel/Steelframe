package steelframe.api.guide;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * A structure for a guide's 3D viewer (the Dimensional Flux Miner and Bigger Reactors Rework guides): the blocks of
 * a multiblock, grouped in parts. The viewer turns it on its own or by dragging, shows one layer at a time, and
 * switches to the formed machine when there is a model of it; the parts list under it counts each part and shows
 * only that part in the viewer while the mouse is over it. Add it to a chapter with {@link Guide.Chapter#structure}.
 */
public final class GuideStructure {

    /** One block: its offset from the structure's origin, its state and the part it belongs to. */
    public record Block(int x, int y, int z, Supplier<BlockState> state, String part) {
    }

    /** One part: its name in the parts list comes from the item of its first block; its description from a key. */
    public record Part(String id, Component description, @Nullable Supplier<ItemStack> icon) {
    }

    private final List<Block> blocks;
    private final Map<String, Part> parts;
    //? if >=26.1 {
    @Nullable
    private final Identifier formed;
    //?} else {
    /*@Nullable
    private final ResourceLocation formed;
    *///?}
    private final float formedX, formedY, formedZ, formedYaw;

    private GuideStructure(Builder builder) {
        this.blocks = List.copyOf(builder.blocks);
        this.parts = new LinkedHashMap<>(builder.parts);
        this.formed = builder.formed;
        this.formedX = builder.formedX;
        this.formedY = builder.formedY;
        this.formedZ = builder.formedZ;
        this.formedYaw = builder.formedYaw;
    }

    public static Builder builder() {
        return new Builder();
    }

    public List<Block> blocks() {
        return blocks;
    }

    /** The parts in the order they were first named. */
    public List<Part> parts() {
        return List.copyOf(parts.values());
    }

    /** The standalone model of the formed machine, or null. */
    //? if >=26.1 {
    public @Nullable Identifier formed() {
    //?} else {
    /*public @Nullable ResourceLocation formed() {
    *///?}
        return formed;
    }

    /** Where the formed model's origin goes, in blocks from the structure's origin, and its turn in degrees. */
    public float[] formedPlacement() {
        return new float[]{formedX, formedY, formedZ, formedYaw};
    }

    /** The layers (distinct heights), bottom first. */
    public List<Integer> layers() {
        return blocks.stream().map(Block::y).distinct().sorted().toList();
    }

    /** How many blocks the part has. */
    public int count(String part) {
        return (int) blocks.stream().filter(block -> block.part.equals(part)).count();
    }

    /** Describes a structure. */
    public static final class Builder {
        private final List<Block> blocks = new ArrayList<>();
        private final Map<String, Part> parts = new LinkedHashMap<>();
        //? if >=26.1 {
        @Nullable
        private Identifier formed;
        //?} else {
        /*@Nullable
        private ResourceLocation formed;
        *///?}
        private float formedX, formedY, formedZ, formedYaw;

        private Builder() {
        }

        /** A block at (x, y, z) from the origin, belonging to {@code part}. */
        public Builder block(int x, int y, int z, Supplier<BlockState> state, String part) {
            blocks.add(new Block(x, y, z, state, part));
            parts.computeIfAbsent(part, id -> new Part(id, Component.empty(), null));
            return this;
        }

        /** Every block of a box from (x0, y0, z0) to (x1, y1, z1), inclusive. */
        public Builder box(int x0, int y0, int z0, int x1, int y1, int z1, Supplier<BlockState> state, String part) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    for (int x = x0; x <= x1; x++) {
                        block(x, y, z, state, part);
                    }
                }
            }
            return this;
        }

        /** The description of a part in the parts list, and optionally the item shown for it. */
        public Builder part(String part, Component description, @Nullable Supplier<ItemStack> icon) {
            parts.put(part, new Part(part, description, icon));
            return this;
        }

        /**
         * The formed machine: a standalone model (registered with {@link Guides#model}) placed with its origin at
         * (x, y, z) blocks from the structure's origin, turned by {@code yaw} degrees.
         */
        //? if >=26.1 {
        public Builder formed(Identifier model, float x, float y, float z, float yaw) {
        //?} else {
        /*public Builder formed(ResourceLocation model, float x, float y, float z, float yaw) {
        *///?}
            formed = model;
            formedX = x;
            formedY = y;
            formedZ = z;
            formedYaw = yaw;
            return this;
        }

        /**
         * The formed machine from the model {@code "namespace:path"} (registered with {@link Guides#model(String)}),
         * placed with its origin at (x, y, z) blocks from the structure's origin, turned by {@code yaw} degrees. The
         * same call works on every supported Minecraft version.
         */
        public Builder formed(String model, float x, float y, float z, float yaw) {
            return formed(steelframe.impl.Ids.parse(model), x, y, z, yaw);
        }

        public GuideStructure build() {
            return new GuideStructure(this);
        }
    }
}
