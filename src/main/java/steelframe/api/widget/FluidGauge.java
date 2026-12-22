package steelframe.api.widget;

import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
*///?}
import net.neoforged.neoforge.fluids.FluidStack;
import steelframe.api.Steelframe;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Style;

/**
 * The liquid gauge of the author's mods, the liquid counterpart of the energy bar: a framed tank 64 pixels tall whose
 * interior fills from the bottom with the liquid's own animated texture and color (at 80% of its opacity), with a
 * shimmering reflection running over the liquid (42 frames, in step with the energy bar) and the frame with its level
 * marks on top. Width from 18 to 30 pixels: narrower tanks drop central columns, never stretch the frame or the marks
 * (origin: Dimensional Flux Miner {@code FluidGauge} and Bigger Reactors Rework {@code GaugeBar}, by the same author).
 * Its tooltip shows the liquid and the amount, unless the mod gives its own. {@link #draw} paints the same gauge
 * straight on a {@link Canvas}, for drawing outside a widget host (a recipe viewer category).
 *
 * <p>In a style with its own level gauge ({@link Style#levelGauge}), such as the plain one, the tank takes that look, at
 * the same size, with the liquid's own animated texture and color.
 */
public final class FluidGauge extends Widget<FluidGauge> {

    //? if >=26.1 {
    private static final Identifier EMPTY = Steelframe.id("textures/gui/gauge/fluid_empty.png");
    private static final Identifier MARKS = Steelframe.id("textures/gui/gauge/fluid_marks.png");
    private static final Identifier SHIMMER = Steelframe.id("textures/gui/gauge/fluid_shimmer_sheet.png");
    /** Textures of the gauge, protected from resource packs by the library. */
    public static final Identifier[] TEXTURES = {EMPTY, MARKS, SHIMMER};
    //?} else {
    /*private static final ResourceLocation EMPTY = Steelframe.id("textures/gui/gauge/fluid_empty.png");
    private static final ResourceLocation MARKS = Steelframe.id("textures/gui/gauge/fluid_marks.png");
    private static final ResourceLocation SHIMMER = Steelframe.id("textures/gui/gauge/fluid_shimmer_sheet.png");
    /^* Textures of the gauge, protected from resource packs by the library. ^/
    public static final ResourceLocation[] TEXTURES = {EMPTY, MARKS, SHIMMER};
    *///?}

    /** Widest gauge (the art's own width) and narrowest one. */
    public static final int MAX_WIDTH = 30, MIN_WIDTH = 18;
    /** Height of the gauge. */
    public static final int HEIGHT = 64;
    static final int FRAME = 3;
    private static final int INTERIOR = HEIGHT - 2 * FRAME, FRAMES = 42;
    private static final long FRAME_MS = 100;
    private static final float OPACITY = 0.8F;

    private final Supplier<FluidStack> fluid;
    private final DoubleSupplier capacity;

    private FluidGauge(Supplier<FluidStack> fluid, DoubleSupplier capacity) {
        super(MAX_WIDTH, HEIGHT);
        this.fluid = fluid;
        this.capacity = capacity;
        tooltip(() -> {
            FluidStack stack = fluid.get();
            String amount = String.format("%,d / %,d mB", stack.getAmount(), (long) capacity.getAsDouble());
            return stack.isEmpty() ? List.of(Component.literal(amount))
                    : List.of(stack.getHoverName(), Component.literal(amount));
        });
    }

    /** A gauge of the liquid {@code fluid} returns, out of {@code capacity} mB. */
    public static FluidGauge of(Supplier<FluidStack> fluid, DoubleSupplier capacity) {
        return new FluidGauge(fluid, capacity);
    }

