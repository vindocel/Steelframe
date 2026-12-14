package steelframe.example;

import java.util.List;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The example mod's settings, a plain NeoForge config; the library builds their screen (client.ExampleClient). */
public final class ExampleConfig {

    /** How the energy read-out is written. */
    public enum Units { FE, KFE }

    public static final ModConfigSpec CLIENT_SPEC, SERVER_SPEC;
    public static final ModConfigSpec.BooleanValue SHOW_HINT;
    public static final ModConfigSpec.EnumValue<Units> UNITS;
    public static final ModConfigSpec.IntValue GAIN, CAPACITY;
    public static final ModConfigSpec.LongValue EXACT_LIMIT;
    public static final ModConfigSpec.BooleanValue SAVE_COLOR;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ALLOWED_DIMENSIONS;

    static {
        ModConfigSpec.Builder client = new ModConfigSpec.Builder();
        SHOW_HINT = client.comment("Shows the hint line on the machine screen.").define("showHint", true);
        UNITS = client.comment("Units of the energy read-out.").defineEnum("units", Units.FE);
        CLIENT_SPEC = client.build();

        ModConfigSpec.Builder server = new ModConfigSpec.Builder();
        server.push("machine");
        GAIN = server.comment("Energy gained per tick in the slow mode.").defineInRange("gain", 25, 1, 1000);
        CAPACITY = server.comment("Energy the machine holds.").defineInRange("capacity", 20_000, 1_000, 30_000);
        SAVE_COLOR = server.comment("Keeps the machine color when it is broken.").define("saveColor", true);
        EXACT_LIMIT = server.comment("Example limit parsed as an exact 64-bit integer.")
                .defineInRange("exactLimit", 9_007_199_254_740_993L, 1L, Long.MAX_VALUE);
        server.pop();
        server.push("world");
        ALLOWED_DIMENSIONS = server.comment("Dimensions where the machine runs.")
                .defineListAllowEmpty("allowedDimensions", List.of("minecraft:overworld", "minecraft:the_nether"),
                        () -> "minecraft:overworld", value -> value instanceof String);
        server.pop();
        SERVER_SPEC = server.build();
    }

    /** Owns the save path so an actual device mod could publish its effective values after saving. */
    public static void save(boolean server, Map<String, Object> changes) {
        changes.forEach((key, value) -> {
            switch (key) {
                case "showHint" -> SHOW_HINT.set((Boolean) value);
                case "units" -> UNITS.set((Units) value);
                case "machine.gain" -> GAIN.set((Integer) value);
                case "machine.capacity" -> CAPACITY.set((Integer) value);
                case "machine.saveColor" -> SAVE_COLOR.set((Boolean) value);
                case "machine.exactLimit" -> EXACT_LIMIT.set((Long) value);
                case "world.allowedDimensions" -> ALLOWED_DIMENSIONS.set(
                        ((List<?>) value).stream().map(String.class::cast).toList());
                default -> throw new IllegalArgumentException(key);
            }
        });
        (server ? SERVER_SPEC : CLIENT_SPEC).save();
    }

    private ExampleConfig() {
    }
}
