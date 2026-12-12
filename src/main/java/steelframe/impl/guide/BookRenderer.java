package steelframe.impl.guide;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * Draws a guide book from its model's parts: standing upright with the cover to the front, and opening like the
 * model's animation when the local player uses it (see {@link BookAnimation}). Every part pivots on the spine.
 * The item model uses it everywhere but in the GUI, which shows the flat icon. From the Dimensional Flux Guide.
 */
public final class BookRenderer implements SpecialModelRenderer<BookAnimation.Pose> {
    public static final Identifier ID = steelframe.api.Steelframe.id("guide_book");
    /** The library's own steel book. */
    public static final Identifier DEFAULT_MODEL = steelframe.api.Steelframe.id("item/guide_book");
    private static final List<String> PARTS = List.of("back_cover", "front_cover", "leaf_1", "leaf_2", "spine");
    /** Half the width of the closed book, in pixels: the closed book is centered, the open one on its spine. */
    private static final float CLOSED_HALF_WIDTH = 4.1F;

    /** The folder of this book's five part models. */
    private final Identifier folder;

    private BookRenderer(Identifier folder) {
        this.folder = folder;
    }

    private Identifier part(String name) {
        return folder.withSuffix("/" + name);
    }

    /** One key per part: standalone model keys are compared by identity. */
    private static final Map<Identifier, StandaloneModelKey<BlockStateModelPart>> KEYS = new ConcurrentHashMap<>();

    private static StandaloneModelKey<BlockStateModelPart> key(Identifier id) {
        return KEYS.computeIfAbsent(id, k -> new StandaloneModelKey<>((ModelDebugName) k::toString));
    }

    /** A model loaded as a standalone model (book parts, formed structures). */
    static BlockStateModelPart standalone(Identifier id) {
        return Minecraft.getInstance().getModelManager().getStandaloneModel(key(id));
    }

        /** Loads the parts of every book model folder (the library's and each registered guide's) as standalone models. */
    public static void registerModels(ModelEvent.RegisterStandalone event) {
        java.util.Set<Identifier> folders = new java.util.LinkedHashSet<>();
        folders.add(DEFAULT_MODEL);
        steelframe.api.guide.Guides.all().forEach(guide -> folders.add(guide.bookModel()));
        for (Identifier model : steelframe.api.guide.Guides.models()) {
            event.register(key(model), SimpleUnbakedStandaloneModel.simpleModelWrapper(model));
        }
        for (Identifier folder : folders) {
            for (String name : PARTS) {
                Identifier id = folder.withSuffix("/" + name);
                event.register(key(id), SimpleUnbakedStandaloneModel.simpleModelWrapper(id));
            }
        }
    }

    /** Only the book in the local player's own hand opens. */
    @Override
    public BookAnimation.@Nullable Pose extractArgument(ItemStack stack) {
        LocalPlayer player = Minecraft.getInstance().player;
        boolean held = player != null && (stack == player.getMainHandItem() || stack == player.getOffhandItem());
        return held ? BookAnimation.pose() : BookAnimation.Pose.CLOSED;
    }

    @Override
    public void submit(BookAnimation.@Nullable Pose argument, PoseStack pose, SubmitNodeCollector collector, int light,
                       int overlay, boolean hasFoil, int outlineColor) {
        BookAnimation.Pose p = argument != null ? argument : BookAnimation.Pose.CLOSED;
        pose.pushPose();
        // the parts are modeled lying with the cover up; stand the book up with the cover to the front
        pose.translate(0.5, 0.5, 0.5);
        rotate(pose, Axis.XP.rotationDegrees(90));
        pose.translate(-CLOSED_HALF_WIDTH / 16.0 * (1.0F - p.openness()), 0, 0);
        pose.translate(-0.5, -0.5, -0.5);
        part(pose, collector, part("back_cover"), 0, 0, light, overlay);
        part(pose, collector, part("front_cover"), p.cover(), 0, light, overlay);
        part(pose, collector, part("leaf_1"), p.leaf1(), 0, light, overlay);
        part(pose, collector, part("leaf_2"), p.leaf2(), 0, light, overlay);
        part(pose, collector, part("spine"), p.spine(), p.spineDrop(), light, overlay);
        pose.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (int corner = 0; corner < 8; corner++) {
            output.accept(new Vector3f(corner & 1, (corner >> 1) & 1, (corner >> 2) & 1));
        }
    }

    /** A part turned around the spine (the block center) by {@code angle} degrees and moved down by {@code drop} pixels. */
    private static void part(PoseStack pose, SubmitNodeCollector collector, Identifier model, float angle, float drop,
                             int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.5 + drop / 16.0, 0.5);
        rotate(pose, Axis.ZP.rotationDegrees(angle));
        pose.translate(-0.5, -0.5, -0.5);
        BlockStateModelPart part = Minecraft.getInstance().getModelManager().getStandaloneModel(key(model));
        collector.submitMultiLayerBlockModel(pose, List.of(part), false, BlockModelRenderState.EMPTY_TINTS, light, overlay, 0);
        pose.popPose();
    }

    private static void rotate(PoseStack pose, org.joml.Quaternionfc rotation) {
        //? if >=26.3 {
        /*pose.rotate(rotation);
        *///?} else {
        pose.mulPose(rotation);
        //?}
    }

    /** The item model's {@code "type": "steelframe:guide_book"}, with the optional {@code "model"} folder of its parts. */
    public record Unbaked(Identifier model) implements SpecialModelRenderer.Unbaked<BookAnimation.Pose> {
        public static final MapCodec<Unbaked> MAP_CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(
                instance -> instance.group(Identifier.CODEC.optionalFieldOf("model", DEFAULT_MODEL).forGetter(Unbaked::model))
                        .apply(instance, Unbaked::new));

        @Override
        public SpecialModelRenderer<BookAnimation.Pose> bake(SpecialModelRenderer.BakingContext context) {
            return new BookRenderer(model);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
