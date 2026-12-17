package steelframe.impl.paint;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import steelframe.api.icon.Icon;

/**
 * The drawn part of an icon (its opaque pixels), read once from the texture and kept, so buttons center the drawing
 * itself rather than the file with its transparent margin. Cleared on resource reload.
 */
public final class IconBounds {

    //? if >=26.1 {
    private static final Map<Identifier, int[]> CACHE = new ConcurrentHashMap<>();
    //?} else {
    /*private static final Map<ResourceLocation, int[]> CACHE = new ConcurrentHashMap<>();
    *///?}

    private IconBounds() {
    }

    /** {x, y, width, height} of the opaque pixels; the whole icon when the texture cannot be read. */
    public static int[] of(Icon icon) {
        return CACHE.computeIfAbsent(icon.texture(), id -> read(icon));
    }

    public static void clear() {
        CACHE.clear();
    }

    private static int[] read(Icon icon) {
        var resource = Minecraft.getInstance().getResourceManager().getResource(icon.texture());
        if (resource.isEmpty()) return new int[]{0, 0, icon.width(), icon.height()};
        try (InputStream in = resource.get().open(); NativeImage image = NativeImage.read(in)) {
            int x0 = image.getWidth(), y0 = image.getHeight(), x1 = -1, y1 = -1;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    //? if >=26.1 {
                    int pixel = image.getPixel(x, y);
                    //?} else {
                    /*int pixel = image.getPixelRGBA(x, y);
                    *///?}
                    if ((pixel >>> 24) != 0) {
                        x0 = Math.min(x0, x);
                        y0 = Math.min(y0, y);
                        x1 = Math.max(x1, x);
                        y1 = Math.max(y1, y);
                    }
                }
            }
            return x1 < 0 ? new int[]{0, 0, icon.width(), icon.height()} : new int[]{x0, y0, x1 - x0 + 1, y1 - y0 + 1};
        } catch (Exception unreadable) {
            return new int[]{0, 0, icon.width(), icon.height()};
        }
    }
}
