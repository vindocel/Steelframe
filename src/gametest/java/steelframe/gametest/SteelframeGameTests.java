package steelframe.gametest;

//? if >=26.1 {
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
    private static final Identifier NEUTRAL_IDS = Steelframe.id("neutral_ids");
    private static final Identifier LIBRARY_ICONS = Steelframe.id("library_icons");
    private static final Identifier TAB_SIZES = Steelframe.id("tab_sizes");
    private static final Identifier THEME_OPTIONS = Steelframe.id("theme_options");
    private static final Identifier STRUCTURE_PREVIEW = Steelframe.id("structure_preview");

    private SteelframeGameTests() {
    }

    @SubscribeEvent
    static void register(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry -> {
            registry.register(LOADS_ON_SERVER, SteelframeGameTests::loadsOnServer);
            registry.register(MATERIALS_INERT, SteelframeGameTests::materialsInert);
            registry.register(NEUTRAL_IDS, SteelframeGameTests::neutralIds);
            registry.register(LIBRARY_ICONS, SteelframeGameTests::libraryIcons);
            registry.register(TAB_SIZES, SteelframeGameTests::tabSizes);
            registry.register(THEME_OPTIONS, SteelframeGameTests::themeOptions);
            registry.register(STRUCTURE_PREVIEW, SteelframeGameTests::structurePreview);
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
        event.registerTest(NEUTRAL_IDS, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, NEUTRAL_IDS), data));
        event.registerTest(LIBRARY_ICONS, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, LIBRARY_ICONS), data));
        event.registerTest(TAB_SIZES, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, TAB_SIZES), data));
        event.registerTest(THEME_OPTIONS, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, THEME_OPTIONS), data));
        event.registerTest(STRUCTURE_PREVIEW, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, STRUCTURE_PREVIEW), data));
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

    /** The version-neutral {@code "namespace:path"} ids of the public API parse to the game's own ids, or fail clearly. */
    private static void neutralIds(GameTestHelper helper) {
        helper.assertTrue(steelframe.impl.Ids.parse("steelframe:textures/gui/x.png").equals(Steelframe.id("textures/gui/x.png")),
                "a neutral id does not parse to the library's id");
        helper.assertTrue(steelframe.impl.Ids.parse("example_machine", "mymod").toString().equals("mymod:example_machine"),
                "a bare path does not take the default namespace");
        for (String bad : new String[]{"no_namespace", ":path", "mod:", "Upper:case", "mod:bad path"}) {
            try {
                steelframe.impl.Ids.parse(bad);
                helper.fail("the invalid id '" + bad + "' was accepted");
                return;
            } catch (IllegalArgumentException expected) {
                // the message names the id and the expected form
            }
        }
        helper.succeed();
    }

    /** Every library icon ships its texture at its size, and the large tab icons fill exactly 14x14. */
    private static void libraryIcons(GameTestHelper helper) {
        String problem = LibraryIcons.problem();
        helper.assertTrue(problem == null, String.valueOf(problem));
        helper.succeed();
    }

    /** The standard and compact side-tab sizes, and their shared geometry: 5 px inset, 3 px to the panel. */
    private static void tabSizes(GameTestHelper helper) {
        String problem = TabSizes.problem();
        helper.assertTrue(problem == null, String.valueOf(problem));
        helper.succeed();
    }

    /** The frame that keeps its colors in the dark look: off by default, kept by every copy of a theme. */
    private static void themeOptions(GameTestHelper helper) {
        String problem = ThemeOptions.problem();
        helper.assertTrue(problem == null, String.valueOf(problem));
        helper.succeed();
    }

    /** The structure viewer: picking, single walls, live counts, arms and liquid surfaces. */
    private static void structurePreview(GameTestHelper helper) {
        String problem = StructurePreview.problem();
        helper.assertTrue(problem == null, String.valueOf(problem));
        helper.succeed();
    }
}
//?} else {
/*import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import steelframe.api.Steelframe;

/^*
 * GameTests of Steelframe Lib, run on a dedicated test server by the {@code runGameTestServer} task and in CI. They
 * live in their own source set and test mod, so they are never part of the released jar. Running on a dedicated
 * server, they also prove that the library loads there without any client class.
 ^/
@GameTestHolder(Steelframe.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SteelframeGameTests {
    static final String MOD_ID = "steelframe_gametest";

    private SteelframeGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = Steelframe.MOD_ID)
    public static void loadsOnServer(GameTestHelper helper) {
        helper.assertTrue(ModList.get().isLoaded(Steelframe.MOD_ID), "Steelframe Lib is not loaded on the server");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = Steelframe.MOD_ID)
    public static void materialsInert(GameTestHelper helper) {
        String shard = steelframe.api.material.Materials.DIMENSIONAL_FLUX_SHARD;
        helper.assertFalse(steelframe.api.material.Materials.requested(shard), "a mod asked for the shard in the test server");
        helper.assertFalse(steelframe.api.material.Materials.generates(shard), "the shard ores generate with only the library");
        var oldOre = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
                ResourceLocation.fromNamespaceAndPath("dimensionalflux", "dimensional_flux_shard_ore"));
        helper.assertTrue(oldOre == steelframe.api.material.Materials.SHARD_ORE.get(), "the old ore id does not lead to the library's ore");
        var oldShard = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("dimensionalflux", "dimensional_flux_shard"));
        helper.assertTrue(oldShard == steelframe.api.material.Materials.SHARD.get(), "the old shard id does not lead to the library's shard");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = Steelframe.MOD_ID)
    public static void neutralIds(GameTestHelper helper) {
        helper.assertTrue(steelframe.impl.Ids.parse("steelframe:textures/gui/x.png").equals(Steelframe.id("textures/gui/x.png")),
                "a neutral id does not parse to the library's id");
        helper.assertTrue(steelframe.impl.Ids.parse("example_machine", "mymod").toString().equals("mymod:example_machine"),
                "a bare path does not take the default namespace");
        for (String bad : new String[]{"no_namespace", ":path", "mod:", "Upper:case", "mod:bad path"}) {
            try {
                steelframe.impl.Ids.parse(bad);
                helper.fail("the invalid id '" + bad + "' was accepted");
                return;
            } catch (IllegalArgumentException expected) {
                // the message names the id and the expected form
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = Steelframe.MOD_ID)
    public static void libraryIcons(GameTestHelper helper) {
        String problem = LibraryIcons.problem();
        helper.assertTrue(problem == null, String.valueOf(problem));
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = Steelframe.MOD_ID)
    public static void tabSizes(GameTestHelper helper) {
        String problem = TabSizes.problem();
        helper.assertTrue(problem == null, String.valueOf(problem));
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = Steelframe.MOD_ID)
    public static void themeOptions(GameTestHelper helper) {
        String problem = ThemeOptions.problem();
        helper.assertTrue(problem == null, String.valueOf(problem));
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = Steelframe.MOD_ID)
    public static void structurePreview(GameTestHelper helper) {
        String problem = StructurePreview.problem();
        helper.assertTrue(problem == null, String.valueOf(problem));
        helper.succeed();
    }
}
*///?}
