package steelframe.impl.guide;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
*///?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import steelframe.api.guide.GuideContext;
import steelframe.api.guide.GuideElement;
import steelframe.api.paint.Canvas;
import steelframe.impl.paint.SteelframePaint;

/** The building blocks of the guide pages, printed in the guide's inks on its paper. */
public final class GuideElements {

    /** Height of a line of text. */
    public static final int LINE = 10;

    private GuideElements() {
    }

    public static GuideElement heading(Component text) {
        return new Heading(text);
    }

    //? if >=26.1 {
    public static GuideElement text(Component text, @Nullable String key, List<Identifier> references) {
        return new Text(text, references);
    }
    //?} else {
    /*public static GuideElement text(Component text, @Nullable String key, List<ResourceLocation> references) {
        return new Text(text, references);
    }
    *///?}

    public static GuideElement note(Component title, Component body, int accent, @Nullable String url) {
        return new Note(title, body, accent, url);
    }

    public static GuideElement expandable(String key, Component title, Component summary, Component details) {
        return new Expandable(key, title, summary, details);
    }

    public static GuideElement itemNote(Supplier<ItemStack> stack, Component description) {
        return new ItemNote(stack, description);
    }

    public static GuideElement itemRow(Supplier<List<ItemStack>> stacks) {
        return new ItemRow(stacks);
    }

    //? if >=26.1 {
    public static GuideElement crafting(Identifier recipe) {
        return new Crafting(recipe);
    }

    public static GuideElement cooking(List<Identifier> recipes) {
        return new Cooking(recipes);
    }
    //?} else {
    /*public static GuideElement crafting(ResourceLocation recipe) {
        return new Crafting(recipe);
    }

    public static GuideElement cooking(List<ResourceLocation> recipes) {
        return new Cooking(recipes);
    }
    *///?}

    public static GuideElement process(Component title, Supplier<ItemStack> input, Supplier<ItemStack> station,
                                       Supplier<ItemStack> output) {
        return new Process(title, input, station, output);
    }

    public static GuideElement table(List<Component> headers, float[] columns, Supplier<List<List<String>>> rows) {
        return new Table(headers, columns, rows);
    }

    public static GuideElement spacer(int size) {
        return new Spacer(size);
    }

    /** Section title with a thin rule under it. */
    record Heading(Component text) implements GuideElement {
        @Override
        public int height(GuideContext guide, int width) {
            return 15;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            guide.fittedText(g, text, x, y + 2, width, guide.palette().heading(), false);
            SteelframePaint.fill(g, x, y + 12, x + width, y + 13, guide.palette().rule());
        }
    }

    /** First block of a chapter: its icon and title. */
    record ChapterTitle(Supplier<ItemStack> icon, Component title) implements GuideElement {
        @Override
        public int height(GuideContext guide, int width) {
            return 24;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            canvas.item(icon.get(), x, y + 1);
            guide.fittedText(g, title, x + 20, y + 5, width - 20, guide.palette().heading(), false);
            SteelframePaint.fill(g, x, y + 20, x + width, y + 21, guide.palette().rule());
            SteelframePaint.fill(g, x, y + 22, x + width, y + 23, guide.palette().rule());
        }
    }

    /**
     * Wrapped paragraph; the pagination may split it into {@link Lines} across pages. It is inked (and its item
     * references marked) when created, so the chapter's first mentions follow the reading order.
     */
    static final class Text implements GuideElement {
        private final Component text;
        private int cachedWidth = -1;
        private Lines lines = new Lines(List.of());

        //? if >=26.1 {
        Text(Component text, List<Identifier> references) {
        //?} else {
        /*Text(Component text, List<ResourceLocation> references) {
        *///?}
            this.text = GuideReferences.ink(text, references);
        }

        List<FormattedCharSequence> lines(GuideContext guide, int width) {
            if (width != cachedWidth) {
                cachedWidth = width;
                lines = new Lines(guide.font().split(text, width));
            }
            return lines.lines();
        }

        @Override
        public int height(GuideContext guide, int width) {
            return lines(guide, width).size() * LINE;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            lines(guide, width);
            lines.render(guide, canvas, x, y, width, mouseX, mouseY);
        }
    }

    /**
     * Some lines of a paragraph (a paragraph split between two pages). Item references are underlined with dots;
     * hovering one tints it and shows the item.
     */
    static final class Lines implements GuideElement {
        private final List<FormattedCharSequence> lines;
        @Nullable
        private List<List<GuideReferences.Span>> spans;

