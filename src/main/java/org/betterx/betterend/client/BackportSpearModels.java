package org.betterx.betterend.client;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

public final class BackportSpearModels {
    private static final Set<String> SPEARS = Set.of("thallasium_spear", "terminite_spear", "aeternium_spear", "crystalite_spear", "end_stone_spear");

    private BackportSpearModels() {
    }

    public static void register() {
        if (FabricLoader.getInstance().isModLoaded("vanillabackport")) {
            ModelLoadingPlugin.register(context -> context.addModels(SPEARS.stream().map(BackportSpearModels::modelFile).toList()));
        }
    }

    private static ResourceLocation modelFile(String name) {
        return ResourceLocation.fromNamespaceAndPath("betterend", "item/" + name + "_in_hand");
    }

    public static BakedModel inHand(ModelManager manager, ItemStack stack, BakedModel inventoryModel) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!"betterend".equals(id.getNamespace()) || !SPEARS.contains(id.getPath())) return inventoryModel;
        String item = id.getPath();
        return ((FabricBakedModelManager) manager).getModel(modelFile(item));
    }
}
