package steelframe.impl.guide;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
//? if >=26.1 {
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import steelframe.api.guide.Guide;
import steelframe.api.guide.GuideBookItem;
import steelframe.api.guide.Guides;
//?} else {
/*import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import steelframe.api.guide.Guide;
import steelframe.api.guide.GuideBookItem;
import steelframe.api.guide.Guides;
*///?}

/**
 * Draws a guide book from its model's parts: standing upright with the cover to the front, and opening like the
 * model's animation when the local player uses it (see {@link BookAnimation}). Every part pivots on the spine.
 * The item model uses it everywhere but in the GUI, which shows the flat icon. Mods that only change the book texture
 * inherit the library's 3D parts and animations automatically; custom 3D part folders remain supported as an override.
 */
//? if >=26.1 {
public final class BookRenderer implements SpecialModelRenderer<BookRenderer.RenderState> {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Identifier ID = steelframe.api.Steelframe.id("guide_book");
    /** The library's own guide book parts. */
    public static final Identifier DEFAULT_MODEL = steelframe.api.Steelframe.id("item/guide_book");
    /** The library's own guide book texture. */
    public static final Identifier DEFAULT_TEXTURE = steelframe.api.Steelframe.id("textures/block/guide_book.png");
    private static final List<String> PARTS = List.of("back_cover", "front_cover", "leaf_1", "leaf_2", "spine");
    /** Half the width of the closed book, in pixels: the closed book is centered, the open one on its spine. */
    private static final float CLOSED_HALF_WIDTH = 4.1F;

    /** Pose plus the resolved book model folder and optional texture sprite override. */
    public record RenderState(BookAnimation.Pose pose, Identifier modelFolder, @Nullable Identifier textureSprite) {
        static final RenderState CLOSED_DEFAULT = new RenderState(BookAnimation.Pose.CLOSED, DEFAULT_MODEL, null);
    }

    /** The folder of this book's five part models. */
    private final Identifier folder;

    private BookRenderer(Identifier folder) {
        this.folder = folder;
    }

    /** One key per part: standalone model keys are compared by identity. */
    private static final Map<Identifier, StandaloneModelKey<BlockStateModelPart>> KEYS = new ConcurrentHashMap<>();
    private static final Map<String, StandaloneModelKey<BlockStateModelPart>> RETEXTURED_KEYS = new ConcurrentHashMap<>();

    private static StandaloneModelKey<BlockStateModelPart> key(Identifier id) {
        return KEYS.computeIfAbsent(id, k -> new StandaloneModelKey<>((ModelDebugName) k::toString));
    }

    private static StandaloneModelKey<BlockStateModelPart> retexturedKey(Identifier sprite, String partName) {
        String id = sprite + "/" + partName;
        return RETEXTURED_KEYS.computeIfAbsent(id, k -> new StandaloneModelKey<>((ModelDebugName) () -> "steelframe:book/" + k));
    }

    /** Converts a block texture path ({@code mod:textures/block/foo.png}) into its block-atlas sprite id. */
    static Identifier toBlockSprite(Identifier texture) {
        String path = texture.getPath();
        if (path.startsWith("textures/")) {
            path = path.substring("textures/".length());
        }
        if (path.endsWith(".png")) {
            path = path.substring(0, path.length() - ".png".length());
        }
        return Identifier.fromNamespaceAndPath(texture.getNamespace(), path);
    }

    /** A model loaded as a standalone model (book parts, formed structures). */
    static BlockStateModelPart standalone(Identifier id) {
        return Minecraft.getInstance().getModelManager().getStandaloneModel(key(id));
    }

