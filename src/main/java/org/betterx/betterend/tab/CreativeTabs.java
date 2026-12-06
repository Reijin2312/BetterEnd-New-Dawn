package org.betterx.betterend.tab;

import org.betterx.bclib.config.WoodenContent;
import net.minecraft.world.item.BlockItem;
import org.betterx.bclib.behaviours.interfaces.BehaviourPlantLike;
import org.betterx.betterend.BetterEnd;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.betterend.registry.EndItems;

public class CreativeTabs {

    public static void register() {
        org.betterx.wover.tabs.api.CreativeTabs
                .start(BetterEnd.C)
                .createTab("nature")
                .setPredicate(item -> BehaviourPlantLike.TAB_PREDICATE.contains(item)
                        || item == EndItems.END_LILY_LEAF
                        || item == EndItems.END_LILY_LEAF_DRIED
                )
                .setIcon(EndBlocks.TENANEA_FLOWERS)
                .buildAndAdd()
                .createBlockOnlyTab(EndBlocks.END_MYCELIUM)
                .setPredicate(item -> item instanceof BlockItem && WoodenContent.visibleInCreative(item))
                .buildAndAdd()
                .createItemOnlyTab(EndItems.ETERNAL_CRYSTAL)
                .buildAndAdd()
                .processRegistries()
                .registerAllTabs();
    }
}
