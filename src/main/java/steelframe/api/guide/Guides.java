package steelframe.api.guide;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import org.jspecify.annotations.Nullable;
import steelframe.impl.Ids;
import steelframe.impl.guide.GuideScreen;
import steelframe.impl.guide.BookAnimation;

/** The guides of every mod. Register yours in your client entry point (during mod construction). */
public final class Guides {

    //? if >=26.1 {
    private static final Map<Identifier, Guide> GUIDES = new LinkedHashMap<>();

    private Guides() {
    }

    /** Registers a guide; its book models load with the game's models. */
    public static void register(Guide guide) {
        GUIDES.put(guide.id(), guide);
    }

    private static final java.util.Set<Identifier> MODELS = new java.util.LinkedHashSet<>();

    /**
     * Loads a model (a block model id such as {@code yourmod:block/machine_formed}) as a standalone model, for a
     * structure's formed view. Call it in your client entry point.
     */
    public static void model(Identifier id) {
        MODELS.add(id);
    }

    /** Every model registered with {@link #model}. */
    public static java.util.Set<Identifier> models() {
        return java.util.Collections.unmodifiableSet(MODELS);
    }

        /** The guide {@code id}, or null. */
    public static @Nullable Guide get(Identifier id) {
        return GUIDES.get(id);
    }

    /** Every registered guide. */
    public static Collection<Guide> all() {
        return GUIDES.values();
    }

    /** Opens the guide {@code id} (the book in the hand opens behind it). */
    public static void open(Identifier id) {
        Guide guide = GUIDES.get(id);
        if (guide == null) return;
        BookAnimation.requestOpen();
        steelframe.impl.client.ClientScreens.set(new GuideScreen(guide));
    }
    //?} else {
    /*private static final Map<ResourceLocation, Guide> GUIDES = new LinkedHashMap<>();

    private Guides() {
    }

    /^* Registers a guide; its book models load with the game's models. ^/
    public static void register(Guide guide) {
        GUIDES.put(guide.id(), guide);
    }

    private static final java.util.Set<ResourceLocation> MODELS = new java.util.LinkedHashSet<>();

    /^*
     * Loads a model (a block model id such as {@code yourmod:block/machine_formed}) as a standalone model, for a
     * structure's formed view. Call it in your client entry point.
     ^/
    public static void model(ResourceLocation id) {
        MODELS.add(id);
    }

    /^* Every model registered with {@link #model}. ^/
    public static java.util.Set<ResourceLocation> models() {
        return java.util.Collections.unmodifiableSet(MODELS);
    }

    /^* The guide {@code id}, or null. ^/
    public static @Nullable Guide get(ResourceLocation id) {
        return GUIDES.get(id);
    }

    /^* Every registered guide. ^/
    public static Collection<Guide> all() {
        return GUIDES.values();
    }

    /^* Opens the guide {@code id} (the book in the hand opens behind it). ^/
    public static void open(ResourceLocation id) {
        Guide guide = GUIDES.get(id);
        if (guide == null) return;
        BookAnimation.requestOpen();
        steelframe.impl.client.ClientScreens.set(new GuideScreen(guide));
    }
    *///?}

    /**
     * Loads the model {@code "namespace:path"} (such as {@code "mymod:block/machine_formed"}) as a standalone model,
     * for a structure's formed view. The same call works on every supported Minecraft version.
     */
    public static void model(String id) {
        model(Ids.parse(id));
    }

    /** The guide {@code "namespace:path"}, or null. The same call works on every supported Minecraft version. */
    public static @Nullable Guide get(String id) {
        return get(Ids.parse(id));
    }

    /**
     * Opens the guide {@code "namespace:path"} (the book in the hand opens behind it). The same call works on every
     * supported Minecraft version.
     */
    public static void open(String id) {
        open(Ids.parse(id));
    }
}