    /** Loads the parts of every book model folder (the library's and each registered guide's) as standalone models. */
    public static void registerModels(ModelEvent.RegisterStandalone event) {
        java.util.Set<Identifier> folders = new java.util.LinkedHashSet<>();
        folders.add(DEFAULT_MODEL);
        java.util.Set<Identifier> sprites = new java.util.LinkedHashSet<>();
        for (Guide guide : Guides.all()) {
            if (!guide.bookModel().equals(DEFAULT_MODEL)) {
                folders.add(guide.bookModel());
            } else if (!guide.bookTexture().equals(DEFAULT_TEXTURE)) {
                sprites.add(toBlockSprite(guide.bookTexture()));
            }
        }
        for (Identifier model : Guides.models()) {
            event.register(key(model), SimpleUnbakedStandaloneModel.simpleModelWrapper(model));
        }
        for (Identifier folder : folders) {
            for (String name : PARTS) {
                Identifier id = folder.withSuffix("/" + name);
                event.register(key(id), SimpleUnbakedStandaloneModel.simpleModelWrapper(id));
            }
        }
        for (Identifier sprite : sprites) {
            for (String name : PARTS) {
                Identifier basePart = DEFAULT_MODEL.withSuffix("/" + name);
                event.register(retexturedKey(sprite, name), new SimpleUnbakedStandaloneModel<>(
                        basePart, (model, baker, debugName) -> bakeRetextured(model, baker, debugName, sprite)));
            }
        }
    }

    private static BlockStateModelPart bakeRetextured(ResolvedModel model, ModelBaker baker,
                                                      ModelDebugName debugName, Identifier sprite) {
        Material material = new Material(sprite);
        TextureSlots slots = new TextureSlots.Resolver()
                .addFirst(new TextureSlots.Data.Builder()
                        .addTexture("0", material)
                        .addTexture("particle", material)
                        .build())
                .resolve(debugName);
        // bake straight from the geometry: the resolved model's own bakeTopGeometry and resolveParticleMaterial keep one
        // cached result per model whatever the textures, and the default and retextured parts share that model and
        // are baked in parallel, so the cache would hand one book's textures to the other
        QuadCollection geometry = model.getTopGeometry().bake(slots, baker, BlockModelRotation.IDENTITY, debugName,
                model.getTopAdditionalProperties());
        for (BakedQuad quad : geometry.getAll()) {
            if (!quad.materialInfo().sprite().atlasLocation().equals(TextureAtlas.LOCATION_BLOCKS)) {
                LOGGER.warn("Rejecting guide book texture {}: sprite {} is not in the blocks atlas (place it under textures/block/)",
                        sprite, quad.materialInfo().sprite().contents().name());
                return SimpleModelWrapper.bake(baker, model, BlockModelRotation.IDENTITY);
            }
        }
        Material.Baked particle = ResolvedModel.resolveParticleMaterial(slots, baker, debugName);
        return new SimpleModelWrapper(geometry, model.getTopAmbientOcclusion(), particle);
    }

    /** Only the book in the local player's own hand opens. */
    @Override
    public @Nullable RenderState extractArgument(ItemStack stack) {
        LocalPlayer player = Minecraft.getInstance().player;
        boolean held = player != null && (stack == player.getMainHandItem() || stack == player.getOffhandItem());
        BookAnimation.Pose pose = held ? BookAnimation.pose() : BookAnimation.Pose.CLOSED;
        if (!folder.equals(DEFAULT_MODEL)) {
            return new RenderState(pose, folder, null);
        }
        if (stack.getItem() instanceof GuideBookItem bookItem) {
            Guide guide = Guides.get(bookItem.guide());
            if (guide != null) {
                if (!guide.bookModel().equals(DEFAULT_MODEL)) {
                    return new RenderState(pose, guide.bookModel(), null);
                }
                if (!guide.bookTexture().equals(DEFAULT_TEXTURE)) {
                    return new RenderState(pose, DEFAULT_MODEL, toBlockSprite(guide.bookTexture()));
                }
            }
        }
        return new RenderState(pose, DEFAULT_MODEL, null);
    }

    @Override
    public void submit(@Nullable RenderState argument, PoseStack pose, SubmitNodeCollector collector, int light,
                       int overlay, boolean hasFoil, int outlineColor) {
        RenderState state = argument != null ? argument : RenderState.CLOSED_DEFAULT;
        BookAnimation.Pose p = state.pose();
        pose.pushPose();
        // the parts are modeled lying with the cover up; stand the book up with the cover to the front
        pose.translate(0.5, 0.5, 0.5);
        rotate(pose, Axis.XP.rotationDegrees(90));
        pose.translate(-CLOSED_HALF_WIDTH / 16.0 * (1.0F - p.openness()), 0, 0);
        pose.translate(-0.5, -0.5, -0.5);
        part(pose, collector, resolvePart(state, "back_cover"), 0, 0, light, overlay);
        part(pose, collector, resolvePart(state, "front_cover"), p.cover(), 0, light, overlay);
        part(pose, collector, resolvePart(state, "leaf_1"), p.leaf1(), 0, light, overlay);
        part(pose, collector, resolvePart(state, "leaf_2"), p.leaf2(), 0, light, overlay);
        part(pose, collector, resolvePart(state, "spine"), p.spine(), p.spineDrop(), light, overlay);
        pose.popPose();
    }

