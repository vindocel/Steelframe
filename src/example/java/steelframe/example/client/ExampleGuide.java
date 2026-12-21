package steelframe.example.client;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import steelframe.api.guide.Guide;
import steelframe.api.guide.GuideStructure;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import steelframe.example.SteelframeExample;

/** The example mod's guide book, built with the library's guide builder. */
final class ExampleGuide {

    private ExampleGuide() {
    }

    /** A 3×3×3 frame of iron with glass sides and the machine in the middle; its formed view is the machine. */
    private static GuideStructure structure() {
        GuideStructure.Builder builder = GuideStructure.builder();
        for (int y = -1; y <= 1; y++) {
            for (int z = -1; z <= 1; z++) {
                for (int x = -1; x <= 1; x++) {
                    int edges = (Math.abs(x) == 1 ? 1 : 0) + (Math.abs(y) == 1 ? 1 : 0) + (Math.abs(z) == 1 ? 1 : 0);
                    if (edges == 0) {
                        builder.block(x, y, z, () -> SteelframeExample.MACHINE.get().defaultBlockState(), "core");
                    } else if (edges == 1) {
                        builder.block(x, y, z, Blocks.GLASS::defaultBlockState, "glass");
                    } else {
                        builder.block(x, y, z, Blocks.IRON_BLOCK::defaultBlockState, "frame");
                    }
                }
            }
        }
        String g = "guide.steelframe_example.structure.";
        return builder.part("frame", Component.translatable(g + "frame"), null)
                .part("glass", Component.translatable(g + "glass"), null)
                .part("core", Component.translatable(g + "core"), null)
                .formed(FORMED, 0, 0, 0, 0)
                .build();
    }

    /**
     * A small working plant of vanilla blocks, with everything the viewer can show: walls that are casing or glass (click
     * one), bars that connect in the whole view and stand alone in a layer, water in the corners and a turning rotor.
     */
    private static GuideStructure plant() {
        GuideStructure.Builder builder = GuideStructure.builder().id(SteelframeExample.MOD_ID + ":plant");
        for (int y = 0; y < 5; y++) {
            for (int z = 0; z < 7; z++) {
                for (int x = 0; x < 7; x++) {
                    int edges = (x == 0 || x == 6 ? 1 : 0) + (y == 0 || y == 4 ? 1 : 0) + (z == 0 || z == 6 ? 1 : 0);
                    if (x == 0 && y == 1 && z == 3) {
                        builder.block(x, y, z, Blocks.GOLD_BLOCK::defaultBlockState, "port").mark(x, y, z, 0xFF57C75E);
                    } else if (edges > 0) {
                        builder.block(x, y, z, Blocks.IRON_BLOCK::defaultBlockState, edges > 1 ? "edges" : "walls");
                    } else if ((x == 1 || x == 5) && (z == 1 || z == 5) || y == 1 && (z == 1 || z == 5)) {
                        builder.block(x, y, z, Blocks.IRON_BARS::defaultBlockState, "bars");
                    }
                }
            }
        }
        for (int x : new int[]{1, 5}) {
            for (int z : new int[]{1, 5}) {
                builder.liquid(() -> new FluidStack(Fluids.WATER, 1000), x + 1 / 16.0, 1, z + 1 / 16.0, x + 15 / 16.0, 3.5, z + 15 / 16.0);
            }
        }
        for (int y = 1; y <= 3; y++) builder.block(3, y, 3, () -> log(Direction.Axis.Y), "shaft");
        for (int y = 2; y <= 3; y++) builder.arms(3, y, 3, 2, side -> log(side.getAxis()), "blades");
        String g = "guide.steelframe_example.plant.";
        for (String part : new String[]{"edges", "walls", "windows", "port", "bars", "shaft", "blades"}) {
            builder.part(part, Component.translatable(g + part), null);
        }
        return builder.walls("walls", "windows", Blocks.GLASS::defaultBlockState)
                .shell("edges", "port")
                .rotor(Direction.Axis.Y, 3, 1, 3, () -> 20, "shaft", "blades")
                .look((view, block, state) -> view.whole() && state.is(Blocks.IRON_BARS) ? connected(view, block, state) : state)
                .build();
    }

