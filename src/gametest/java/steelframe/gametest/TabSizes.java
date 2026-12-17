package steelframe.gametest;

import org.jspecify.annotations.Nullable;
import steelframe.api.style.Metrics;
import steelframe.api.style.TabSize;

/** Checks of the side-tab sizes, shared by the GameTests of every Minecraft version. */
final class TabSizes {

    private TabSizes() {
    }

    /** The first problem found, or null. */
    static @Nullable String problem() {
        if (TabSize.STANDARD.ear() != Metrics.EAR || TabSize.STANDARD.button() != Metrics.TAB_BUTTON
                || TabSize.STANDARD.pitch() != Metrics.TAB_PITCH) {
            return "the standard tab size does not match Metrics.EAR, TAB_BUTTON and TAB_PITCH";
        }
        if (Metrics.EAR != 28 || Metrics.TAB_BUTTON != 20 || Metrics.TAB_PITCH != 24) {
            return "the standard tab metrics changed";
        }
        if (TabSize.COMPACT.ear() != 26 || TabSize.COMPACT.button() != 18 || TabSize.COMPACT.pitch() != 22) {
            return "the compact tab size is not 18x18 on a 26-pixel ear every 22 pixels";
        }
        for (TabSize size : TabSize.values()) {
            if (size.inset() != 5 || size.ear() - size.inset() - size.button() != 3) {
                return size + ": the button is not 5 px from the ear's outer edge and 3 px from the panel";
            }
            if (size.pitch() != size.button() + 4 || size.singleEarHeight() != size.pitch() + 4
                    || size.stackedEarHeight(2) != 8 + 2 * size.pitch() - 4) {
                return size + ": pitch or ear heights do not follow the button";
            }
        }
        return null;
    }
}
