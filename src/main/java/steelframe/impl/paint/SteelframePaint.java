package steelframe.impl.paint;

//? if >=26.1 {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
//? if >=26.4 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.Optional;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
*///?} else if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
*///?} else {
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
//?}
import steelframe.api.Steelframe;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
//? if <26.4 {
import net.minecraft.client.renderer.RenderPipelines;
//?}
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;
//?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import steelframe.api.Steelframe;
*///?}

/**
 * How Steelframe Lib puts its rectangles and text on screen (origin: Dimensional Flux {@code SteelframePaint}, by the
 * same author): straight into the GUI render state, through the
 * mod's own pipelines and shaders, instead of the game's {@code fill} and {@code text} methods and its GUI shaders.
 * Mods that recolor screens usually hook those methods, swap those shaders or tint them with the color modulator; the
 * Steelframe screens have their own light and dark looks, so none of that should reach them. The shaders here draw the
 * exact vertex colors and ignore the color modulator. Elements go in through NeoForge's public
 * {@code submitGuiElementRenderState} and {@code peekScissorStack} on 26.x, and dedicated GLSL 150 {@code ShaderInstance}s
 * on 1.21.1, so no reflection is needed.
 */
public final class SteelframePaint {

    //? if >=26.1 {
    //? if >=26.4 {
    /*private static final RenderPipeline FILL_PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(Steelframe.id("pipeline/steelframe_fill"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withVertexShader(Steelframe.id("core/separate/steelframe_fill"))
            .withFragmentShader(Steelframe.id("core/separate/steelframe_fill"))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .build();

    private static final RenderPipeline TEXT_PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(Steelframe.id("pipeline/steelframe_text"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(Optional.empty())
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withVertexShader(Steelframe.id("core/separate/steelframe_text"))
            .withFragmentShader(Steelframe.id("core/separate/steelframe_text"))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .build();

    private static final RenderPipeline TEXT_GRAYSCALE_PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(Steelframe.id("pipeline/steelframe_text_grayscale"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(Optional.empty())
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withVertexShader(Steelframe.id("core/separate/steelframe_text"))
            .withFragmentShader(Steelframe.id("core/separate/steelframe_text"))
            .withShaderDefine("IS_GRAYSCALE")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .build();

    public static final GuiPipeline FILL = GuiPipeline.of(() -> FILL_PIPELINE);
    public static final GuiPipeline TEXT = GuiPipeline.of(() -> TEXT_PIPELINE);
    public static final GuiPipeline TEXT_GRAYSCALE = GuiPipeline.of(() -> TEXT_GRAYSCALE_PIPELINE);
    *///?} else if >=26.3 {
    /*// The game's own GUI pipelines with the Steelframe shaders, which declare their inputs and outputs by location
    // as the game's 26.3 shaders do.
    /^* Plain colored rectangles. ^/
    public static final RenderPipeline FILL = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
            .withLocation(Steelframe.id("pipeline/steelframe_fill"))
            .withVertexShader(Steelframe.id("core/separate/steelframe_fill"))
            .withFragmentShader(Steelframe.id("core/separate/steelframe_fill"))
            .build();

    /^* Text glyphs from the font atlas. ^/
    public static final RenderPipeline TEXT = RenderPipeline.builder(RenderPipelines.GUI_TEXT_SNIPPET)
            .withLocation(Steelframe.id("pipeline/steelframe_text"))
            .withVertexShader(Steelframe.id("core/separate/steelframe_text"))
            .withFragmentShader(Steelframe.id("core/separate/steelframe_text"))
            .build();
    *///?} else {
    /** Plain colored rectangles. */
    public static final RenderPipeline FILL = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
            .withLocation(Steelframe.id("pipeline/steelframe_fill"))
            .withVertexShader(Steelframe.id("core/steelframe_fill"))
            .withFragmentShader(Steelframe.id("core/steelframe_fill"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
            .build();

    /** Text glyphs from the font atlas. */
    public static final RenderPipeline TEXT = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
            .withLocation(Steelframe.id("pipeline/steelframe_text"))
            .withVertexShader(Steelframe.id("core/steelframe_text"))
            .withFragmentShader(Steelframe.id("core/steelframe_text"))
            .withSampler("Sampler0")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS)
            .build();
    //?}

    private SteelframePaint() {
    }

    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        //? if >=26.4 {
        /*event.registerStaticPipeline(FILL_PIPELINE, RenderPassLayouts.COLOR_ONLY);
        event.registerStaticPipeline(TEXT_PIPELINE, RenderPassLayouts.COLOR_ONLY);
        event.registerStaticPipeline(TEXT_GRAYSCALE_PIPELINE, RenderPassLayouts.COLOR_ONLY);
        *///?} else {
        event.registerPipeline(FILL);
        event.registerPipeline(TEXT);
        //?}
    }