    private static BlockState log(Direction.Axis axis) {
        return Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, axis);
    }

    /** Bars joined to the bars beside them. */
    private static BlockState connected(GuideStructure.View view, GuideStructure.Block block, BlockState state) {
        return state.setValue(BlockStateProperties.NORTH, view.at(block.x(), block.y(), block.z() - 1).is(Blocks.IRON_BARS))
                .setValue(BlockStateProperties.SOUTH, view.at(block.x(), block.y(), block.z() + 1).is(Blocks.IRON_BARS))
                .setValue(BlockStateProperties.WEST, view.at(block.x() - 1, block.y(), block.z()).is(Blocks.IRON_BARS))
                .setValue(BlockStateProperties.EAST, view.at(block.x() + 1, block.y(), block.z()).is(Blocks.IRON_BARS));
    }

    /** The formed view's model, loaded as a standalone model ({@code "namespace:path"}). */
    static final String FORMED = SteelframeExample.MOD_ID + ":block/example_machine";

    static Guide create() {
        String g = "guide.steelframe_example.";
        return Guide.builder(SteelframeExample.GUIDE_ID)
                .book("steelframe:textures/block/guide_book.png")
                .pageArrows(Guide.PageArrows.of(arrow("page_forward"), arrow("page_forward_highlighted"),
                        arrow("page_backward"), arrow("page_backward_highlighted")))
                .chapter("start", () -> new ItemStack(SteelframeExample.MACHINE_ITEM.get()), chapter -> chapter
                        .text(g + "start.welcome", "example_machine", "minecraft:redstone")
                        .crafting("example_machine")
                        .tip(g + "tip", g + "start.tip"))
                .chapter("screen", () -> new ItemStack(Items.REDSTONE_TORCH), chapter -> chapter
                        .text(g + "screen.intro", "example_machine")
                        .heading(g + "screen.controls")
                        .item(() -> new ItemStack(Items.LEVER), g + "screen.switch")
                        .item(() -> new ItemStack(Items.COMPARATOR), g + "screen.mode")
                        .heading(g + "screen.colors")
                        .text(g + "screen.colors.text")
                        .items(() -> List.of(new ItemStack(Items.REDSTONE), new ItemStack(Items.LAPIS_LAZULI),
                                new ItemStack(Items.EMERALD), new ItemStack(Items.GOLD_INGOT)))
                        .warning(g + "warning", g + "screen.warning"))
                .chapter("structure", () -> new ItemStack(Items.IRON_BLOCK), chapter -> chapter
                        .text(g + "structure.intro")
                        .structure(structure())
                        .text(g + "plant.intro")
                        .structure(plant()))
                .chapter("modes", () -> new ItemStack(Items.CLOCK), chapter -> chapter
                        .text(g + "modes.intro")
                        .table(List.of(Component.translatable(g + "modes.mode"), Component.translatable(g + "modes.gain")),
                                new float[]{2, 1}, () -> List.of(
                                        List.of(Component.translatable("screen.steelframe_example.mode.0").getString(), gain(1)),
                                        List.of(Component.translatable("screen.steelframe_example.mode.1").getString(), gain(2)),
                                        List.of(Component.translatable("screen.steelframe_example.mode.2").getString(), gain(3))))
                        .link(g + "link", g + "modes.link", "https://github.com/vindocel/Steelframe"))
                .chapter("processing", () -> new ItemStack(Items.FURNACE), chapter -> chapter
                        .expandable("cooking", g + "processing.note", g + "processing.summary", g + "processing.details")
                        .cooking("minecraft:iron_ingot_from_smelting_raw_iron", "minecraft:iron_ingot_from_blasting_raw_iron")
                        .process(Component.translatable(g + "processing.stone"),
                                () -> new ItemStack(Items.STONE), () -> new ItemStack(Items.STONECUTTER),
                                () -> new ItemStack(Items.STONE_BRICKS)))
                .build();
    }

    private static String arrow(String name) {
        return "steelframe:textures/gui/guide/" + name + ".png";
    }

    private static String gain(int multiplier) {
        var gain = steelframe.example.ExampleConfig.GAIN;
        int base = steelframe.example.ExampleConfig.SERVER_SPEC.isLoaded() ? gain.get() : gain.getDefault();
        return (base * multiplier) + " FE/t";
    }
}
