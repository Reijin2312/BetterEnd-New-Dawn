package org.betterx.betterend.integration;

import org.betterx.betterend.BetterEnd;
import org.betterx.betterend.interfaces.BetterEndElytra;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import top.theillusivec4.curios.api.CuriosApi;

public final class CuriosElytraCompat {
    public static final String SLOT = "betterend_elytra";
    private static final AttributeModifier GLIDING = new AttributeModifier(
            BetterEnd.C.mk("curios_elytra_flight"), 1.0, AttributeModifier.Operation.ADD_VALUE);
    private static volatile boolean enabled;

    private CuriosElytraCompat() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CuriosElytraCompat::tick);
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

    private static void tick(PlayerTickEvent.Post event) {
        var player = event.getEntity();
        if (!(player.level() instanceof ServerLevel level)) return;

        ItemStack wings = getWings(player, false);
        boolean usable = LivingEntity.canGlideUsing(wings, EquipmentSlot.CHEST);
        var gliding = player.getAttribute(NeoForgeMod.GLIDING_FLIGHT);
        if (gliding != null && gliding.hasModifier(GLIDING.id()) != usable) {
            if (usable) gliding.addTransientModifier(GLIDING);
            else gliding.removeModifier(GLIDING.id());
        }

        int ticks = player.getFallFlyingTicks();
        if (!usable || !player.isFallFlying() || ticks == 0 || ticks % 20 != 0) return;
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            if (LivingEntity.canGlideUsing(player.getItemBySlot(slot), slot)) return;
        }
        wings.hurtAndBreak(1, level, player, broken -> {});
    }
}
