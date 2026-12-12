package steelframe.api.guide;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import steelframe.impl.guide.GuideScreen;
import steelframe.impl.guide.BookAnimation;

/** The guides of every mod. Register yours in your client entry point (during mod construction). */
public final class Guides {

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
}
