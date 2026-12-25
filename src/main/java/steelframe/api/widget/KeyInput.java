package steelframe.api.widget;

//? if >=26.1 {
import net.minecraft.client.input.KeyEvent;
//?} else {
/*import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;
*///?}

/**
 * Reads the modifier bits and shortcuts of a key passed to {@link Widget#onKeyDown}, the same way on every supported
 * Minecraft version (the bits themselves differ between versions, so never test them with numbers). Client only.
 *
 * <pre>{@code
 * protected boolean onKeyDown(int key, int scanCode, int modifiers) {
 *     if (KeyInput.isCopy(key, scanCode, modifiers)) { copy(); return true; }
 *     if (key == InputConstants.KEY_UP) { move(KeyInput.shiftDown(modifiers) ? -10 : -1); return true; }
 *     return false;
 * }
 * }</pre>
 */
public final class KeyInput {

    private KeyInput() {
    }

    //? if >=26.1 {
    /** Whether Shift is among {@code modifiers}. */
    public static boolean shiftDown(int modifiers) {
        return event(0, 0, modifiers).hasShiftDown();
    }

    /** Whether Control is among {@code modifiers}. */
    public static boolean controlDown(int modifiers) {
        return event(0, 0, modifiers).hasControlDown();
    }

    /** Whether Alt is among {@code modifiers}. */
    public static boolean altDown(int modifiers) {
        return event(0, 0, modifiers).hasAltDown();
    }

    /** Whether the key is the platform's Select All shortcut. */
    public static boolean isSelectAll(int key, int scanCode, int modifiers) {
        return event(key, scanCode, modifiers).isSelectAll();
    }

    /** Whether the key is the platform's Copy shortcut. */
    public static boolean isCopy(int key, int scanCode, int modifiers) {
        return event(key, scanCode, modifiers).isCopy();
    }

    /** Whether the key is the platform's Paste shortcut. */
    public static boolean isPaste(int key, int scanCode, int modifiers) {
        return event(key, scanCode, modifiers).isPaste();
    }

    /** Whether the key is the platform's Cut shortcut. */
    public static boolean isCut(int key, int scanCode, int modifiers) {
        return event(key, scanCode, modifiers).isCut();
    }

    private static KeyEvent event(int key, int scanCode, int modifiers) {
        //? if >=26.4 {
        /*return new KeyEvent(key, scanCode, modifiers, false);
        *///?} else {
        return new KeyEvent(key, scanCode, modifiers);
        //?}
    }
    //?} else {
    /*public static boolean shiftDown(int modifiers) {
        return (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
    }

    public static boolean controlDown(int modifiers) {
        return (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
    }

    public static boolean altDown(int modifiers) {
        return (modifiers & GLFW.GLFW_MOD_ALT) != 0;
    }

    public static boolean isSelectAll(int key, int scanCode, int modifiers) {
        return Screen.isSelectAll(key);
    }

    public static boolean isCopy(int key, int scanCode, int modifiers) {
        return Screen.isCopy(key);
    }

    public static boolean isPaste(int key, int scanCode, int modifiers) {
        return Screen.isPaste(key);
    }

    public static boolean isCut(int key, int scanCode, int modifiers) {
        return Screen.isCut(key);
    }
    *///?}
}
