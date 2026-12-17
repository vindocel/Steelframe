//? if <26.1 {
/*package steelframe.impl.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.widget.Bounds;
import net.minecraft.client.renderer.Rect2i;
import steelframe.api.screen.SteelframeAreas;

/^*
 * EMI integration: the side tabs and open windows of every Steelframe screen, also while a window is dragged,
 * are kept free of EMI's panels so recipe lists move aside automatically on Minecraft 1.21.1.
 ^/
@EmiEntrypoint
public final class SteelframeEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        registry.addGenericExclusionArea((screen, out) -> {
            if (screen instanceof SteelframeAreas areas) {
                for (Rect2i area : areas.steelframeAreas()) {
                    out.accept(new Bounds(area.getX(), area.getY(), area.getWidth(), area.getHeight()));
                }
            }
        });
    }
}
*///?}
