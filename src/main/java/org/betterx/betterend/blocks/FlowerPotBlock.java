package org.betterx.betterend.blocks;

import org.betterx.bclib.behaviours.interfaces.BehaviourStone;
import org.betterx.bclib.blocks.BaseBlockNotFull;
import org.betterx.bclib.client.models.BasePatterns;
import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.bclib.client.models.ModelsHelper.MultiPartBuilder;
import org.betterx.bclib.client.models.PatternsHelper;
import org.betterx.bclib.client.render.BCLRenderLayer;
import org.betterx.bclib.interfaces.PostInitable;
import org.betterx.bclib.interfaces.CustomColorProvider;
import org.betterx.bclib.interfaces.ItemColorProvider;
import org.betterx.bclib.interfaces.BlockColorProvider;
import org.betterx.bclib.interfaces.RenderLayerProvider;
import org.betterx.bclib.interfaces.RuntimeBlockModelProvider;
import org.betterx.bclib.util.JsonFactory;
import org.betterx.bclib.util.BlocksHelper;
import org.betterx.betterend.BetterEnd;
import org.betterx.betterend.blocks.basis.PottableLeavesBlock;
import org.betterx.betterend.blocks.entities.FlowerPotBlockEntity;
import org.betterx.betterend.client.models.Patterns;
import org.betterx.betterend.interfaces.PottablePlant;
import org.betterx.betterend.interfaces.PottableTerrain;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.wover.pottable.api.PottablePlantRegistry;
import org.betterx.wover.pottable.api.PottableSoil;
import org.betterx.wover.pottable.api.PottableSoilRegistry;

import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.fml.loading.FMLPaths;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.joml.Vector3f;

import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.jetbrains.annotations.NotNull;

public class FlowerPotBlock extends BaseBlockNotFull implements RenderLayerProvider, PostInitable, RuntimeBlockModelProvider, CustomColorProvider {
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
        super(BlockBehaviour.Properties.ofFullCopy(source).lightLevel(state -> state.getValue(POT_LIGHT) * 5));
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

