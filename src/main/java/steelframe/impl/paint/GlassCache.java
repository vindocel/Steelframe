package steelframe.impl.paint;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
//? if <26.4 {
import net.minecraft.client.renderer.texture.DynamicTexture;
//?}
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import org.jspecify.annotations.Nullable;
import steelframe.impl.SteelframeMod;

/**
 * The body of a glass display painted once into a small texture and reused, pixel for pixel the same as painting it:
 * a large display is otherwise a few hundred one-pixel rectangles a frame, and every rectangle costs the game's GUI
 * render state an overlap search. One texture is kept for each size and accent in use, the least recently used
 * released past {@link #LIMIT}.
 */
public final class GlassCache {

    private static final int LIMIT = 96;
    private static int sNext;

    private record Key(int width, int height, int top, int bottom, int rim) {
    }

    //? if >=26.1 {
    private static final Map<Key, Identifier> TEXTURES = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Key, Identifier> eldest) {
            if (size() <= LIMIT) return false;
            Minecraft.getInstance().getTextureManager().release(eldest.getValue());
            return true;
        }
    };
    //?} else {
    /*private static final Map<Key, ResourceLocation> TEXTURES = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Key, ResourceLocation> eldest) {
            if (size() <= LIMIT) return false;
            Minecraft.getInstance().getTextureManager().release(eldest.getValue());
            return true;
        }
    };
    *///?}

    private GlassCache() {
    }

    /**
     * The texture of a glass body of {@code width}×{@code height} (the area inside the outer frame), or null when it
     * cannot be made; the caller then paints it rectangle by rectangle.
     */
    //? if >=26.1 {
    public static @Nullable Identifier body(int width, int height, int top, int bottom, int rim) {
        if (width <= 0 || height <= 0 || width > 1024 || height > 1024) return null;
        Key key = new Key(width, height, top, bottom, rim);
        Identifier id = TEXTURES.get(key);
        if (id != null) return id;
        try {
            NativeImage image = new NativeImage(width, height, false);
            paint(image, width, height, top, bottom, rim);
            id = steelframe.api.Steelframe.id("glass/" + (sNext++));
            //? if >=26.4 {
            /*ProtectedTextures.registerImage(Minecraft.getInstance().getTextureManager(), id, image);
            *///?} else {
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, image));
            //?}
            TEXTURES.put(key, id);
            return id;
        } catch (RuntimeException failed) {
            SteelframeMod.LOGGER.debug("Glass texture {}x{} not made: {}", width, height, failed.toString());
            return null;
        }
    }
    //?} else {
    /*public static @Nullable ResourceLocation body(int width, int height, int top, int bottom, int rim) {
        if (width <= 0 || height <= 0 || width > 1024 || height > 1024) return null;
        Key key = new Key(width, height, top, bottom, rim);
        ResourceLocation id = TEXTURES.get(key);
        if (id != null) return id;
        try {
            NativeImage image = new NativeImage(width, height, false);
            paint(image, width, height, top, bottom, rim);
            id = steelframe.api.Steelframe.id("glass/" + (sNext++));
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
            TEXTURES.put(key, id);
            return id;
        } catch (RuntimeException failed) {
            SteelframeMod.LOGGER.debug("Glass texture {}x{} not made: {}", width, height, failed.toString());
            return null;
        }
    }
    *///?}

    private static void putPixel(NativeImage image, int x, int y, int argb) {
        //? if >=26.1 {
        image.setPixel(x, y, argb);
        //?} else {
        /*// NativeImage.setPixelRGBA expects ABGR (0xAABBGGRR) on 1.21.1.
        int abgr = (argb & 0xFF00FF00) | ((argb & 0xFF) << 16) | ((argb >>> 16) & 0xFF);
        image.setPixelRGBA(x, y, abgr);
        *///?}
    }

    /** The same pixels as the rectangle-by-rectangle glass body, with (0, 0) at the rim's top left. */
    private static void paint(NativeImage image, int width, int height, int top, int bottom, int rim) {
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++) putPixel(image, x, y, 0xFF000000 | rim);
        int gw = width - 2, gh = height - 2;
        if (gw <= 0 || gh <= 0) return;
        for (int row = 0; row < gh; row++) {
            int color = ColorMath.mix(top, bottom, gh <= 1 ? 0 : row / (float) (gh - 1));
            if (row == 0) color = ColorMath.mix(rim, color, 0.7f);
            for (int x = 0; x < gw; x++) putPixel(image, 1 + x, 1 + row, 0xFF000000 | color);
        }
        if (gh >= 10) {
            int start = gh * 3 / 5;
            for (int col = 0; col < gw; col++) {
                int first = start - col / 2;
                for (int step = 0; step < 2; step++) {
                    int row = first + step;
                    if (row >= 1 && row < gh) {
                        int base = ColorMath.mix(top, bottom, row / (float) (gh - 1));
                        putPixel(image, 1 + col, 1 + row, 0xFF000000 | ColorMath.add(base, step == 0 ? 0x07090B : 0x05070A));
                    }
                }
            }
        }
        int cornerTop = ColorMath.mix(rim, top, 0.55f), cornerBottom = ColorMath.mix(rim, bottom, 0.7f);
        putPixel(image, 1, 1, 0xFF000000 | cornerTop);
        putPixel(image, gw, 1, 0xFF000000 | cornerTop);
        putPixel(image, 1, gh, 0xFF000000 | cornerBottom);
        putPixel(image, gw, gh, 0xFF000000 | cornerBottom);
    }
}
