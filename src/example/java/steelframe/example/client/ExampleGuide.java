package steelframe.example.client;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import steelframe.api.guide.Guide;
import steelframe.api.guide.GuideStructure;
import net.minecraft.world.level.block.Blocks;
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

    /** The formed view's model, loaded as a standalone model. */
    static final Identifier FORMED = Identifier.fromNamespaceAndPath(SteelframeExample.MOD_ID, "block/example_machine");

    static Guide create() {
        String g = "guide.steelframe_example.";
        return Guide.builder(SteelframeExample.GUIDE_ID)
                .book(Identifier.parse("steelframe:textures/block/guide_book.png"),
                        Identifier.parse("steelframe:item/guide_book"))
                .pageArrows(new Guide.PageArrows(arrow("page_forward"), arrow("page_forward_highlighted"),
                        arrow("page_backward"), arrow("page_backward_highlighted")))
                .chapter("start", () -> new ItemStack(SteelframeExample.MACHINE_ITEM.get()), chapter -> chapter
                        .text(g + "start.welcome", "example_machine", "minecraft:redstone")
                        .crafting(Identifier.fromNamespaceAndPath(SteelframeExample.MOD_ID, "example_machine"))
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
                        .structure(structure()))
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
                        .cooking(Identifier.parse("minecraft:iron_ingot_from_smelting_raw_iron"),
                                Identifier.parse("minecraft:iron_ingot_from_blasting_raw_iron"))
                        .process(Component.translatable(g + "processing.stone"),
                                () -> new ItemStack(Items.STONE), () -> new ItemStack(Items.STONECUTTER),
                                () -> new ItemStack(Items.STONE_BRICKS)))
                .build();
    }

    private static Identifier arrow(String name) {
        return Identifier.fromNamespaceAndPath("steelframe", "textures/gui/guide/" + name + ".png");
    }

    private static String gain(int multiplier) {
        var gain = steelframe.example.ExampleConfig.GAIN;
        int base = steelframe.example.ExampleConfig.SERVER_SPEC.isLoaded() ? gain.get() : gain.getDefault();
        return (base * multiplier) + " FE/t";
    }
}
