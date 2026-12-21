package steelframe.impl.guide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.world.level.CardinalLighting;
//?} else {
/*import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.world.level.BlockAndTintGetter;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;
import steelframe.api.guide.GuideStructure;

/**
 * The faces of a structure as it is being viewed, worked out once and drawn until the view, the walls or the game's
 * models change. Faces nobody can see are left out: those against a solid block and those between two equal full blocks.
 */
final class StructureMesh {

    /** The outside of the machine: as it is, see-through, or not drawn at all in the whole view. */
    enum Shell {
        SOLID, CLEAR, HIDDEN
    }

    /** What the mesh was made for; another key needs another mesh. */
    record Key(GuideStructure structure, StructureGeometry.Filter filter, Shell shell, int walls, Object models) {
    }

    /** The faces of one block that share a render type. */
    record Cell(int x, int y, int z, List<BakedQuad> quads) {
    }

    /** The surface of every box of one fluid. */
    record Liquid(Supplier<FluidStack> fluid, List<StructureGeometry.Face> faces) {
    }

    /** Cells by render type; {@code clear} ones are drawn see-through. */
    static final class Group {
        final Map<RenderType, List<Cell>> solid = new LinkedHashMap<>();
        final List<Cell> clear = new ArrayList<>();

        boolean isEmpty() {
            return solid.isEmpty() && clear.isEmpty();
        }
    }

    final Key key;
    final StructureGeometry.Bounds bounds;
    /** What stands still. */
    final Group still = new Group();
    /** What turns, one group per rotor of the structure (empty groups in a single layer). */
    final List<Group> turning = new ArrayList<>();
    final List<Liquid> liquids = new ArrayList<>();
    final List<GuideStructure.Mark> marks = new ArrayList<>();
    /** Faces kept, for the tests. */
    int faces;

    static Key key(GuideStructure structure, StructureGeometry.Filter filter, Shell shell) {
        return new Key(structure, filter, shell, structure.wallChoice().revision(), models());
    }

    /** Something that is replaced when the game loads its models again. */
    private static Object models() {
        //? if >=26.1 {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet();
        //?} else {
        /*return Minecraft.getInstance().getModelManager().getMissingModel();
        *///?}
    }

    StructureMesh(Key key) {
        this.key = key;
        GuideStructure structure = key.structure;
        StructureGeometry.Filter filter = key.filter;
        boolean whole = filter.whole();
        bounds = StructureGeometry.Bounds.of(structure.blocks());
        structure.rotors().forEach(rotor -> turning.add(new Group()));

        Map<BlockPos, BlockState> looks = new HashMap<>();
        Map<BlockPos, Drawn> drawn = new LinkedHashMap<>();
        for (GuideStructure.Block block : structure.blocks()) {
            boolean shows = filter.shows(structure, block);
            if (!whole && !shows) continue;
            BlockPos pos = new BlockPos(block.x(), block.y(), block.z());
            BlockState state = structure.shown(block, whole);
            looks.put(pos, state);
            if (!shows || state.isAir()) continue;
            boolean clear = whole && key.shell == Shell.CLEAR && structure.isShell(block);
            drawn.put(pos, new Drawn(state, whole ? rotor(structure, block) : -1, clear));
        }
        Surroundings all = new Surroundings(looks);
        drawn.forEach((pos, block) -> {
            Group group = block.rotor < 0 ? still : turning.get(block.rotor);
            // a model that looks at its neighbours finds none in a single layer: every block stands on its own
            Surroundings around = whole ? all : new Surroundings(Map.of(pos, block.state));
            add(group, around, pos, block, drawn);
        });

        if (whole && filter.part() == null) {
            List<List<StructureGeometry.Face>> surfaces = StructureGeometry.surfaces(structure.liquids());
            Map<Supplier<FluidStack>, List<StructureGeometry.Face>> byFluid = new LinkedHashMap<>();
            for (int i = 0; i < surfaces.size(); i++) {
                byFluid.computeIfAbsent(structure.liquids().get(i).fluid(), fluid -> new ArrayList<>()).addAll(surfaces.get(i));
            }
            byFluid.forEach((fluid, faces) -> liquids.add(new Liquid(fluid, faces)));
        }
        for (GuideStructure.Mark mark : structure.marks()) {
            if (drawn.containsKey(new BlockPos(mark.x(), mark.y(), mark.z()))) marks.add(mark);
        }
    }

