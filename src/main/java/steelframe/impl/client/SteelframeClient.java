package steelframe.impl.client;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
//? if >=26.1 {
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
//?} else {
/*import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
*///?}
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import steelframe.api.Steelframe;
import steelframe.impl.client.showcase.ShowcaseScreen;
import steelframe.impl.compat.DarkModeGuard;
import steelframe.impl.paint.ProtectedTextures;
import steelframe.impl.paint.SteelframePaint;

/**
 * The client entry point of Steelframe Lib, constructed only on the physical client. It registers the paint pipelines,
 * the protected textures and the dark mode guard, and opens the Showcase, the library's in-game samples: from the
 * button of the library in the mod list, and with the client command {@code /steelframe showcase}.
 */
@Mod(value = Steelframe.MOD_ID, dist = Dist.CLIENT)
public final class SteelframeClient {

    /** Set by the command; the screen opens on the next client tick, once the chat screen has closed. */
    private static boolean sOpenShowcase;

    public SteelframeClient(IEventBus modBus, ModContainer container) {
        // the library's icons come straight from its jar, whatever resource packs or recoloring mods do
        //? if >=26.1 {
        Steelframe.protectTextures(steelframe.api.icon.Icons.all().stream()
                .map(steelframe.api.icon.Icon::texture).toArray(net.minecraft.resources.Identifier[]::new));
        //?} else {
        /*Steelframe.protectTextures(steelframe.api.icon.Icons.all().stream()
                .map(steelframe.api.icon.Icon::texture).toArray(ResourceLocation[]::new));
        *///?}
        Steelframe.protectTextures(steelframe.api.widget.EnergyGauge.TEXTURES);
        Steelframe.protectTextures(steelframe.api.widget.FluidGauge.TEXTURES);
        Steelframe.protectTextures(steelframe.impl.paint.ArrowArt.TEXTURES);
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ShowcaseScreen(parent));
        //? if >=26.1 {
        modBus.addListener((RegisterRenderPipelinesEvent event) -> SteelframePaint.registerPipelines(event));
        modBus.addListener((AddClientReloadListenersEvent event) -> ProtectedTextures.register(event));
        modBus.addListener((InterModEnqueueEvent event) -> DarkModeGuard.sendExceptions());
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,
                (ScreenEvent.Render.Pre event) -> DarkModeGuard.beforeScreen(event.getScreen()));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ScreenEvent.Render.Post event) -> DarkModeGuard.afterScreen());
        // guide books: the book model in the hand, its opening, and the recipes the guides show
        //? if >=26.4 {
        /*var specialRenderers = net.neoforged.neoforge.registries.DeferredRegister.create(
                net.minecraft.client.core.registries.ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Steelframe.MOD_ID);
        specialRenderers.register(steelframe.impl.guide.BookRenderer.ID.getPath(),
                () -> steelframe.impl.guide.BookRenderer.Unbaked.MAP_CODEC);
        specialRenderers.register(modBus);
        var particleProviders = net.neoforged.neoforge.client.registries.DependentDeferredRegister
                .createParticleProviders(Steelframe.MOD_ID);
        particleProviders.registerSpriteRegistration(
                steelframe.impl.material.MaterialContent.TINTED_REVERSE_PORTAL, TintedPortalParticle::new);
        particleProviders.register(modBus);
        *///?} else {
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent event) ->
                event.register(steelframe.impl.guide.BookRenderer.ID, steelframe.impl.guide.BookRenderer.Unbaked.MAP_CODEC));
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent event) ->
                event.registerSpriteSet(steelframe.impl.material.MaterialContent.TINTED_REVERSE_PORTAL.get(), TintedPortalParticle::new));
        //?}
        modBus.addListener((net.neoforged.neoforge.client.event.ModelEvent.RegisterStandalone event) ->
                steelframe.impl.guide.BookRenderer.registerModels(event));
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent event) ->
                event.register(steelframe.impl.guide.StructureRenderer.State.class, steelframe.impl.guide.StructureRenderer::new));
        steelframe.api.guide.GuideBookItem.setOpener(steelframe.api.guide.Guides::open);
        NeoForge.EVENT_BUS.addListener(steelframe.impl.guide.BookAnimation::onClientTick);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RecipesReceivedEvent event) ->
                steelframe.impl.guide.GuideRecipes.set(event.getRecipeMap()));
        //?} else {
        /*modBus.addListener((RegisterShadersEvent event) -> SteelframePaint.registerShaders(event));
        modBus.addListener((RegisterClientReloadListenersEvent event) -> ProtectedTextures.register(event));
        modBus.addListener((InterModEnqueueEvent event) -> DarkModeGuard.sendExceptions());
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,
                (ScreenEvent.Render.Pre event) -> DarkModeGuard.beforeScreen(event.getScreen()));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ScreenEvent.Render.Post event) -> DarkModeGuard.afterScreen());
        modBus.addListener((net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional event) ->
                steelframe.impl.guide.BookRenderer.registerModels(event));
        modBus.addListener((net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult event) ->
                steelframe.impl.guide.BookRenderer.modifyBakingResult(event));
        modBus.addListener((RegisterClientExtensionsEvent event) -> {
            var extension = steelframe.impl.guide.BookRenderer.itemExtension();
            for (var item : BuiltInRegistries.ITEM) {
                if (item instanceof steelframe.api.guide.GuideBookItem) {
                    event.registerItem(extension, item);
                }
            }
        });
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent event) ->
                event.registerSpriteSet(steelframe.impl.material.MaterialContent.TINTED_REVERSE_PORTAL.get(), TintedPortalParticle::new));
        steelframe.api.guide.GuideBookItem.setOpener(steelframe.api.guide.Guides::open);
        NeoForge.EVENT_BUS.addListener(steelframe.impl.guide.BookAnimation::onClientTick);
        *///?}
        Steelframe.protectTextures(steelframe.api.Steelframe.id("textures/gui/guide/page_forward.png"),
                steelframe.api.Steelframe.id("textures/gui/guide/page_forward_highlighted.png"),
                steelframe.api.Steelframe.id("textures/gui/guide/page_backward.png"),
                steelframe.api.Steelframe.id("textures/gui/guide/page_backward_highlighted.png"));
        NeoForge.EVENT_BUS.addListener(SteelframeClient::registerCommands);
        NeoForge.EVENT_BUS.addListener(SteelframeClient::openPending);
    }

    private static void registerCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(Steelframe.MOD_ID)
                .then(Commands.literal("showcase").executes(context -> {
                    sOpenShowcase = true;
                    context.getSource().sendSuccess(() -> Component.translatable("steelframe.showcase.opening"), false);
                    return 1;
                })));
    }

    private static void openPending(ClientTickEvent.Post event) {
        if (sOpenShowcase) {
            sOpenShowcase = false;
            ClientScreens.set(new ShowcaseScreen(null));
        }
    }
}