        Lines(List<FormattedCharSequence> lines) {
            this.lines = lines;
        }

        List<FormattedCharSequence> lines() {
            return lines;
        }

        @Override
        public int height(GuideContext guide, int width) {
            return lines.size() * LINE;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            if (spans == null) {
                spans = new ArrayList<>(lines.size());
                for (FormattedCharSequence line : lines) spans.add(GuideReferences.spans(guide.font(), line));
            }
            for (int i = 0; i < lines.size(); i++) {
                int ly = y + i * LINE;
                for (GuideReferences.Span span : spans.get(i)) {
                    if (mouseX >= x + span.start() && mouseX < x + span.end() && mouseY >= ly - 1 && mouseY < ly + 10) {
                        SteelframePaint.fill(g, x + span.start() - 1, ly - 1, x + span.end() + 1, ly + 10, guide.palette().tint());
                        guide.hoverReference(span.id());
                    }
                }
                SteelframePaint.text(g, guide.font(), lines.get(i), x, ly, guide.palette().body(), false);
                for (GuideReferences.Span span : spans.get(i)) {
                    for (int px = span.start(); px < span.end() - 1; px += 2) {
                        SteelframePaint.fill(g, x + px, ly + 9, x + px + 1, ly + 10, guide.palette().reference());
                    }
                }
            }
        }
    }

    /** Boxed note with a colored bar and a title (tip, warning or link). */
    static final class Note implements GuideElement {
        private final Component title;
        private final Text body;
        private final int accent;
        @Nullable
        private final String url;

        Note(Component title, Component body, int accent, @Nullable String url) {
            this.title = title;
            this.body = new Text(body, List.of());
            this.accent = accent;
            this.url = url;
        }

        @Override
        public int height(GuideContext guide, int width) {
            return 15 + body.height(guide, width - 10) + 4;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            int h = height(guide, width);
            SteelframePaint.fill(g, x, y, x + width, y + h, 0x1E000000 | accent & 0xFFFFFF);
            SteelframePaint.fill(g, x, y, x + 2, y + h, accent);
            guide.fittedText(g, title, x + 6, y + 4, width - 12, accent, false);
            if (url != null) {
                int lineWidth = Math.min(width - 12, guide.font().width(title));
                SteelframePaint.fill(g, x + 6, y + 13, x + 6 + lineWidth, y + 14, accent);
                if (mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + 15) {
                    SteelframePaint.fill(g, x + 4, y + 2, x + width - 4, y + 15, guide.palette().tint());
                    guide.hoverText(Component.translatable("steelframe.guide.link"));
                }
            }
            body.render(guide, canvas, x + 6, y + 15, width - 10, mouseX, mouseY);
        }

        @Override
        public boolean click(GuideContext guide, double mx, double my, int x, int y, int width, int button) {
            if (url == null || button != 0 || mx < x || mx >= x + width || my < y || my >= y + 15) return false;
            guide.playClick();
            net.minecraft.client.gui.screens.ConfirmLinkScreen.confirmLinkNow(guide.screen(), java.net.URI.create(url));
            return true;
        }
    }

    /** The summary remains on the note; its details are paginated separately. */
    record Expandable(String key, Component title, Component summary, Component details) implements GuideElement {
        private static final int HEIGHT = 43;
        private static final int BUTTON_Y = 26;
        private static final int BUTTON_HEIGHT = 13;

        @Override
        public int height(GuideContext guide, int width) {
            return HEIGHT;
        }

        private Component label(GuideScreen screen) {
            return Component.translatable(screen.expanded(key)
                    ? "steelframe.guide.expand.less" : "steelframe.guide.expand.more");
        }