    private record Drawn(BlockState state, int rotor, boolean clear) {
    }

    private static int rotor(GuideStructure structure, GuideStructure.Block block) {
        for (int i = 0; i < structure.rotors().size(); i++) {
            if (structure.rotors().get(i).blocks().test(block)) return i;
        }
        return -1;
    }

    /** True when the neighbour covers this side of the block. */
    private static boolean covered(Drawn block, BlockPos pos, Direction side, Map<BlockPos, Drawn> drawn) {
        if (block.rotor >= 0) return false;
        BlockPos beside = pos.relative(side);
        Drawn other = drawn.get(beside);
        if (other == null || other.rotor >= 0 || other.clear && !block.clear) return false;
        if (other.state.is(block.state.getBlock()) && full(block.state) && full(other.state)) return true;
        //? if >=26.1 {
        return !Block.shouldRenderFace(block.state, other.state, side);
        //?} else {
        /*return !Block.shouldRenderFace(block.state, new Surroundings(Map.of(pos, block.state, beside, other.state)), pos, side, beside);
        *///?}
    }

    private static boolean full(BlockState state) {
        return state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    private void add(Group group, Surroundings around, BlockPos pos, Drawn block, Map<BlockPos, Drawn> drawn) {
        RandomSource random = RandomSource.create(42L);
        Map<RenderType, List<BakedQuad>> quads = new LinkedHashMap<>();
        //? if >=26.1 {
        List<BlockStateModelPart> parts = new ArrayList<>();
        Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(block.state)
                .collectParts(around, pos, block.state, random, parts);
        for (Direction side : SIDES) {
            if (side != null && covered(block, pos, side, drawn)) continue;
            for (BlockStateModelPart part : parts) {
                for (BakedQuad quad : part.getQuads(side)) {
                    RenderType type = quad.materialInfo().layer().translucent() ? StructureRenderer.translucent()
                            : quad.materialInfo().itemRenderType();
                    quads.computeIfAbsent(type, key -> new ArrayList<>()).add(quad);
                }
            }
        }
        //?} else {
        /*var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(block.state);
        ModelData data = model.getModelData(around, pos, block.state, ModelData.EMPTY);
        for (RenderType chunkType : model.getRenderTypes(block.state, random, data)) {
            RenderType type = chunkType == RenderType.translucent() ? StructureRenderer.translucent()
                    : RenderTypeHelper.getEntityRenderType(chunkType, true);
            for (Direction side : SIDES) {
                if (side != null && covered(block, pos, side, drawn)) continue;
                random.setSeed(42L);
                quads.computeIfAbsent(type, key -> new ArrayList<>())
                        .addAll(model.getQuads(block.state, side, random, data, chunkType));
            }
        }
        *///?}
        quads.forEach((type, list) -> {
            if (list.isEmpty()) return;
            faces += list.size();
            Cell cell = new Cell(pos.getX(), pos.getY(), pos.getZ(), list);
            if (block.clear) group.clear.add(cell);
            else group.solid.computeIfAbsent(type, key -> new ArrayList<>()).add(cell);
        });
    }

    /** Every side of a block, and null for the faces that belong to none. */
    private static final @Nullable Direction[] SIDES = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH,
            Direction.WEST, Direction.EAST, null};

    /** The structure as a small world, for models that look at their neighbours. */
    private record Surroundings(Map<BlockPos, BlockState> states) implements BlockAndTintGetter {

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return states.getOrDefault(pos, Blocks.AIR.defaultBlockState());
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Override
        public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public int getBlockTint(BlockPos pos, ColorResolver color) {
            return -1;
        }

        @Override
        public int getHeight() {
            return 4096;
        }

        //? if >=26.1 {
        @Override
        public int getMinY() {
            return -2048;
        }

        @Override
        public CardinalLighting cardinalLighting() {
            return CardinalLighting.DEFAULT;
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return LevelLightEngine.EMPTY;
        }
        //?} else {
        /*@Override
        public int getMinBuildHeight() {
            return -2048;
        }

        @Override
        public float getShade(Direction side, boolean shade) {
            return 1.0F;
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return Minecraft.getInstance().level.getLightEngine();
        }
        *///?}
    }
}
