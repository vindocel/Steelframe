package steelframe.impl.material;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
//? if >=26.4 {
/*import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
*///?} else if >=26.1 {
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
*///?}
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;
import steelframe.api.Steelframe;

/**
 * The shared materials' registrations: the Dimensional Flux Shard, its two ores, the vein feature and the tinted portal
 * particle of the ores. The ids Dimensional Flux used ({@code dimensionalflux:...}) are aliases of the library's, so
 * worlds and recipes made with Dimensional Flux keep their blocks and items.
 */
public final class MaterialContent {

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Steelframe.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Steelframe.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, Steelframe.MOD_ID);

    public static final DeferredItem<Item> SHARD = ITEMS.registerSimpleItem("dimensional_flux_shard");
    //? if >=26.4 {
    /*public static final DeferredBlock<Block> SHARD_ORE = BLOCKS.registerBlock("dimensional_flux_shard_ore", FluxOreBlock::new,
            () -> ore(MapColor.STONE, 3.0F, BlockSoundSets.STONE));
    public static final DeferredBlock<Block> DEEPSLATE_SHARD_ORE = BLOCKS.registerBlock("deepslate_dimensional_flux_shard_ore",
            FluxOreBlock::new, () -> ore(MapColor.DEEPSLATE, 4.5F, BlockSoundSets.DEEPSLATE));
    *///?} else if >=26.1 {
    public static final DeferredBlock<Block> SHARD_ORE = BLOCKS.registerBlock("dimensional_flux_shard_ore", FluxOreBlock::new,
            () -> ore(MapColor.STONE, 3.0F, SoundType.STONE));
    public static final DeferredBlock<Block> DEEPSLATE_SHARD_ORE = BLOCKS.registerBlock("deepslate_dimensional_flux_shard_ore",
            FluxOreBlock::new, () -> ore(MapColor.DEEPSLATE, 4.5F, SoundType.DEEPSLATE));
    //?} else {
    /*public static final DeferredBlock<Block> SHARD_ORE = BLOCKS.registerBlock("dimensional_flux_shard_ore", FluxOreBlock::new,
            ore(MapColor.STONE, 3.0F, SoundType.STONE));
    public static final DeferredBlock<Block> DEEPSLATE_SHARD_ORE = BLOCKS.registerBlock("deepslate_dimensional_flux_shard_ore",
            FluxOreBlock::new, ore(MapColor.DEEPSLATE, 4.5F, SoundType.DEEPSLATE));
    *///?}
    public static final DeferredItem<BlockItem> SHARD_ORE_ITEM = ITEMS.registerSimpleBlockItem(SHARD_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SHARD_ORE_ITEM = ITEMS.registerSimpleBlockItem(DEEPSLATE_SHARD_ORE);
    /** The reverse portal particle in any color (the blue of the shard). */
    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> TINTED_REVERSE_PORTAL =
            PARTICLES.register("tinted_reverse_portal", () -> new ParticleType<ColorParticleOption>(false) {
                @Override
                public com.mojang.serialization.MapCodec<ColorParticleOption> codec() {
                    return ColorParticleOption.codec(this);
                }

                @Override
                public net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, ColorParticleOption> streamCodec() {
                    return ColorParticleOption.streamCodec(this);
                }
            });

    private static final String OLD = "dimensionalflux";

    private MaterialContent() {
    }

    //? if >=26.4 {
    /*private static BlockBehaviour.Properties ore(MapColor color, float hardness, ResourceKey<BlockSoundSet> sound) {
    *///?} else {
    private static BlockBehaviour.Properties ore(MapColor color, float hardness, SoundType sound) {
    //?}
        return BlockBehaviour.Properties.of().mapColor(color).strength(hardness, 3.0F).sound(sound).requiresCorrectToolForDrops()
                // the crystals light up while the ore is touched, like redstone ore
                .lightLevel(state -> state.getValue(FluxOreBlock.LIT) ? FluxOreBlock.LIGHT : 0)
                .randomTicks();
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        PARTICLES.register(bus);
        bus.addListener(MaterialContent::onRegister);
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
                event.accept(SHARD_ORE_ITEM.get());
                event.accept(DEEPSLATE_SHARD_ORE_ITEM.get());
            } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
                event.accept(SHARD.get());
            }
        });
    }

    private static void onRegister(RegisterEvent event) {
        //? if >=26.3 {
        /*event.register(BuiltInRegistries.FEATURE_TYPE.key(), helper -> helper.register(
                Steelframe.id("dimensional_flux_shard_vein"), ShardVeinFeature.CODEC));
        *///?} else {
        event.register(BuiltInRegistries.FEATURE.key(), helper -> helper.register(
                Steelframe.id("dimensional_flux_shard_vein"), new ShardVeinFeature()));
        //?}
        // the ids Dimensional Flux registered before the library held them
        if (event.getRegistryKey().equals(Registries.BLOCK)) {
            for (String id : new String[]{"dimensional_flux_shard_ore", "deepslate_dimensional_flux_shard_ore"}) {
                //? if >=26.1 {
                BuiltInRegistries.BLOCK.addAlias(Identifier.fromNamespaceAndPath(OLD, id), Steelframe.id(id));
                //?} else {
                /*BuiltInRegistries.BLOCK.addAlias(ResourceLocation.fromNamespaceAndPath(OLD, id), Steelframe.id(id));
                *///?}
            }
        }
        if (event.getRegistryKey().equals(Registries.ITEM)) {
            for (String id : new String[]{"dimensional_flux_shard", "dimensional_flux_shard_ore", "deepslate_dimensional_flux_shard_ore"}) {
                //? if >=26.1 {
                BuiltInRegistries.ITEM.addAlias(Identifier.fromNamespaceAndPath(OLD, id), Steelframe.id(id));
                //?} else {
                /*BuiltInRegistries.ITEM.addAlias(ResourceLocation.fromNamespaceAndPath(OLD, id), Steelframe.id(id));
                *///?}
            }
        }
    }
}
