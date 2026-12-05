package org.betterx.betterend.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("betterend")
@PrefixGameTestTemplate(false)

public final class BetterEndContentGameTests {
    @GameTest(template = "biome/lantern_woods/stump_1", timeoutTicks = 200)
    public static void everyEnabledStandardRecipeMatchesAndProducesOutput(GameTestHelper helper) {
        var level = helper.getLevel();
        var failed = new ArrayList<String>();
        int checked = 0;
        int unavailable = 0;
        for (var holder : level.getRecipeManager().getRecipes()) {
            if (!holder.id().getNamespace().equals("betterend")) continue;
            var recipe = holder.value();
            if (!(recipe instanceof ShapedRecipe || recipe instanceof ShapelessRecipe
                    || recipe instanceof AbstractCookingRecipe)) continue;
            var ingredients = recipe.getIngredients();
            if (ingredients.stream().anyMatch(ingredient -> !ingredient.isEmpty() && example(ingredient).isEmpty())) {
                unavailable++;
                continue;
            }
            int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth()
                    : recipe instanceof AbstractCookingRecipe ? 1 : Math.min(3, ingredients.size());
            int height = (ingredients.size() + width - 1) / width;
            var items = new ArrayList<>(java.util.Collections.nCopies(width * height, ItemStack.EMPTY));
            for (int i = 0; i < ingredients.size(); i++) {
                items.set(i, example(ingredients.get(i)));
            }
            boolean matches;
            ItemStack output;
            if (recipe instanceof AbstractCookingRecipe cooking) {
                var input = new SingleRecipeInput(items.get(0));
                matches = cooking.matches(input, level);
                output = cooking.assemble(input, level.registryAccess());
            } else {
                var input = CraftingInput.of(width, height, items);
                if (recipe instanceof ShapedRecipe shaped) {
                    matches = shaped.matches(input, level);
                    output = shaped.assemble(input, level.registryAccess());
                } else {
                    var shapeless = (ShapelessRecipe) recipe;
                    matches = shapeless.matches(input, level);
                    output = shapeless.assemble(input, level.registryAccess());
                }
            }
            checked++;
            if (!matches || output.isEmpty()) failed.add(holder.id().toString());
        }
        helper.assertTrue(checked > 0 && failed.isEmpty(), "Broken standard recipes: " + failed);
        LoggerFactory.getLogger(BetterEndContentGameTests.class).info(
                "Executed {} standard recipe fixtures, {} had unavailable ingredients", checked, unavailable);
        helper.succeed();
    }

    private static ItemStack example(Ingredient ingredient) {
        if (ingredient.isEmpty()) return ItemStack.EMPTY;
        return Arrays.stream(ingredient.getItems()).filter(ingredient::test).findFirst().orElse(ItemStack.EMPTY);
    }

    @GameTest(template = "biome/lantern_woods/stump_1", timeoutTicks = 200)
    public static void everyPackagedStructureTemplateLoads(GameTestHelper helper) {
        var templates = helper.getLevel().getStructureManager();
        var ids = templates.listTemplates().filter(id -> id.getNamespace().equals("betterend")).sorted().toList();
        var invalid = new ArrayList<String>();
        for (var id : ids) {
            var template = templates.get(id);
            if (template.isEmpty() || template.get().getSize().getX() == 0
                    || template.get().getSize().getY() == 0 || template.get().getSize().getZ() == 0) {
                invalid.add(id.toString());
            }
        }
        helper.assertTrue(!ids.isEmpty() && invalid.isEmpty(), "Invalid structure templates: " + invalid);
        LoggerFactory.getLogger(BetterEndContentGameTests.class).info("Loaded {} playable structure templates", ids.size());
        helper.succeed();
    }
}
