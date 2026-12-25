package steelframe.impl.paint;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
//? if <26.4 {
import net.minecraft.client.renderer.texture.DynamicTexture;
//?}
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.metadata.gui.GuiMetadataSection;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.Nullable;
import steelframe.api.Steelframe;
import steelframe.api.paint.Canvas;
import steelframe.impl.SteelframeMod;

/**
 * The game's control sprites as the plain style draws them: read from the resource packs into the library's own
 * textures after every resource reload, instead of taken from the game's GUI atlas. Mods that recolor screens (Dark
 * Mode) rewrite the sprites of that atlas while it loads, which no guard at drawing time can undo; these copies never
 * pass through it. Resource packs still restyle the controls, their nine-slice metadata included. A sprite that cannot
 * be read is drawn from the atlas; an animated one shows its first frame.
 */
public enum PlainSprite {
    BUTTON("widget/button"),
    BUTTON_HIGHLIGHTED("widget/button_highlighted"),
    BUTTON_DISABLED("widget/button_disabled"),
    SLIDER("widget/slider"),
    SLIDER_HANDLE("widget/slider_handle"),
    SLIDER_HANDLE_HIGHLIGHTED("widget/slider_handle_highlighted"),
    TEXT_FIELD("widget/text_field"),
    TEXT_FIELD_HIGHLIGHTED("widget/text_field_highlighted");

    private final String path;
    //? if >=26.1 {
    private final Identifier texture;
    //?} else {
    /*private final ResourceLocation texture;
    *///?}
    /** How the loaded copy fills its area; null while there is no copy. */
    @Nullable
    private GuiSpriteScaling scaling;

    PlainSprite(String path) {
        this.path = path;
        this.texture = Steelframe.id("plain/" + path);
    }

    /** Reads every sprite again; runs on the render thread after the game reloaded its resources. */
    static void reload(ResourceManager manager) {
        for (PlainSprite sprite : values()) {
            sprite.scaling = null;
            try {
                sprite.load(manager);
            } catch (Exception unreadable) {
                SteelframeMod.LOGGER.debug("Plain sprite {} drawn from the game's atlas: {}", sprite.path,
                        unreadable.toString());
            }
        }
    }

    private void load(ResourceManager manager) throws Exception {
        //? if >=26.1 {
        Identifier file = Identifier.withDefaultNamespace("textures/gui/sprites/" + path + ".png");
        //?} else {
        /*ResourceLocation file = ResourceLocation.withDefaultNamespace("textures/gui/sprites/" + path + ".png");
        *///?}
        Resource resource = manager.getResourceOrThrow(file);
        GuiSpriteScaling read = resource.metadata().getSection(GuiMetadataSection.TYPE)
                .orElse(GuiMetadataSection.DEFAULT).scaling();
        //? if >=26.1 {
        AnimationMetadataSection animation = resource.metadata().getSection(AnimationMetadataSection.TYPE).orElse(null);
        //?} else {
        /*AnimationMetadataSection animation = resource.metadata().getSection(AnimationMetadataSection.SERIALIZER).orElse(null);
        *///?}
        NativeImage image;
        try (InputStream in = resource.open()) {
            image = NativeImage.read(in);
        }
        if (animation != null) {
            image = firstFrame(image, animation.calculateFrameSize(image.getWidth(), image.getHeight()));
        }
        //? if >=26.4 {
        /*ProtectedTextures.registerImage(Minecraft.getInstance().getTextureManager(), texture, image);
        *///?} else if >=26.1 {
        DynamicTexture copy = new DynamicTexture(texture::toString, image);
        Minecraft.getInstance().getTextureManager().register(texture, copy);
        //?} else {
        /*DynamicTexture copy = new DynamicTexture(image);
        Minecraft.getInstance().getTextureManager().register(texture, copy);
        *///?}
        scaling = read;
    }

