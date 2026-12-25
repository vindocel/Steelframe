package steelframe.example;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
//? if >=26.4 {
/*import net.minecraft.world.level.block.sounds.BlockSoundSets;
*///?} else {
import net.minecraft.world.level.block.SoundType;
//?}
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The example mod: one machine block with a block entity and a menu, registered the usual NeoForge way. Everything on
 * its screen comes from Steelframe Lib (see {@code client.ExampleMachineScreen}); nothing here is library code.
 */
@Mod(SteelframeExample.MOD_ID)
public final class SteelframeExample {

    public static final String MOD_ID = "steelframe_example";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MOD_ID);

    public static final DeferredBlock<ExampleMachineBlock> MACHINE = BLOCKS.registerBlock("example_machine",
            //? if >=26.4 {
            /*ExampleMachineBlock::new, () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F).sound(BlockSoundSets.METAL));
            *///?} else if >=26.1 {
            ExampleMachineBlock::new, () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F).sound(SoundType.METAL));
            //?} else {
            /*ExampleMachineBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F).sound(SoundType.METAL));
            *///?}
    public static final DeferredItem<BlockItem> MACHINE_ITEM = ITEMS.registerSimpleBlockItem(MACHINE);
    /** The example guide's id, {@code "namespace:path"}: the same on every supported Minecraft version. */
    public static final String GUIDE_ID = MOD_ID + ":guide";
    public static final DeferredItem<steelframe.api.guide.GuideBookItem> GUIDE = ITEMS.registerItem("example_guide",
            props -> new steelframe.api.guide.GuideBookItem(props.stacksTo(1), GUIDE_ID));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExampleMachineBlockEntity>> MACHINE_ENTITY =
            BLOCK_ENTITIES.register("example_machine",
                    //? if >=26.1 {
                    () -> new BlockEntityType<>(ExampleMachineBlockEntity::new, MACHINE.get()));
                    //?} else {
                    /*() -> BlockEntityType.Builder.of(ExampleMachineBlockEntity::new, MACHINE.get()).build(null));
                    *///?}
    public static final DeferredHolder<MenuType<?>, MenuType<ExampleMachineMenu>> MACHINE_MENU =
            MENUS.register("example_machine", () -> IMenuTypeExtension.create(ExampleMachineMenu::new));

    public SteelframeExample(IEventBus modBus, ModContainer container) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        MENUS.register(modBus);
        container.registerConfig(ModConfig.Type.CLIENT, ExampleConfig.CLIENT_SPEC);
        // the server options are per world; 26.3 calls that kind of config SYNCED
        //? if >=26.3 {
        /*container.registerConfig(ModConfig.Type.SYNCED, ExampleConfig.SERVER_SPEC, MOD_ID + "-server.toml");
        *///?} else {
        container.registerConfig(ModConfig.Type.SERVER, ExampleConfig.SERVER_SPEC);
        //?}
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(MACHINE_ITEM.get());
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(GUIDE.get());
        });
    }
}
