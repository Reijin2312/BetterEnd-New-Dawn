package org.betterx.betterend.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

@EventBusSubscriber(modid = "betterend", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BackportSpearModels {
    private static final Set<String> SPEARS = Set.of("thallasium_spear", "terminite_spear", "aeternium_spear", "crystalite_spear", "end_stone_spear");

    private BackportSpearModels() {
    }

    @SubscribeEvent
    public static void register(ModelEvent.RegisterAdditional event) {
        if (ModList.get().isLoaded("vanillabackport")) SPEARS.forEach(name -> event.register(bakedId(name)));
    }

    private static ModelResourceLocation bakedId(String name) {
        return ModelResourceLocation.standalone(modelFile(name));
    }

    private static ResourceLocation modelFile(String name) {
        return ResourceLocation.fromNamespaceAndPath("betterend", "item/" + name + "_in_hand");
    }

    public static BakedModel inHand(ModelManager manager, ItemStack stack, BakedModel inventoryModel) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!"betterend".equals(id.getNamespace()) || !SPEARS.contains(id.getPath())) return inventoryModel;
        String item = id.getPath();
        return manager.getModel(bakedId(item));
    }
}