    private static StandaloneModelKey<BlockStateModelPart> resolvePart(RenderState state, String name) {
        if (state.textureSprite() != null) {
            StandaloneModelKey<BlockStateModelPart> custom = RETEXTURED_KEYS.get(state.textureSprite() + "/" + name);
            if (custom != null) {
                return custom;
            }
        }
        return key(state.modelFolder().withSuffix("/" + name));
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (int corner = 0; corner < 8; corner++) {
            output.accept(new Vector3f(corner & 1, (corner >> 1) & 1, (corner >> 2) & 1));
        }
    }

    /** A part turned around the spine (the block center) by {@code angle} degrees and moved down by {@code drop} pixels. */
    private static void part(PoseStack pose, SubmitNodeCollector collector, StandaloneModelKey<BlockStateModelPart> modelKey,
                             float angle, float drop, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.5 + drop / 16.0, 0.5);
        rotate(pose, Axis.ZP.rotationDegrees(angle));
        pose.translate(-0.5, -0.5, -0.5);
        BlockStateModelPart part = Minecraft.getInstance().getModelManager().getStandaloneModel(modelKey);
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
    public record Unbaked(Identifier model) implements SpecialModelRenderer.Unbaked<RenderState> {
        public static final MapCodec<Unbaked> MAP_CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(
                instance -> instance.group(Identifier.CODEC.optionalFieldOf("model", DEFAULT_MODEL).forGetter(Unbaked::model))
                        .apply(instance, Unbaked::new));

