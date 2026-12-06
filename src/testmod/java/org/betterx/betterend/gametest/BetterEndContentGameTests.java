package org.betterx.betterend.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.function.Function;

public final class BetterEndContentGameTests {
    @GameTest
    public void everyEnabledStandardRecipeMatchesAndProducesOutput(GameTestHelper helper) {
        var level = helper.getLevel();
        var context = SlotDisplayContext.fromLevel(level);
        Function<Ingredient, ItemStack> example = ingredient -> ingredient.display().resolveForStacks(context)
                .stream().filter(ingredient::test).findFirst().orElse(ItemStack.EMPTY);
        int checked = 0;
        int unavailable = 0;
        var failed = new ArrayList<String>();
        for (var holder : level.getServer().getRecipeManager().getRecipes()) {
            if (!holder.id().identifier().getNamespace().equals("betterend")) continue;
            var recipe = holder.value();
            boolean matches;
            ItemStack output;
            if (recipe instanceof ShapedRecipe shaped) {
                if (shaped.placementInfo().isImpossibleToPlace()) {
                    unavailable++;
                    continue;
                }
                var items = shaped.getIngredients().stream()
                        .map(slot -> slot.map(example).orElse(ItemStack.EMPTY)).toList();
                var input = CraftingInput.of(shaped.getWidth(), shaped.getHeight(), items);
                matches = shaped.matches(input, level);
                output = shaped.assemble(input, level.registryAccess());
            } else if (recipe instanceof ShapelessRecipe shapeless) {
                var placement = shapeless.placementInfo();
                if (placement.isImpossibleToPlace()) {
                    unavailable++;
                    continue;
                }
                var items = new ArrayList<>(placement.ingredients().stream().map(example).toList());
                while (items.size() % 3 != 0) items.add(ItemStack.EMPTY);
                var input = CraftingInput.of(3, items.size() / 3, items);
                matches = shapeless.matches(input, level);
                output = shapeless.assemble(input, level.registryAccess());
            } else if (recipe instanceof AbstractCookingRecipe cooking) {
                var stack = example.apply(cooking.input());
                if (stack.isEmpty()) {
                    unavailable++;
                    continue;
                }
                var input = new SingleRecipeInput(stack);
                matches = cooking.matches(input, level);
                output = cooking.assemble(input, level.registryAccess());
            } else {
                continue;
            }
            checked++;
            if (!matches || output.isEmpty()) failed.add(holder.id().identifier().toString());
        }
        helper.assertTrue(checked > 0 && failed.isEmpty(), "Broken standard recipes: " + failed);
        LoggerFactory.getLogger(getClass()).info("Executed {} standard recipe fixtures, {} had unavailable ingredients", checked, unavailable);
        helper.succeed();
    }

    @GameTest
    public void everyPackagedStructureTemplateLoads(GameTestHelper helper) {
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
        LoggerFactory.getLogger(getClass()).info("Loaded {} playable structure templates", ids.size());
        helper.succeed();
    }
}
