package org.betterx.betterend.integration;

import com.blackgear.vanillabackport.common.level.items.spear.SpearItem;
import org.betterx.betterend.item.material.EndToolMaterial;
import org.betterx.betterend.registry.EndItems;

import net.minecraft.world.item.Item;

public final class VanillaBackportSpears {
    private VanillaBackportSpears() {
    }

    public static void register() {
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
