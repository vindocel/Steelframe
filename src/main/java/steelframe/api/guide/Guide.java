package steelframe.api.guide;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jspecify.annotations.Nullable;
import steelframe.impl.Ids;
import steelframe.impl.guide.GuideElements;
import steelframe.impl.guide.GuideReferences;

/**
 * A guide book in the style of the author's mods: an open book whose first spread holds the cover page (the mod icon,
 * title, subtitle, version and introduction) and the clickable contents, then every chapter from a left page, flowing
 * page after page; page turns animate, a ribbon goes back to the contents, items named in the text show themselves on
 * hover, and the book in the player's hand opens and turns its leaves with the screen. Build it in your client entry
 * point and register it with {@link Guides#register}; give players a {@link GuideBookItem} to open it.
 *
 * <pre>{@code
 * Guides.register(Guide.builder(Identifier.fromNamespaceAndPath("yourmod", "guide"))
 *         .palette(GuidePalette.LEATHER)
 *         .chapter("start", () -> new ItemStack(YourItems.MACHINE.get()), chapter -> chapter
 *                 .text("guide.yourmod.start.welcome", "machine", "minecraft:redstone")
 *                 .crafting(Identifier.fromNamespaceAndPath("yourmod", "machine"))
 *                 .tip("guide.yourmod.tip", "guide.yourmod.start.tip"))
 *         .build());
 * }</pre>
 *
 * <p>Texts from the mod's language files, under {@code guide.<modid>.}: {@code cover.title}, {@code cover.subtitle},
 * {@code cover.version} (with the version as {@code %s}), {@code cover.intro}, {@code index.title},
 * {@code index.howto}, {@code index.back}, {@code chapter.<chapter>}, and {@code alias.<namespace>.<path>}: other
 * words that name an item in the text, separated by {@code |}.
 */
public final class Guide {

    //? if >=26.1 {
    private final Identifier id;
    private final String modId;
    private final GuidePalette palette;
    private final Identifier icon;
    private final int iconSize;
    private final Identifier bookTexture;
    private final Supplier<String> version;
    private final Map<String, ChapterSpec> chapters;
    private final Identifier bookModel;
    @Nullable
    private final PageArrows pageArrows;
    //?} else {
    /*private final ResourceLocation id;
    private final String modId;
    private final GuidePalette palette;
    private final ResourceLocation icon;
    private final int iconSize;
    private final ResourceLocation bookTexture;
    private final Supplier<String> version;
    private final Map<String, ChapterSpec> chapters;
    private final ResourceLocation bookModel;
    @Nullable
    private final PageArrows pageArrows;
    *///?}

    private record ChapterSpec(Supplier<ItemStack> icon, Consumer<Chapter> content) {
    }

    /** A chapter as it is laid out: its id, icon and content. */
    public record Built(String id, Supplier<ItemStack> icon, List<Object> content) {
    }

    private Guide(Builder builder) {
        this.id = builder.id;
        this.modId = builder.id.getNamespace();
        this.palette = builder.palette;
        this.icon = builder.icon;
        this.iconSize = builder.iconSize;
        this.bookTexture = builder.bookTexture;
        this.version = builder.version != null ? builder.version : () -> defaultVersion(modId);
        this.chapters = new LinkedHashMap<>(builder.chapters);
        this.bookModel = builder.bookModel;
        this.pageArrows = builder.pageArrows;
    }

    //? if >=26.1 {
    /** A builder for the guide {@code id}; its namespace is the mod whose texts it uses. */
    public static Builder builder(Identifier id) {
        return new Builder(id);
    }
    //?} else {
    /*/^* A builder for the guide {@code id}; its namespace is the mod whose texts it uses. ^/
    public static Builder builder(ResourceLocation id) {
        return new Builder(id);
    }
    *///?}

    /**
     * A builder for the guide {@code "namespace:id"}, such as {@code "mymod:guide"}; its namespace is the mod whose
     * texts it uses. The same call works on every supported Minecraft version.
     *
     * @throws IllegalArgumentException when {@code id} is not a valid {@code "namespace:path"}
     */
    public static Builder builder(String id) {
        return new Builder(Ids.parse(id));
    }

