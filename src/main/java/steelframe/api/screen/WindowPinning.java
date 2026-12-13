package steelframe.api.screen;

import org.jspecify.annotations.Nullable;

/**
 * The pinned-window store of the library, for a mod that keeps its own window engine: the same client file
 * ({@code config/steelframe-window-pins.properties}) the library's own windows use. A pinned window reopens by itself
 * when its screen opens again, at the place the player left it, also after the game restarts. Screens built with
 * {@link ScreenBuilder} do all of this themselves ({@link Window#pinnable()}); call this only for windows drawn by a
 * mod's own code. Draw the pin button with {@code Icons.PIN_SMALL} and {@code Icons.PINNED_SMALL}, as the library does.
 * Client only.
 */
public final class WindowPinning {

    private WindowPinning() {
    }

    /**
     * Where a pinned window was left, as {x, y} from its default position, or null when it is not pinned.
     *
     * @param key a key unique to the screen and window, such as {@code mymod:machine/statistics}
     */
    public static int @Nullable [] offset(String key) {
        WindowPins.Offset offset = WindowPins.client().get(key);
        return offset == null ? null : new int[]{offset.x(), offset.y()};
    }

    /** Whether the window {@code key} is pinned. */
    public static boolean isPinned(String key) {
        return WindowPins.client().get(key) != null;
    }

    /** Pins the window {@code key} at {x, y} from its default position, or moves its pinned place there. */
    public static void pin(String key, int x, int y) {
        WindowPins.client().set(key, new WindowPins.Offset(x, y));
    }

    /** Unpins the window {@code key}: it stops reopening by itself. */
    public static void unpin(String key) {
        WindowPins.client().set(key, null);
    }
}
