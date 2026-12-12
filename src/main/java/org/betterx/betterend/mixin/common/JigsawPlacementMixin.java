package org.betterx.betterend.mixin.common;

import org.betterx.betterend.BetterEnd;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;

import net.minecraft.core.Holder;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(JigsawPlacement.class)
public abstract class JigsawPlacementMixin {
    @WrapOperation(
            method = "addPieces",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/ChunkGenerator;getFirstFreeHeight(IILnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/world/level/LevelHeightAccessor;Lnet/minecraft/world/level/levelgen/RandomState;)I")
    )
    private static int be_sampleStartingTerrain(
            ChunkGenerator generator, int x, int z, Heightmap.Types heightmap,
            LevelHeightAccessor level, RandomState random, Operation<Integer> original,
            @Share("voidStart") LocalBooleanRef voidStart
    ) {
        int surface = original.call(generator, x, z, heightmap, level, random);
        voidStart.set(surface <= level.getMinBuildHeight());
        return surface;
    }

    @ModifyReturnValue(method = "addPieces", at = @At("RETURN"))
    private static Optional<Structure.GenerationStub> be_skipGroundedStructuresOverVoid(
            Optional<Structure.GenerationStub> original, Structure.GenerationContext context,
            Holder<StructureTemplatePool> startPool, @Share("voidStart") LocalBooleanRef voidStart
    ) {
        // Absolute-height pools, including floating houses, never sample the surface.
        if (voidStart.get() && startPool.unwrapKey()
                .filter(key -> key.location().getNamespace().equals(BetterEnd.MOD_ID)).isPresent()) {
            return Optional.empty();
        }
        return original;
    }
}