    /** The guide's version: the {@code guideVersion} property of the mod's metadata, or the mod version. */
    private static String defaultVersion(String modId) {
        return ModList.get().getModContainerById(modId).map(container -> {
            Object guide = container.getModInfo().getModProperties().get("guideVersion");
            return guide != null ? guide.toString() : container.getModInfo().getVersion().toString();
        }).orElse("?");
    }

    //? if >=26.1 {
    public Identifier id() {
        return id;
    }

    public String modId() {
        return modId;
    }

    public GuidePalette palette() {
        return palette;
    }

    /** The picture on the cover page, drawn 32×32 (the library's book icon by default). */
    public Identifier icon() {
        return icon;
    }

    /** The size of the cover picture's image file (square). */
    public int iconSize() {
        return iconSize;
    }

    /** The book texture (128×128, the model's own) whose page illustrations decorate blank pages. */
    public Identifier bookTexture() {
        return bookTexture;
    }

    /** The folder of the book model's parts (back_cover, front_cover, leaf_1, leaf_2, spine). */
    public Identifier bookModel() {
        return bookModel;
    }

    /** Custom navigation artwork, or null to use the palette-tinted library arrows. */
    public @Nullable PageArrows pageArrows() {
        return pageArrows;
    }

    /** The four 23×13 navigation textures, drawn in their own colors. */
    public record PageArrows(Identifier forward, Identifier forwardHovered, Identifier backward,
                             Identifier backwardHovered) {
        /**
         * The four arrows from {@code "namespace:path"} texture locations, the same call on every supported Minecraft
         * version.
         */
        public static PageArrows of(String forward, String forwardHovered, String backward, String backwardHovered) {
            return new PageArrows(Ids.parse(forward), Ids.parse(forwardHovered), Ids.parse(backward),
                    Ids.parse(backwardHovered));
        }

        /** Gets the texture for the direction and hover state. */
        public Identifier texture(boolean next, boolean hovered) {
            if (next) return hovered ? forwardHovered : forward;
            return hovered ? backwardHovered : backward;
        }
    }
    //?} else {
    /*public ResourceLocation id() {
        return id;
    }

    public String modId() {
        return modId;
    }

    public GuidePalette palette() {
        return palette;
    }

    /^* The picture on the cover page, drawn 32×32 (the library's book icon by default). ^/
    public ResourceLocation icon() {
        return icon;
    }

    /^* The size of the cover picture's image file (square). ^/
    public int iconSize() {
        return iconSize;
    }

    /^* The book texture (128×128, the model's own) whose page illustrations decorate blank pages. ^/
    public ResourceLocation bookTexture() {
        return bookTexture;
    }

    /^* The folder of the book model's parts (back_cover, front_cover, leaf_1, leaf_2, spine). ^/
    public ResourceLocation bookModel() {
        return bookModel;
    }

    /^* Custom navigation artwork, or null to use the palette-tinted library arrows. ^/
    public @Nullable PageArrows pageArrows() {
        return pageArrows;
    }

    /^* The four 23×13 navigation textures, drawn in their own colors. ^/
    public record PageArrows(ResourceLocation forward, ResourceLocation forwardHovered, ResourceLocation backward,
                             ResourceLocation backwardHovered) {
        public static PageArrows of(String forward, String forwardHovered, String backward, String backwardHovered) {
            return new PageArrows(Ids.parse(forward), Ids.parse(forwardHovered), Ids.parse(backward),
                    Ids.parse(backwardHovered));
        }

        /^* Gets the texture for the direction and hover state. ^/
        public ResourceLocation texture(boolean next, boolean hovered) {
            if (next) return hovered ? forwardHovered : forward;
            return hovered ? backwardHovered : backward;
        }
    }
    *///?}

    public String version() {
        return version.get();
    }

    /** A translation key under {@code guide.<modid>.}. */
    public Component text(String key, Object... args) {
        return Component.translatable("guide." + modId + "." + key, args);
    }

    /** Builds every chapter's content, in order (each chapter marks its own first mentions of items). */
    public List<Built> build() {
        List<Built> out = new ArrayList<>();
        chapters.forEach((chapterId, spec) -> {
            GuideReferences.startChapter(modId);
            Chapter chapter = new Chapter(this);
            spec.content.accept(chapter);
            out.add(new Built(chapterId, spec.icon, List.copyOf(chapter.content)));
        });
        return out;
    }

