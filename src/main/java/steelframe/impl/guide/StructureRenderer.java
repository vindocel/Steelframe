package steelframe.impl.guide;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
//? if <26.3 {
import net.minecraft.client.renderer.MultiBufferSource;
//?}
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.LightCoordsUtil;
//?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import steelframe.api.paint.Canvas;
import steelframe.impl.paint.SteelframePaint;
*///?}
import net.minecraft.core.Direction;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;
import steelframe.api.guide.GuideStructure;

/**
 * Draws a guide structure (its {@link StructureMesh} or its formed model) into its own picture on the page. From the
 * DFM guide; layers, liquids and turning rotors follow the Bigger Reactors Rework showcase page.
 */
//? if >=26.1 {
public final class StructureRenderer extends PictureInPictureRenderer<StructureRenderer.State> {
//?} else {
/*public final class StructureRenderer {
*///?}

    /** How strongly a see-through casing is drawn (0 to 255). */
    private static final int CLEAR_ALPHA = 41;
    private static final float OUTLINE = 0.015F;

    /**
     * One frame of the viewer.
     *
     * @param mesh   the faces to draw, or null for the formed model
     * @param angles the angle of each rotor, in degrees
     * @param marks  the outlined blocks
     * @param scale  GUI pixels per block
     * @param panX   how far the picture is moved, in GUI pixels
     */
    public record Scene(GuideStructure structure, @Nullable StructureMesh mesh, float[] angles, List<GuideStructure.Mark> marks,
                        float yaw, float pitch, float scale, float panX, float panY) {
    }

    /** One render type holds everything see-through, so it is all sorted together. */
    static RenderType translucent() {
        //? if >=26.3 {
        /*return RenderTypes.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS);
        *///?} else if >=26.1 {
        return RenderTypes.entityTranslucentCullItemTarget(TextureAtlas.LOCATION_BLOCKS);
        //?} else {
        /*return RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS);
        *///?}
    }

    /** Where the faces of one render type go. */
    private interface Output {
        void draw(PoseStack pose, RenderType type, Geometry geometry);
    }

    private interface Geometry {
        void write(PoseStack.Pose pose, VertexConsumer buffer);
    }

    private static void rotate(PoseStack pose, Axis axis, float degrees) {
        //? if >=26.3 {
        /*pose.rotate(axis.rotationDegrees(degrees));
        *///?} else {
        pose.mulPose(axis.rotationDegrees(degrees));
        //?}
    }

    /**
     * Keeps the structure inside {@code room} units of depth, however far it is zoomed in. Only positions are squeezed,
     * so the light on the faces does not change.
     */
    private static void squeeze(PoseStack pose, Scene scene, float unitsPerBlock, float room) {
        float depth = StructureGeometry.Bounds.of(scene.structure.blocks()).radius() * unitsPerBlock;
        if (depth > room) pose.last().pose().scale(1, 1, room / depth);
    }

    /** Draws the mesh; the pose has the view's turn applied and its origin at the center of the structure. */
    private static void drawMesh(Scene scene, PoseStack pose, Output output) {
        StructureMesh mesh = scene.mesh;
        pose.pushPose();
        pose.translate(-mesh.bounds.centerX(), -mesh.bounds.centerY(), -mesh.bounds.centerZ());
        drawGroup(mesh.still, pose, output);
        for (int i = 0; i < mesh.turning.size(); i++) {
            if (mesh.turning.get(i).isEmpty()) continue;
            GuideStructure.Rotor rotor = scene.structure.rotors().get(i);
            pose.pushPose();
            pose.translate(rotor.x() + 0.5F, rotor.y() + 0.5F, rotor.z() + 0.5F);
            rotate(pose, rotor.axis() == Direction.Axis.X ? Axis.XP : rotor.axis() == Direction.Axis.Y ? Axis.YP : Axis.ZP, scene.angles[i]);
            pose.translate(-rotor.x() - 0.5F, -rotor.y() - 0.5F, -rotor.z() - 0.5F);
            drawGroup(mesh.turning.get(i), pose, output);
            pose.popPose();
        }
        for (StructureMesh.Liquid liquid : mesh.liquids) drawLiquid(liquid, pose, output);
        if (!scene.marks.isEmpty()) {
            //? if >=26.1 {
            output.draw(pose, RenderTypes.lines(), (at, buffer) -> scene.marks.forEach(mark -> outline(at, buffer, mark)));
            //?} else {
            /*float half = Math.min(0.5F / scene.scale, 0.1F);
            output.draw(pose, RenderType.debugQuads(), (at, buffer) -> scene.marks.forEach(mark -> outline(at, buffer, mark, half)));
            *///?}
        }
        pose.popPose();
    }

