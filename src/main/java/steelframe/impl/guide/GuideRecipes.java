package steelframe.impl.guide;

import java.util.List;
import java.util.Optional;
//? if >=26.1 {
import java.util.function.Function;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
//?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
*///?}

/** The recipes the server sends to this client when a mod has a guide book. */
public final class GuideRecipes {

    //? if >=26.1 {
    private static volatile RecipeMap sRecipes = RecipeMap.EMPTY;

    private GuideRecipes() {
    }

    public static void set(RecipeMap recipes) {
        sRecipes = recipes;
    }

    static Optional<RecipeHolder<?>> byKey(ResourceKey<Recipe<?>> key) {
        return Optional.ofNullable(sRecipes.byKey(key));
    }

    /** One stack of every item the ingredient accepts. */
    static ItemStack[] stacks(Ingredient ingredient) {
        return ingredient.items().map(ItemStack::new).toArray(ItemStack[]::new);
    }

    /** The result of one craft, as the recipe's display shows it, or EMPTY. */
    static ItemStack result(RegistryAccess registries, Recipe<?> recipe) {
        return displayStack(registries, recipe, RecipeDisplay::result);
    }

    /** The station pictured in the recipe display, or EMPTY. */
    static ItemStack station(RegistryAccess registries, Recipe<?> recipe) {
        return displayStack(registries, recipe, RecipeDisplay::craftingStation);
    }

    private static ItemStack displayStack(RegistryAccess registries, Recipe<?> recipe,
                                          Function<RecipeDisplay, SlotDisplay> slot) {
        //? if >=26.3 {
        /*ContextMap context = ContextMap.builder().set(SlotDisplayContext.REGISTRIES, registries)
                .buildAndValidate(SlotDisplayContext.CONTEXT);
        *///?} else {
        ContextMap context = new ContextMap.Builder().withParameter(SlotDisplayContext.REGISTRIES, registries)
                .create(SlotDisplayContext.CONTEXT);
        //?}
        for (RecipeDisplay display : recipe.display()) {
            ItemStack result = slot.apply(display).resolveForFirstStack(context);
            if (!result.isEmpty()) return result;
        }
        return ItemStack.EMPTY;
    }

    /** The crafting grid, row by row ({@code width} cells per row for shaped recipes); empty cells are empty. */
    static List<Optional<Ingredient>> grid(Recipe<?> recipe) {
        if (recipe instanceof ShapedRecipe shaped) return shaped.getIngredients();
        return recipe.placementInfo().ingredients().stream().map(Optional::of).toList();
    }
    //?} else {
    /*private GuideRecipes() {
    }

    static Optional<RecipeHolder<?>> byId(ResourceLocation id) {
        var level = Minecraft.getInstance().level;
        if (level == null) return Optional.empty();
        return level.getRecipeManager().byKey(id);
    }

    /^* One stack of every item the ingredient accepts. ^/
    static ItemStack[] stacks(Ingredient ingredient) {
        return ingredient.getItems();
    }

    /^* The result of one craft, or EMPTY. ^/
    static ItemStack result(RegistryAccess registries, Recipe<?> recipe) {
        return recipe.getResultItem(registries);
    }

    /^* The station pictured for the recipe, or EMPTY. ^/
    static ItemStack station(RegistryAccess registries, Recipe<?> recipe) {
        return recipe.getToastSymbol();
    }

    /^* The crafting grid, row by row; empty ingredients are empty optionals. ^/
    static List<Optional<Ingredient>> grid(Recipe<?> recipe) {
        return recipe.getIngredients().stream()
                .map(ingredient -> ingredient.isEmpty() ? Optional.<Ingredient>empty() : Optional.of(ingredient))
                .toList();
    }
    *///?}
}
