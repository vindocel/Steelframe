package steelframe.impl.paint;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
//? if >=26.4 {
/*import java.nio.file.Path;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.resources.VanillaClientListeners;
*///?} else if >=26.1 {
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.resources.VanillaClientListeners;
//?} else {
/*import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
*///?}
import steelframe.api.Steelframe;
import steelframe.impl.Registrations;
import steelframe.impl.SteelframeMod;

/**
 * Protected textures are loaded straight from their mod's own jar after every resource reload and replace whatever the
 * texture manager loaded under the same names, so resource packs and mods that recolor GUI textures while they load
 * never reach Steelframe screens. A texture that cannot be read from its jar keeps the one the game loaded. Origin:
 * Dimensional Flux {@code SteelframeTextures}, by the same author.
 */
public final class ProtectedTextures {

    //? if >=26.1 {
    private static final Identifier LISTENER = Steelframe.id("protected_textures");
    //?}

    private ProtectedTextures() {
    }

    /** Runs after the game reloaded its textures. */
    //? if >=26.1 {
    public static void register(AddClientReloadListenersEvent event) {
        event.addListener(LISTENER, (ResourceManagerReloadListener) manager -> {
            IconBounds.clear();
            protect();
            PlainSprite.reload(manager);
        });
        event.addDependency(VanillaClientListeners.TEXTURES, LISTENER);
    }
    //?} else {
    /*public static void register(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> {
            IconBounds.clear();
            protect();
            PlainSprite.reload(manager);
        });
    }
    *///?}

    private static void protect() {
        var manager = Minecraft.getInstance().getTextureManager();
        //? if >=26.1 {
        List<Identifier> textures = new ArrayList<>(Registrations.textures());
        for (Identifier id : textures) {
        //?} else {
        /*List<ResourceLocation> textures = new ArrayList<>(Registrations.textures());
        for (ResourceLocation id : textures) {
        *///?}
            String path = "assets/" + id.getNamespace() + "/" + id.getPath();
            try (InputStream in = open(path)) {
                if (in == null) {
                    continue;
                }
                NativeImage image = NativeImage.read(in);
                //? if >=26.4 {
                /*registerImage(manager, id, image);
                *///?} else if >=26.1 {
                manager.register(id, new DynamicTexture(id::toString, image));
                //?} else {
                /*manager.register(id, new DynamicTexture(image));
                *///?}
            } catch (Exception unreadable) {
                SteelframeMod.LOGGER.debug("Protected texture {} kept as loaded: {}", id, unreadable.toString());
            }
        }
    }

    //? if >=26.4 {
    /*static void registerImage(TextureManager manager, Identifier id, NativeImage image) {
        int[] pixels = image.getPixelsABGR();
        int width = image.getWidth();
        int height = image.getHeight();
        image.close();
        manager.registerProvider(id, new TextureProvider<TextureContents, TextureResources>() {
            @Override
            public TextureContents prepareState(ResourceManager resourceManager, Identifier identifier) {
                NativeImage copy = new NativeImage(width, height, false);
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        copy.setPixelABGR(x, y, pixels[y * width + x]);
                    }
                }
                return new TextureContents(copy, null);
            }

            @Override
            public TextureContents missingState() {
                return TextureContents.createMissing();
            }

            @Override
            public TextureResources createTexture(TextureContents state, Identifier identifier) {
                return TextureResources.from2dImage(identifier::toString, state.image());
            }

            @Override
            public void dumpContents(Identifier identifier, Path outputDirectory, TextureResources texture) {
                texture.dumpContents(identifier, outputDirectory);
            }

            @Override
            public void releaseTexture(TextureResources texture) {
                texture.close();
            }
        });
    }
    *///?}

    /**
     * The file from the jars of the mods: the mods share one class loader, and asset paths are not Java packages, so
     * any mod's assets are reachable through it. Resource packs are not part of it.
     */
    private static InputStream open(String path) {
        return ProtectedTextures.class.getClassLoader().getResourceAsStream(path);
    }
}
