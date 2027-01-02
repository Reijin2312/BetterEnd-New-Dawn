package org.betterx.betterend.mixin.common;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.betterx.betterend.integration.CuriosElytraCompat;

import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class CuriosGlidingMixin {
    @WrapOperation(method = {"canGlide", "updateFallFlying"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack betterend$readFlightWings(LivingEntity entity, EquipmentSlot slot, Operation<ItemStack> original) {
        ItemStack equipped = original.call(entity, slot);
        if (slot != EquipmentSlot.CHEST || LivingEntity.canGlideUsing(equipped, slot)) return equipped;
        ItemStack wings = CuriosElytraCompat.getWings(entity, false);
        return wings.isEmpty() ? equipped : wings;
    }

    @WrapOperation(method = "updateFallFlying", at = @At(value = "INVOKE",
            target = "Ljava/util/stream/Stream;filter(Ljava/util/function/Predicate;)Ljava/util/stream/Stream;"))
    private Stream<EquipmentSlot> betterend$includeCurioWings(
            Stream<EquipmentSlot> slots, Predicate<EquipmentSlot> nativeGlider, Operation<Stream<EquipmentSlot>> original
    ) {
        LivingEntity entity = (LivingEntity) (Object) this;
        boolean curioGlider = LivingEntity.canGlideUsing(CuriosElytraCompat.getWings(entity, false), EquipmentSlot.CHEST);
        return curioGlider ? original.call(slots, nativeGlider.or(slot -> slot == EquipmentSlot.CHEST))
                : original.call(slots, nativeGlider);
    }
}
