package org.betterx.betterend.integration;

import com.illusivesoulworks.elytraslot.client.ElytraRenderResult;
import com.illusivesoulworks.elytraslot.common.IElytraProvider;
import org.betterx.betterend.interfaces.BetterEndElytra;

import net.minecraft.world.item.ItemStack;

/**
 * Supplies the wings to Elytra Slot. BetterEnd's armor modifiers apply only in the chest slot.
 */
public final class ElytraSlotProvider implements IElytraProvider {
    @Override
    public boolean matches(ItemStack stack) {
        return stack.getItem() instanceof BetterEndElytra;
    }

    @Override
    public ElytraRenderResult getRender(ItemStack stack) {
        BetterEndElytra elytra = (BetterEndElytra) stack.getItem();
        return new ElytraRenderResult(COLOR, elytra.getModelTexture(), stack.hasFoil(), stack, false);
    }
}
