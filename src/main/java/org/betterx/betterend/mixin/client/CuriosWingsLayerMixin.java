package org.betterx.betterend.mixin.client;

import org.betterx.betterend.client.render.CuriosElytraRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(WingsLayer.class)
public abstract class CuriosWingsLayerMixin {
    @ModifyVariable(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
            at = @At("STORE"), ordinal = 0)
    private ItemStack betterend$renderCurioWings(
            ItemStack equipped, PoseStack pose, SubmitNodeCollector collector, int light,
            HumanoidRenderState state, float yRot, float xRot
    ) {
        ItemStack wings = CuriosElytraRenderState.getWings(state);
        return wings.isEmpty() ? equipped : wings;
    }
}
