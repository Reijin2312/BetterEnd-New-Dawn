package org.betterx.betterend.blocks;

import org.betterx.betterend.blocks.basis.EndTerrainBlock;
import org.betterx.betterend.registry.EndBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

public class PallidiumBlock extends EndTerrainBlock {
    private final Block nextLevel;

    public PallidiumBlock(String thickness, Block nextLevel) {
        super(MapColor.COLOR_LIGHT_GRAY);
        this.nextLevel = nextLevel;
    }

    public boolean canBePotted() {
        return this == EndBlocks.PALLIDIUM_FULL;
    }

    @Override
    public Block getBaseBlock() {
        return EndBlocks.UMBRALITH.stone;
    }


    @Override
    public ItemInteractionResult useItemOn(
            ItemStack itemStack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        if (nextLevel == null || !itemStack.is(Items.BONE_MEAL)) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!level.setBlockAndUpdate(pos, nextLevel.defaultBlockState())) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (!player.isCreative()) {
            itemStack.shrink(1);
        }
        level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, 0);
        return ItemInteractionResult.sidedSuccess(false);
    }
}
