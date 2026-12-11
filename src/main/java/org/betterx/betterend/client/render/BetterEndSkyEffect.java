package org.betterx.betterend.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import org.joml.Matrix4fc;

public class BetterEndSkyEffect implements CustomSkyboxRenderer {
    private final BetterEndSkyRenderer renderer = new BetterEndSkyRenderer();

    @Override
    public boolean renderSky(
            RenderPass renderPass,
            LevelRenderState levelRenderState,
            SkyRenderState skyRenderState,
            Matrix4fc modelViewMatrix
    ) {
        PoseStack poseStack = new PoseStack();
        poseStack.last().pose().set(modelViewMatrix);
        float time = (float) ((levelRenderState.gameTime % 360000L) * 0.000017453292F);
        renderer.renderSkyboxWithStars(renderPass, poseStack, time, () -> {});
        return true;
    }
}
