package org.betterx.betterend.integration;

import org.betterx.betterend.item.material.EndToolMaterial;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.betterend.registry.EndItems;

import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import vectorwing.farmersdelight.common.block.CabinetBlock;
import vectorwing.farmersdelight.common.item.KnifeItem;

import java.util.ArrayList;
import java.util.List;

public final class FarmersDelightCompat {
    private static final ResourceLocation CABINET_TYPE = ResourceLocation.fromNamespaceAndPath("farmersdelight", "cabinet");
    private static final List<Block> CABINETS = new ArrayList<>();
    private static final List<String> WOODS = List.of("dragon_tree", "end_lotus", "helix_tree", "jellyshroom", "lacugrove", "lucernia", "mossy_glowshroom", "pythadendron", "tenanea", "umbrella_tree");

    private FarmersDelightCompat() {
    }

    public static void registerCabinets() {
        for (String wood : WOODS) {
            String name = wood + "_cabinet";
            Block cabinet = new CabinetBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD));
            CABINETS.add(EndBlocks.registerBlock(name, cabinet));
        }
        BuiltInRegistries.BLOCK_ENTITY_TYPE.getOptional(CABINET_TYPE).ifPresentOrElse(
                FarmersDelightCompat::addCabinetsToBlockEntityType,
                () -> RegistryEntryAddedCallback.event(BuiltInRegistries.BLOCK_ENTITY_TYPE).register((rawId, id, type) -> {
                    if (CABINET_TYPE.equals(id)) addCabinetsToBlockEntityType(type);
                })
        );
    }

    private static void addCabinetsToBlockEntityType(BlockEntityType<?> type) {
        CABINETS.forEach(((FabricBlockEntityType) type)::addSupportedBlock);
    }

    public static void registerKnives() {
        EndItems.registerEndTool("thallasium_knife", knife(EndToolMaterial.THALLASIUM, false));
        EndItems.registerEndTool("terminite_knife", knife(EndToolMaterial.TERMINITE, false));
        EndItems.registerEndTool("aeternium_knife", knife(EndToolMaterial.AETERNIUM, true));
    }

    private static KnifeItem knife(Tier tier, boolean fireResistant) {
        var properties = new Item.Properties().attributes(DiggerItem.createAttributes(tier, 0.5F, -2.0F));
        if (fireResistant) properties.fireResistant();
        return new KnifeItem(tier, properties);
    }
}
