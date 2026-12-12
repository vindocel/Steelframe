package steelframe.api.screen;

import java.util.List;
import net.minecraft.client.renderer.Rect2i;

/**
 * A screen with parts outside its panel (side tabs, floating windows) that recipe viewers must keep their lists clear
 * of. Every Steelframe screen implements it; the library's JEI and REI plugins read it every frame, so the lists move
 * aside while a window is dragged next to them. A hand-written container screen may implement it too.
 */
public interface SteelframeAreas {

    /** The areas outside the panel, in screen coordinates. */
    List<Rect2i> steelframeAreas();
}