    /** Describes a guide. */
    public static final class Builder {
        //? if >=26.1 {
        private final Identifier id;
        private GuidePalette palette = GuidePalette.LEATHER;
        private Identifier icon = steelframe.api.Steelframe.id("textures/item/guide_book_icon.png");
        private int iconSize = 32;
        private Identifier bookTexture = steelframe.api.Steelframe.id("textures/block/guide_book.png");
        private Identifier bookModel = steelframe.api.Steelframe.id("item/guide_book");
        @Nullable private PageArrows pageArrows;
        @Nullable
        private Supplier<String> version;
        private final Map<String, ChapterSpec> chapters = new LinkedHashMap<>();

        private Builder(Identifier id) {
            this.id = id;
        }

        /** The colors of the open book and its inks ({@link GuidePalette#LEATHER} by default). */
        public Builder palette(GuidePalette value) {
            palette = value;
            return this;
        }

        /** The picture on the cover page (usually the mod icon), a square image {@code size} pixels wide, drawn 32×32. */
        public Builder icon(Identifier texture, int size) {
            icon = texture;
            iconSize = size;
            return this;
        }

        /**
         * Uses a custom 128×128 book texture (placed under {@code assets/<modid>/textures/block/}) while inheriting the
         * library's 3D book model and opening/page-turn animations. Also supplies the page illustrations for blank pages.
         */
        public Builder book(Identifier texture) {
            bookTexture = texture;
            bookModel = steelframe.api.Steelframe.id("item/guide_book");
            return this;
        }

        /**
         * Overrides both the book texture (128×128, laid out like {@code steelframe:block/guide_book}) and the folder
         * of the five custom 3D part models ({@code back_cover}, {@code front_cover}, {@code leaf_1}, {@code leaf_2},
         * {@code spine}). Mods that only retexture the library's book should call {@link #book(Identifier)} instead so
         * they inherit the library's 3D model and animations automatically.
         */
        public Builder book(Identifier texture, Identifier modelFolder) {
            bookTexture = texture;
            bookModel = modelFolder;
            return this;
        }
        //?} else {
        /*private final ResourceLocation id;
        private GuidePalette palette = GuidePalette.LEATHER;
        private ResourceLocation icon = steelframe.api.Steelframe.id("textures/item/guide_book_icon.png");
        private int iconSize = 32;
        private ResourceLocation bookTexture = steelframe.api.Steelframe.id("textures/block/guide_book.png");
        private ResourceLocation bookModel = steelframe.api.Steelframe.id("item/guide_book");
        @Nullable private PageArrows pageArrows;
        @Nullable
        private Supplier<String> version;
        private final Map<String, ChapterSpec> chapters = new LinkedHashMap<>();

        private Builder(ResourceLocation id) {
            this.id = id;
        }

        /^* The colors of the open book and its inks ({@link GuidePalette#LEATHER} by default). ^/
        public Builder palette(GuidePalette value) {
            palette = value;
            return this;
        }

        /^* The picture on the cover page (usually the mod icon), a square image {@code size} pixels wide, drawn 32×32. ^/
        public Builder icon(ResourceLocation texture, int size) {
            icon = texture;
            iconSize = size;
            return this;
        }

        /^*
         * Uses a custom 128×128 book texture (placed under {@code assets/<modid>/textures/block/}) while inheriting the
         * library's 3D book model and opening/page-turn animations. Also supplies the page illustrations for blank pages.
         ^/
        public Builder book(ResourceLocation texture) {
            bookTexture = texture;
            bookModel = steelframe.api.Steelframe.id("item/guide_book");
            return this;
        }

        /^*
         * Overrides both the book texture (128×128, laid out like {@code steelframe:block/guide_book}) and the folder
         * of the five custom 3D part models ({@code back_cover}, {@code front_cover}, {@code leaf_1}, {@code leaf_2},
         * {@code spine}). Mods that only retexture the library's book should call {@link #book(ResourceLocation)} instead so
         * they inherit the library's 3D model and animations automatically.
         ^/
        public Builder book(ResourceLocation texture, ResourceLocation modelFolder) {
            bookTexture = texture;
            bookModel = modelFolder;
            return this;
        }
        *///?}

