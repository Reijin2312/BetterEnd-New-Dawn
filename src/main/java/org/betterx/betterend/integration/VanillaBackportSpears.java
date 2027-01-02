package org.betterx.betterend.integration;

import com.blackgear.vanillabackport.common.level.items.spear.SpearItem;
import org.betterx.betterend.item.material.EndToolMaterial;
import org.betterx.betterend.registry.EndItems;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;

public final class VanillaBackportSpears {
    private VanillaBackportSpears() {
    }

    public static void register() {
        EndItems.registerEndTool("crystalite_spear", new SpearItem(EndToolMaterial.CRYSTALITE,
                0.9F, 1.0F, 0.55F, 2.5F, 10.0F, 6.25F, 5.1F, 10.5F, 4.6F, new Item.Properties()));
        EndItems.registerEndTool("end_stone_spear", new SpearItem(Tiers.STONE,
                0.75F, 0.82F, 0.7F, 4.5F, 10.0F, 9.0F, 5.1F, 13.75F, 4.6F, new Item.Properties()));
        EndItems.registerEndTool("thallasium_spear", new SpearItem(EndToolMaterial.THALLASIUM,
                0.95F, 0.95F, 0.6F, 2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F, new Item.Properties()));
        EndItems.registerEndItem("thallasium_spear_tip", new Item(new Item.Properties()));
        EndItems.registerEndTool("terminite_spear", new SpearItem(EndToolMaterial.TERMINITE,
                1.05F, 1.075F, 0.5F, 3.0F, 10.0F, 6.5F, 5.1F, 10.0F, 4.6F, new Item.Properties()));
        EndItems.registerEndItem("terminite_spear_tip", new Item(new Item.Properties()));
        EndItems.registerEndTool("aeternium_spear", new SpearItem(EndToolMaterial.AETERNIUM,
                1.15F, 1.2F, 0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F, new Item.Properties().fireResistant()));
        EndItems.registerEndItem("aeternium_spear_tip", new Item(new Item.Properties().fireResistant()));
    }
}
