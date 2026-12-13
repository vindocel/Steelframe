package steelframe.api.screen;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.Properties;
import net.neoforged.fml.loading.FMLPaths;
import org.jspecify.annotations.Nullable;
import steelframe.impl.SteelframeMod;

/** Client preferences for windows that reopen automatically. Loaded once, written only when a pin changes. */
final class WindowPins {
    record Offset(int x, int y) { }

    private static final class ClientFile {
        private static final WindowPins PINS = new WindowPins(FMLPaths.CONFIGDIR.get().resolve("steelframe-window-pins.properties"));
    }

    static WindowPins client() {
        return ClientFile.PINS;
    }

    private final Path file;
    private final Properties entries = new Properties();

    WindowPins(Path file) {
        this.file = file;
        if (Files.notExists(file)) return;
        try (var input = Files.newInputStream(file)) {
            entries.load(input);
        } catch (IOException | IllegalArgumentException e) {
            entries.clear();
            SteelframeMod.LOGGER.warn("Could not read Steelframe window pins", e);
        }
    }

    @Nullable Offset get(String key) {
        String value = entries.getProperty(key);
        if (value == null) return null;
        int comma = value.indexOf(',');
        if (comma < 0) return null;
        try {
            return new Offset(Integer.parseInt(value, 0, comma, 10),
                    Integer.parseInt(value, comma + 1, value.length(), 10));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    void set(String key, @Nullable Offset offset) {
        String value = offset == null ? null : offset.x() + "," + offset.y();
        if (Objects.equals(entries.getProperty(key), value)) return;
        if (value == null) entries.remove(key);
        else entries.setProperty(key, value);
        try {
            Path dir = Files.createDirectories(file.getParent());
            Path temporary = Files.createTempFile(dir, "steelframe-window-pins-", ".tmp");
            try {
                try (var output = Files.newOutputStream(temporary)) {
                    entries.store(output, "Steelframe pinned windows");
                }
                try {
                    Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException e) {
            SteelframeMod.LOGGER.warn("Could not save Steelframe window pins", e);
        }
    }
}
