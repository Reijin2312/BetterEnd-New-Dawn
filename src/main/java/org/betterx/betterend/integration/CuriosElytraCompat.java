package org.betterx.betterend.integration;

import org.betterx.betterend.interfaces.BetterEndElytra;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

public final class CuriosElytraCompat {
    public static final String SLOT = "betterend_elytra";
    private static volatile boolean enabled;

    private CuriosElytraCompat() {}

    public static void register() {
        enabled = true;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static ItemStack getWings(LivingEntity entity, boolean rendering) {
        if (!enabled) return ItemStack.EMPTY;
        return SlotAccess.getWings(entity, rendering);
    }

    private static final class SlotAccess {
        private static ItemStack getWings(LivingEntity entity, boolean rendering) {
            return CuriosApi.getCuriosInventory(entity)
                    .flatMap(inventory -> inventory.getStacksHandler(SLOT))
                    .filter(slot -> slot.getStacks().getSlots() > 0
                            && (!rendering || slot.getRenders().get(0)))
                    .map(slot -> slot.getStacks().getStackInSlot(0))
                    .filter(stack -> stack.getItem() instanceof BetterEndElytra)
                    .orElse(ItemStack.EMPTY);
        }
    }
}
