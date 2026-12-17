package steelframe.impl;

//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

/**
 * Turns the version-neutral {@code "namespace:path"} strings of the public API into the game's resource location
 * type ({@code Identifier} on 26.1 and later, {@code ResourceLocation} on 1.21.1). Internal: the API accepts strings so
 * a mod writes the same code on every supported Minecraft version.
 */
public final class Ids {

    private Ids() {
    }

    //? if >=26.1 {
    /**
     * Parses {@code "namespace:path"}. The namespace is required.
     *
     * @throws IllegalArgumentException when the text has no namespace or holds characters a resource location does not
     *                                  allow
     */
    public static Identifier parse(String id) {
        check(id);
        Identifier parsed = Identifier.tryParse(id);
        if (parsed == null) throw invalid(id);
        return parsed;
    }

    /** {@code "namespace:path"}, or {@code path} in {@code defaultNamespace} when the text has no namespace. */
    public static Identifier parse(String id, String defaultNamespace) {
        if (id != null && id.indexOf(':') < 0) return of(defaultNamespace, id);
        return parse(id);
    }

    /** A location from its namespace and path, both validated. */
    public static Identifier of(String namespace, String path) {
        Identifier parsed = Identifier.tryBuild(namespace, path);
        if (parsed == null) throw invalid(namespace + ":" + path);
        return parsed;
    }

    /** The location as {@code "namespace:path"}. */
    public static String text(Identifier id) {
        return id.toString();
    }
    //?} else {
    /*public static ResourceLocation parse(String id) {
        check(id);
        ResourceLocation parsed = ResourceLocation.tryParse(id);
        if (parsed == null) throw invalid(id);
        return parsed;
    }

    public static ResourceLocation parse(String id, String defaultNamespace) {
        if (id != null && id.indexOf(':') < 0) return of(defaultNamespace, id);
        return parse(id);
    }

    public static ResourceLocation of(String namespace, String path) {
        ResourceLocation parsed = ResourceLocation.tryBuild(namespace, path);
        if (parsed == null) throw invalid(namespace + ":" + path);
        return parsed;
    }

    public static String text(ResourceLocation id) {
        return id.toString();
    }
    *///?}

    private static void check(String id) {
        if (id == null) throw new IllegalArgumentException("Steelframe: a resource id is required, got null");
        int colon = id.indexOf(':');
        if (colon <= 0 || colon == id.length() - 1) {
            throw new IllegalArgumentException("Steelframe: invalid resource id '" + id
                    + "': expected \"namespace:path\", such as \"mymod:textures/gui/icon.png\"");
        }
    }

    private static IllegalArgumentException invalid(String id) {
        return new IllegalArgumentException("Steelframe: invalid resource id '" + id
                + "': the namespace allows [a-z0-9_.-] and the path [a-z0-9_.-/]");
    }
}
