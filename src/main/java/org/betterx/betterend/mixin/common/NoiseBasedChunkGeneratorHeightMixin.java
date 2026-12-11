package org.betterx.betterend.mixin.common;

import org.betterx.betterend.interfaces.BETargetChecker;
import org.betterx.betterend.world.generator.TerrainGenerator;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.minecraft.core.Holder;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorHeightMixin {
    @Shadow
    @Final
    private Holder<NoiseGeneratorSettings> settings;

    @WrapMethod(method = "createNoiseChunk")
    private NoiseChunk be_scopeTerrainSampling(
            RandomState random,
            DensityVolume volume,
            ContextMap context,
            Operation<NoiseChunk> original
    ) {
        final NoiseSettings terrainSettings = be_isEndTarget() ? settings.value().noiseSettings() : null;
        return ScopedValue.where(TerrainGenerator.ACTIVE_TERRAIN_SETTINGS, terrainSettings)
                          .call(() -> original.call(random, volume, context));
    }

    @Inject(
            method = "getBaseColumn(IILnet/minecraft/world/level/LevelHeightAccessor;Lnet/minecraft/world/level/levelgen/RandomState;)Lnet/minecraft/world/level/levelgen/NoiseColumn;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void be_getBaseColumn(
            int x,
            int z,
            LevelHeightAccessor level,
            RandomState random,
            CallbackInfoReturnable<NoiseColumn> cir
    ) {
        if (!be_isEndTarget()) return;
        final int surfaceY = be_islandSurfaceY(x, z);
        final int minY = level.getMinY();
        final int height = level.getHeight();
        final NoiseColumn column = new NoiseColumn(minY, height);
        // Vanilla derives first-free height from the top solid block of this column.
        final int firstFreeY = Math.min(surfaceY, minY + height);
        for (int y = minY; y < firstFreeY; y++) {
            column.setSolid(y);
        }
        cir.setReturnValue(column);
    }

    @Unique
    private boolean be_isEndTarget() {
        return settings.isBound() && BETargetChecker.class.cast(settings.value()).be_isTarget();
    }

    @Unique
    private int be_islandSurfaceY(int x, int z) {
        final NoiseSettings noise = settings.value().noiseSettings();
        return TerrainGenerator.getSurfaceHeight(
                x,
                z,
                4,
                8,
                noise.height(),
                noise.minY()
        );
    }
}
