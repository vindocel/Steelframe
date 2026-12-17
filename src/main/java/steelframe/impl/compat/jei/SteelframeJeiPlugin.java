package steelframe.impl.compat.jei;

import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.renderer.Rect2i;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import steelframe.api.Steelframe;
import steelframe.api.screen.SteelframeContainerScreen;

/**
 * JEI integration: the side tabs and the open windows of every Steelframe screen, also while a window is dragged, are
 * kept free of JEI's lists, so the ingredient list moves aside (origin: Dimensional Flux {@code DfJeiPlugin}).
 */
@JeiPlugin
public final class SteelframeJeiPlugin implements IModPlugin {

    @Override
    //? if >=26.1 {
    public Identifier getPluginUid() {
    //?} else {
    /*public ResourceLocation getPluginUid() {
    *///?}
        return Steelframe.id("jei_plugin");
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGenericGuiContainerHandler(SteelframeContainerScreen.class, new IGuiContainerHandler() {
            @Override
            public List<Rect2i> getGuiExtraAreas(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen screen) {
                return ((SteelframeContainerScreen<?>) screen).steelframeAreas();
            }
        });
    }
}