        @Override
        public SpecialModelRenderer<RenderState> bake(SpecialModelRenderer.BakingContext context) {
            return new BookRenderer(model);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
//?} else {
/*public final class BookRenderer extends BlockEntityWithoutLevelRenderer {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ResourceLocation ID = steelframe.api.Steelframe.id("guide_book");
    /^* The library's own guide book parts. ^/
    public static final ResourceLocation DEFAULT_MODEL = steelframe.api.Steelframe.id("item/guide_book");
    /^* The library's own guide book texture. ^/
    public static final ResourceLocation DEFAULT_TEXTURE = steelframe.api.Steelframe.id("textures/block/guide_book.png");
    private static final List<String> PARTS = List.of("back_cover", "front_cover", "leaf_1", "leaf_2", "spine");
    /^* Half the width of the closed book, in pixels: the closed book is centered, the open one on its spine. ^/
    private static final float CLOSED_HALF_WIDTH = 4.1F;
    private static final Map<String, BakedModel> RETEXTURED_MODELS = new ConcurrentHashMap<>();

    private BookRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static IClientItemExtensions itemExtension() {
        return new IClientItemExtensions() {
            private @Nullable BookRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new BookRenderer();
                }
                return renderer;
            }
        };
    }

    /^* Converts a block texture path ({@code mod:textures/block/foo.png}) into its block-atlas sprite id. ^/
    static ResourceLocation toBlockSprite(ResourceLocation texture) {
        String path = texture.getPath();
        if (path.startsWith("textures/")) {
            path = path.substring("textures/".length());
        }
        if (path.endsWith(".png")) {
            path = path.substring(0, path.length() - ".png".length());
        }
        return ResourceLocation.fromNamespaceAndPath(texture.getNamespace(), path);
    }

    /^* A model loaded as a standalone model (book parts, formed structures). ^/
    static BakedModel standalone(ResourceLocation id) {
        return Minecraft.getInstance().getModelManager().getModel(ModelResourceLocation.standalone(id));
    }

    /^* Registers every book part and guide structure formed model for baking. ^/
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        java.util.Set<ResourceLocation> folders = new java.util.LinkedHashSet<>();
        folders.add(DEFAULT_MODEL);
        for (Guide guide : Guides.all()) {
            if (!guide.bookModel().equals(DEFAULT_MODEL)) {
                folders.add(guide.bookModel());
            }
        }
        for (ResourceLocation model : Guides.models()) {
            event.register(ModelResourceLocation.standalone(model));
        }
        // the library's held-book model, whose hand, ground and frame transforms every guide book inherits
        event.register(ModelResourceLocation.standalone(DEFAULT_MODEL));
        for (ResourceLocation folder : folders) {
            for (String name : PARTS) {
                event.register(ModelResourceLocation.standalone(folder.withSuffix("/" + name)));
            }
        }
    }

    /^* Bakes retextured copies of Steelframe's book parts for guides using a custom block texture. ^/
    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        RETEXTURED_MODELS.clear();
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        inheritHeldTransforms(models);
        Function<Material, TextureAtlasSprite> textures = event.getTextureGetter();
        java.util.Set<ResourceLocation> sprites = new java.util.LinkedHashSet<>();
        for (Guide guide : Guides.all()) {
            if (guide.bookModel().equals(DEFAULT_MODEL) && !guide.bookTexture().equals(DEFAULT_TEXTURE)) {
                sprites.add(toBlockSprite(guide.bookTexture()));
            }
        }
        for (ResourceLocation spriteId : sprites) {
            TextureAtlasSprite target = textures.apply(new Material(InventoryMenu.BLOCK_ATLAS, spriteId));
            if (target.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
                LOGGER.warn("Rejecting guide book texture {}: sprite is not in the blocks atlas (place it under textures/block/)",
                        spriteId);
                continue;
            }
            for (String partName : PARTS) {
                BakedModel base = models.get(ModelResourceLocation.standalone(DEFAULT_MODEL.withSuffix("/" + partName)));
                if (base != null) {
                    RETEXTURED_MODELS.put(spriteId + "/" + partName, new RetexturedModel(base, target));
                }
            }
        }
    }

    // Gives every guide book item the size and pose of the library's held book. A mod's item model usually only says
    // "draw me with the book renderer" (builtin/entity) and has no display transforms, which would show the book at
    // full block size and off the hand. Wherever the mod's model leaves a context untransformed (all but the GUI),
    // the library's transforms apply; a mod that sets its own transforms for a context keeps them.
    private static void inheritHeldTransforms(Map<ModelResourceLocation, BakedModel> models) {
        BakedModel library = models.get(ModelResourceLocation.standalone(DEFAULT_MODEL));
        if (library == null) {
            LOGGER.warn("Steelframe guide book model {} is missing; guide books keep their own transforms", DEFAULT_MODEL);
            return;
        }
        for (var entry : net.minecraft.core.registries.BuiltInRegistries.ITEM.entrySet()) {
            if (!(entry.getValue() instanceof GuideBookItem)) continue;
            ModelResourceLocation key = ModelResourceLocation.inventory(entry.getKey().location());
            BakedModel own = models.get(key);
            if (own != null && !(own instanceof HeldBookModel)) {
                models.put(key, new HeldBookModel(own, library));
            }
        }
    }

    private static final class HeldBookModel extends BakedModelWrapper<BakedModel> {
        private final BakedModel library;

        HeldBookModel(BakedModel own, BakedModel library) {
            super(own);
            this.library = library;
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
            if (context != ItemDisplayContext.GUI && context != ItemDisplayContext.NONE) {
                PoseStack probe = new PoseStack();
                BakedModel drawn = originalModel.applyTransform(context, probe, leftHand);
                if (probe.last().pose().equals(new org.joml.Matrix4f())) {
                    library.applyTransform(context, pose, leftHand);
                    return drawn;
                }
            }
            return originalModel.applyTransform(context, pose, leftHand);
        }
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay) {
        LocalPlayer player = Minecraft.getInstance().player;
        boolean held = player != null && (stack == player.getMainHandItem() || stack == player.getOffhandItem());
        BookAnimation.Pose p = held ? BookAnimation.pose() : BookAnimation.Pose.CLOSED;
        ResourceLocation modelFolder = DEFAULT_MODEL;
        @Nullable ResourceLocation sprite = null;
        if (stack.getItem() instanceof GuideBookItem bookItem) {
            Guide guide = Guides.get(bookItem.guide());
            if (guide != null) {
                if (!guide.bookModel().equals(DEFAULT_MODEL)) {
                    modelFolder = guide.bookModel();
                } else if (!guide.bookTexture().equals(DEFAULT_TEXTURE)) {
                    sprite = toBlockSprite(guide.bookTexture());
                }
            }
        }
        var consumer = buffers.getBuffer(Sheets.cutoutBlockSheet());
        pose.pushPose();
        // the parts are modeled lying with the cover up; stand the book up with the cover to the front
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.translate(-CLOSED_HALF_WIDTH / 16.0 * (1.0F - p.openness()), 0, 0);
        pose.translate(-0.5, -0.5, -0.5);
        part(pose, consumer, resolvePart(modelFolder, sprite, "back_cover"), 0, 0, light, overlay);
        part(pose, consumer, resolvePart(modelFolder, sprite, "front_cover"), p.cover(), 0, light, overlay);
        part(pose, consumer, resolvePart(modelFolder, sprite, "leaf_1"), p.leaf1(), 0, light, overlay);
        part(pose, consumer, resolvePart(modelFolder, sprite, "leaf_2"), p.leaf2(), 0, light, overlay);
        part(pose, consumer, resolvePart(modelFolder, sprite, "spine"), p.spine(), p.spineDrop(), light, overlay);
        pose.popPose();
    }

    private static BakedModel resolvePart(ResourceLocation folder, @Nullable ResourceLocation sprite, String name) {
        if (sprite != null) {
            BakedModel custom = RETEXTURED_MODELS.get(sprite + "/" + name);
            if (custom != null) return custom;
        }
        return standalone(folder.withSuffix("/" + name));
    }

    private static void part(PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, BakedModel model,
                             float angle, float drop, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.5 + drop / 16.0, 0.5);
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        pose.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                pose.last(), consumer, null, model, 1.0F, 1.0F, 1.0F, light, overlay);
        pose.popPose();
    }

    private static final class RetexturedModel implements BakedModel {
        private final BakedModel delegate;
        private final TextureAtlasSprite sprite;
        private final List<BakedQuad> unculled;
        private final Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);

        RetexturedModel(BakedModel delegate, TextureAtlasSprite sprite) {
            this.delegate = delegate;
            this.sprite = sprite;
            RandomSource random = RandomSource.create(0L);
            this.unculled = remap(delegate.getQuads(null, null, random), sprite);
            for (Direction dir : Direction.values()) {
                this.culled.put(dir, remap(delegate.getQuads(null, dir, random), sprite));
            }
        }

        private static List<BakedQuad> remap(List<BakedQuad> quads, TextureAtlasSprite target) {
            if (quads.isEmpty()) return List.of();
            List<BakedQuad> out = new ArrayList<>(quads.size());
            for (BakedQuad quad : quads) {
                TextureAtlasSprite from = quad.getSprite();
                int[] verts = quad.getVertices().clone();
                float du = from.getU1() - from.getU0();
                float dv = from.getV1() - from.getV0();
                if (du != 0 && dv != 0) {
                    for (int v = 0; v < 4; v++) {
                        int o = v * 8;
                        float lu = (Float.intBitsToFloat(verts[o + 4]) - from.getU0()) / du;
                        float lv = (Float.intBitsToFloat(verts[o + 5]) - from.getV0()) / dv;
                        verts[o + 4] = Float.floatToRawIntBits(target.getU0() + lu * (target.getU1() - target.getU0()));
                        verts[o + 5] = Float.floatToRawIntBits(target.getV0() + lv * (target.getV1() - target.getV0()));
                    }
                }
                out.add(new BakedQuad(verts, quad.getTintIndex(), quad.getDirection(), target,
                        quad.isShade(), quad.hasAmbientOcclusion()));
            }
            return List.copyOf(out);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
            return side == null ? unculled : culled.getOrDefault(side, List.of());
        }

        @Override public boolean useAmbientOcclusion() { return delegate.useAmbientOcclusion(); }
        @Override public boolean isGui3d() { return delegate.isGui3d(); }
        @Override public boolean usesBlockLight() { return delegate.usesBlockLight(); }
        @Override public boolean isCustomRenderer() { return delegate.isCustomRenderer(); }
        @Override public TextureAtlasSprite getParticleIcon() { return sprite; }
        @Override public ItemTransforms getTransforms() { return delegate.getTransforms(); }
        @Override public ItemOverrides getOverrides() { return delegate.getOverrides(); }
    }
}
*///?}
