package steelframe.example.client;

import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
//? if >=26.4 {
/*import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
*///?} else {
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
//?}
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import steelframe.api.config.ConfigScreen;
import steelframe.example.ExampleConfig;
import steelframe.example.SteelframeExample;

/** The example mod on the client: its screen is registered like any container screen. */
@Mod(value = SteelframeExample.MOD_ID, dist = Dist.CLIENT)
public final class ExampleClient {
    private static boolean previewOverrides;
    private static String pictureLanguage = "en_us";
    private static String machineName = "Example Machine";
    private static final String EXACT = "machine.exactLimit";

    public ExampleClient(IEventBus modBus, ModContainer container) {
        //? if >=26.4 {
        /*var menus = DependentDeferredRegister.createMenuScreens(SteelframeExample.MOD_ID);
        menus.registerScreen(SteelframeExample.MACHINE_MENU, ExampleMachineScreen::new);
        menus.register(modBus);
        *///?} else {
        modBus.addListener((RegisterMenuScreensEvent event) ->
                event.register(SteelframeExample.MACHINE_MENU.get(), ExampleMachineScreen::new));
        //?}
        // the guide opened by the example guide book
        steelframe.api.guide.Guides.model(ExampleGuide.FORMED);
        steelframe.api.guide.Guides.register(ExampleGuide.create());
        // the mod list's Config button opens the library's configuration screen, built from the mod's specs
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigScreen.factory(SteelframeExample.MOD_ID,
                screen -> screen.accent(0x3FA7D6)
                        .tab("client", ExampleConfig.CLIENT_SPEC, false)
                        .tab("machine", ExampleConfig.SERVER_SPEC, true, "machine")
                        .tabRemaining("world", ExampleConfig.SERVER_SPEC, true, "machine")
                        .toggle("client", "previewOverrides", false, () -> previewOverrides, value -> previewOverrides = value)
                        // options kept by the mod itself: a choice and a text checked while typing
                        .choice("client", "pictureLanguage", "en_us", List.of("en_us", "pt_br"), () -> pictureLanguage,
                                value -> pictureLanguage = value)
                        .string("client", "machineName", "Example Machine", () -> machineName, value -> machineName = value)
                        .validator("machineName", ExampleClient::parseName)
                        // a picture that follows the value being edited, before Done
                        .preview("pictureLanguage", value -> preview("pt_br".equals(value) ? "pt_br/exact_limit.png"
                                : "exact_limit.png"), 160, 48)
                        .values(() -> previewOverrides ? Map.of("machine.capacity", 28_000) : Map.of())
                        .editable(key -> !key.equals(EXACT) || ExampleConfig.SERVER_SPEC.isLoaded())
                        .readOnly(key -> previewOverrides && key.equals("machine.capacity")
                                ? Component.translatable("config.steelframe_example.override") : null)
                        .validator(EXACT, ExampleClient::parseLimit)
                        .onSave(ExampleConfig::save)
                        .preview(EXACT, preview("exact_limit.png"), 160, 48)
                        .previewFor("pt_br", EXACT, preview("pt_br/exact_limit.png"), 160, 48)));
    }

    private static String parseName(String text) {
        String name = text.trim();
        if (name.isEmpty() || name.length() > 24) {
            throw new IllegalArgumentException(Component.translatable("config.steelframe_example.invalid_name").getString());
        }
        return name;
    }

    private static long parseLimit(String text) {
        try {
            long value = Long.parseLong(text.trim());
            if (value > 0) return value;
        } catch (NumberFormatException ignored) {
            // The same message covers invalid syntax and overflow.
        }
        throw new IllegalArgumentException(Component.translatable("config.steelframe_example.invalid_long").getString());
    }

    /** A config preview texture of the example mod, as {@code "namespace:path"}. */
    private static String preview(String path) {
        return SteelframeExample.MOD_ID + ":textures/gui/config/" + path;
    }
}
