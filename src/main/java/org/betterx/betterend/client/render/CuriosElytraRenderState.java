package org.betterx.betterend.client.render;

import org.betterx.betterend.BetterEnd;
import org.betterx.betterend.integration.CuriosElytraCompat;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;

public final class CuriosElytraRenderState {
    private static final ContextKey<ItemStack> WINGS = new ContextKey<>(BetterEnd.C.mk("curios_elytra"));

    private CuriosElytraRenderState() {}

    public static void extract(Avatar avatar, HumanoidRenderState state) {
        if (!CuriosElytraCompat.isEnabled()) return;
        ItemStack wings = state.chestEquipment.has(DataComponents.GLIDER)
                ? ItemStack.EMPTY : CuriosElytraCompat.getWings(avatar, true);
        state.setRenderData(WINGS, wings.isEmpty() ? null : wings.copy());
    }

    public static ItemStack getWings(HumanoidRenderState state) {
        return state.getRenderDataOrDefault(WINGS, ItemStack.EMPTY);
    }
}
