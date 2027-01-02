package org.betterx.betterend.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;

final class VanillaFlowerPotPlants {
    // Keep the entire original range available for pots saved by previous releases.
    static final int PLANT_START = 63;
    static final int SOIL_START = 16;

    private static final Block[] PLANTS = {
            Blocks.ACACIA_SAPLING,
            Blocks.ALLIUM,
            Blocks.AZALEA,
            Blocks.AZURE_BLUET,
            Blocks.BAMBOO,
            Blocks.BIRCH_SAPLING,
            Blocks.BLUE_ORCHID,
            Blocks.BROWN_MUSHROOM,
            Blocks.CACTUS,
            Blocks.CHERRY_SAPLING,
            Blocks.CORNFLOWER,
            Blocks.CRIMSON_FUNGUS,
            Blocks.CRIMSON_ROOTS,
            Blocks.DANDELION,
            Blocks.DARK_OAK_SAPLING,
            Blocks.DEAD_BUSH,
            Blocks.FERN,
            Blocks.FLOWERING_AZALEA,
            Blocks.JUNGLE_SAPLING,
            Blocks.LILY_OF_THE_VALLEY,
            Blocks.MANGROVE_PROPAGULE,
            Blocks.OAK_SAPLING,
            Blocks.ORANGE_TULIP,
            Blocks.OXEYE_DAISY,
            Blocks.PINK_TULIP,
            Blocks.POPPY,
            Blocks.RED_MUSHROOM,
            Blocks.RED_TULIP,
            Blocks.SPRUCE_SAPLING,
            Blocks.TORCHFLOWER,
            Blocks.WARPED_FUNGUS,
            Blocks.WARPED_ROOTS,
            Blocks.WHITE_TULIP,
            Blocks.WITHER_ROSE,
            Blocks.CLOSED_EYEBLOSSOM,
            Blocks.OPEN_EYEBLOSSOM,
            Blocks.PALE_OAK_SAPLING,
            Blocks.GOLDEN_DANDELION,
            Blocks.POPLAR_SAPLING
    };
    private static final Block[] SOILS = {
            Blocks.DIRT,
            Blocks.GRASS_BLOCK,
            Blocks.COARSE_DIRT,
            Blocks.ROOTED_DIRT,
            Blocks.PODZOL,
            Blocks.MYCELIUM,
            Blocks.MOSS_BLOCK,
            Blocks.FARMLAND,
            Blocks.MUD,
            Blocks.CLAY,
            Blocks.SAND,
            Blocks.RED_SAND,
            Blocks.GRAVEL,
            Blocks.TERRACOTTA,
            Blocks.CRIMSON_NYLIUM,
            Blocks.WARPED_NYLIUM,
            Blocks.SOUL_SOIL,
            Blocks.SOUL_SAND,
            Blocks.NETHERRACK
    };

    private VanillaFlowerPotPlants() {}

    static int maxPlantId() {
        return PLANT_START + PLANTS.length;
    }

    static int maxSoilId() {
        return SOIL_START + SOILS.length;
    }

    static Block[] addPlants(Block[] legacy) {
        Block[] result = Arrays.copyOf(legacy, maxPlantId());
        System.arraycopy(PLANTS, 0, result, PLANT_START, PLANTS.length);
        return result;
    }

    static Block[] addSoils(Block[] legacy) {
        Block[] result = Arrays.copyOf(legacy, maxSoilId());
        System.arraycopy(SOILS, 0, result, SOIL_START, SOILS.length);
        return result;
    }

    static boolean canPlantOn(Block plant, BlockState soil, Level level, BlockPos pos) {
        boolean supportsVegetation = soil.is(BlockTags.SUPPORTS_VEGETATION);
        if (plant == Blocks.CACTUS) return soil.is(BlockTags.SUPPORTS_CACTUS);
        if (plant == Blocks.BAMBOO) return soil.is(BlockTags.SUPPORTS_BAMBOO);
        if (plant == Blocks.DEAD_BUSH) return soil.is(BlockTags.SUPPORTS_DRY_VEGETATION);
        if (plant == Blocks.BROWN_MUSHROOM || plant == Blocks.RED_MUSHROOM) {
            return soil.is(BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT)
                    || (level.getRawBrightness(pos, 0) < 13 && soil.isSolidRender());
        }
        if (plant == Blocks.AZALEA || plant == Blocks.FLOWERING_AZALEA) {
            return soil.is(BlockTags.SUPPORTS_AZALEA);
        }
        if (plant == Blocks.MANGROVE_PROPAGULE) {
            return soil.is(BlockTags.SUPPORTS_MANGROVE_PROPAGULE);
        }
        if (plant == Blocks.WITHER_ROSE) {
            return soil.is(BlockTags.SUPPORTS_WITHER_ROSE);
        }
        if (plant == Blocks.CRIMSON_FUNGUS) return soil.is(BlockTags.SUPPORTS_CRIMSON_FUNGUS);
        if (plant == Blocks.WARPED_FUNGUS) return soil.is(BlockTags.SUPPORTS_WARPED_FUNGUS);
        if (plant == Blocks.CRIMSON_ROOTS) return soil.is(BlockTags.SUPPORTS_CRIMSON_ROOTS);
        if (plant == Blocks.WARPED_ROOTS) return soil.is(BlockTags.SUPPORTS_WARPED_ROOTS);
        return supportsVegetation;
    }
}
