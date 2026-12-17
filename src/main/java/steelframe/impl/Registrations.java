package steelframe.impl;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

/**
 * What consumer mods registered with the library: textures to protect and the packages of their Steelframe screens.
 * Plain data, safe on a dedicated server; the client parts read it.
 */
public final class Registrations {

    //? if >=26.1 {
    private static final Set<Identifier> TEXTURES = new LinkedHashSet<>();
    //?} else {
    /*private static final Set<ResourceLocation> TEXTURES = new LinkedHashSet<>();
    *///?}
    private static final Set<String> SCREEN_PACKAGES = new LinkedHashSet<>(List.of("steelframe."));

    private Registrations() {
    }

    //? if >=26.1 {
    public static synchronized void protectTextures(Collection<Identifier> textures) {
        TEXTURES.addAll(textures);
    }

    public static synchronized List<Identifier> textures() {
        return List.copyOf(TEXTURES);
    }
    //?} else {
    /*public static synchronized void protectTextures(Collection<ResourceLocation> textures) {
        TEXTURES.addAll(textures);
    }

    public static synchronized List<ResourceLocation> textures() {
        return List.copyOf(TEXTURES);
    }
    *///?}

    public static synchronized void protectScreens(String packagePrefix) {
        SCREEN_PACKAGES.add(packagePrefix.endsWith(".") ? packagePrefix : packagePrefix + ".");
    }

    public static synchronized List<String> screenPackages() {
        return List.copyOf(SCREEN_PACKAGES);
    }
}
