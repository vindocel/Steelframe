package steelframe.gametest;

import java.util.List;
import org.jspecify.annotations.Nullable;
import steelframe.api.theme.Accent;
import steelframe.api.theme.Metal;
import steelframe.api.theme.Theme;

/** Checks of the theme's fixed metal option, shared by the GameTests of every Minecraft version. */
final class ThemeOptions {

    private ThemeOptions() {
    }

    /** The first problem found, or null. */
    static @Nullable String problem() {
        Accent green = Accent.of(0x73AE30), purple = Accent.of(0x9366DE);
        Theme old = new Theme(true, green, purple, Metal.WARM_WHITE);
        if (Theme.LIGHT.fixedMetal() || Theme.DARK.fixedMetal() || old.fixedMetal()) {
            return "the fixed metal option is not off by default";
        }
        if (!old.dark() || !old.accent().equals(green) || !purple.equals(old.split()) || !old.metal().equals(Metal.WARM_WHITE)) {
            return "the four-value constructor lost a value";
        }
        Theme filled = new Theme(false, null, null, null);
        if (!filled.equals(Theme.LIGHT)) return "the four-value constructor does not fill in the defaults";
        for (boolean fixed : new boolean[]{false, true}) {
            Theme theme = old.withFixedMetal(fixed);
            if (theme.fixedMetal() != fixed || !theme.withFixedMetal(false).equals(old)) {
                return "withFixedMetal(" + fixed + ") changed something else";
            }
            for (Theme copy : List.of(theme.withDark(true), theme.withDark(false), theme.withAccent(purple),
                    theme.withAccent(0x9366DE), theme.withSplit(green), theme.withSplit(null),
                    theme.withMetal(Metal.STEEL))) {
                if (copy.fixedMetal() != fixed) return "a with... method changed the option from " + fixed + ": " + copy;
            }
        }
        return null;
    }
}