        /**
         * The picture on the cover page from a {@code "namespace:path"} texture location, a square image {@code size}
         * pixels wide, drawn 32×32. The same call works on every supported Minecraft version.
         */
        public Builder icon(String texture, int size) {
            icon = Ids.parse(texture);
            iconSize = size;
            return this;
        }

        /**
         * Uses a custom 128×128 book texture ({@code "namespace:path"}, such as
         * {@code "mymod:textures/block/guide_book.png"}) while inheriting the library's 3D book model and its
         * opening and page-turn animations. The same call works on every supported Minecraft version.
         */
        public Builder book(String texture) {
            bookTexture = Ids.parse(texture);
            bookModel = steelframe.api.Steelframe.id("item/guide_book");
            return this;
        }

        /**
         * Overrides the book texture and the folder of the five custom 3D part models, both as
         * {@code "namespace:path"}. Mods that only retexture the library's book should call {@link #book(String)}.
         */
        public Builder book(String texture, String modelFolder) {
            bookTexture = Ids.parse(texture);
            bookModel = Ids.parse(modelFolder);
            return this;
        }

        /** Uses mod-supplied page arrow textures, including separate hovered artwork. */
        public Builder pageArrows(PageArrows value) {
            pageArrows = value;
            return this;
        }

        /** The version on the cover page. */
        public Builder version(Supplier<String> value) {
            version = value;
            return this;
        }

        /**
         * A chapter, in order: its id (its name is {@code guide.<modid>.chapter.<id>}), the item on its title and in
         * the contents, and its content, built each time the guide opens.
         */
        public Builder chapter(String chapterId, Supplier<ItemStack> chapterIcon, Consumer<Chapter> content) {
            chapters.put(chapterId, new ChapterSpec(chapterIcon, content));
            return this;
        }

        /** The guide. */
        public Guide build() {
            return new Guide(this);
        }
    }

    /** The content of one chapter, top to bottom. */
    public static final class Chapter {
        private final Guide guide;
        private final List<Object> content = new ArrayList<>();

        private Chapter(Guide guide) {
            this.guide = guide;
        }

        //? if >=26.1 {
        private Identifier item(String reference) {
            return reference.contains(":") ? Identifier.parse(reference) : Identifier.fromNamespaceAndPath(guide.modId, reference);
        }
        //?} else {
        /*private ResourceLocation item(String reference) {
            return reference.contains(":") ? ResourceLocation.parse(reference)
                    : ResourceLocation.fromNamespaceAndPath(guide.modId, reference);
        }
        *///?}

        /**
         * A paragraph from the translation {@code key}. The first mention in the chapter of each item in
         * {@code references} (an id, or a path in the mod's namespace) is underlined and shows the item on hover.
         * Highlight colors of the translation print in darker inks on the paper.
         */
        public Chapter text(String key, String... references) {
            content.add(GuideElements.text(Component.translatable(key), key,
                    java.util.Arrays.stream(references).map(this::item).toList()));
            return this;
        }

        /** A paragraph. */
        public Chapter text(Component text) {
            content.add(GuideElements.text(text, null, List.of()));
            return this;
        }

        /** A section title with a rule under it. */
        public Chapter heading(String key) {
            content.add(GuideElements.heading(Component.translatable(key)));
            return this;
        }

        /** A boxed tip. */
        public Chapter tip(String titleKey, String bodyKey) {
            content.add(GuideElements.note(Component.translatable(titleKey), Component.translatable(bodyKey), guide.palette.tip(), null));
            return this;
        }

        /** A boxed warning. */
        public Chapter warning(String titleKey, String bodyKey) {
            content.add(GuideElements.note(Component.translatable(titleKey), Component.translatable(bodyKey), guide.palette.warning(), null));
            return this;
        }

        /** A boxed note whose title opens {@code url} (after the game's link confirmation). */
        public Chapter link(String titleKey, String bodyKey, String url) {
            content.add(GuideElements.note(Component.translatable(titleKey), Component.translatable(bodyKey), guide.palette.tip(), url));
            return this;
        }