    /** A filled rectangle from (x0, y0) to (x1, y1) in any corner order. */
    public static void fill(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int color) {
        // a fully transparent or empty rectangle draws nothing: skip the render state and its overlap search
        if ((color >>> 24) == 0 || x0 == x1 || y0 == y1) {
            return;
        }
        // the same corner order as the game's own fill
        int left = Math.max(x0, x1), right = Math.min(x0, x1);
        int top = Math.max(y0, y1), bottom = Math.min(y0, y1);
        // the render state is drawn after the screen, so each element keeps its own copy of the pose, as the game's fill does
        g.submitGuiElementRenderState(new ColoredRectangleRenderState(FILL, TextureSetup.noTexture(), new Matrix3x2f(g.pose()),
                left, top, right, bottom, color, color, g.peekScissorStack()));
    }

    public static void text(GuiGraphicsExtractor g, Font font, @Nullable String text, int x, int y, int color, boolean shadow) {
        if (text != null) {
            text(g, font, Component.literal(text).getVisualOrderText(), x, y, color, shadow);
        }
    }

    public static void text(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int color, boolean shadow) {
        text(g, font, text.getVisualOrderText(), x, y, color, shadow);
    }

    /** One line of text; a fully transparent color draws nothing, as with the game's own text. */
    public static void text(GuiGraphicsExtractor g, Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        if ((color >>> 24) == 0) {
            return;
        }
        Matrix3x2f pose = new Matrix3x2f(g.pose());
        ScreenRectangle scissor = g.peekScissorStack();
        Font.PreparedText prepared = font.prepareText(text, x, y, color, shadow, false, 0);
        // the render state drops elements without bounds: every glyph carries the bounds of its whole line
        ScreenRectangle bounds = prepared.bounds();
        if (bounds == null) {
            return;
        }
        bounds = bounds.transformMaxBounds(pose);
        if (scissor != null) {
            bounds = scissor.intersection(bounds);
            if (bounds == null) {
                return;
            }
        }
        ScreenRectangle area = bounds;
        prepared.visit(new Font.GlyphVisitor() {
            @Override
            public void acceptGlyph(TextRenderable.Styled glyph) {
                g.submitGuiElementRenderState(new Glyph(pose, glyph, scissor, area));
            }

            @Override
            public void acceptEffect(TextRenderable effect) {
                g.submitGuiElementRenderState(new Glyph(pose, effect, scissor, area));
            }
        });
    }

    public static void centeredText(GuiGraphicsExtractor g, Font font, String text, int centerX, int y, int color) {
        text(g, font, text, centerX - font.width(text) / 2, y, color, true);
    }

