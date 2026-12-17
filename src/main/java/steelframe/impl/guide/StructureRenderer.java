package steelframe.impl.guide;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import java.util.ArrayList;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
//? if <26.3 {
import net.minecraft.client.renderer.MultiBufferSource;
//?}
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;
import steelframe.api.guide.GuideStructure;
//?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jspecify.annotations.Nullable;
import steelframe.api.guide.GuideStructure;
import steelframe.api.paint.Canvas;
import steelframe.impl.paint.SteelframePaint;
*///?}

/** Draws a guide structure (its blocks or its formed model) into its own picture on the page. From the DFM guide. */
//? if >=26.1 {
public final class StructureRenderer extends PictureInPictureRenderer<StructureRenderer.State> {

    /** The view: turned by {@code yaw} / {@code pitch}, one layer (0 = all) or one part (null = all). */
    public record State(GuideStructure structure, boolean formed, int layer, @Nullable String highlight, float yaw,
                        float pitch, int x0, int y0, int x1, int y1, float scale, @Nullable ScreenRectangle scissorArea,
                        @Nullable ScreenRectangle bounds) implements PictureInPictureRenderState {
        public State(GuideStructure structure, boolean formed, int layer, @Nullable String highlight, float yaw, float pitch,
                     int x0, int y0, int x1, int y1, float scale, @Nullable ScreenRectangle scissorArea) {
            this(structure, formed, layer, highlight, yaw, pitch, x0, y0, x1, y1, scale, scissorArea,
                    PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea));
        }
    }

    //? if <26.3 {
    public StructureRenderer(MultiBufferSource.BufferSource buffers) {
        super(buffers);
    }
    //?}

    @Override
    public Class<State> getRenderStateClass() {
        return State.class;
    }

    private static void rotate(PoseStack pose, org.joml.Quaternionfc rotation) {
        //? if >=26.3 {
        /*pose.rotate(rotation);
        *///?} else {
        pose.mulPose(rotation);
        //?}
    }

    @Override
    //? if >=26.3 {
    /*protected void renderToTexture(State state, PoseStack pose, SubmitNodeCollector collector) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
    *///?} else {
    protected void renderToTexture(State state, PoseStack pose) {
        var dispatcher = Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher();
        SubmitNodeCollector collector = dispatcher.getSubmitNodeStorage();
        Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_3D);
    //?}
        // the picture's Y grows downward and its Z is flipped: a half turn on X puts the world's up on top
        rotate(pose, Axis.XP.rotationDegrees(180));
        rotate(pose, Axis.XP.rotationDegrees(state.pitch()));
        rotate(pose, Axis.YP.rotationDegrees(state.yaw()));
        GuideStructure structure = state.structure();
        List<GuideStructure.Block> blocks = structure.blocks();
        float cx = center(blocks, 0), cy = center(blocks, 1), cz = center(blocks, 2);
        List<Integer> layers = structure.layers();
        if (state.formed() && structure.formed() != null) {
            float[] at = structure.formedPlacement();
            pose.pushPose();
            pose.translate(at[0] - cx, at[1] - cy, at[2] - cz);
            rotate(pose, Axis.YP.rotationDegrees(-at[3]));
            pose.translate(-0.5, -0.5, -0.5);
            collector.submitMultiLayerBlockModel(pose, List.of(BookRenderer.standalone(structure.formed())), false,
                    BlockModelRenderState.EMPTY_TINTS, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        } else {
            RandomSource random = RandomSource.create(42L);
            for (GuideStructure.Block block : blocks) {
                if (state.layer() != 0 && block.y() != layers.get(state.layer() - 1)) continue;
                if (state.highlight() != null && !block.part().equals(state.highlight())) continue;
                BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(block.state().get());
                List<BlockStateModelPart> parts = new ArrayList<>();
                model.collectParts(random, parts);
                pose.pushPose();
                pose.translate(block.x() - cx - 0.5, block.y() - cy - 0.5, block.z() - cz - 0.5);
                collector.submitMultiLayerBlockModel(pose, parts, model.hasMaterialFlag(BakedQuad.FLAG_TRANSLUCENT),
                        BlockModelRenderState.EMPTY_TINTS, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
            }
        }
        //? if <26.3 {
        dispatcher.renderAllFeatures();
        bufferSource.endBatch();
        //?}
    }

    /** The middle of the blocks on one axis. */
    private static float center(List<GuideStructure.Block> blocks, int axis) {
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (GuideStructure.Block block : blocks) {
            int v = axis == 0 ? block.x() : axis == 1 ? block.y() : block.z();
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        return blocks.isEmpty() ? 0 : (min + max) / 2.0F;
    }

    /** The structure is centered in the picture. */
    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0F;
    }

    @Override
    protected String getTextureLabel() {
        return "steelframe guide structure";
    }
}
//?} else {
/*public final class StructureRenderer {
    private StructureRenderer() {
    }

    public static void render(Canvas canvas, GuideStructure structure, boolean formed, int layer, @Nullable String highlight,
                              float yaw, float pitch, int x0, int y0, int x1, int y1, float scale) {
        GuiGraphics g = canvas.graphics();
        g.flush();
        SteelframePaint.enableScissor(g, x0, y0, x1, y1);
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, 150.0F);
        pose.scale(scale, -scale, scale);
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        Lighting.setupFor3DItems();
        RenderSystem.enableDepthTest();
        Minecraft mc = Minecraft.getInstance();
        var renderer = mc.getBlockRenderer().getModelRenderer();
        List<GuideStructure.Block> blocks = structure.blocks();
        float cx = center(blocks, 0), cy = center(blocks, 1), cz = center(blocks, 2);
        List<Integer> layers = structure.layers();
        if (formed && structure.formed() != null) {
            float[] at = structure.formedPlacement();
            pose.pushPose();
            pose.translate(at[0] - cx, at[1] - cy, at[2] - cz);
            pose.mulPose(Axis.YP.rotationDegrees(-at[3]));
            pose.translate(-0.5, -0.5, -0.5);
            BakedModel model = BookRenderer.standalone(structure.formed());
            renderer.renderModel(pose.last(), g.bufferSource().getBuffer(Sheets.cutoutBlockSheet()),
                    null, model, 1.0F, 1.0F, 1.0F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        } else {
            RandomSource random = RandomSource.create(42L);
            for (GuideStructure.Block block : blocks) {
                if (layer != 0 && block.y() != layers.get(layer - 1)) continue;
                if (highlight != null && !block.part().equals(highlight)) continue;
                BlockState blockState = block.state().get();
                BakedModel model = mc.getBlockRenderer().getBlockModel(blockState);
                pose.pushPose();
                pose.translate(block.x() - cx - 0.5, block.y() - cy - 0.5, block.z() - cz - 0.5);
                for (RenderType renderType : model.getRenderTypes(blockState, random, ModelData.EMPTY)) {
                    renderer.renderModel(pose.last(), g.bufferSource().getBuffer(renderType),
                            blockState, model, 1.0F, 1.0F, 1.0F, LightTexture.FULL_BRIGHT,
                            OverlayTexture.NO_OVERLAY, ModelData.EMPTY, renderType);
                }
                pose.popPose();
            }
        }
        g.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
        g.disableScissor();
    }

    private static float center(List<GuideStructure.Block> blocks, int axis) {
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (GuideStructure.Block block : blocks) {
            int v = axis == 0 ? block.x() : axis == 1 ? block.y() : block.z();
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        return blocks.isEmpty() ? 0 : (min + max) / 2.0F;
    }
}
*///?}
