package steelframe.impl.paint;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.resources.VanillaClientListeners;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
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
                //? if >=26.1 {
                manager.register(id, new DynamicTexture(id::toString, image));
                //?} else {
                /*manager.register(id, new DynamicTexture(image));
                *///?}
            } catch (Exception unreadable) {
                SteelframeMod.LOGGER.debug("Protected texture {} kept as loaded: {}", id, unreadable.toString());
            }
        }
    }

    /**
     * The file from the jars of the mods: the mods share one class loader, and asset paths are not Java packages, so
     * any mod's assets are reachable through it. Resource packs are not part of it.
     */
    private static InputStream open(String path) {
        return ProtectedTextures.class.getClassLoader().getResourceAsStream(path);
    }
}
