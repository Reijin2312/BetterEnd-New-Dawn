package org.betterx.betterend.blocks.entities;

import org.betterx.betterend.blocks.basis.PedestalBlock;
import org.betterx.betterend.registry.EndBlockEntities;
import org.betterx.betterend.registry.EndItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.NotNull;

public class PedestalBlockEntity extends BlockEntity implements Container {
    private ItemStack activeItem = ItemStack.EMPTY;

    public PedestalBlockEntity(BlockPos blockPos, BlockState blockState) {
        this(EndBlockEntities.PEDESTAL, blockPos, blockState);
    }

    public PedestalBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return activeItem.isEmpty();
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return activeItem;
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        return removeItemNoUpdate(slot);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return isEmpty();
    }

    @Override
    public void clearContent() {
        activeItem = ItemStack.EMPTY;
        setChanged();
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        ItemStack stored = activeItem;
        clearContent();
        return stored;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        activeItem = stack.split(1);
        setChanged();
    }

    @Override
    public void setChanged() {
        if (level != null && !level.isClientSide()) {
            BlockState oldState = level.getBlockState(worldPosition);
            BlockState newState = oldState;
            if (newState.getBlock() instanceof PedestalBlock) {
                newState = newState.setValue(PedestalBlock.HAS_ITEM, !isEmpty());
                newState = newState.setValue(
                        PedestalBlock.HAS_LIGHT,
                        activeItem.getItem() == EndItems.ETERNAL_CRYSTAL
                );
            }
            level.setBlockAndUpdate(worldPosition, newState);
            level.blockEntityChanged(worldPosition);
            // A state update can be coalesced with another pedestal change in the same tick.
            // Explicitly send the block entity tag so clients also receive an empty inventory.
            level.sendBlockUpdated(worldPosition, oldState, newState, Block.UPDATE_CLIENTS);
        }
        super.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        activeItem = ItemStack.parseOptional(provider, tag.getCompound("active_item"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        if (activeItem != ItemStack.EMPTY) {
            tag.put("active_item", activeItem.save(provider, new CompoundTag()));
        }
        super.saveAdditional(tag, provider);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        CompoundTag tag = this.saveWithoutMetadata(provider);
        // NeoForge ignores a block entity packet whose outer tag is empty.
        if (activeItem.isEmpty()) {
            tag.put("active_item", activeItem.saveOptional(provider));
        }
        return tag;
    }

    public void setClientItem(ItemStack stack) {
        if (level != null && level.isClientSide()) {
            activeItem = stack.copy();
        }
    }
}
