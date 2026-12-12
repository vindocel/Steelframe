package steelframe.impl;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.Identifier;

/**
 * What consumer mods registered with the library: textures to protect and the packages of their Steelframe screens.
 * Plain data, safe on a dedicated server; the client parts read it.
 */
public final class Registrations {

    private static final Set<Identifier> TEXTURES = new LinkedHashSet<>();
    private static final Set<String> SCREEN_PACKAGES = new LinkedHashSet<>(List.of("steelframe."));

    private Registrations() {
    }

    public static synchronized void protectTextures(Collection<Identifier> textures) {
        TEXTURES.addAll(textures);
    }

    public static synchronized List<Identifier> textures() {
        return List.copyOf(TEXTURES);
    }

    public static synchronized void protectScreens(String packagePrefix) {
        SCREEN_PACKAGES.add(packagePrefix.endsWith(".") ? packagePrefix : packagePrefix + ".");
    }

    public static synchronized List<String> screenPackages() {
        return List.copyOf(SCREEN_PACKAGES);
    }
}