    /** Only the width counts (18 to 30); the height is always 64. */
    @Override
    public FluidGauge size(int width, int height) {
        return super.size(Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, width)), HEIGHT);
    }

    @Override
    public FluidGauge width(int width) {
        return size(width, HEIGHT);
    }

    @Override
    protected boolean focusable() {
        return false;
    }

    @Override
    protected void paint(Canvas c, Style style, WidgetState state, int mouseX, int mouseY) {
        draw(c, x, y, width, fluid.get(), capacity.getAsDouble());
    }

    /**
     * Paints a gauge on {@code canvas}, as the widget does: {@code width} from 18 to 30 (64 tall), holding
     * {@code stack} out of {@code capacity} mB.
     */
    public static void draw(Canvas c, int x, int y, int width, FluidStack stack, double capacity) {
        int w = Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, width));
        double fraction = stack.isEmpty() || !(capacity > 0) ? 0 : stack.getAmount() / capacity;
        if (c.style().levelGauge(c, x, y, w, HEIGHT, fraction, false, (canvas, left, top, inner, tall) ->
                liquid(canvas, left, left + inner, top + tall - (tall + 15) / 16 * 16, top, top + tall, stack, 1))) {
            return;
        }
        int chrome = c.theme().chrome(0xFFFFFFFF);
        frameTexture(c, x, y, w, EMPTY, chrome);
        int bottom = HEIGHT - FRAME;
        int top = bottom - filled(stack, capacity);
        if (top < bottom) {
            liquid(c, x + FRAME, x + w - FRAME, y + FRAME, y + top, y + bottom, stack, OPACITY);
            int frameV = (int) ((Util.getMillis() / FRAME_MS) % FRAMES) * HEIGHT;
            int shimmerU = FRAME + (MAX_WIDTH - w) / 2; // keeps the diagonal reflection whole when narrower
            c.texture(SHIMMER, x + FRAME, y + top, w - 2 * FRAME, bottom - top, shimmerU, frameV + top,
                    w - 2 * FRAME, bottom - top, MAX_WIDTH, HEIGHT * FRAMES, 0xFFFFFFFF);
        }
        frameTexture(c, x, y, w, MARKS, chrome);
    }

    /**
     * The tank art for {@link LevelGauge}: the frame with its level marks and nothing behind them, or the empty tank, or
     * only the frame.
     */
    static void tank(Canvas c, int x, int y, int width, boolean background, boolean marks) {
        int chrome = c.theme().chrome(0xFFFFFFFF);
        if (marks || background) {
            frameTexture(c, x, y, width, marks ? MARKS : EMPTY, chrome);
            return;
        }
        int inner = HEIGHT - 2 * FRAME, right = MAX_WIDTH - FRAME;
        for (int v : new int[]{0, HEIGHT - FRAME}) {
            int split = width - 2 * FRAME;
            c.texture(EMPTY, x, y + v, split, FRAME, 0, v, split, FRAME, MAX_WIDTH, HEIGHT, chrome);
            c.texture(EMPTY, x + split, y + v, width - split, FRAME, split + MAX_WIDTH - width, v, width - split, FRAME,
                    MAX_WIDTH, HEIGHT, chrome);
        }
        c.texture(EMPTY, x, y + FRAME, FRAME, inner, 0, FRAME, FRAME, inner, MAX_WIDTH, HEIGHT, chrome);
        c.texture(EMPTY, x + width - FRAME, y + FRAME, FRAME, inner, right, FRAME, FRAME, inner, MAX_WIDTH, HEIGHT,
                chrome);
    }

    /** The frame art at this width: the left part and the right part, central columns left out. */
    //? if >=26.1 {
    private static void frameTexture(Canvas c, int x, int y, int width, Identifier texture, int tint) {
    //?} else {
    /*private static void frameTexture(Canvas c, int x, int y, int width, ResourceLocation texture, int tint) {
    *///?}
        int split = width - 2 * FRAME;
        c.texture(texture, x, y, split, HEIGHT, 0, 0, split, HEIGHT, MAX_WIDTH, HEIGHT, tint);
        c.texture(texture, x + split, y, width - split, HEIGHT, split + MAX_WIDTH - width, 0, width - split, HEIGHT,
                MAX_WIDTH, HEIGHT, tint);
    }

    private static int filled(FluidStack stack, double capacity) {
        if (stack.isEmpty() || !(capacity > 0)) return 0;
        return (int) Math.max(1, Math.min(INTERIOR, INTERIOR * (double) stack.getAmount() / capacity));
    }

    /**
     * The rows from {@code top} to {@code bottom} tiled with the liquid's still sprite, tinted with its color. The tiles
     * start at row {@code origin}, at or above {@code top}.
     */
    private static void liquid(Canvas c, int left, int right, int origin, int top, int bottom, FluidStack stack,
                               float opacity) {
        //? if >=26.1 {
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(stack.getFluid().defaultFluidState());
        TextureAtlasSprite sprite = model.stillMaterial().sprite();
        int tint = model.fluidTintSource() != null ? model.fluidTintSource().colorAsStack(stack) : 0xFFFFFFFF;
        int color = ARGB.color(Math.round(ARGB.alpha(tint) * opacity), tint);
        Identifier atlas = sprite.atlasLocation();
        //?} else {
        /*IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(stack.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(ext.getStillTexture(stack));
        int tint = ext.getTintColor(stack);
        int color = FastColor.ARGB32.color(Math.round(FastColor.ARGB32.alpha(tint) * opacity), tint);
        ResourceLocation atlas = InventoryMenu.BLOCK_ATLAS;
        *///?}
        int spriteWidth = sprite.contents().width(), spriteHeight = sprite.contents().height();
        int atlasWidth = Math.round(spriteWidth / (sprite.getU1() - sprite.getU0()));
        int atlasHeight = Math.round(spriteHeight / (sprite.getV1() - sprite.getV0()));
        float spriteU = sprite.getU0() * atlasWidth, spriteV = sprite.getV0() * atlasHeight;
        for (int tileY = origin; tileY < bottom; tileY += 16) {
            int drawY = Math.max(tileY, top);
            int drawHeight = Math.min(tileY + 16, bottom) - drawY;
            if (drawHeight <= 0) continue;
            for (int tileX = left; tileX < right; tileX += 16) {
                int drawWidth = Math.min(16, right - tileX);
                c.texture(atlas, tileX, drawY, drawWidth, drawHeight,
                        spriteU, spriteV + (drawY - tileY) * spriteHeight / 16.0F,
                        drawWidth * spriteWidth / 16, drawHeight * spriteHeight / 16, atlasWidth, atlasHeight, color);
            }
        }
    }
}
