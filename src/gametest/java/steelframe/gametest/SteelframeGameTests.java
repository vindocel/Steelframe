package steelframe.gametest;

import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import steelframe.api.Steelframe;

/**
 * GameTests of Steelframe Lib, run on a dedicated test server by the {@code runGameTestServer} task and in CI. They
 * live in their own source set and test mod, so they are never part of the released jar. Running on a dedicated
 * server, they also prove that the library loads there without any client class.
 */
@EventBusSubscriber(modid = SteelframeGameTests.MOD_ID)
final class SteelframeGameTests {
    static final String MOD_ID = "steelframe_gametest";

    private static final Identifier STRUCTURE = Steelframe.id("empty");
    private static final Identifier LOADS_ON_SERVER = Steelframe.id("loads_on_server");
    private static final Identifier MATERIALS_INERT = Steelframe.id("materials_inert");

    private SteelframeGameTests() {
    }

    @SubscribeEvent
    static void register(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry -> {
            registry.register(LOADS_ON_SERVER, SteelframeGameTests::loadsOnServer);
            registry.register(MATERIALS_INERT, SteelframeGameTests::materialsInert);
        });
    }

    @SubscribeEvent
    static void tests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(STRUCTURE, new TestEnvironmentDefinition.AllOf(List.of()));
        var data = new TestData<>(environment, STRUCTURE, 100, 0, true, Rotation.NONE);
        event.registerTest(LOADS_ON_SERVER, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, LOADS_ON_SERVER), data));
        event.registerTest(MATERIALS_INERT, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, MATERIALS_INERT), data));
    }

    /** The library is loaded on the dedicated test server. */
    private static void loadsOnServer(GameTestHelper helper) {
        helper.assertTrue(ModList.get().isLoaded(Steelframe.MOD_ID), "Steelframe Lib is not loaded on the server");
        helper.succeed();
    }

    /**
     * The shared materials are registered but inert while no mod asks for them, and the ids Dimensional Flux used
     * still lead to them.
     */
    private static void materialsInert(GameTestHelper helper) {
        String shard = steelframe.api.material.Materials.DIMENSIONAL_FLUX_SHARD;
        helper.assertFalse(steelframe.api.material.Materials.requested(shard), "a mod asked for the shard in the test server");
        helper.assertFalse(steelframe.api.material.Materials.generates(shard), "the shard ores generate with only the library");
        var oldOre = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
                Identifier.fromNamespaceAndPath("dimensionalflux", "dimensional_flux_shard_ore"));
        helper.assertTrue(oldOre == steelframe.api.material.Materials.SHARD_ORE.get(), "the old ore id does not lead to the library's ore");
        var oldShard = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(
                Identifier.fromNamespaceAndPath("dimensionalflux", "dimensional_flux_shard"));
        helper.assertTrue(oldShard == steelframe.api.material.Materials.SHARD.get(), "the old shard id does not lead to the library's shard");
        helper.succeed();
    }
}
