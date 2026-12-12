package steelframe.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

/** Opening screens, which moved from {@code Minecraft} to its {@code Gui} in Minecraft 26.3. */
public final class ClientScreens {

    private ClientScreens() {
    }

    /** The screen that is open, or null in game. */
    @Nullable
    public static Screen current() {
        //? if >=26.3 {
        /*return Minecraft.getInstance().gui.screen();
        *///?} else {
        return Minecraft.getInstance().screen;
        //?}
    }

    /** Opens {@code screen}, or closes the open screen when it is null. */
    public static void set(@Nullable Screen screen) {
        //? if >=26.3 {
        /*Minecraft.getInstance().gui.setScreen(screen);
        *///?} else {
        Minecraft.getInstance().setScreen(screen);
        //?}
    }
}
