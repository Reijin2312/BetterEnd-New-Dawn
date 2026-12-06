package org.betterx.betterend.blocks;

import org.betterx.bclib.blocks.BaseBlock;
import org.betterx.bclib.client.render.BCLRenderLayer;
import org.betterx.bclib.interfaces.BlockColorProvider;
import org.betterx.bclib.interfaces.CustomColorProvider;
import org.betterx.bclib.interfaces.ItemColorProvider;
import org.betterx.bclib.interfaces.RenderLayerProvider;
import org.betterx.bclib.util.BlocksHelper;
import org.betterx.betterend.particle.InfusionParticleType;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.betterend.registry.EndItems;
import org.betterx.ui.ColorUtil;
import org.betterx.wover.block.api.BlockProperties;
import org.betterx.wover.block.api.BlockProperties.TripleShape;
import org.betterx.wover.loot.api.LootLookupProvider;

import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.util.RandomSource;

import net.minecraft.world.level.block.state.BlockBehaviour;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RespawnObeliskBlock extends BaseBlock.Stone implements CustomColorProvider, RenderLayerProvider {
    private static final VoxelShape VOXEL_SHAPE_BOTTOM = Block.box(1, 0, 1, 15, 16, 15);
    private static final VoxelShape VOXEL_SHAPE_MIDDLE_TOP = Block.box(2, 0, 2, 14, 16, 14);

    public static final EnumProperty<TripleShape> SHAPE = BlockProperties.TRIPLE_SHAPE;

    public RespawnObeliskBlock() {
        super(BlockBehaviour.Properties.ofLegacyCopy(Blocks.END_STONE).lightLevel((state) -> {
            return (state.getValue(SHAPE) == TripleShape.BOTTOM) ? 0 : 15;
        }));
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
        return (state.getValue(SHAPE) == TripleShape.BOTTOM) ? VOXEL_SHAPE_BOTTOM : VOXEL_SHAPE_MIDDLE_TOP;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> stateManager) {
        stateManager.add(SHAPE);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level world = context.getLevel();
        for (int i = 1; i <= 2; i++) {
            BlockPos part = pos.above(i);
            if (world.isOutsideBuildHeight(part) || !world.getBlockState(part).canBeReplaced()) {
                return null;
            }
        }
        return defaultBlockState().setValue(SHAPE, TripleShape.BOTTOM);
    }

    @Override
    public void setPlacedBy(
            Level world,
            BlockPos pos,
            BlockState state,
            @Nullable LivingEntity placer,
            ItemStack itemStack
    ) {
        // Install both upper parts before any neighboring block can validate the column.
        int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
        world.setBlock(pos.above(), state.setValue(SHAPE, TripleShape.MIDDLE), flags);
        world.setBlock(pos.above(2), state.setValue(SHAPE, TripleShape.TOP), flags);
        for (int i = 0; i <= 2; i++) {
            world.updateNeighborsAt(pos.above(i), this);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState updateShape(
            BlockState state,
            LevelReader world,
            ScheduledTickAccess scheduledTickAccess,
            BlockPos pos,
            Direction facing,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        TripleShape shape = state.getValue(SHAPE);
        TripleShape expected = switch (facing) {
            case UP -> switch (shape) {
                case BOTTOM -> TripleShape.MIDDLE;
                case MIDDLE -> TripleShape.TOP;
                case TOP -> null;
            };
            case DOWN -> switch (shape) {
                case TOP -> TripleShape.MIDDLE;
                case MIDDLE -> TripleShape.BOTTOM;
                case BOTTOM -> null;
            };
            default -> null;
        };
        if (expected != null && (!neighborState.is(this) || neighborState.getValue(SHAPE) != expected)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, world, scheduledTickAccess, pos, facing, neighborPos, neighborState, random);
    }

    @Override
    public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        if (player.isCreative()) {
            TripleShape shape = state.getValue(SHAPE);
            if (shape == TripleShape.MIDDLE) {
                BlocksHelper.setWithUpdate(world, pos.below(), Blocks.AIR);
            } else if (shape == TripleShape.TOP) {
                BlocksHelper.setWithUpdate(world, pos.below(2), Blocks.AIR);
            }
        }
        return super.playerWillDestroy(world, pos, state, player);
    }

    @Override
    protected void affectNeighborsAfterRemoval(
            BlockState state,
            ServerLevel world,
            BlockPos pos,
            boolean movedByPiston
    ) {
        clearRespawnPoints(world, getBottomPos(pos, state.getValue(SHAPE)));
        super.affectNeighborsAfterRemoval(state, world, pos, movedByPiston);
    }

    private static BlockPos getBottomPos(BlockPos pos, TripleShape shape) {
        return switch (shape) {
            case BOTTOM -> pos;
            case MIDDLE -> pos.below();
            case TOP -> pos.below(2);
        };
    }

    private static boolean belongsToObelisk(BlockPos respawnPos, BlockPos bottomPos) {
        return respawnPos.getX() == bottomPos.getX()
                && respawnPos.getZ() == bottomPos.getZ()
                && respawnPos.getY() >= bottomPos.getY()
                && respawnPos.getY() <= bottomPos.getY() + 2;
    }

    private static void clearRespawnPoints(ServerLevel world, BlockPos bottomPos) {
        for (ServerPlayer player : world.getServer().getPlayerList().getPlayers()) {
            ServerPlayer.RespawnConfig respawn = player.getRespawnConfig();
            if (respawn != null
                    && respawn.respawnData().dimension().equals(world.dimension())
                    && belongsToObelisk(respawn.respawnData().pos(), bottomPos)) {
                player.setRespawnPosition(null, false);
            }
        }
    }

    @Override
    public LootTable.Builder registerBlockLoot(
            @NotNull Identifier location,
            @NotNull LootLookupProvider provider,
            @NotNull ResourceKey<LootTable> tableKey
    ) {
        return LootTable
                .lootTable()
                .withPool(LootPool
                        .lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .when(MatchBlock.blockMatches(
                                provider.getProvider().lookupOrThrow(Registries.BLOCK),
                                this,
                                StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(SHAPE, TripleShape.BOTTOM)))
                        .add(LootItem.lootTableItem(this)));
    }

    @Override
    public BCLRenderLayer getRenderLayer() {
        return BCLRenderLayer.TRANSLUCENT;
    }

    @Override
    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    public BlockColorProvider getProvider() {
        return ((CustomColorProvider) EndBlocks.AURORA_CRYSTAL).getProvider();
    }

    @Override
    public ItemColorProvider getItemProvider() {
        return (stack, tintIndex) -> {
            return ColorUtil.color(255, 255, 255);
        };
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult useItemOn(
            ItemStack itemStack,
            BlockState state,
            Level world,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        boolean canActivate = itemStack.getItem() == EndItems.AMBER_GEM && itemStack.getCount() > 5;
        if (hand != InteractionHand.MAIN_HAND || !canActivate) {
            if (!world.isClientSide() && !(itemStack.getItem() instanceof BlockItem) && !player.isCreative()) {
                ServerPlayer serverPlayerEntity = (ServerPlayer) player;
                serverPlayerEntity.sendSystemMessage(
                        Component.translatable("message.betterend.fail_spawn"),
                        true
                );
            }
            return InteractionResult.FAIL;
        } else if (!world.isClientSide()) {
            ServerPlayer serverPlayerEntity = (ServerPlayer) player;
            serverPlayerEntity.setRespawnPosition(
                    new ServerPlayer.RespawnConfig(
                            LevelData.RespawnData.of(world.dimension(), pos, 0.0F, 0.0F),
                            false
                    ),
                    false
            );
            serverPlayerEntity.sendSystemMessage(Component.translatable("message.betterend.set_spawn"), true);
            double px = pos.getX() + 0.5;
            double py = pos.getY() + 0.5;
            double pz = pos.getZ() + 0.5;
            InfusionParticleType particle = new InfusionParticleType(new ItemStack(EndItems.AMBER_GEM));
            if (world instanceof ServerLevel) {
                double py1 = py;
                double py2 = py - 0.2;
                if (state.getValue(SHAPE) == TripleShape.BOTTOM) {
                    py1 += 1;
                    py2 += 2;
                } else if (state.getValue(SHAPE) == TripleShape.MIDDLE) {
                    py1 += 0;
                    py2 += 1;
                } else {
                    py1 -= 2;
                }
                ((ServerLevel) world).sendParticles(particle, px, py1, pz, 20, 0.14, 0.5, 0.14, 0.1);
                ((ServerLevel) world).sendParticles(particle, px, py2, pz, 20, 0.14, 0.3, 0.14, 0.1);
            }
            world.playSound(null, px, py, pz, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 1F, 1F);
            if (!player.isCreative()) {
                itemStack.shrink(6);
            }
        }
        return player.isCreative()
                ? InteractionResult.TRY_WITH_EMPTY_HAND
                : (world.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER);
    }
}
