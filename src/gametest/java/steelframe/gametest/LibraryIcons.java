package steelframe.gametest;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import javax.imageio.ImageIO;
import org.jspecify.annotations.Nullable;
import steelframe.api.icon.Icon;
import steelframe.api.icon.Icons;

/**
 * Checks of the library icon set, shared by the GameTests of every Minecraft version: each icon of {@link Icons#all()}
 * ships its texture at the declared size, and the large tab icons stay one flat white color filling exactly the 14×14
 * area of a 20×20 tab button (a one-pixel transparent margin on every side of the 16×16 file).
 */
final class LibraryIcons {
    /** The icons that must fill the 14×14 drawing area of a tab button. */
    private static final Map<String, Icon> LARGE = Map.of(
            "SETTINGS_LARGE", Icons.SETTINGS_LARGE,
            "SIDE_CONFIG_LARGE", Icons.SIDE_CONFIG_LARGE);

    /** The icons drawn for compact 18×18 tab buttons: at most 12×12, leaving a pixel of fill inside the frame. */
    private static final Map<String, Icon> COMPACT = Map.of(
            "SETTINGS_COMPACT", Icons.SETTINGS_COMPACT,
            "SIDE_CONFIG_COMPACT", Icons.SIDE_CONFIG_COMPACT,
            "STATISTICS_COMPACT", Icons.STATISTICS_COMPACT);

    private LibraryIcons() {
    }

    /** The first problem found in the icon set, or {@code null} when every icon is in order. */
    @Nullable
    static String problem() {
        for (Icon icon : Icons.all()) {
            BufferedImage image = read(icon);
            if (image == null) {
                return "the texture of " + icon.texture() + " is missing from the jar";
            }
            if (image.getWidth() != icon.width() || image.getHeight() != icon.height()) {
                return icon.texture() + " is " + image.getWidth() + "x" + image.getHeight() + ", declared "
                        + icon.width() + "x" + icon.height();
            }
        }
        for (Map.Entry<String, Icon> entry : LARGE.entrySet()) {
            String problem = largeProblem(entry.getKey(), read(entry.getValue()));
            if (problem != null) {
                return problem;
            }
        }
        for (Map.Entry<String, Icon> entry : COMPACT.entrySet()) {
            String problem = compactProblem(entry.getKey(), read(entry.getValue()));
            if (problem != null) {
                return problem;
            }
        }
        return null;
    }

    @Nullable
    private static String compactProblem(String name, @Nullable BufferedImage image) {
        if (image == null) {
            return name + " has no texture";
        }
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int argb = image.getRGB(x, y);
                if (argb >>> 24 == 0) {
                    continue;
                }
                if (argb != 0xFFFFFFFF) {
                    return name + " has a pixel that is not opaque white at " + x + "," + y;
                }
                minX = Math.min(minX, x);
                minY = Math.min(minY, y);
                maxX = Math.max(maxX, x);
                maxY = Math.max(maxY, y);
            }
        }
        if (maxX < 0 || maxX - minX + 1 > 12 || maxY - minY + 1 > 12) {
            return name + " draws " + (maxX - minX + 1) + "x" + (maxY - minY + 1) + ", expected at most 12x12";
        }
        return null;
    }

    @Nullable
    private static String largeProblem(String name, @Nullable BufferedImage image) {
        if (image == null) {
            return name + " has no texture";
        }
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int argb = image.getRGB(x, y);
                int alpha = argb >>> 24;
                if (alpha == 0) {
                    continue;
                }
                if (argb != 0xFFFFFFFF) {
                    return name + " has a pixel that is not opaque white at " + x + "," + y;
                }
                minX = Math.min(minX, x);
                minY = Math.min(minY, y);
                maxX = Math.max(maxX, x);
                maxY = Math.max(maxY, y);
            }
        }
        if (minX != 1 || minY != 1 || maxX != 14 || maxY != 14) {
            return name + " draws from " + minX + "," + minY + " to " + maxX + "," + maxY + ", expected 1,1 to 14,14";
        }
        return null;
    }

    @Nullable
    private static BufferedImage read(Icon icon) {
        String path = "/assets/" + icon.texture().getNamespace() + "/" + icon.texture().getPath();
        try (InputStream in = Icons.class.getResourceAsStream(path)) {
            return in == null ? null : ImageIO.read(in);
        } catch (IOException e) {
            return null;
        }
    }
}
