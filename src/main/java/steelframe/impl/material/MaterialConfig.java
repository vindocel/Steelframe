package steelframe.impl.material;

import net.neoforged.neoforge.common.ModConfigSpec;
import steelframe.api.material.Materials;

/** The library's server options: whether each shared material generates (per world). */
public final class MaterialConfig {

    /** AUTO generates when an installed mod asks for the material; ALWAYS and NEVER override the mods. */
    public enum Mode { AUTO, ALWAYS, NEVER }

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.EnumValue<Mode> SHARD;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("worldgen");
        SHARD = builder.comment("Dimensional Flux Shard ores: AUTO generates them when an installed mod uses them (such as",
                        "Dimensional Flux); ALWAYS and NEVER override the mods.")
                .translation("config.steelframe.option.worldgen.dimensional_flux_shard")
                .defineEnum(Materials.DIMENSIONAL_FLUX_SHARD, Mode.AUTO);
        builder.pop();
        SPEC = builder.build();
    }

    private MaterialConfig() {
    }

    /** The player's setting for {@code material}; AUTO before the config loads. */
    public static Mode mode(String material) {
        if (!SPEC.isLoaded()) return Mode.AUTO;
        return Materials.DIMENSIONAL_FLUX_SHARD.equals(material) ? SHARD.get() : Mode.AUTO;
    }
}
