package steelframe.example.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import steelframe.api.config.ConfigScreen;
import steelframe.example.ExampleConfig;
import steelframe.example.SteelframeExample;

/** The example mod on the client: its screen is registered like any container screen. */
@Mod(value = SteelframeExample.MOD_ID, dist = Dist.CLIENT)
public final class ExampleClient {

    public ExampleClient(IEventBus modBus, ModContainer container) {
        modBus.addListener((RegisterMenuScreensEvent event) ->
                event.register(SteelframeExample.MACHINE_MENU.get(), ExampleMachineScreen::new));
        // the guide opened by the example guide book
        steelframe.api.guide.Guides.model(ExampleGuide.FORMED);
        steelframe.api.guide.Guides.register(ExampleGuide.create());
        // the mod list's Config button opens the library's configuration screen, built from the mod's specs
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigScreen.factory(SteelframeExample.MOD_ID,
                screen -> screen.accent(0x3FA7D6)
                        .tab("client", ExampleConfig.CLIENT_SPEC, false)
                        .tab("machine", ExampleConfig.SERVER_SPEC, true, "machine")
                        .tab("world", ExampleConfig.SERVER_SPEC, true, "world")));
    }
}