    private static NativeImage firstFrame(NativeImage sheet, FrameSize size) {
        int width = Math.min(size.width(), sheet.getWidth()), height = Math.min(size.height(), sheet.getHeight());
        if (width == sheet.getWidth() && height == sheet.getHeight()) {
            return sheet;
        }
        try (sheet) {
            NativeImage frame = new NativeImage(width, height, false);
            sheet.copyRect(frame, 0, 0, 0, 0, width, height, false, false);
            return frame;
        }
    }

    /** Draws the sprite over an area as the game would: stretched, tiled or nine-sliced as its metadata says. */
    public void draw(Canvas c, int x, int y, int width, int height, int argb) {
        if (width <= 0 || height <= 0) {
            return;
        }
        if (scaling instanceof GuiSpriteScaling.NineSlice slice) {
            nineSlice(c, slice, x, y, width, height, argb);
        } else if (scaling instanceof GuiSpriteScaling.Tile tile) {
            tiled(c, x, y, width, height, 0, 0, tile.width(), tile.height(), tile.width(), tile.height(), argb);
        } else if (scaling != null) {
            c.texture(texture, x, y, width, height, 0, 0, 1, 1, 1, 1, argb);
        } else {
            c.sprite("minecraft:" + path, x, y, width, height, argb);
        }
    }

    /**
     * Borders at their own size, the rest repeated (or stretched when the metadata asks for it). A side that measures the
     * same as the sprite is drawn in one piece, as the game does.
     */
    private void nineSlice(Canvas c, GuiSpriteScaling.NineSlice slice, int x, int y, int width, int height, int argb) {
        int left = Math.min(slice.border().left(), width / 2), right = Math.min(slice.border().right(), width / 2);
        int top = Math.min(slice.border().top(), height / 2), bottom = Math.min(slice.border().bottom(), height / 2);
        if (width == slice.width()) left = right = 0;
        if (height == slice.height()) top = bottom = 0;
        for (int row = 0; row < 3; row++) {
            int dy = row == 0 ? 0 : row == 1 ? top : height - bottom;
            int dh = row == 0 ? top : row == 1 ? height - top - bottom : bottom;
            int v = row == 0 ? 0 : row == 1 ? top : slice.height() - bottom;
            int vh = row == 1 ? slice.height() - top - bottom : dh;
            for (int column = 0; column < 3; column++) {
                int dx = column == 0 ? 0 : column == 1 ? left : width - right;
                int dw = column == 0 ? left : column == 1 ? width - left - right : right;
                int u = column == 0 ? 0 : column == 1 ? left : slice.width() - right;
                int uw = column == 1 ? slice.width() - left - right : dw;
                if (dw <= 0 || dh <= 0) continue;
                if (stretches(slice)) {
                    c.texture(texture, x + dx, y + dy, dw, dh, u, v, uw, vh, slice.width(), slice.height(), argb);
                } else {
                    tiled(c, x + dx, y + dy, dw, dh, u, v, uw, vh, slice.width(), slice.height(), argb);
                }
            }
        }
    }

    private static boolean stretches(GuiSpriteScaling.NineSlice slice) {
        //? if >=26.1 {
        return slice.stretchInner();
        //?} else {
        /*return false; // the option does not exist in this version
        *///?}
    }

    /** Repeats the part (u, v, tileWidth, tileHeight) of the sprite over an area, cutting the last ones. */
    private void tiled(Canvas c, int x, int y, int width, int height, int u, int v, int tileWidth, int tileHeight,
                       int spriteWidth, int spriteHeight, int argb) {
        for (int dy = 0; dy < height; dy += tileHeight) {
            int h = Math.min(tileHeight, height - dy);
            for (int dx = 0; dx < width; dx += tileWidth) {
                int w = Math.min(tileWidth, width - dx);
                c.texture(texture, x + dx, y + dy, w, h, u, v, w, h, spriteWidth, spriteHeight, argb);
            }
        }
    }
}
