package org.betterx.betterend.mixin.client;

import org.betterx.betterend.client.BackportSpearModels;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemRenderer.class)
public abstract class BackportSpearItemRendererMixin {
    @Shadow public abstract ItemModelShaper getItemModelShaper();

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
    private BakedModel newDawn$selectSpearModel(BakedModel model, ItemStack stack, ItemDisplayContext context,
                                               boolean leftHand, PoseStack pose, MultiBufferSource buffers,
                                               int light, int overlay, BakedModel modelArgument) {
        return switch (context) {
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND ->
                    BackportSpearModels.inHand(getItemModelShaper().getModelManager(), stack, model);
            default -> model;
        };
    }
}
