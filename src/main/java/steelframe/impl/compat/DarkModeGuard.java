package steelframe.impl.compat;

import java.lang.reflect.Field;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModList;
import org.jspecify.annotations.Nullable;
import steelframe.impl.Registrations;
import steelframe.impl.SteelframeMod;

/**
 * Keeps the dark mode mods off Steelframe screens, which have their own light and dark looks (origin: Dimensional Flux
 * {@code DarkModeCompat}, by the same author):
 * <ul>
 * <li>Dark Mode Everywhere: its shader skips every draw call made from the packages on its exception list, sent as an
 * inter-mod message. Its text recoloring does not read that list, so its chosen theme is also cleared while a
 * Steelframe screen draws and put back right after.</li>
 * <li>Dark Mode: it darkens filled rectangles and recolors text while it is active. It is switched off while a
 * Steelframe screen draws and switched back on right after.</li>
 * </ul>
 * A screen is a Steelframe screen when its class is in the library or in a package a mod registered with
 * {@code Steelframe.protectScreens}. Without these mods nothing happens; if they change, the guard quietly does nothing.
 */
public final class DarkModeGuard {

    private static final String EVERYWHERE_ID = "darkmodeeverywhere";
    private static final String DARK_MODE_ID = "darkmode";

    @Nullable
    private static Field sTheme;
    @Nullable
    private static Field sDarkGate;
    private static boolean sLookedUp;
    @Nullable
    private static Object sSuspendedTheme;
    private static boolean sSuspendedGate;

    private DarkModeGuard() {
    }

    /** Puts the library and every registered screen package on Dark Mode Everywhere's shader exception list. */
    public static void sendExceptions() {
        if (ModList.get().isLoaded(EVERYWHERE_ID)) {
            for (String prefix : Registrations.screenPackages()) {
                InterModComms.sendTo(EVERYWHERE_ID, "dme-shaderblacklist", () -> prefix);
            }
        }
    }

    private static boolean protectedScreen(Object screen) {
        String name = screen.getClass().getName();
        for (String prefix : Registrations.screenPackages()) {
            if (name.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static void lookUp() {
        if (sLookedUp) {
            return;
        }
        sLookedUp = true;
        if (ModList.get().isLoaded(EVERYWHERE_ID)) {
            try {
                sTheme = Class.forName("com.buuz135.darkmodeeverywhere.ClientProxy").getField("SELECTED_SHADER_VALUE");
            } catch (ReflectiveOperationException | RuntimeException unavailable) {
                SteelframeMod.LOGGER.debug("Dark Mode Everywhere theme not reachable: {}", unavailable.toString());
            }
        }
        if (ModList.get().isLoaded(DARK_MODE_ID)) {
            try {
                Field gate = Class.forName("my.celium.org.darkmode.DarkGate").getDeclaredField("active");
                gate.setAccessible(true);
                sDarkGate = gate;
            } catch (ReflectiveOperationException | RuntimeException unavailable) {
                SteelframeMod.LOGGER.debug("Dark Mode switch not reachable: {}", unavailable.toString());
            }
        }
    }

    /** Before a screen draws: turns the dark mode mods off when it is a Steelframe screen. */
    public static void beforeScreen(Object screen) {
        if (!protectedScreen(screen)) {
            return;
        }
        lookUp();
        if (sTheme != null) {
            try {
                sSuspendedTheme = sTheme.get(null);
                sTheme.set(null, null);
            } catch (ReflectiveOperationException | RuntimeException unavailable) {
                sSuspendedTheme = null;
            }
        }
        if (sDarkGate != null) {
            try {
                sSuspendedGate = sDarkGate.getBoolean(null);
                if (sSuspendedGate) {
                    sDarkGate.setBoolean(null, false);
                }
            } catch (ReflectiveOperationException | RuntimeException unavailable) {
                sSuspendedGate = false;
            }
        }
    }

    /** After a screen drew: turns them back on as they were. */
    public static void afterScreen() {
        if (sSuspendedTheme != null && sTheme != null) {
            try {
                sTheme.set(null, sSuspendedTheme);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // left as the mod set it
            }
        }
        sSuspendedTheme = null;
        if (sSuspendedGate && sDarkGate != null) {
            try {
                sDarkGate.setBoolean(null, true);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // left as the mod set it
            }
        }
        sSuspendedGate = false;
    }
}
