package steelframe.impl;

import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import steelframe.api.Steelframe;

/**
 * The common entry point of Steelframe Lib, constructed on both the client and a dedicated server. It registers
 * the shared materials (inert until a mod asks for them, see {@code steelframe.api.material.Materials}) and, when a mod
 * has a guide book, sends crafting and cooking recipes to clients. Nothing here may name a
 * client class, not even in a lambda: the client setup lives in {@code steelframe.impl.client.SteelframeClient}.
 */
@Mod(Steelframe.MOD_ID)
public final class SteelframeMod {

    public static final Logger LOGGER = LogManager.getLogger("Steelframe");

    public SteelframeMod(IEventBus bus, net.neoforged.fml.ModContainer container) {
        LOGGER.debug("Steelframe Lib loaded");
        // shared materials: always registered, inert until a mod asks for them
        steelframe.impl.material.MaterialContent.register(bus);
        //? if >=26.3 {
        /*container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SYNCED, steelframe.impl.material.MaterialConfig.SPEC,
                "steelframe-server.toml");
        *///?} else {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, steelframe.impl.material.MaterialConfig.SPEC);
        //?}
        //? if >=26.1 {
        // Guides show recipe cards from the server's data packs.
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.OnDatapackSyncEvent event) -> {
            if (steelframe.api.guide.GuideBookItem.used()) {
                event.sendRecipes(RecipeType.CRAFTING, RecipeType.SMELTING, RecipeType.BLASTING,
                        RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING);
            }
        });
        //?}
    }
}
