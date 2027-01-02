package org.betterx.betterend.blocks;

import org.betterx.bclib.behaviours.interfaces.BehaviourStone;
import org.betterx.bclib.blocks.BaseBlockNotFull;
import org.betterx.bclib.client.render.BCLRenderLayer;
import org.betterx.bclib.interfaces.PostInitable;
import org.betterx.bclib.interfaces.CustomColorProvider;
import org.betterx.bclib.interfaces.ItemColorProvider;
import org.betterx.bclib.interfaces.BlockColorProvider;
import org.betterx.bclib.interfaces.RenderLayerProvider;
import org.betterx.bclib.util.BlocksHelper;
import org.betterx.bclib.util.JsonFactory;
import org.betterx.betterend.BetterEnd;
import org.betterx.betterend.interfaces.PottablePlant;
import org.betterx.betterend.interfaces.PottableTerrain;
import org.betterx.betterend.registry.EndBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.fabricmc.loader.api.FabricLoader;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class FlowerPotBlock extends BaseBlockNotFull implements RenderLayerProvider, PostInitable, CustomColorProvider {
    private static final PotPlantProperty PLANT_ID = EndBlockProperties.PLANT_ID;
    private static final IntegerProperty SOIL_ID = EndBlockProperties.SOIL_ID;
    public static final IntegerProperty POT_LIGHT = EndBlockProperties.POT_LIGHT;
    private static final VoxelShape SHAPE_EMPTY;
    private static final VoxelShape SHAPE_FULL;
    private static Block[] plants;
    private static Block[] soils;
    private static final String[] DEFAULT_PLANT_IDS = new String[]{
            "twisted_umbrella_moss",
            "dragon_tree_sapling",
            "bolux_mushroom",
            "small_amaranita_mushroom",
            "crystal_grass",
            "creeping_moss",
            "pythadendron_sapling",
            "salteago",
            "murkweed",
            "chorus_grass",
            "tenanea_sapling",
            "lucernia_leaves",
            "neon_cactus",
            "amber_grass",
            "umbrella_moss",
            "flammalix",
            "lucernia_sapling",
            "lutebus",
            "small_jellyshroom",
            "blossom_berry_seed",
            "jungle_grass",
            "tenanea_leaves",
            "shadow_plant",
            "cave_grass",
            "aeridium",
            "dragon_tree_leaves",
            "blooming_cooksonia",
            "helix_tree_sapling",
            "mossy_glowshroom_sapling",
            "shadow_berry",
            "fracturn",
            "inflexia",
            "lacugrove_sapling",
            "vaiolush_fern",
            "orango",
            "end_lotus_flower",
            "chorus_mushroom_seed",
            "needlegrass",
            "amber_root_seed",
            "clawfern",
            "globulagus",
            "pythadendron_leaves",
            "bushy_grass",
            "lamellarium",
            "umbrella_tree_sapling",
            "lacugrove_leaves"
    };
    private static final String[] DEFAULT_SOIL_IDS = new String[]{
            "end_mycelium",
            "chorus_nylium",
            "shadow_grass",
            "sangnum",
            "pink_moss",
            "amber_moss",
            "jungle_moss",
            "rutiscus",
            "pallidium_full",
            "crystal_moss",
            "cave_moss",
            "end_moss"
    };

    public FlowerPotBlock(Block source) {
        super(BlockBehaviour.Properties.ofLegacyCopy(source).lightLevel(state -> state.getValue(POT_LIGHT) * 5));
        this.registerDefaultState(
                this.defaultBlockState()
                    .setValue(PLANT_ID, PLANT_ID.slot(0))
                    .setValue(SOIL_ID, 0)
                    .setValue(POT_LIGHT, 0)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PLANT_ID, SOIL_ID, POT_LIGHT);
    }

    /*
     * Disabled New Dawn/WorldWeaver block-entity flower-pot pipeline.
     * Keep the implementation in the source tree until it is stable enough to re-enable.
     *
     * @Override
     * public BlockEntity newBlockEntity(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
     *     return new FlowerPotBlockEntity(blockPos, blockState);
     * }
     */

    @Override
    public List<ItemStack> getDrops(BlockState state, Builder builder) {
        ensureInit();
        List<ItemStack> drop = Lists.newArrayList(new ItemStack(this));
        int id = state.getValue(SOIL_ID) - 1;
        if (id >= 0 && id < soils.length && soils[id] != null) {
            drop.add(new ItemStack(soils[id]));
        }
        id = state.getValue(PLANT_ID).id() - 1;
        if (id >= 0 && id < plants.length && plants[id] != null) {
            drop.add(new ItemStack(plants[id]));
        }
        return drop;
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
        ensureInit();
        int plantID = state.getValue(PLANT_ID).id();
        if (plantID < 1 || plantID > plants.length || plants[plantID - 1] == null) {
            return state.getValue(POT_LIGHT) > 0 ? state.setValue(POT_LIGHT, 0) : state;
        }
        int light = plants[plantID - 1].defaultBlockState().getLightEmission() / 5;
        if (state.getValue(POT_LIGHT) != light) {
            state = state.setValue(POT_LIGHT, light);
        }
        return state;
    }

    @Override
    public void postInit() {
        ensureInit();
    }

    private static void ensureInit() {
        if (plants != null && soils != null) {
            return;
        }
        synchronized (FlowerPotBlock.class) {
            if (plants != null && soils != null) {
                return;
            }
            initPottableLists();
        }
    }

    public static void refreshPottableLists() {
        synchronized (FlowerPotBlock.class) {
            initPottableLists();
        }
    }

    private static void initPottableLists() {
        Block[] plants = new Block[VanillaFlowerPotPlants.PLANT_START];
        Block[] soils = new Block[VanillaFlowerPotPlants.SOIL_START];

        Map<String, Integer> reservedPlantsIDs = defaultPottableIds(DEFAULT_PLANT_IDS);
        Map<String, Integer> reservedSoilIDs = defaultPottableIds(DEFAULT_SOIL_IDS);

        var configDir = FabricLoader.getInstance().getConfigDir().resolve(BetterEnd.MOD_ID);
        File potIds = configDir.resolve("flower_pots.json").toFile();
        if (!potIds.isFile()) {
            potIds = configDir.resolve("blocks.json").toFile();
        }
        JsonObject obj = JsonFactory.getJsonObject(potIds);
        if (obj.get("flower_pots") != null) {
            JsonElement plantsObj = obj.get("flower_pots").getAsJsonObject().get("plants");
            JsonElement soilsObj = obj.get("flower_pots").getAsJsonObject().get("soils");
            if (plantsObj != null) {
                plantsObj.getAsJsonObject().entrySet().forEach(entry -> {
                    String name = entry.getKey().substring(0, entry.getKey().indexOf(' '));
                    reservedPlantsIDs.put(name, entry.getValue().getAsInt());
                });
            }
            if (soilsObj != null) {
                soilsObj.getAsJsonObject().entrySet().forEach(entry -> {
                    String name = entry.getKey().substring(0, entry.getKey().indexOf(' '));
                    reservedSoilIDs.put(name, entry.getValue().getAsInt());
                });
            }
        }

        EndBlocks.getModBlocks()
                 .stream()
                 .sorted(Comparator.comparing(FlowerPotBlock::blockId))
                 .forEach(block -> {
                     if (block instanceof PottablePlant && ((PottablePlant) block).canBePotted()) {
                         processBlock(plants, block, "flower_pots.plants", reservedPlantsIDs);
                     } else if (block instanceof PottableTerrain && ((PottableTerrain) block).canBePotted()) {
                         processBlock(soils, block, "flower_pots.soils", reservedSoilIDs);
                     }
                 });

        FlowerPotBlock.plants = VanillaFlowerPotPlants.addPlants(plants);
        FlowerPotBlock.soils = VanillaFlowerPotPlants.addSoils(soils);

    }

    public static PottableEntries getPottableEntries() {
        ensureInit();
        return new PottableEntries(plants.clone(), soils.clone());
    }

    public record PottableEntries(Block[] plants, Block[] soils) {
    }

    private static String blockId(Block block) {
        Identifier location = BuiltInRegistries.BLOCK.getKey(block);
        return location == null ? "" : location.toString();
    }

    private static Map<String, Integer> defaultPottableIds(String[] blockIds) {
        Map<String, Integer> ids = Maps.newHashMap();
        for (int i = 0; i < blockIds.length; i++) {
            ids.put(blockIds[i], i);
        }
        return ids;
    }

    private static void processBlock(Block[] target, Block block, String path, Map<String, Integer> idMap) {
        Identifier location = BuiltInRegistries.BLOCK.getKey(block);
        if (location == null) {
            return;
        }
        Integer reserved = idMap.get(location.getPath());
        if (reserved != null && reserved >= 0 && reserved < target.length) {
            target[reserved] = block;
        } else {
            for (int i = 0; i < target.length; i++) {
                if (!idMap.containsValue(i)) {
                    target[i] = block;
                    idMap.put(location.getPath(), i);
                    break;
                }
            }
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult useItemOn(
            ItemStack itemStack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        ensureInit();
        if (level.isClientSide()) {
            return InteractionResult.CONSUME;
        }
        int soilID = state.getValue(SOIL_ID);
        if (soilID == 0 || soilID > soils.length || soils[soilID - 1] == null) {
            if (!(itemStack.getItem() instanceof BlockItem)) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            Block block = ((BlockItem) itemStack.getItem()).getBlock();
            for (int i = 0; i < soils.length; i++) {
                if (block == soils[i]) {
                    BlocksHelper.setWithUpdate(level, pos, state.setValue(SOIL_ID, i + 1));
                    if (!player.isCreative()) {
                        itemStack.shrink(1);
                    }
                    Blocks.SOUL_SOIL.defaultBlockState().getSounds(level).placeSound().ifPresent(sound -> level.playSound(
                            player,
                            pos.getX() + 0.5,
                            pos.getY() + 0.5,
                            pos.getZ() + 0.5,
                            sound,
                            SoundSource.BLOCKS,
                            1,
                            1
                    ));
                    return InteractionResult.SUCCESS;
                }
            }
            level.playSound(
                    player,
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5,
                    SoundEvents.DISPENSER_FAIL,
                    SoundSource.BLOCKS,
                    0.6F,
                    1
            );
            return InteractionResult.FAIL;
        }

        int plantID = state.getValue(PLANT_ID).id();
        if (itemStack.isEmpty()) {
            if (plantID > 0 && plantID <= plants.length && plants[plantID - 1] != null) {
                BlocksHelper.setWithUpdate(level, pos, state.setValue(PLANT_ID, PLANT_ID.slot(0)).setValue(POT_LIGHT, 0));
                player.addItem(new ItemStack(plants[plantID - 1]));
                return InteractionResult.SUCCESS;
            }
            if (soilID > 0 && soilID <= soils.length && soils[soilID - 1] != null) {
                BlocksHelper.setWithUpdate(level, pos, state.setValue(SOIL_ID, 0));
                player.addItem(new ItemStack(soils[soilID - 1]));
            }
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!(itemStack.getItem() instanceof BlockItem)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        BlockItem item = (BlockItem) itemStack.getItem();
        for (int i = 0; i < plants.length; i++) {
            if (plantID == 0 && item.getBlock() == plants[i]) {
                if (!canPlantOn(i, soils[soilID - 1], level, pos)) {
                    return InteractionResult.TRY_WITH_EMPTY_HAND;
                }
                int light = plants[i].defaultBlockState().getLightEmission() / 5;
                BlocksHelper.setWithUpdate(level, pos, state.setValue(PLANT_ID, PLANT_ID.slot(i + 1)).setValue(POT_LIGHT, light));
                level.playSound(
                        player,
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5,
                        SoundEvents.HOE_TILL,
                        SoundSource.BLOCKS,
                        1,
                        1
                );
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    private static boolean canPlantOn(int index, Block soil, Level level, BlockPos pos) {
        Block plant = plants[index];
        if (index >= VanillaFlowerPotPlants.PLANT_START) {
            return VanillaFlowerPotPlants.canPlantOn(plant, soil.defaultBlockState(), level, pos);
        }
        return plant instanceof PottablePlant pottable && pottable.canPlantOn(soil);
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
        ensureInit();
        int id = state.getValue(PLANT_ID).id();
        return id > 0 && id <= plants.length ? SHAPE_FULL : SHAPE_EMPTY;
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getCollisionShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
        return SHAPE_EMPTY;
    }

    @Override
    public BCLRenderLayer getRenderLayer() {
        return BCLRenderLayer.CUTOUT;
    }

    @Override
    public BlockColorProvider getProvider() {
        return (state, world, pos, tintIndex) -> switch (tintIndex) {
            case 1 -> 0xFF7CBD6B; // Potted fern
            case 2 -> 0xFF91BD59; // Grass block soil
            default -> -1;
        };
    }

    @Override
    public ItemColorProvider getItemProvider() {
        return (stack, tintIndex) -> -1;
    }

    public static class Stone extends FlowerPotBlock implements BehaviourStone {
        public Stone(Block source) {
            super(source);
        }
    }

    static {
        SHAPE_EMPTY = Shapes.or(Block.box(4, 1, 4, 12, 8, 12), Block.box(5, 0, 5, 11, 1, 11));
        SHAPE_FULL = Shapes.or(SHAPE_EMPTY, Block.box(3, 8, 3, 13, 16, 13));
    }
}
