package org.betterx.betterend.gametest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RenderShape;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;

public final class BetterEndModelsClientTest {
    public void runTest(ClientTestContext test) {
        test.runOnClient(client -> {
            var models = client.getModelManager();
            var blockModels = models.getBlockModelShaper();
            var missing = new ArrayList<String>();
            int itemCount = 0;
            int blockCount = 0;
            int stateCount = 0;

            for (var item : BuiltInRegistries.ITEM) {
                var id = BuiltInRegistries.ITEM.getKey(item);
                if (!id.getNamespace().equals("betterend")) continue;
                itemCount++;
                if (client.getItemRenderer().getModel(new ItemStack(item), null, null, 0) == models.getMissingModel()) {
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
                    if (blockModels.getBlockModel(state) == models.getMissingModel()) missingStates++;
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
