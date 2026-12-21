package steelframe.gametest;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;
import steelframe.api.guide.GuideStructure;
import steelframe.api.guide.GuideWalls;
import steelframe.api.theme.Metal;
import steelframe.impl.guide.StructureGeometry;

/** Checks of the structure viewer that need no client, shared by the GameTests of every Minecraft version. */
final class StructurePreview {

    private StructurePreview() {
    }

    /** A 5x5x5 machine with its corner at the origin: edges, walls, a shaft and four arms. */
    private static GuideStructure machine(GuideWalls walls) {
        GuideStructure.Builder builder = GuideStructure.builder();
        for (int x = 0; x < 5; x++) {
            for (int y = 0; y < 5; y++) {
                for (int z = 0; z < 5; z++) {
                    int edges = (x % 4 == 0 ? 1 : 0) + (y % 4 == 0 ? 1 : 0) + (z % 4 == 0 ? 1 : 0);
                    if (edges > 0) builder.block(x, y, z, Blocks.IRON_BLOCK::defaultBlockState, edges > 1 ? "edges" : "walls");
                }
            }
        }
        builder.block(2, 2, 2, Blocks.OAK_LOG::defaultBlockState, "shaft");
        builder.arms(2, 2, 2, 1, side -> Blocks.OAK_LOG.defaultBlockState()
                .setValue(BlockStateProperties.AXIS, side.getAxis()), "arms");
        return builder.walls("walls", "glass", Blocks.GLASS::defaultBlockState).wallChoice(walls).shell("edges")
                .look((view, block, state) -> view.whole() ? state : Blocks.STONE.defaultBlockState()).build();
    }

    /** The first problem found, or null. */
    static @Nullable String problem() {
        int[] changes = {0};
        GuideWalls walls = new GuideWalls(true).onChange(() -> changes[0]++);
        GuideStructure machine = machine(walls);
        if (machine.count("glass") != 54 || machine.count("walls") != 0 || machine.count("edges") != 44) return "wrong first counts";

        // looking from the south, a little above: the middle of the picture is the middle of the south wall
        var whole = new StructureGeometry.Filter(null, null, false);
        GuideStructure.Block hit = StructureGeometry.pick(machine, whole, 0, 0, 0, 0);
        if (hit == null || hit.x() != 2 || hit.y() != 2 || hit.z() != 4) return "the south wall is not under the pointer: " + hit;
        hit = StructureGeometry.pick(machine, whole, 0, 0, 1, -1);
        if (hit == null || hit.x() != 3 || hit.y() != 3 || hit.z() != 4) return "right and up are not east and up: " + hit;
        hit = StructureGeometry.pick(machine, whole, 0, 90, 1, 1);
        if (hit == null || hit.x() != 3 || hit.y() != 4 || hit.z() != 3) return "from above, the roof is not under the pointer: " + hit;
        hit = StructureGeometry.pick(machine, whole, 90, 0, 1, 0);
        if (hit == null || hit.x() != 0 || hit.z() != 3) return "a quarter turn does not show the west side: " + hit;
        if (StructureGeometry.pick(machine, whole, 0, 0, 4, 0) != null) return "something is picked outside the machine";
        var layer = new StructureGeometry.Filter(2, null, false);
        hit = StructureGeometry.pick(machine, layer, 0, 89, 0, 0);
        if (hit == null || !hit.part().equals("shaft")) return "a layer does not open the inside: " + hit;
        hit = StructureGeometry.pick(machine, new StructureGeometry.Filter(null, null, true), 0, 0, 0, 0);
        if (hit == null || !hit.part().equals("arms")) return "a hidden casing is still picked: " + hit;

        // a click switches one block, and the counts follow
        walls.toggle(2, 2, 4);
        if (machine.count("glass") != 53 || machine.count("walls") != 1 || changes[0] != 1) return "the counts do not follow a click";
        if (!machine.stateOf(machine.block(2, 2, 4)).is(Blocks.IRON_BLOCK)) return "the switched wall is not casing";
        if (!machine.stateOf(machine.block(1, 2, 4)).is(Blocks.GLASS)) return "a neighbour was switched too";
        walls.toggle(0, 0, 0);
        if (machine.count("edges") != 44) return "an edge became glass";
        if (machine(walls).count("walls") != 1) return "the choice is lost when the structure is built again";
        walls.setAll(false);
        if (walls.mixed() || machine.count("walls") != 54 || machine.count("glass") != 0) return "all walls did not become casing";

        if (!machine.shown(machine.block(0, 0, 0), true).is(Blocks.IRON_BLOCK) || !machine.shown(machine.block(0, 0, 0), false).is(Blocks.STONE)) {
            return "the look does not tell the whole view from a layer";
        }
        for (Direction side : List.of(Direction.NORTH, Direction.EAST)) {
            BlockState arm = machine.stateOf(machine.block(2 + side.getStepX(), 2, 2 + side.getStepZ()));
            if (arm.getValue(BlockStateProperties.AXIS) != side.getAxis()) return "the arm to the " + side + " does not point outwards";
        }
        String metals = metalHover();
        return metals != null ? metals : liquids();
    }

    /** The frame colors the hover outline on every metal but the steel; each stands apart from the resting outline. */
    static @Nullable String metalHover() {
        for (Metal metal : List.of(Metal.DARK_GREY, Metal.LIGHT_BLUE_GREY, Metal.REDDISH_BROWN, Metal.WARM_WHITE, Metal.MEDIUM_GREY)) {
            int r = metal.hover() >> 16 & 0xFF, g = metal.hover() >> 8 & 0xFF, b = metal.hover() & 0xFF;
            if (metal.hover() >>> 24 != 0xFF || Math.max(r, Math.max(g, b)) < 0x80) return "the hover color of " + metal + " is too dark";
            int br = metal.body() >> 16 & 0xFF, bb = metal.body() & 0xFF;
            if (Integer.signum(r - b) != Integer.signum(br - bb)) return "the hover color of " + metal + " left the hue of the frame";
        }
        return null;
    }

    private static @Nullable String liquids() {
        List<GuideStructure.Liquid> boxes = new ArrayList<>();
        java.util.function.Supplier<FluidStack> water = () -> new FluidStack(Fluids.WATER, 1000);
        boxes.add(new GuideStructure.Liquid(water, 0, 0, 0, 1, 1, 1));
        boxes.add(new GuideStructure.Liquid(water, 0, 1, 0, 1, 1.5F, 1));
        var surfaces = StructureGeometry.surfaces(boxes);
        if (surfaces.get(0).size() != 5 || surfaces.get(1).size() != 5) return "a surface is drawn between two joined liquids";
        for (var faces : surfaces) {
            for (var face : faces) {
                if (Math.abs(face.plane() - Math.round(face.plane())) < 0.001F) return "a liquid shares a plane with a block: " + face;
            }
        }
        // a narrow column on a wide one leaves a ring uncovered
        boxes.set(1, new GuideStructure.Liquid(water, 0.25F, 1, 0.25F, 0.75F, 1.5F, 0.75F));
        double top = StructureGeometry.surfaces(boxes).get(0).stream().filter(face -> face.axis() == 1 && face.positive())
                .mapToDouble(face -> (face.u1() - face.u0()) * (face.v1() - face.v0())).sum();
        double open = (14 / 16.0) * (14 / 16.0) - 0.25;
        return Math.abs(top - open) < 0.001 ? null : "a partly covered surface is " + top + " instead of " + open;
    }
}