        private int buttonWidth(GuideScreen screen, int width, Component label) {
            return Math.min(width - 12, screen.font().width(label) + 10);
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            GuideScreen screen = (GuideScreen) guide;
            var palette = guide.palette();
            SteelframePaint.fill(g, x, y, x + width, y + HEIGHT, palette.tint());
            SteelframePaint.fill(g, x, y, x + 2, y + HEIGHT, palette.heading());
            guide.fittedText(g, title, x + 6, y + 4, width - 12, palette.heading(), false);
            guide.fittedText(g, summary, x + 6, y + 15, width - 12, palette.body(), false);

            Component label = label(screen);
            int buttonX = x + 6;
            int buttonY = y + BUTTON_Y;
            int buttonWidth = buttonWidth(screen, width, label);
            boolean hovered = inside(mouseX, mouseY, buttonX, buttonY, buttonWidth);
            SteelframePaint.fill(g, buttonX, buttonY, buttonX + buttonWidth, buttonY + BUTTON_HEIGHT, palette.rule());
            SteelframePaint.fill(g, buttonX + 1, buttonY + 1, buttonX + buttonWidth - 1,
                    buttonY + BUTTON_HEIGHT - 1, hovered || screen.expanded(key) ? palette.paperLight() : palette.paper());
            guide.fittedText(g, label, buttonX + 4, buttonY + 2, buttonWidth - 8, palette.heading(), true);
        }

        @Override
        public boolean click(GuideContext guide, double mx, double my, int x, int y, int width, int button) {
            GuideScreen screen = (GuideScreen) guide;
            if (button != 0 || !inside(mx, my, x + 6, y + BUTTON_Y, buttonWidth(screen, width, label(screen)))) {
                return false;
            }
            screen.toggleExpanded(key);
            return true;
        }

        private static boolean inside(double mx, double my, int x, int y, int width) {
            return mx >= x && mx < x + width && my >= y && my < y + BUTTON_HEIGHT;
        }
    }

    /** An item with its name and a description beside it. */
    static final class ItemNote implements GuideElement {
        private final Supplier<ItemStack> stack;
        private final Text description;

        ItemNote(Supplier<ItemStack> stack, Component description) {
            this.stack = stack;
            this.description = new Text(description, List.of());
        }

        @Override
        public int height(GuideContext guide, int width) {
            return Math.max(20, 11 + description.height(guide, width - 22)) + 2;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            ItemStack item = stack.get();
            guide.itemSlot(g, item, x, y, mouseX, mouseY);
            guide.fittedText(g, item.getHoverName(), x + 22, y + 1, width - 22, guide.palette().heading(), false);
            description.render(guide, canvas, x + 22, y + 12, width - 22, mouseX, mouseY);
        }
    }

    /** A row of items (wrapping), with their tooltips. */
    record ItemRow(Supplier<List<ItemStack>> items) implements GuideElement {
        private int perRow(int width) {
            return Math.max(1, (width + 2) / 20);
        }

        @Override
        public int height(GuideContext guide, int width) {
            int count = items.get().size();
            return (count + perRow(width) - 1) / perRow(width) * 20;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            List<ItemStack> list = items.get();
            int per = perRow(width);
            for (int i = 0; i < list.size(); i++) {
                guide.itemSlot(g, list.get(i), x + i % per * 20, y + i / per * 20, mouseX, mouseY);
            }
        }
    }

