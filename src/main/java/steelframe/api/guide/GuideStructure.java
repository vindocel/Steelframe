package steelframe.api.guide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.DoubleSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;

/**
 * A structure for a guide's 3D viewer (the Dimensional Flux Miner and Bigger Reactors Rework guides): the blocks of
 * a multiblock, grouped in parts. The viewer turns it on its own or by dragging, shows one layer at a time, and
 * switches to the formed machine when there is a model of it; the parts list under it counts each part and shows
 * only that part in the viewer while the mouse is over it. Add it to a chapter with {@link Guide.Chapter#structure}.
 *
 * <p>The viewer has two ways of showing the blocks. The <b>whole view</b> is the working machine: the look the mod gives
 * its blocks ({@link Builder#look}, connected textures for instance), its {@link Builder#liquid liquids} and its turning
 * {@link Builder#rotor rotors}. A <b>single layer</b> is a building plan: only the blocks, each on its own, with no
 * liquids and the rotors at rest. {@link Builder#walls Walls} switch between casing and glass, all together or one block
 * at a time with a click, and {@link #count} follows at once.
 */
public final class GuideStructure {

    /** One block: its offset from the structure's origin, its state and the part it belongs to. */
    public record Block(int x, int y, int z, Supplier<BlockState> state, String part) {
    }

    /** One part: its name in the parts list comes from the item of its first block; its description from a key. */
    public record Part(String id, Component description, @Nullable Supplier<ItemStack> icon) {
    }

    /** What a {@link Look} can ask about the structure around a block. */
    public interface View {

        /** True in the whole view, false in a single layer. */
        boolean whole();

        /** The block at (x, y, z), walls already casing or glass by the reader's choice; air where there is none. */
        BlockState at(int x, int y, int z);
    }

    /**
     * The state a block is drawn with. {@code state} is the block's own state, or the glass of a wall the reader made
     * glass. In the whole view connect and assemble it; in a single layer return it loose, keeping only what the block
     * needs to be recognised (a pipe keeps its direction).
     */
    @FunctionalInterface
    public interface Look {
        BlockState shown(View view, Block block, BlockState state);
    }

    /** Walls: the blocks of {@code part} that can also be glass, counted then as {@code glassPart}. */
    public record Walls(String part, String glassPart, Supplier<BlockState> glass) {
    }

    /** Blocks that turn together in the whole view, about the axis through the middle of the block (x, y, z). */
    public record Rotor(Direction.Axis axis, int x, int y, int z, DoubleSupplier rpm, Predicate<Block> blocks) {
    }

    /** A box of liquid, in blocks from the corner of the origin block. */
    public record Liquid(Supplier<FluidStack> fluid, float x0, float y0, float z0, float x1, float y1, float z1) {
    }

    /** A block outlined in a color. */
    public record Mark(int x, int y, int z, int argb) {
    }

