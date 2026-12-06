package org.betterx.betterend.integration;

import org.betterx.betterend.item.material.EndToolMaterial;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.betterend.registry.EndItems;

import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import vectorwing.farmersdelight.common.block.CabinetBlock;
import vectorwing.farmersdelight.common.item.KnifeItem;
import vectorwing.farmersdelight.common.registry.ModItems;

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
        EndItems.registerEndTool(EndItems.prepareItemPath("thallasium_knife"), knife("thallasium_knife", EndToolMaterial.THALLASIUM.toolMaterial(), false));
        EndItems.registerEndTool(EndItems.prepareItemPath("terminite_knife"), knife("terminite_knife", EndToolMaterial.TERMINITE.toolMaterial(), false));
        EndItems.registerEndTool(EndItems.prepareItemPath("aeternium_knife"), knife("aeternium_knife", EndToolMaterial.AETERNIUM.toolMaterial(), true));
    }

    private static KnifeItem knife(String name, ToolMaterial tier, boolean fireResistant) {
        var id = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("betterend", name));
        var properties = ModItems.knifeItem(tier).setId(id);
        if (fireResistant) properties.fireResistant();
        return new KnifeItem(properties);
    }
}
