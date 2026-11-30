package org.betterx.betterend.registry;

// import org.betterx.betterend.client.render.FlowerPotItemRenderer;
import org.betterx.betterend.client.render.PedestalItemRenderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.betterx.bclib.registry.BaseBlockEntityRenders;

@Environment(EnvType.CLIENT)
public class EndBlockEntityRenders {
    public static void register() {
        BaseBlockEntityRenders.registerBlockEntityRenderer(EndBlockEntities.PEDESTAL, PedestalItemRenderer::new);
        BaseBlockEntityRenders.registerBlockEntityRenderer(EndBlockEntities.ETERNAL_PEDESTAL, PedestalItemRenderer::new);
        BaseBlockEntityRenders.registerBlockEntityRenderer(EndBlockEntities.INFUSION_PEDESTAL, PedestalItemRenderer::new);
        // Disabled together with the experimental block-entity flower-pot pipeline.
        // BaseBlockEntityRenders.registerBlockEntityRenderer(EndBlockEntities.FLOWER_POT, FlowerPotItemRenderer::new);
    }
}