    private static void drawGroup(StructureMesh.Group group, PoseStack pose, Output output) {
        group.solid.forEach((type, cells) -> output.draw(pose, type, (at, buffer) -> quads(at, buffer, cells, 255)));
        if (!group.clear.isEmpty()) {
            output.draw(pose, translucent(), (at, buffer) -> quads(at, buffer, group.clear, CLEAR_ALPHA));
        }
    }

    private static void quads(PoseStack.Pose pose, VertexConsumer buffer, List<StructureMesh.Cell> cells, int alpha) {
        //? if >=26.1 {
        QuadInstance look = new QuadInstance();
        look.setColor(alpha << 24 | 0xFFFFFF);
        look.setLightCoords(LightCoordsUtil.FULL_BRIGHT);
        look.setOverlayCoords(OverlayTexture.NO_OVERLAY);
        //?}
        for (StructureMesh.Cell cell : cells) {
            PoseStack.Pose at = pose.copy();
            at.pose().translate(cell.x(), cell.y(), cell.z());
            for (BakedQuad quad : cell.quads()) {
                //? if >=26.1 {
                buffer.putBakedQuad(at, quad, look);
                //?} else {
                /*buffer.putBulkData(at, quad, 1, 1, 1, alpha / 255F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                *///?}
            }
        }
    }

