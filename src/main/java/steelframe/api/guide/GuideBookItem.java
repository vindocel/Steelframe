package steelframe.api.guide;

import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * The guide book item: using it opens its guide on the client, and the book opens in the hand. Register one in your
 * mod like any item ({@code props -> new GuideBookItem(props, guideId)}); its item model is the library's book (see
 * {@code docs/guide.md}). The server also sends the crafting recipes to the clients, so the guide can show them.
 */
public class GuideBookItem extends Item {

    /** Opens a guide; set by the library's client, nothing on a dedicated server. */
    private static Consumer<Identifier> sOpen = id -> {
    };
    private static volatile boolean sUsed;

    private final Identifier guide;

    public GuideBookItem(Properties properties, Identifier guide) {
        super(properties);
        this.guide = guide;
        sUsed = true;
    }

    /** The guide this book opens. */
    public Identifier guide() {
        return guide;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) sOpen.accept(guide);
        return InteractionResult.SUCCESS;
    }

    /** Set by the library's client entry point. */
    public static void setOpener(Consumer<Identifier> opener) {
        sOpen = opener;
    }

    /** Whether any mod made a guide book (the server then sends the crafting recipes to clients). */
    public static boolean used() {
        return sUsed;
    }
}
