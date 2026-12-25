package steelframe.impl.style;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/** The sounds of the components: the vanilla button click, once per action. */
public final class Sounds {

    private Sounds() {
    }

    public static void click() {
        //? if >=26.4 {
        /*Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
        *///?} else {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        //?}
    }
}
