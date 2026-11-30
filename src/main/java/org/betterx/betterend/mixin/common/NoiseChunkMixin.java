package org.betterx.betterend.mixin.common;

import org.betterx.betterend.world.generator.TerrainGenerator;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.ScopedDensityBuffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Supplies BetterEnd density where vanilla constructs the terrain sample buffer. */
@Mixin(NoiseChunk.class)
public class NoiseChunkMixin {
    @WrapOperation(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/densityfunction/DensitySampler$Bound;sampleVolume(Lnet/minecraft/world/level/levelgen/densityfunction/DensityVolume;)Lnet/minecraft/world/level/levelgen/densityfunction/ScopedDensityBuffer;"
            )
    )
    private ScopedDensityBuffer be_fillBetterEndDensity(
            DensitySampler.Bound sampler,
            DensityVolume volume,
            Operation<ScopedDensityBuffer> original
    ) {
        final var terrainSettings = TerrainGenerator.ACTIVE_TERRAIN_SETTINGS;
        final NoiseSettings settings = terrainSettings.isBound() ? terrainSettings.get() : null;
        if (settings == null) {
            return original.call(sampler, volume);
        }

        ScopedDensityBuffer buffer = sampler.context().acquireBuffer(volume);
        TerrainGenerator.fillDensityVolume(buffer, volume, settings);
        return buffer;
    }
}