    @Override
    public List<ItemStack> getDrops(BlockState state, Builder builder) {
        ensureInit();
        List<ItemStack> drop = Lists.newArrayList(new ItemStack(this));
        int soilID = state.getValue(SOIL_ID);
        int plantID = state.getValue(PLANT_ID).id();
        if (soilID > 0 && soilID <= soils.length && soils[soilID - 1] != null) {
            drop.add(new ItemStack(soils[soilID - 1]));
        }
        if (plantID > 0 && plantID <= plants.length && plants[plantID - 1] != null) {
            drop.add(new ItemStack(plants[plantID - 1]));
        }
        return drop;
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState updateShape(
            BlockState state,
            Direction facing,
            BlockState neighborState,
            LevelAccessor world,
            BlockPos pos,
            BlockPos neighborPos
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

    private static void initPottableLists() {
        Block[] plants = new Block[VanillaFlowerPotPlants.PLANT_START];
        Block[] soils = new Block[VanillaFlowerPotPlants.SOIL_START];

        Map<String, Integer> reservedPlantsIDs = defaultPottableIds(DEFAULT_PLANT_IDS);
        Map<String, Integer> reservedSoilIDs = defaultPottableIds(DEFAULT_SOIL_IDS);

        var configDir = FMLPaths.CONFIGDIR.get().resolve(BetterEnd.MOD_ID);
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

        if (PLANT_ID.getValue(Integer.toString(FlowerPotBlock.plants.length)).isEmpty()) {
            throw new RuntimeException("There are too much plant ID values!");
        }
        if (SOIL_ID.getValue(Integer.toString(FlowerPotBlock.soils.length)).isEmpty()) {
            throw new RuntimeException("There are too much soil ID values!");
        }
    }

    public static PottableEntries getPottableEntries() {
        ensureInit();
        return new PottableEntries(plants.clone(), soils.clone());
    }

    public record PottableEntries(Block[] plants, Block[] soils) {
    }

    private static String blockId(Block block) {
        ResourceLocation location = BuiltInRegistries.BLOCK.getKey(block);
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
        ResourceLocation location = BuiltInRegistries.BLOCK.getKey(block);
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
    public ItemInteractionResult useItemOn(
            ItemStack itemStack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        if (level.isClientSide) {
            return ItemInteractionResult.CONSUME;
        }
        ensureInit();
        int soilID = state.getValue(SOIL_ID);
        if (soilID == 0 || soilID > soils.length || soils[soilID - 1] == null) {
            if (!(itemStack.getItem() instanceof BlockItem)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            Block block = ((BlockItem) itemStack.getItem()).getBlock();
            for (int i = 0; i < soils.length; i++) {
                if (block == soils[i]) {
                    BlocksHelper.setWithUpdate(level, pos, state.setValue(SOIL_ID, i + 1));
                    if (!player.isCreative()) itemStack.shrink(1);
                    return ItemInteractionResult.SUCCESS;
                }
            }
            return ItemInteractionResult.FAIL;
        }
        int plantID = state.getValue(PLANT_ID).id();
        if (itemStack.isEmpty()) {
            if (plantID > 0 && plantID <= plants.length && plants[plantID - 1] != null) {
                BlocksHelper.setWithUpdate(level, pos, state.setValue(PLANT_ID, PLANT_ID.slot(0)).setValue(POT_LIGHT, 0));
                player.addItem(new ItemStack(plants[plantID - 1]));
                return ItemInteractionResult.SUCCESS;
            }
            if (soilID > 0 && soilID <= soils.length && soils[soilID - 1] != null) {
                BlocksHelper.setWithUpdate(level, pos, state.setValue(SOIL_ID, 0));
                player.addItem(new ItemStack(soils[soilID - 1]));
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(itemStack.getItem() instanceof BlockItem item)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        for (int i = 0; i < plants.length; i++) {
            if (plantID == 0 && item.getBlock() == plants[i] && canPlantOn(i, soils[soilID - 1], level, pos)) {
                int light = plants[i].defaultBlockState().getLightEmission() / 5;
                BlocksHelper.setWithUpdate(level, pos, state.setValue(PLANT_ID, PLANT_ID.slot(i + 1)).setValue(POT_LIGHT, light));
                if (!player.isCreative()) itemStack.shrink(1);
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static boolean isPottableSoil(
            Registry<PottableSoil> registry,
            Block block,
            ResourceKey<Block> blockKey
    ) {
        if (registry != null && findByBlock(registry, blockKey, soil -> soil.block) != null) {
            return true;
        }
        ensureInit();
        if (block.defaultBlockState().is(BlockTags.DIRT)) {
            return true;
        }
        for (Block soil : FlowerPotBlock.soils) {
            if (soil == block) {
                return true;
            }
        }
        return false;
    }

    private static boolean isLegacyPottablePlant(Block block, Block soil) {
        ensureInit();
        for (Block plant : FlowerPotBlock.plants) {
            if (plant == block && plant instanceof org.betterx.betterend.interfaces.PottablePlant pottable) {
                return pottable.canPlantOn(soil);
            }
        }
        return false;
    }

    private static <T> T findByBlock(
            Registry<T> registry,
            ResourceKey<Block> blockKey,
            Function<T, ResourceKey<Block>> accessor
    ) {
        for (T entry : registry) {
            if (accessor.apply(entry).equals(blockKey)) {
                return entry;
            }
        }
        return null;
    }

    private static boolean canPlantOn(int index, Block soil, Level level, BlockPos pos) {
        Block plant = plants[index];
        if (index >= VanillaFlowerPotPlants.PLANT_START) {
            return VanillaFlowerPotPlants.canPlantOn(plant, soil.defaultBlockState(), level, pos);
        }
        return plant instanceof PottablePlant pottable && pottable.canPlantOn(soil);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public BlockModel getItemModel(ResourceLocation blockId) {
        Optional<String> pattern = PatternsHelper.createJson(Patterns.BLOCK_FLOWER_POT, blockId);
        return ModelsHelper.fromPattern(pattern);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public BlockModel getBlockModel(ResourceLocation blockId, BlockState blockState) {
        Optional<String> pattern = PatternsHelper.createJson(Patterns.BLOCK_FLOWER_POT, blockId);
        return ModelsHelper.fromPattern(pattern);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public UnbakedModel getModelVariant(
            ModelResourceLocation stateId,
            BlockState blockState,
            Map<ResourceLocation, UnbakedModel> modelCache
    ) {
        ensureInit();
        MultiPartBuilder model = MultiPartBuilder.create(stateDefinition);
        ModelResourceLocation baseId = RuntimeBlockModelProvider.remapModelResourceLocation(stateId, blockState);
        registerBlockModel(stateId, baseId, blockState, modelCache);
        model.part(baseId.id()).add();
        Transformation offset = new Transformation(new Vector3f(0, 7.5F / 16F, 0), null, null, null);

        for (int i = 0; i < plants.length; i++) {
            if (plants[i] == null) {
                continue;
            }

            final int compareID = i + 1;
            if (i >= VanillaFlowerPotPlants.PLANT_START) {
                ResourceLocation vanillaPlant = BuiltInRegistries.BLOCK.getKey(plants[i]);
                model.part(BetterEnd.C.mk("block/potted_vanilla/" + vanillaPlant.getPath()))
                     .setCondition(state -> state.getValue(PLANT_ID).id() == compareID)
                     .add();
                continue;
            }
            ResourceLocation modelPath = BuiltInRegistries.BLOCK.getKey(plants[i]);
            ResourceLocation objSource = ResourceLocation.fromNamespaceAndPath(
                    modelPath.getNamespace(),
                    "models/block/" + modelPath.getPath() + "_potted.json"
            );

            if (Minecraft.getInstance().getResourceManager().getResource(objSource).isPresent()) {
                objSource = ResourceLocation.fromNamespaceAndPath(modelPath.getNamespace(), "block/" + modelPath.getPath() + "_potted");
                model.part(objSource)
                     .setTransformation(offset)
                     .setCondition(state -> state.getValue(PLANT_ID).id() == compareID)
                     .add();
                continue;
            } else if (plants[i] instanceof SaplingBlock) {
                ResourceLocation loc = BuiltInRegistries.BLOCK.getKey(plants[i]);
                modelPath = ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), "block/" + loc.getPath() + "_potted");
                Map<String, String> textures = Maps.newHashMap();
                textures.put("%modid%", loc.getNamespace());
                textures.put("%texture%", loc.getPath());
                Optional<String> pattern = Patterns.createJson(BasePatterns.BLOCK_CROSS, textures);
                UnbakedModel unbakedModel = ModelsHelper.fromPattern(pattern);
                if (unbakedModel != null) {
                    modelCache.put(modelPath, unbakedModel);
                    model.part(modelPath)
                         .setTransformation(offset)
                         .setCondition(state -> state.getValue(PLANT_ID).id() == compareID)
                         .add();
                } else {
                    BetterEnd.LOGGER.warn("Missing pattern for pot plant " + modelPath);
                }
                continue;
            } else if (plants[i] instanceof PottableLeavesBlock) {
                ResourceLocation loc = BuiltInRegistries.BLOCK.getKey(plants[i]);
                modelPath = ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), "block/" + loc.getPath() + "_potted");
                Map<String, String> textures = Maps.newHashMap();
                textures.put("%leaves%", loc.getPath().contains("lucernia") ? loc.getPath() + "_1" : loc.getPath());
                textures.put("%stem%", loc.getPath().replace("_leaves", "_log_side"));
                Optional<String> pattern = Patterns.createJson(Patterns.BLOCK_POTTED_LEAVES, textures);
                UnbakedModel unbakedModel = ModelsHelper.fromPattern(pattern);
                if (unbakedModel != null) {
                    modelCache.put(modelPath, unbakedModel);
                    model.part(modelPath)
                         .setTransformation(offset)
                         .setCondition(state -> state.getValue(PLANT_ID).id() == compareID)
                         .add();
                } else {
                    BetterEnd.LOGGER.warn("Missing pattern for pot plant " + modelPath);
                }
                continue;
            }

            objSource = ResourceLocation.fromNamespaceAndPath(modelPath.getNamespace(), "blockstates/" + modelPath.getPath() + ".json");
            JsonObject obj = JsonFactory.getJsonObject(objSource);
            if (obj != null) {
                JsonElement variants = obj.get("variants");
                JsonElement list = null;
                String path = null;

                if (variants == null) {
                    continue;
                }

                if (variants.isJsonArray()) {
                    list = variants.getAsJsonArray().get(0);
                } else if (variants.isJsonObject()) {
                    list = variants.getAsJsonObject().get(((PottablePlant) plants[i]).getPottedState());
                }

                if (list == null) {
                    BetterEnd.LOGGER.warn("Incorrect json for pot plant " + objSource + ", no matching variants");
                    continue;
                }

                if (list.isJsonArray()) {
                    path = list.getAsJsonArray().get(0).getAsJsonObject().get("model").getAsString();
                } else {
                    path = list.getAsJsonObject().get("model").getAsString();
                }

                if (path == null) {
                    BetterEnd.LOGGER.warn("Incorrect json for pot plant " + objSource + ", no matching variants");
                    continue;
                }

                model.part(ResourceLocation.parse(path))
                     .setTransformation(offset)
                     .setCondition(state -> state.getValue(PLANT_ID).id() == compareID)
                     .add();
            } else {
                ResourceLocation loc = BuiltInRegistries.BLOCK.getKey(plants[i]);
                modelPath = ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), "block/" + loc.getPath() + "_potted");
                Map<String, String> textures = Maps.newHashMap();
                textures.put("%modid%", loc.getNamespace());
                textures.put("%texture%", loc.getPath());
                Optional<String> pattern = Patterns.createJson(BasePatterns.BLOCK_CROSS, textures);
                UnbakedModel unbakedModel = ModelsHelper.fromPattern(pattern);
                if (unbakedModel != null) {
                    modelCache.put(modelPath, unbakedModel);
                    model.part(modelPath)
                         .setTransformation(offset)
                         .setCondition(state -> state.getValue(PLANT_ID).id() == compareID)
                         .add();
                } else {
                    BetterEnd.LOGGER.warn("Missing pattern for pot plant " + modelPath);
                }
            }
        }

        for (int i = 0; i < soils.length; i++) {
            if (soils[i] == null) {
                continue;
            }

            if (i >= VanillaFlowerPotPlants.SOIL_START) {
                final int compareID = i + 1;
                model.part(BetterEnd.C.mk("block/flower_pot_soil_" + i))
                     .setCondition(state -> state.getValue(SOIL_ID) == compareID)
                     .add();
                continue;
            }
            ResourceLocation soilLoc = BetterEnd.C.mk("flower_pot_soil_" + i);
            if (!modelCache.containsKey(soilLoc)) {
                String texture = BuiltInRegistries.BLOCK.getKey(soils[i]).getPath() + "_top";
                if (texture.contains("rutiscus")) {
                    texture += "_1";
                }
                Optional<String> pattern = Patterns.createJson(Patterns.BLOCK_FLOWER_POT_SOIL, texture);
                UnbakedModel soil = ModelsHelper.fromPattern(pattern);
                if (soil != null) {
                    modelCache.put(soilLoc, soil);
                } else {
                    BetterEnd.LOGGER.warn("Missing pattern for flower pot soil " + soilLoc);
                }
            }
            final int compareID = i + 1;
            if (modelCache.containsKey(soilLoc)) {
                model.part(soilLoc).setCondition(state -> state.getValue(SOIL_ID) == compareID).add();
            }
        }

        UnbakedModel result = model.build();
        modelCache.put(stateId.id(), result);
        return result;
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
        if (state.getValue(PLANT_ID).id() > 0) {
            return SHAPE_FULL;
        }
        return SHAPE_EMPTY;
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