        /**
         * A note with a one-line summary and details that flow onto the following pages when expanded.
         * Use a distinct {@code key} for each expandable note in the guide.
         */
        public Chapter expandable(String key, String titleKey, String summaryKey, String detailsKey) {
            content.add(GuideElements.expandable(key, Component.translatable(titleKey),
                    Component.translatable(summaryKey), Component.translatable(detailsKey)));
            return this;
        }

        /** An item with its name and a description beside it. */
        public Chapter item(Supplier<ItemStack> stack, String descriptionKey) {
            content.add(GuideElements.itemNote(stack, Component.translatable(descriptionKey)));
            return this;
        }

        /** A row of items with their tooltips. */
        public Chapter items(Supplier<List<ItemStack>> stacks) {
            content.add(GuideElements.itemRow(stacks));
            return this;
        }

        /** A crafting table recipe from the recipes the server sends; tag ingredients cycle. */
        //? if >=26.1 {
        public Chapter crafting(Identifier recipe) {
        //?} else {
        /*public Chapter crafting(ResourceLocation recipe) {
        *///?}
            content.add(GuideElements.crafting(recipe));
            return this;
        }

        /** A cooking recipe from the server; supplied alternatives and tag ingredients cycle in the card. */
        //? if >=26.1 {
        public Chapter cooking(Identifier recipe, Identifier... alternatives) {
            List<Identifier> recipes = new ArrayList<>(alternatives.length + 1);
        //?} else {
        /*public Chapter cooking(ResourceLocation recipe, ResourceLocation... alternatives) {
            List<ResourceLocation> recipes = new ArrayList<>(alternatives.length + 1);
        *///?}
            recipes.add(recipe);
            recipes.addAll(List.of(alternatives));
            content.add(GuideElements.cooking(List.copyOf(recipes)));
            return this;
        }

        /**
         * A crafting table recipe by id: {@code "namespace:path"}, or a path in the guide's own namespace. The same
         * call works on every supported Minecraft version.
         */
        public Chapter crafting(String recipe) {
            content.add(GuideElements.crafting(Ids.parse(recipe, guide.modId)));
            return this;
        }

        /**
         * A cooking recipe by id ({@code "namespace:path"}, or a path in the guide's own namespace) with optional
         * alternatives that cycle in the card. The same call works on every supported Minecraft version.
         */
        public Chapter cooking(String recipe, String... alternatives) {
            var recipes = new ArrayList<>(List.of(Ids.parse(recipe, guide.modId)));
            for (String alternative : alternatives) recipes.add(Ids.parse(alternative, guide.modId));
            content.add(GuideElements.cooking(List.copyOf(recipes)));
            return this;
        }

        /** An item flow showing an input, the station that transforms it, and an output. */
        public Chapter process(Component title, Supplier<ItemStack> input, Supplier<ItemStack> station,
                               Supplier<ItemStack> output) {
            content.add(GuideElements.process(title, input, station, output));
            return this;
        }

        /** A table; {@code columns} are the relative widths. A long table continues on the next pages. */
        public Chapter table(List<Component> headers, float[] columns, Supplier<List<List<String>>> rows) {
            content.add(GuideElements.table(headers, columns, rows));
            return this;
        }

        /** Empty space. */
        public Chapter space(int pixels) {
            content.add(GuideElements.spacer(pixels));
            return this;
        }

        /** An element of the mod's own. */
        public Chapter add(GuideElement element) {
            content.add(element);
            return this;
        }

        /** A 3D viewer of a multiblock structure (drag to turn it, layers, formed view) and its parts list. */
        public Chapter structure(GuideStructure structure) {
            content.add(steelframe.impl.guide.StructureViewer.viewer(structure));
            content.add(steelframe.impl.guide.StructureViewer.partList(structure));
            return this;
        }

        /** The same with a viewer {@code height} pixels tall, buttons included. */
        public Chapter structure(GuideStructure structure, int height) {
            content.add(Guides.structureViewer(structure, height));
            content.add(Guides.structureParts(structure));
            return this;
        }

        /** Content that takes whole pages, from a left page. */
        public Chapter spread(GuideSpread spread) {
            content.add(spread);
            return this;
        }
    }
}
