package org.betterx.betterend.registry;

// import org.betterx.betterend.client.render.FlowerPotItemRenderer;
import org.betterx.betterend.client.render.PedestalItemRenderer;

import org.betterx.bclib.registry.BaseBlockEntityRenders;
import net.neoforged.neoforge.registries.RegisterEvent;

public class EndBlockEntityRenders {
    public static void registerRenderers(RegisterEvent event) {
        BaseBlockEntityRenders.registerBlockEntityRenderer(event, EndBlockEntities.PEDESTAL, PedestalItemRenderer::new);
        BaseBlockEntityRenders.registerBlockEntityRenderer(event, EndBlockEntities.ETERNAL_PEDESTAL, PedestalItemRenderer::new);
        BaseBlockEntityRenders.registerBlockEntityRenderer(event, EndBlockEntities.INFUSION_PEDESTAL, PedestalItemRenderer::new);
        // Disabled together with the experimental block-entity flower-pot pipeline.
        // BaseBlockEntityRenders.registerBlockEntityRenderer(event, EndBlockEntities.FLOWER_POT, FlowerPotItemRenderer::new);
    }
}
