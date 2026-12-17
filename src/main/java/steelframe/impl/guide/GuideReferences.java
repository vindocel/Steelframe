package steelframe.impl.guide;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Item references in guide text: the first time a chapter names an item the paragraph lists, the words are underlined
 * and hovering them shows the item's icon and name. Words are matched against the item's name in the current language
 * and the aliases in {@code guide.<modid>.alias.<namespace>.<path>} ("|"-separated).
 */
public final class GuideReferences {

    /** Marks a referenced word through its style's insertion, which survives line wrapping. */
    private static final String PREFIX = "steelframe:guide_ref/";
    /** Items already referenced in the chapter being built: only the first mention is marked. */
    //? if >=26.1 {
    private static final Set<Identifier> SEEN = new HashSet<>();
    private static String sModId = "minecraft";

    /** What a reference shows. */
    public record Target(ItemStack stack, Component name) {
    }

    /** A referenced word on one line, in pixels from the start of the line. */
    public record Span(int start, int end, Identifier id) {
    }

    private record Alias(String text, Identifier id) {
    }
    //?} else {
    /*private static final Set<ResourceLocation> SEEN = new HashSet<>();
    private static String sModId = "minecraft";

    /^* What a reference shows. ^/
    public record Target(ItemStack stack, Component name) {
    }

    /^* A referenced word on one line, in pixels from the start of the line. ^/
    public record Span(int start, int end, ResourceLocation id) {
    }

    private record Alias(String text, ResourceLocation id) {
    }
    *///?}

    private GuideReferences() {
    }

    /** Every chapter marks its own first mentions; aliases come from the guide's mod. */
    public static void startChapter(String modId) {
        SEEN.clear();
        sModId = modId;
    }

    /**
     * The text in the book's inks: translations color their highlights for dark screens (aqua, yellow, green, red);
     * on paper they print in the darker inks of the same families. The first mention of each referenced item is
     * marked.
     */
    //? if >=26.1 {
    public static Component ink(Component text, List<Identifier> references) {
    //?} else {
    /*public static Component ink(Component text, List<ResourceLocation> references) {
    *///?}
        String raw = text.getString();
        StringBuilder plain = new StringBuilder(raw.length());
        List<Style> styles = new ArrayList<>(raw.length());
        Style style = Style.EMPTY;
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '§' && i + 1 < raw.length()) {
                char code = Character.toLowerCase(raw.charAt(++i));
                ChatFormatting format = ChatFormatting.getByCode(switch (code) {
                    case 'b' -> '5';
                    case 'e' -> '3';
                    case 'a' -> '2';
                    case 'c' -> '4';
                    default -> code;
                });
                if (format != null) {
                    style = format == ChatFormatting.RESET ? Style.EMPTY : style.applyLegacyFormat(format);
                }
                continue;
            }
            plain.append(c);
            styles.add(style);
        }
        mark(plain.toString(), styles, references);
        MutableComponent out = Component.empty();
        int start = 0;
        for (int i = 1; i <= plain.length(); i++) {
            if (i == plain.length() || !styles.get(i).equals(styles.get(start))) {
                out.append(Component.literal(plain.substring(start, i)).withStyle(styles.get(start)));
                start = i;
            }
        }
        return out;
    }

    /** Marks the first whole-word mention of each referenced item not yet seen in the chapter, longest name first. */
    //? if >=26.1 {
    private static void mark(String plain, List<Style> styles, List<Identifier> allowed) {
    //?} else {
    /*private static void mark(String plain, List<Style> styles, List<ResourceLocation> allowed) {
    *///?}
        if (allowed.isEmpty()) return;
        List<Alias> aliases = new ArrayList<>();
        //? if >=26.1 {
        for (Identifier id : allowed) {
        //?} else {
        /*for (ResourceLocation id : allowed) {
        *///?}
            Target target = target(id);
            if (target == null) continue;
            aliases.add(new Alias(fold(target.name().getString()), id));
            String key = "guide." + sModId + ".alias." + id.getNamespace() + "." + id.getPath();
            if (Language.getInstance().has(key)) {
                for (String alias : Language.getInstance().getOrDefault(key).split("\\|")) {
                    if (!alias.isBlank()) aliases.add(new Alias(fold(alias.strip()), id));
                }
            }
        }
        aliases.sort(Comparator.comparingInt((Alias a) -> a.text().length()).reversed());
        String folded = fold(plain);
        for (int i = 0; i < folded.length(); i++) {
            if (i > 0 && Character.isLetterOrDigit(folded.charAt(i - 1))) continue;
            for (Alias alias : aliases) {
                int end = i + alias.text().length();
                if (alias.text().isEmpty() || !folded.startsWith(alias.text(), i)
                        || end < folded.length() && Character.isLetterOrDigit(folded.charAt(end))) {
                    continue;
                }
                // a name already seen still takes its words, so a shorter name inside it is not marked
                if (SEEN.add(alias.id())) {
                    for (int c = i; c < end; c++) {
                        styles.set(c, styles.get(c).withInsertion(PREFIX + alias.id()));
                    }
                }
                i = end - 1;
                break;
            }
        }
    }

    /** Lower case without accents, one character for one, so positions match the original text. */
    private static String fold(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            String decomposed = Normalizer.normalize(String.valueOf(text.charAt(i)), Normalizer.Form.NFD);
            out.append(Character.toLowerCase(decomposed.charAt(0)));
        }
        return out.toString();
    }

    /** The item behind an id, or null when nothing is registered under it. */
    //? if >=26.1 {
    public static @Nullable Target target(Identifier id) {
        if (!BuiltInRegistries.ITEM.containsKey(id)) return null;
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(id));
        return new Target(stack, stack.getHoverName());
    }
    //?} else {
    /*public static @Nullable Target target(ResourceLocation id) {
        if (!BuiltInRegistries.ITEM.containsKey(id)) return null;
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(id));
        return new Target(stack, stack.getHoverName());
    }
    *///?}

    /** The referenced words of one wrapped line, with their position in pixels. */
    public static List<Span> spans(Font font, FormattedCharSequence line) {
        List<Span> out = new ArrayList<>();
        int[] x = {0};
        int[] start = {0};
        String[] current = {null};
        line.accept((index, style, codePoint) -> {
            String insertion = style.getInsertion();
            String id = insertion != null && insertion.startsWith(PREFIX) ? insertion.substring(PREFIX.length()) : null;
            if (!Objects.equals(id, current[0])) {
                //? if >=26.1 {
                if (current[0] != null) out.add(new Span(start[0], x[0], Identifier.parse(current[0])));
                //?} else {
                /*if (current[0] != null) out.add(new Span(start[0], x[0], ResourceLocation.parse(current[0])));
                *///?}
                current[0] = id;
                start[0] = x[0];
            }
            x[0] += font.width(FormattedCharSequence.codepoint(codePoint, style));
            return true;
        });
        //? if >=26.1 {
        if (current[0] != null) out.add(new Span(start[0], x[0], Identifier.parse(current[0])));
        //?} else {
        /*if (current[0] != null) out.add(new Span(start[0], x[0], ResourceLocation.parse(current[0])));
        *///?}
        return out;
    }
}
