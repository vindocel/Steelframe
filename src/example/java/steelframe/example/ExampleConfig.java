package steelframe.example;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The example mod's settings, a plain NeoForge config; the library builds their screen (client.ExampleClient). */
public final class ExampleConfig {

    /** How the energy read-out is written. */
    public enum Units { FE, KFE }

    public static final ModConfigSpec CLIENT_SPEC, SERVER_SPEC;
    public static final ModConfigSpec.BooleanValue SHOW_HINT;
    public static final ModConfigSpec.EnumValue<Units> UNITS;
    public static final ModConfigSpec.IntValue GAIN, CAPACITY;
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
        server.pop();
        server.push("world");
        ALLOWED_DIMENSIONS = server.comment("Dimensions where the machine runs.")
                .defineListAllowEmpty("allowedDimensions", List.of("minecraft:overworld", "minecraft:the_nether"),
                        () -> "minecraft:overworld", value -> value instanceof String);
        server.pop();
        SERVER_SPEC = server.build();
    }

    private ExampleConfig() {
    }
}
