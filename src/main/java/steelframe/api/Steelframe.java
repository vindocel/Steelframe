package steelframe.api;

import java.util.List;
import net.minecraft.resources.Identifier;
import steelframe.impl.Registrations;

/**
 * Entry point of the Steelframe Lib API: the library's mod id and its resource locations. More entry points (screens,
 * registration of a consumer mod, protected textures) are added stage by stage.
 */
public final class Steelframe {

    /** Mod id of the library, also the namespace of its resources. */
    public static final String MOD_ID = "steelframe";

    private Steelframe() {
    }

    /**
     * A resource location in the library's namespace.
     *
     * @param path the path inside the {@code steelframe} namespace, such as {@code textures/gui/icon/16/home.png}
     * @return the location {@code steelframe:<path>}
     */
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    /**
     * Protects textures of a mod from resource packs and recoloring mods: after every resource reload they are read
     * again straight from the mod's own jar and replace whatever was loaded under the same names. Use it for the icons
     * and pictures of Steelframe screens. Call it during mod construction; safe on a dedicated server (it does nothing
     * there).
     *
     * @param textures full texture locations, such as {@code mymod:textures/gui/icons/fuel.png}
     */
    public static void protectTextures(Identifier... textures) {
        Registrations.protectTextures(List.of(textures));
    }

    /**
     * Keeps the dark mode mods (Dark Mode, Dark Mode Everywhere) off the screens of a package, because Steelframe
     * screens have their own light and dark looks. The library's own screens are always covered. Call it during mod
     * construction.
     *
     * @param packagePrefix the package of the mod's screens, such as {@code mymod.client.screen}
     */
    public static void protectScreens(String packagePrefix) {
        Registrations.protectScreens(packagePrefix);
    }
}
