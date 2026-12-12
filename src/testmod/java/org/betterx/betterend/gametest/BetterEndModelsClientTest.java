package org.betterx.betterend.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.renderer.item.MissingItemModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RenderShape;
import org.betterx.betterend.registry.EndBlocks;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;

public final class BetterEndModelsClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext test) {
        test.runOnClient(client -> {
            var models = client.getModelManager();
            var blockModels = models.getBlockStateModelSet();
            var mossStates = EndBlocks.CAVE_MOSS.getStateDefinition().getPossibleStates();
            if (mossStates.size() != 3 || mossStates.stream().map(blockModels::get).distinct().count() != 3) {
                throw new AssertionError("Cave Moss must bake a distinct model for bottom, top and middle");
            }
            var missing = new ArrayList<String>();
            int itemCount = 0;
            int blockCount = 0;
            int stateCount = 0;

            for (var item : BuiltInRegistries.ITEM) {
                var id = BuiltInRegistries.ITEM.getKey(item);
                if (!id.getNamespace().equals("betterend")) continue;
                itemCount++;
                var modelId = new ItemStack(item).get(DataComponents.ITEM_MODEL);
                if (modelId == null || models.getItemModel(modelId) instanceof MissingItemModel) {
                    missing.add("item " + id);
                }
            }
            for (var block : BuiltInRegistries.BLOCK) {
                var id = BuiltInRegistries.BLOCK.getKey(block);
                if (!id.getNamespace().equals("betterend")) continue;
                int missingStates = 0;
                for (var state : block.getStateDefinition().getPossibleStates()) {
                    if (state.getRenderShape() != RenderShape.MODEL) continue;
                    stateCount++;
                    if (blockModels.get(state) == blockModels.missingModel()) missingStates++;
                }
                if (missingStates > 0) missing.add("block " + id + " (" + missingStates + " states)");
                blockCount++;
            }
            if (itemCount == 0 || blockCount == 0 || stateCount == 0) {
                throw new AssertionError("Expected registered items and visible block states");
            }
            if (!missing.isEmpty()) {
                missing.sort(String::compareTo);
                throw new AssertionError("Missing baked BetterEnd models (" + missing.size() + "): " + missing);
            }
            LoggerFactory.getLogger(getClass()).info("Baked models loaded for {} items and {} visible states across {} blocks",
                    itemCount, stateCount, blockCount);
        });
    }
}