    private final List<Block> blocks;
    private final Map<Long, Block> byPosition = new HashMap<>();
    private final Map<String, Part> parts;
    private final Map<String, Walls> walls;
    private final GuideWalls wallChoice;
    private final Look look;
    private final List<Rotor> rotors;
    private final List<Liquid> liquids;
    private final List<Mark> marks;
    private final Set<String> shell;
    @Nullable
    private final String id;
    private final List<Integer> layers;
    private Map<String, Integer> counts = Map.of();
    private int countsRevision = -1;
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
        this.walls = Map.copyOf(builder.walls);
        this.wallChoice = builder.wallChoice != null ? builder.wallChoice : new GuideWalls(true);
        this.look = builder.look;
        this.rotors = List.copyOf(builder.rotors);
        this.liquids = List.copyOf(builder.liquids);
        this.marks = List.copyOf(builder.marks);
        this.shell = Set.copyOf(builder.shell);
        this.id = builder.id;
        this.layers = blocks.stream().map(Block::y).distinct().sorted().toList();
        for (Block block : blocks) byPosition.put(BlockPos.asLong(block.x, block.y, block.z), block);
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
        return layers;
    }

    /** How many blocks the part has now: walls count as casing or as glass, whichever they are at the moment. */
    public int count(String part) {
        if (countsRevision != wallChoice.revision()) {
            Map<String, Integer> now = new HashMap<>();
            for (Block block : blocks) now.merge(partOf(block), 1, Integer::sum);
            counts = now;
            countsRevision = wallChoice.revision();
        }
        return counts.getOrDefault(part, 0);
    }

    /** The part the block counts as now: its own, or the glass part while it is a glass wall. */
    public String partOf(Block block) {
        return isGlass(block) ? walls.get(block.part).glassPart : block.part;
    }

    /** The block at (x, y, z), or null. */
    public @Nullable Block block(int x, int y, int z) {
        return byPosition.get(BlockPos.asLong(x, y, z));
    }

    /** True when the block is a wall, which can be casing or glass. */
    public boolean isWall(Block block) {
        return walls.containsKey(block.part);
    }

    /** True while the block is a wall made of glass. */
    public boolean isGlass(Block block) {
        return isWall(block) && wallChoice.isGlass(block.x, block.y, block.z);
    }

    /** The block's state before its {@link Look}: its own, or the glass of a glass wall. */
    public BlockState stateOf(Block block) {
        return (isGlass(block) ? walls.get(block.part).glass : block.state).get();
    }

    /** The state the block is drawn with, in the whole view or in a single layer. */
    public BlockState shown(Block block, boolean whole) {
        return look.shown(new View() {
            @Override
            public boolean whole() {
                return whole;
            }

            @Override
            public BlockState at(int x, int y, int z) {
                Block other = block(x, y, z);
                return other == null ? Blocks.AIR.defaultBlockState() : stateOf(other);
            }
        }, block, stateOf(block));
    }

    /** The kinds of walls. */
    public List<Walls> walls() {
        return List.copyOf(walls.values());
    }

    /** Which walls are glass; changing it changes the picture and the counts. */
    public GuideWalls wallChoice() {
        return wallChoice;
    }

    /** The turning groups. */
    public List<Rotor> rotors() {
        return rotors;
    }

    /** The liquids of the whole view. */
    public List<Liquid> liquids() {
        return liquids;
    }

    /** The outlined blocks. */
    public List<Mark> marks() {
        return marks;
    }

    /** True when the block belongs to the outside the reader can see through or hide. */
    public boolean isShell(Block block) {
        return shell.contains(block.part) || isWall(block);
    }

    /** True when some block belongs to the shell. */
    public boolean hasShell() {
        return !shell.isEmpty() || !walls.isEmpty();
    }

    /** The name the viewer keeps its angle, layer and zoom under, or null. */
    public @Nullable String id() {
        return id;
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
        private final Map<String, Walls> walls = new LinkedHashMap<>();
        @Nullable
        private GuideWalls wallChoice;
        private Look look = (view, block, state) -> state;
        private final List<Rotor> rotors = new ArrayList<>();
        private final List<Liquid> liquids = new ArrayList<>();
        private final List<Mark> marks = new ArrayList<>();
        private final Set<String> shell = new HashSet<>();
        @Nullable
        private String id;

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

        /**
         * Four arms of {@code length} blocks from (x, y, z), to the north, south, west and east, as a turbine's blades.
         * {@code state} gives each arm its own state for the direction it points to, so every blade faces outwards.
         */
        public Builder arms(int x, int y, int z, int length, Function<Direction, BlockState> state, String part) {
            for (Direction side : List.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)) {
                for (int i = 1; i <= length; i++) {
                    block(x + side.getStepX() * i, y, z + side.getStepZ() * i, () -> state.apply(side), part);
                }
            }
            return this;
        }

        /**
         * Lets the blocks of {@code part} be casing or glass. The viewer gets a button for all of them, and a click on
         * one switches only that block; while glass, it counts as {@code glassPart}. Call it once per kind of wall.
         */
        public Builder walls(String part, String glassPart, Supplier<BlockState> glass) {
            walls.put(part, new Walls(part, glassPart, glass));
            parts.computeIfAbsent(part, id -> new Part(id, Component.empty(), null));
            parts.computeIfAbsent(glassPart, id -> new Part(id, Component.empty(), null));
            return this;
        }

        /** Which walls are glass, kept by the mod; without it the structure starts with glass walls. */
        public Builder wallChoice(GuideWalls choice) {
            wallChoice = choice;
            return this;
        }

        /** How each block looks in the whole view and in a single layer; without it, always its own state. */
        public Builder look(Look look) {
            this.look = look;
            return this;
        }

        /**
         * The blocks of {@code parts} turn in the whole view, {@code rpm} turns a minute about the {@code axis} through
         * the middle of the block (x, y, z); a negative speed turns the other way. In a single layer they rest.
         */
        public Builder rotor(Direction.Axis axis, int x, int y, int z, DoubleSupplier rpm, String... parts) {
            Set<String> turning = Set.of(parts);
            return rotor(axis, x, y, z, rpm, block -> turning.contains(block.part));
        }

        /** The same for the blocks {@code blocks} accepts, for a plant with several rotors of the same parts. */
        public Builder rotor(Direction.Axis axis, int x, int y, int z, DoubleSupplier rpm, Predicate<Block> blocks) {
            rotors.add(new Rotor(axis, x, y, z, rpm, blocks));
            return this;
        }

        /**
         * A box of liquid seen in the whole view, from (x0, y0, z0) to (x1, y1, z1) in blocks: the block (2, 1, 3) goes
         * from 2, 1, 3 to 3, 2, 4. Boxes that touch are drawn as one liquid, and an open surface that lies exactly
         * between two blocks is pulled one pixel in, so it never shares a plane with a block's face. The fluid is read
         * every frame; an empty one is not drawn.
         */
        public Builder liquid(Supplier<FluidStack> fluid, double x0, double y0, double z0, double x1, double y1, double z1) {
            if (!(x1 > x0 && y1 > y0 && z1 > z0)) throw new IllegalArgumentException("Empty box of liquid");
            liquids.add(new Liquid(fluid, (float) x0, (float) y0, (float) z0, (float) x1, (float) y1, (float) z1));
            return this;
        }

        /** Outlines the block at (x, y, z), for an inlet or an outlet for instance. */
        public Builder mark(int x, int y, int z, int argb) {
            marks.add(new Mark(x, y, z, argb));
            return this;
        }

        /** Parts of the machine's outside, besides its walls: the reader can see through them or hide them. */
        public Builder shell(String... parts) {
            shell.addAll(List.of(parts));
            return this;
        }

        /**
         * A name to keep the reader's angle, layer and zoom under when the structure is built again, such as
         * {@code "mymod:calculator/reactor"}.
         */
        public Builder id(String id) {
            this.id = id;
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