    private static void drawLiquid(StructureMesh.Liquid liquid, PoseStack pose, Output output) {
        FluidStack stack = liquid.fluid().get();
        if (stack.isEmpty()) return;
        //? if >=26.1 {
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(stack.getFluid().defaultFluidState());
        TextureAtlasSprite sprite = model.stillMaterial().sprite();
        int color = model.fluidTintSource() != null ? model.fluidTintSource().colorAsStack(stack) : 0xFFFFFFFF;
        int light = LightCoordsUtil.FULL_BRIGHT;
        //?} else {
        /*IClientFluidTypeExtensions look = IClientFluidTypeExtensions.of(stack.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(look.getStillTexture(stack));
        int color = look.getTintColor(stack);
        int light = LightTexture.FULL_BRIGHT;
        *///?}
        output.draw(pose, translucent(), (at, buffer) -> {
            for (StructureGeometry.Face face : liquid.faces()) {
                int across = (face.axis() + 1) % 3, along = (face.axis() + 2) % 3;
                // the texture starts over at each block
                float u0 = (float) Math.floor(face.u0() + 0.001F), v0 = (float) Math.floor(face.v0() + 0.001F);
                float normal = face.positive() ? 1 : -1;
                for (int i = 0; i < 4; i++) {
                    float u = Math.clamp(face.corner(i, across) - u0, 0, 1), v = Math.clamp(face.corner(i, along) - v0, 0, 1);
                    buffer.addVertex(at, face.corner(i, 0), face.corner(i, 1), face.corner(i, 2)).setColor(color)
                            .setUv(sprite.getU(u), sprite.getV(1 - v)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                            .setNormal(at, face.axis() == 0 ? normal : 0, face.axis() == 1 ? normal : 0, face.axis() == 2 ? normal : 0);
                }
            }
        });
    }

    /** The twelve edges of a block, a little outside it. */
    //? if >=26.1 {
    private static void outline(PoseStack.Pose pose, VertexConsumer buffer, GuideStructure.Mark mark) {
        for (int axis = 0; axis < 3; axis++) {
            for (int edge = 0; edge < 4; edge++) {
                float[] from = new float[3];
                from[axis] = -OUTLINE;
                from[(axis + 1) % 3] = (edge & 1) == 0 ? -OUTLINE : 1 + OUTLINE;
                from[(axis + 2) % 3] = (edge & 2) == 0 ? -OUTLINE : 1 + OUTLINE;
                float[] to = from.clone();
                to[axis] = 1 + OUTLINE;
                for (float[] end : new float[][]{from, to}) {
                    buffer.addVertex(pose, mark.x() + end[0], mark.y() + end[1], mark.z() + end[2]).setColor(mark.argb())
                            .setLineWidth(2)
                            .setNormal(pose, axis == 0 ? 1 : 0, axis == 1 ? 1 : 0, axis == 2 ? 1 : 0);
                }
            }
        }
    }
    //?} else {
    /*private static void outline(PoseStack.Pose pose, VertexConsumer buffer, GuideStructure.Mark mark, float half) {
        // bars, not lines: the line shader pulls everything toward the viewer, which shows through blocks in a GUI
        for (int axis = 0; axis < 3; axis++) {
            for (int edge = 0; edge < 4; edge++) {
                float[] low = new float[3], high = new float[3];
                for (int i = 0; i < 3; i++) {
                    boolean far = i == (axis + 1) % 3 ? (edge & 1) != 0 : (edge & 2) != 0;
                    float middle = far ? 1 + OUTLINE : -OUTLINE;
                    float start = i == 0 ? mark.x() : i == 1 ? mark.y() : mark.z();
                    low[i] = start + (i == axis ? -OUTLINE : middle) - half;
                    high[i] = start + (i == axis ? 1 + OUTLINE : middle) + half;
                }
                for (int side = 0; side < 6; side++) {
                    int across = (side / 2 + 1) % 3, along = (side / 2 + 2) % 3;
                    for (int corner = 0; corner < 4; corner++) {
                        float[] at = (side & 1) == 0 ? low.clone() : high.clone();
                        at[across] = corner == 1 || corner == 2 ? high[across] : low[across];
                        at[along] = corner >= 2 ? high[along] : low[along];
                        buffer.addVertex(pose, at[0], at[1], at[2]).setColor(mark.argb());
                    }
                }
            }
        }
    }
    *///?}

    /** Moves to where the formed model goes; the pose starts at the center of the structure. */
    private static void placeFormed(PoseStack pose, GuideStructure structure) {
        StructureGeometry.Bounds bounds = StructureGeometry.Bounds.of(structure.blocks());
        float[] at = structure.formedPlacement();
        pose.translate(at[0] + 0.5F - bounds.centerX(), at[1] + 0.5F - bounds.centerY(), at[2] + 0.5F - bounds.centerZ());
        rotate(pose, Axis.YP, -at[3]);
        pose.translate(-0.5F, -0.5F, -0.5F);
    }

    //? if >=26.1 {
    /** A frame and where it goes on the screen. */
    public record State(Scene scene, int x0, int y0, int x1, int y1, @Nullable ScreenRectangle scissorArea,
                        @Nullable ScreenRectangle bounds) implements PictureInPictureRenderState {
        public State(Scene scene, int x0, int y0, int x1, int y1, @Nullable ScreenRectangle scissorArea) {
            this(scene, x0, y0, x1, y1, scissorArea, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea));
        }

        @Override
        public float scale() {
            return scene.scale;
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
        Scene scene = state.scene;
        pose.translate(scene.panX / scene.scale, scene.panY / scene.scale, 0);
        // the picture holds 1000 units of depth to each side
        squeeze(pose, scene, scene.scale * Minecraft.getInstance().getWindow().getGuiScale(), 900);
        // the picture's Y grows downward and its Z is flipped: a half turn on X puts the world's up on top
        rotate(pose, Axis.XP, 180);
        rotate(pose, Axis.XP, scene.pitch);
        rotate(pose, Axis.YP, scene.yaw);
        if (scene.mesh != null) {
            // see-through faces go last: they are blended over the solid ones behind them
            //? if >=26.3 {
            /*drawMesh(scene, pose, (at, type, geometry) ->
                    collector.order(type == translucent() ? 1 : 0).submitCustomGeometry(at, type, geometry::write));
            *///?} else {
            for (boolean clear : new boolean[]{false, true}) {
                drawMesh(scene, pose, (at, type, geometry) -> {
                    if ((type == translucent()) == clear) collector.submitCustomGeometry(at, type, geometry::write);
                });
                dispatcher.renderAllFeatures();
                bufferSource.endBatch();
            }
            //?}
        } else {
            placeFormed(pose, scene.structure);
            collector.submitMultiLayerBlockModel(pose, List.of(BookRenderer.standalone(scene.structure.formed())), false,
                    BlockModelRenderState.EMPTY_TINTS, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        }
        //? if <26.3 {
        dispatcher.renderAllFeatures();
        bufferSource.endBatch();
        //?}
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
    //?} else {
    /*private StructureRenderer() {
    }

    public static void render(Canvas canvas, Scene scene, int x0, int y0, int x1, int y1) {
        GuiGraphics g = canvas.graphics();
        g.flush();
        SteelframePaint.enableScissor(g, x0, y0, x1, y1);
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate((x0 + x1) / 2.0F + scene.panX, (y0 + y1) / 2.0F + scene.panY, 150.0F);
        // in front of the page and behind the tooltips
        squeeze(pose, scene, scene.scale, 140);
        pose.scale(scene.scale, -scene.scale, scene.scale);
        rotate(pose, Axis.XP, scene.pitch);
        rotate(pose, Axis.YP, scene.yaw);
        Lighting.setupFor3DItems();
        RenderSystem.enableDepthTest();
        var buffers = g.bufferSource();
        if (scene.mesh != null) {
            // solid faces first: see-through ones are blended over what is behind them
            drawMesh(scene, pose, (at, type, geometry) -> {
                if (type != translucent()) geometry.write(at.last(), buffers.getBuffer(type));
            });
            g.flush();
            drawMesh(scene, pose, (at, type, geometry) -> {
                if (type == translucent()) geometry.write(at.last(), buffers.getBuffer(type));
            });
        } else {
            placeFormed(pose, scene.structure);
            BakedModel model = BookRenderer.standalone(scene.structure.formed());
            Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(pose.last(),
                    buffers.getBuffer(Sheets.cutoutBlockSheet()), null, model, 1.0F, 1.0F, 1.0F,
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        g.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
        g.disableScissor();
    }
    *///?}
}
