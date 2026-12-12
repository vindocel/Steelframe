package steelframe.impl.compat.rei;

import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.screen.ExclusionZones;
import me.shedaniel.rei.forge.REIPluginClient;
import steelframe.api.screen.SteelframeContainerScreen;

/**
 * REI integration: the side tabs and the open windows of every Steelframe screen, also while a window is dragged, are
 * kept free of REI's lists, so the entry list moves aside (origin: Dimensional Flux {@code DfReiPlugin}).
 */
@REIPluginClient
public final class SteelframeReiPlugin implements REIClientPlugin {

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void registerExclusionZones(ExclusionZones zones) {
        zones.register(SteelframeContainerScreen.class, screen -> ((SteelframeContainerScreen<?>) screen).steelframeAreas()
                .stream().map(area -> new Rectangle(area.getX(), area.getY(), area.getWidth(), area.getHeight())).toList());
    }
}
