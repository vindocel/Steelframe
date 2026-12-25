package steelframe.impl.client;

//? if >=26.1 {
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
//?} else {
/*import net.minecraft.client.gui.screens.Screen;
*///?}

/**
 * Bridges the version-neutral input of the public API (pointer position and button, key code, scan code and
 * modifiers, code point) and the game's own input types, which differ between Minecraft versions. Internal, client
 * only.
 */
public final class Inputs {

    private Inputs() {
    }

    /** Whether either Shift key is held now. */
    public static boolean shiftHeld() {
        //? if >=26.1 {
        return Minecraft.getInstance().hasShiftDown();
        //?} else {
        /*return Screen.hasShiftDown();
        *///?}
    }

    /** Whether either Control key is held now. */
    public static boolean controlHeld() {
        //? if >=26.1 {
        return Minecraft.getInstance().hasControlDown();
        //?} else {
        /*return Screen.hasControlDown();
        *///?}
    }

    /** Whether either Alt key is held now. */
    public static boolean altHeld() {
        //? if >=26.1 {
        return Minecraft.getInstance().hasAltDown();
        //?} else {
        /*return Screen.hasAltDown();
        *///?}
    }

    //? if >=26.1 {
    /** The modifier keys held now, as the game's modifier bits. */
    public static int currentModifiers() {
        return (shiftHeld() ? InputConstants.MOD_SHIFT : 0) | (controlHeld() ? InputConstants.MOD_CONTROL : 0)
                | (altHeld() ? InputConstants.MOD_ALT : 0);
    }

    /** A mouse event for a neutral pointer, with the modifier keys held now. */
    public static MouseButtonEvent mouse(double x, double y, int button) {
        return new MouseButtonEvent(x, y, new MouseButtonInfo(button, currentModifiers()));
    }

    /** A key event from its neutral parts. */
    public static KeyEvent key(int key, int scanCode, int modifiers) {
        //? if >=26.4 {
        /*return new KeyEvent(key, scanCode, modifiers, false);
        *///?} else {
        return new KeyEvent(key, scanCode, modifiers);
        //?}
    }

    /** The second code of a key event: the scan code on 26.1, the platform key code on 26.3. */
    public static int scanCode(KeyEvent event) {
        //? if >=26.3 {
        /*return event.keycode();
        *///?} else {
        return event.scancode();
        //?}
    }

    /** A character event from its code point. */
    public static CharacterEvent character(int codePoint) {
        return new CharacterEvent(codePoint);
    }
    //?}
}
