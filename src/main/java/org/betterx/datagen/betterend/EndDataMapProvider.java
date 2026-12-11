package org.betterx.datagen.betterend;

import org.betterx.bclib.behaviours.interfaces.BehaviourCompostable;
import org.betterx.betterend.BetterEnd;
import org.betterx.betterend.registry.EndItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

public class EndDataMapProvider extends DataMapProvider {
    public EndDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        var compostables = builder(NeoForgeDataMaps.COMPOSTABLES);
        Map<ResourceLocation, Float> entries = new TreeMap<>();

        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (!BetterEnd.MOD_ID.equals(id.getNamespace())) {
                continue;
            }
            if (block instanceof BehaviourCompostable compostable) {
                Item item = block.asItem();
                if (item != Items.AIR) {
                    ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
                    float chance = compostable.compostingChance();
                    entries.put(itemId, chance);
                }
            }
        }

        for (Item item : EndItems.getModItems()) {
            FoodProperties food = item.components().get(DataComponents.FOOD);
            if (food != null) {
                ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
                float chance = EndItems.getFoodCompostChance(food);
                if (chance > 0) {
                    entries.put(itemId, chance);
                }
            }
        }

        entries.forEach((itemId, chance) ->
                compostables.add(itemId, new Compostable(chance), false));
    }
}