    /**
     * A glyph or a text effect (underline, strike-through) drawn through the Steelframe pipelines: font atlas glyphs
     * through {@link #TEXT}, flat effects through {@link #FILL}; anything else (a special font) keeps its own.
     */
    private record Glyph(Matrix3x2fc pose, TextRenderable renderable, @Nullable ScreenRectangle scissorArea,
                         ScreenRectangle bounds) implements GuiElementRenderState {
        @Override
        public void buildVertices(VertexConsumer consumer) {
            renderable.render(new Matrix4f().mul(pose), consumer, 15728880, true);
        }

        //? if >=26.4 {
        /*@Override
        public GuiPipeline pipeline() {
            GuiPipeline own = renderable.guiPipeline();
            if (own == GuiPipeline.TEXT) {
                return TEXT;
            }
            if (own == GuiPipeline.TEXT_GRAYSCALE) {
                return TEXT_GRAYSCALE;
            }
            return own == GuiPipeline.DEFAULT ? FILL : own;
        }

        @Override
        public TextureSetup textureSetup() {
            GuiPipeline own = renderable.guiPipeline();
            if (own == GuiPipeline.DEFAULT) {
                return TextureSetup.noTexture();
            }
            var sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            return own == GuiPipeline.TEXT || own == GuiPipeline.TEXT_GRAYSCALE
                    ? TextureSetup.singleTexture(renderable.textureView(), sampler)
                    : TextureSetup.singleTextureWithLightmap(renderable.textureView(), sampler);
        }
        *///?} else {
        @Override
        public RenderPipeline pipeline() {
            RenderPipeline own = renderable.guiPipeline();
            if (own == RenderPipelines.GUI_TEXT) {
                return TEXT;
            }
            return own == RenderPipelines.GUI ? FILL : own;
        }

        @Override
        public TextureSetup textureSetup() {
            RenderPipeline own = renderable.guiPipeline();
            if (own == RenderPipelines.GUI) {
                return TextureSetup.noTexture();
            }
            var sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            return own == RenderPipelines.GUI_TEXT ? TextureSetup.singleTexture(renderable.textureView(), sampler)
                    : TextureSetup.singleTextureWithLightmap(renderable.textureView(), sampler);
        }
        //?}
    }
    //?} else {
    /*private static @Nullable ShaderInstance sFillShader;
    private static @Nullable ShaderInstance sTextShader;
    private static @Nullable ShaderInstance sTextIntensityShader;

    private static final class Types extends RenderType {
        private Types(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize,
                      boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
            super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
        }

        private static final RenderType FILL = RenderType.create(
                "steelframe_fill",
                DefaultVertexFormat.POSITION_COLOR,
                VertexFormat.Mode.QUADS,
                786432,
                false,
                true,
                CompositeState.builder()
                        .setShaderState(new ShaderStateShard(() -> sFillShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .createCompositeState(false));
    }

    private static final Map<RenderType, RenderType> TEXT_TYPES = new ConcurrentHashMap<>();

    private SteelframePaint() {
    }

    public static void registerShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), Steelframe.id("steelframe_fill"),
                    DefaultVertexFormat.POSITION_COLOR), shader -> sFillShader = shader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), Steelframe.id("steelframe_text"),
                    DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP), shader -> sTextShader = shader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), Steelframe.id("steelframe_text_intensity"),
                    DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP), shader -> sTextIntensityShader = shader);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load Steelframe GUI shaders", e);
        }
    }

    /^* Enables scissoring using pose-local coordinates, matching 26.x scissor behavior in translated windows. ^/
    public static void enableScissor(GuiGraphics g, int x0, int y0, int x1, int y1) {
        Matrix4f pose = g.pose().last().pose();
        Vector3f min = pose.transformPosition((float) x0, (float) y0, 0.0F, new Vector3f());
        Vector3f max = pose.transformPosition((float) x1, (float) y1, 0.0F, new Vector3f());
        g.enableScissor(Math.round(min.x), Math.round(min.y), Math.round(max.x), Math.round(max.y));
    }

    /^* A filled rectangle from (x0, y0) to (x1, y1) in any corner order. ^/
    public static void fill(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
        if ((color >>> 24) == 0) {
            return;
        }
        g.fill(sFillShader != null ? Types.FILL : RenderType.gui(), x0, y0, x1, y1, color);
    }

    public static void text(GuiGraphics g, Font font, @Nullable String text, int x, int y, int color, boolean shadow) {
        if (text != null) {
            text(g, font, Component.literal(text).getVisualOrderText(), x, y, color, shadow);
        }
    }

    public static void text(GuiGraphics g, Font font, Component text, int x, int y, int color, boolean shadow) {
        text(g, font, text.getVisualOrderText(), x, y, color, shadow);
    }

    /^* One line of text; a fully transparent color draws nothing, as with the game's own text. ^/
    public static void text(GuiGraphics g, Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        if ((color >>> 24) == 0) {
            return;
        }
        MultiBufferSource.BufferSource buffers = g.bufferSource();
        MultiBufferSource wrapped = type -> buffers.getBuffer(wrapTextType(type));
        font.drawInBatch(text, (float) x, (float) y, color, shadow, g.pose().last().pose(), wrapped,
                Font.DisplayMode.NORMAL, 0, 15728880);
        g.flush();
    }

    public static void centeredText(GuiGraphics g, Font font, String text, int centerX, int y, int color) {
        text(g, font, text, centerX - font.width(text) / 2, y, color, true);
    }

    private static RenderType wrapTextType(RenderType original) {
        return TEXT_TYPES.computeIfAbsent(original, type -> {
            boolean flat = type.format() == DefaultVertexFormat.POSITION_COLOR;
            boolean intensity = !flat && type.toString().contains("intensity");
            return new RenderType("steelframe_" + type, type.format(), type.mode(), type.bufferSize(),
                    type.affectsCrumbling(), type.sortOnUpload(),
                    () -> {
                        type.setupRenderState();
                        ShaderInstance shader = flat ? sFillShader : (intensity ? sTextIntensityShader : sTextShader);
                        if (shader != null) {
                            RenderSystem.setShader(() -> shader);
                        }
                    },
                    type::clearRenderState) {
            };
        });
    }
    *///?}
}
