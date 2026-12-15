package org.betterx.betterend.integration;

import org.betterx.betterend.BetterEnd;
import org.betterx.betterend.item.material.EndToolMaterial;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.betterend.registry.EndItems;

import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import vectorwing.farmersdelight.common.block.CabinetBlock;
import vectorwing.farmersdelight.common.item.KnifeItem;

import java.util.ArrayList;
import java.util.List;

public final class FarmersDelightCompat {
    private static final Identifier CABINET_TYPE = Identifier.fromNamespaceAndPath("farmersdelight", "cabinet");
    private static final List<Block> CABINETS = new ArrayList<>();
    private static final List<String> WOODS = List.of("dragon_tree", "end_lotus", "helix_tree", "jellyshroom", "lacugrove", "lucernia", "mossy_glowshroom", "pythadendron", "tenanea", "umbrella_tree");

    private FarmersDelightCompat() {
    }

    public static void registerCabinets() {
        for (String wood : WOODS) {
            String name = wood + "_cabinet";
            String path = EndBlocks.prepareBlockPath(name);
            Block cabinet = new CabinetBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD));
            CABINETS.add(EndBlocks.registerBlock(path, cabinet));
        }
    }

    public static void addCabinetsToBlockEntityType(BlockEntityTypeAddBlocksEvent event) {
        event.modify(ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, CABINET_TYPE), CABINETS.toArray(Block[]::new));
    }

    public static void registerKnives() {
        registerKnife("thallasium_knife", EndToolMaterial.THALLASIUM.toolMaterial(), false);
        registerKnife("terminite_knife", EndToolMaterial.TERMINITE.toolMaterial(), false);
        registerKnife("aeternium_knife", EndToolMaterial.AETERNIUM.toolMaterial(), true);
    }

    private static void registerKnife(String name, ToolMaterial tier, boolean fireResistant) {
        var item = knife(name, tier, fireResistant);
        EndItems.getItemRegistry().registerAsTool(name, item);
    }

    private static KnifeItem knife(String name, ToolMaterial tier, boolean fireResistant) {
        var id = ResourceKey.create(Registries.ITEM, BetterEnd.C.mk(name));
        var properties = new Item.Properties().setId(id);
        if (fireResistant) properties.fireResistant();
        return new KnifeItem(tier, properties);
    }
}
