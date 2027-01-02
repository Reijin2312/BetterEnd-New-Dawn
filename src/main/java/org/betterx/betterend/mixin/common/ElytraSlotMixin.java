package org.betterx.betterend.mixin.common;

import com.illusivesoulworks.elytraslot.common.IElytraProvider;
import org.betterx.betterend.integration.ElytraSlotProvider;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Pseudo
@Mixin(targets = "com.illusivesoulworks.elytraslot.ElytraSlotCommonMod", remap = false)
public abstract class ElytraSlotMixin {
    @Shadow
    @Final
    private static List<IElytraProvider> PROVIDERS;

    @Inject(method = "init", at = @At("TAIL"))
    private static void betterend$registerElytras(CallbackInfo info) {
        PROVIDERS.add(new ElytraSlotProvider());
    }
}