    /** A crafting table recipe (shaped or shapeless) read from the synced recipes, tag ingredients cycling. */
    //? if >=26.1 {
    record Crafting(Identifier id) implements GuideElement {
        @Override
        public int height(GuideContext guide, int width) {
            return 67;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            Level level = Minecraft.getInstance().level;
            RecipeHolder<?> holder = level == null ? null
                    : GuideRecipes.byKey(ResourceKey.create(Registries.RECIPE, id)).orElse(null);
    //?} else {
    /*record Crafting(ResourceLocation id) implements GuideElement {
        @Override
        public int height(GuideContext guide, int width) {
            return 67;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            Level level = Minecraft.getInstance().level;
            RecipeHolder<?> holder = level == null ? null : GuideRecipes.byId(id).orElse(null);
    *///?}
            if (holder == null) {
                guide.fittedText(g, Component.translatable("steelframe.guide.recipe_missing"), x, y + 4, width,
                        guide.palette().muted(), false);
                return;
            }
            Recipe<?> recipe = holder.value();
            ItemStack result = GuideRecipes.result(level.registryAccess(), recipe);
            Component name = result.getCount() > 1
                    ? Component.literal(result.getCount() + "× ").append(result.getHoverName()) : result.getHoverName();
            guide.fittedText(g, name, x, y + 1, width, guide.palette().heading(), false);
            int gridY = y + 11;
            List<Optional<Ingredient>> ingredients = GuideRecipes.grid(recipe);
            int recipeW = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    int index = row * recipeW + col;
                    ItemStack shown = ItemStack.EMPTY;
                    if (col < recipeW && index < ingredients.size()) {
                        shown = ingredients.get(index).map(Crafting::cycle).orElse(ItemStack.EMPTY);
                    }
                    guide.itemSlot(g, shown, x + col * 18, gridY + row * 18, mouseX, mouseY);
                }
            }
            int arrowX = x + 3 * 18 + 6;
            SteelframePaint.text(g, guide.font(), "→", arrowX + 2, gridY + 23, guide.palette().heading(), false);
            guide.itemSlot(g, result, arrowX + 16, gridY + 18, mouseX, mouseY);
            Component kind = Component.translatable(recipe instanceof ShapedRecipe
                    ? "steelframe.guide.recipe_shaped" : "steelframe.guide.recipe_shapeless");
            int kindX = arrowX + 38;
            if (x + width - kindX > 16) {
                guide.fittedText(g, kind, kindX, gridY + 23, x + width - kindX, guide.palette().muted(), false);
            }
        }

        private static ItemStack cycle(Ingredient ingredient) {
            ItemStack[] options = GuideRecipes.stacks(ingredient);
            if (options.length == 0) return ItemStack.EMPTY;
            return options[(int) (Util.getMillis() / 1000 % options.length)];
        }
    }

    /** Flow of items through a processing station. */
    record Process(Component title, Supplier<ItemStack> input, Supplier<ItemStack> station,
                   Supplier<ItemStack> output) implements GuideElement {
        @Override
        public int height(GuideContext guide, int width) {
            return 39;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            guide.fittedText(g, title, x, y + 1, width, guide.palette().heading(), false);
            flow(guide, g, x, y + 15, width, mouseX, mouseY, input.get(), station.get(), output.get());
        }
    }

    /** Cooking recipe cards show the actual station, result and time from the synced recipe. */
    //? if >=26.1 {
    record Cooking(List<Identifier> recipes) implements GuideElement {
        @Override
        public int height(GuideContext guide, int width) {
            return 52;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            Level level = Minecraft.getInstance().level;
            List<AbstractCookingRecipe> available = level == null ? List.of() : recipes.stream()
                    .flatMap(id -> GuideRecipes.byKey(ResourceKey.create(Registries.RECIPE, id)).stream())
                    .map(RecipeHolder::value)
                    .filter(AbstractCookingRecipe.class::isInstance)
                    .map(AbstractCookingRecipe.class::cast)
                    .toList();
            if (level == null || available.isEmpty()) {
                guide.fittedText(g, Component.translatable("steelframe.guide.recipe_missing"), x, y + 4, width,
                        guide.palette().muted(), false);
                return;
            }
            long cycle = Util.getMillis() / 1500;
            AbstractCookingRecipe recipe = available.get((int) (cycle % available.size()));
            ItemStack[] inputs = GuideRecipes.stacks(recipe.input());
            ItemStack input = inputs.length == 0 ? ItemStack.EMPTY
                    : inputs[(int) (cycle / available.size() % inputs.length)];
            var registries = level.registryAccess();
            ItemStack result = GuideRecipes.result(registries, recipe);
            guide.fittedText(g, result.getHoverName(), x, y + 1, width, guide.palette().heading(), false);
            flow(guide, g, x, y + 15, width, mouseX, mouseY, input, GuideRecipes.station(registries, recipe), result);
            guide.fittedText(g, Component.translatable("steelframe.guide.cooking_time", recipe.cookingTime()),
                    x, y + 40, width, guide.palette().muted(), false);
        }
    }

    private static void flow(GuideContext guide, GuiGraphicsExtractor g, int x, int y, int width, int mouseX, int mouseY,
                             ItemStack input, ItemStack station, ItemStack output) {
    //?} else {
    /*record Cooking(List<ResourceLocation> recipes) implements GuideElement {
        @Override
        public int height(GuideContext guide, int width) {
            return 52;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            Level level = Minecraft.getInstance().level;
            List<AbstractCookingRecipe> available = level == null ? List.of() : recipes.stream()
                    .flatMap(id -> GuideRecipes.byId(id).stream())
                    .map(RecipeHolder::value)
                    .filter(AbstractCookingRecipe.class::isInstance)
                    .map(AbstractCookingRecipe.class::cast)
                    .toList();
            if (level == null || available.isEmpty()) {
                guide.fittedText(g, Component.translatable("steelframe.guide.recipe_missing"), x, y + 4, width,
                        guide.palette().muted(), false);
                return;
            }
            long cycle = Util.getMillis() / 1500;
            AbstractCookingRecipe recipe = available.get((int) (cycle % available.size()));
            var ingredients = GuideRecipes.grid(recipe);
            ItemStack[] inputs = ingredients.isEmpty() || ingredients.get(0).isEmpty() ? new ItemStack[0]
                    : GuideRecipes.stacks(ingredients.get(0).get());
            ItemStack input = inputs.length == 0 ? ItemStack.EMPTY
                    : inputs[(int) (cycle / available.size() % inputs.length)];
            var registries = level.registryAccess();
            ItemStack result = GuideRecipes.result(registries, recipe);
            guide.fittedText(g, result.getHoverName(), x, y + 1, width, guide.palette().heading(), false);
            flow(guide, g, x, y + 15, width, mouseX, mouseY, input, GuideRecipes.station(registries, recipe), result);
            guide.fittedText(g, Component.translatable("steelframe.guide.cooking_time", recipe.getCookingTime()),
                    x, y + 40, width, guide.palette().muted(), false);
        }
    }

    private static void flow(GuideContext guide, GuiGraphics g, int x, int y, int width, int mouseX, int mouseY,
                             ItemStack input, ItemStack station, ItemStack output) {
    *///?}
        int start = x + (width - 114) / 2;
        guide.itemSlot(g, input, start, y, mouseX, mouseY);
        guide.itemSlot(g, station, start + 48, y, mouseX, mouseY);
        guide.itemSlot(g, output, start + 96, y, mouseX, mouseY);
        SteelframePaint.text(g, guide.font(), "→", start + 29, y + 5, guide.palette().heading(), false);
        SteelframePaint.text(g, guide.font(), "→", start + 77, y + 5, guide.palette().heading(), false);
    }

    /** Table with a header row; a table longer than the page continues on the next pages, the header repeated. */
    static final class Table implements GuideElement {
        static final int ROW = 11;
        private final List<Component> headers;
        private final Supplier<List<List<String>>> rows;
        private final float[] columns;

        Table(List<Component> headers, float[] columns, Supplier<List<List<String>>> rows) {
            this.headers = headers;
            this.columns = columns;
            this.rows = rows;
        }

        int rowCount() {
            return rows.get().size();
        }

        /** Rows {@code from} (inclusive) to {@code to} (exclusive) under the same header. */
        Table slice(int from, int to) {
            return new Table(headers, columns, () -> {
                List<List<String>> all = rows.get();
                return all.subList(Math.min(from, all.size()), Math.min(to, all.size()));
            });
        }

        @Override
        public int height(GuideContext guide, int width) {
            return (rows.get().size() + 1) * ROW + 3;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
            int[] starts = new int[columns.length + 1];
            float total = 0;
            for (float c : columns) total += c;
            float acc = 0;
            for (int i = 0; i < columns.length; i++) {
                starts[i] = x + Math.round(acc / total * width);
                acc += columns[i];
            }
            starts[columns.length] = x + width;
            SteelframePaint.fill(g, x, y, x + width, y + ROW, 0x33000000 | guide.palette().heading() & 0xFFFFFF);
            for (int c = 0; c < headers.size(); c++) {
                guide.fittedText(g, headers.get(c), starts[c] + 2, y + 2, starts[c + 1] - starts[c] - 3,
                        guide.palette().heading(), false);
            }
            List<List<String>> list = rows.get();
            for (int r = 0; r < list.size(); r++) {
                int ry = y + (r + 1) * ROW;
                if (r % 2 == 1) SteelframePaint.fill(g, x, ry, x + width, ry + ROW, guide.palette().tint());
                List<String> cells = list.get(r);
                for (int c = 0; c < cells.size() && c < columns.length; c++) {
                    guide.fittedText(g, Component.literal(cells.get(c)), starts[c] + 2, ry + 2, starts[c + 1] - starts[c] - 3,
                            c == 0 ? guide.palette().heading() : guide.palette().body(), false);
                }
            }
            SteelframePaint.fill(g, x, y + (list.size() + 1) * ROW, x + width, y + (list.size() + 1) * ROW + 1,
                    guide.palette().rule());
        }
    }

    /** Empty space. */
    record Spacer(int size) implements GuideElement {
        @Override
        public int height(GuideContext guide, int width) {
            return size;
        }

        @Override
        public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
            var g = canvas.graphics();
        }
    }
}
