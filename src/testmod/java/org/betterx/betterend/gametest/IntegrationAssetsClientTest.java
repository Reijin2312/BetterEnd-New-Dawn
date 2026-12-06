package org.betterx.betterend.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.renderer.item.MissingItemModel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.slf4j.LoggerFactory;

public final class IntegrationAssetsClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext test) {
        try (var world = test.worldBuilder().setUseConsistentSettings(true).create()) {
            test.waitFor(client -> client.player != null && client.level != null);
            checkAssets(test);
        }
    }

    private void checkAssets(ClientGameTestContext test) {
        test.runOnClient(client -> {
            var models = client.getModelManager();
            var blockModels = models.getBlockStateModelSet();
            var blocks = client.getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
            var items = client.getAtlasManager().getAtlasOrThrow(AtlasIds.ITEMS);
            int cabinets = 0;
            int knives = 0;
            int cabinetStates = 0;
            for (var item : BuiltInRegistries.ITEM) {
                var id = BuiltInRegistries.ITEM.getKey(item);
                if (!id.getNamespace().equals("betterend")) continue;
                var path = id.getPath();
                if (!path.endsWith("_cabinet") && !path.endsWith("_knife")) continue;

                var modelId = new ItemStack(item).get(DataComponents.ITEM_MODEL);
                if (modelId == null || models.getItemModel(modelId) instanceof MissingItemModel) {
                    throw new AssertionError("Missing baked model for " + id);
                }
                if (path.endsWith("_knife")) {
                    requireSprite(items, id.withPath("item/" + path));
                    knives++;
                    continue;
                }
                requireSprite(blocks, id.withPath("block/" + path + "_front"));
                requireSprite(blocks, id.withPath("block/" + path + "_front_open"));
                var cabinet = BuiltInRegistries.BLOCK.getOptional(id).orElseThrow();
                for (var state : cabinet.getStateDefinition().getPossibleStates()) {
                    if (blockModels.get(state) == blockModels.missingModel()) {
                        throw new AssertionError("Missing baked cabinet state " + state);
                    }
                    cabinetStates++;
                }
                cabinets++;
            }
            if (cabinets != 10 || knives != 3 || cabinetStates == 0) {
                throw new AssertionError("Expected 10 cabinets and 3 knives, got " + cabinets + " and " + knives);
            }
            LoggerFactory.getLogger(getClass()).info("INTEGRATION ASSETS PASSED: {} cabinets, {} cabinet states, {} knives",
                    cabinets, cabinetStates, knives);
        });
    }

    private static void requireSprite(TextureAtlas atlas, Identifier sprite) {
        if (!atlas.getSprite(sprite).contents().name().equals(sprite)) {
            throw new AssertionError("Missing stitched texture " + sprite);
        }
    }
}
