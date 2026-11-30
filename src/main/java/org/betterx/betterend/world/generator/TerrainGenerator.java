package org.betterx.betterend.world.generator;

import org.betterx.bclib.util.MHelper;
import org.betterx.betterend.interfaces.BETargetChecker;
import org.betterx.betterend.mixin.common.NoiseBasedChunkGeneratorAccessor;
import org.betterx.betterend.noise.OpenSimplexNoise;
import org.betterx.wover.biome.api.BiomeManager;
import org.betterx.wover.block.api.BlockHelper;
import org.betterx.wover.common.generator.api.biomesource.BiomeSourceWithConfig;
import org.betterx.wover.generator.api.biomesource.WoverBiomeData;
import org.betterx.wover.generator.api.biomesource.end.WoverEndConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import org.jetbrains.annotations.Nullable;

public class TerrainGenerator {
    private static final Map<Point, TerrainBoolCache> TERRAIN_BOOL_CACHE_MAP = Maps.newHashMap();
    private static final ReentrantLock LOCKER = new ReentrantLock();
    private static final Point POS = new Point();
    private static final double SCALE_XZ = 8.0;
    private static final double SCALE_Y = 4.0;
    private static final float[] COEF;
    private static final Point[] OFFS;

    private static IslandLayer largeIslands;
    private static IslandLayer mediumIslands;
    private static IslandLayer smallIslands;
    private static OpenSimplexNoise noise1;
    private static OpenSimplexNoise noise2;
    private static BiomeSource biomeSource;
    public static WoverEndConfig config;
    private static NoiseBiomeResolver biomeResolver;

    public static void initNoise(long seed, BiomeSource biomeSource, NoiseBiomeResolver biomeResolver) {
        TerrainGenerator.config = resolveEndConfig(biomeSource);
        if (config == null) {
            TerrainGenerator.biomeSource = null;
            TerrainGenerator.biomeResolver = null;
            return;
        }

        RandomSource random = new LegacyRandomSource(seed);
        largeIslands = new IslandLayer(random.nextInt(), GeneratorOptions.bigOptions);
        mediumIslands = new IslandLayer(random.nextInt(), GeneratorOptions.mediumOptions);
        smallIslands = new IslandLayer(random.nextInt(), GeneratorOptions.smallOptions);
        noise1 = new OpenSimplexNoise(random.nextInt());
        noise2 = new OpenSimplexNoise(random.nextInt());
        TERRAIN_BOOL_CACHE_MAP.clear();
        TerrainGenerator.biomeSource = biomeSource;
        TerrainGenerator.biomeResolver = biomeResolver;

    }

    private static @Nullable WoverEndConfig resolveEndConfig(BiomeSource biomeSource) {
        BiomeSource source = biomeSource;
        for (int depth = 0; depth < 8 && source != null; depth++) {
            if (source instanceof BiomeSourceWithConfig bcl) {
                if (bcl.getBiomeSourceConfig() instanceof WoverEndConfig resolved) {
                    return resolved;
                }
            }
            BiomeSource original = BlueprintCompat.unwrapOriginalSource(source);
            if (original != null && original != source) {
                source = original;
                continue;
            }
            break;
        }
        return null;
    }

    public static void fillTerrainDensity(double[] buffer, int posX, int posZ, int scaleXZ, int scaleY, int maxHeight) {
        // try/finally so a RuntimeException from the biome source (getAverageDepth -> getNoiseBiome) or the
        // island caches can never orphan the static LOCKER and deadlock every worker + the server thread.
        LOCKER.lock();
        try {
        final float fadeOutDist = 27.0f;
        final float fadOutStart = maxHeight - (fadeOutDist + 1);
        largeIslands.clearCache();
        mediumIslands.clearCache();
        smallIslands.clearCache();

        int x = posX / scaleXZ;
        int z = posZ / scaleXZ;
        double distortion1 = noise1.eval(x * 0.1, z * 0.1) * 20 + noise2.eval(
                x * 0.2,
                z * 0.2
        ) * 10 + noise1.eval(x * 0.4, z * 0.4) * 5;
        double distortion2 = noise2.eval(x * 0.1, z * 0.1) * 20 + noise1.eval(
                x * 0.2,
                z * 0.2
        ) * 10 + noise2.eval(x * 0.4, z * 0.4) * 5;
        double px = (double) x * scaleXZ + distortion1;
        double pz = (double) z * scaleXZ + distortion2;

        largeIslands.updatePositions(px, pz, maxHeight);
        mediumIslands.updatePositions(px, pz, maxHeight);
        smallIslands.updatePositions(px, pz, maxHeight);

        float height = getAverageDepth(x << 1, z << 1) * 0.5F;

        for (int y = 0; y < buffer.length; y++) {
            double py = (double) y * scaleY;
            float dist = largeIslands.getDensity(px, py, pz, height);
            dist = dist > 1 ? dist : MHelper.max(dist, mediumIslands.getDensity(px, py, pz, height));
            dist = dist > 1 ? dist : MHelper.max(dist, smallIslands.getDensity(px, py, pz, height));
            if (dist > -0.5F) {
                dist += (float) (noise1.eval(px * 0.01, py * 0.01, pz * 0.01) * 0.02 + 0.02);
                dist += (float) (noise2.eval(px * 0.05, py * 0.05, pz * 0.05) * 0.01 + 0.01);
                dist += (float) (noise1.eval(px * 0.1, py * 0.1, pz * 0.1) * 0.005 + 0.005);
            }

            if (py >= maxHeight) dist = -1;
            else if (py > fadOutStart) {
                dist = (float) Mth.lerp((py - fadOutStart) / fadeOutDist, dist, -1);
            }
            buffer[y] = dist;
        }

        } finally {
            LOCKER.unlock();
        }
    }

    public static int getSurfaceHeight(
            int blockX,
            int blockZ,
            int scaleXZ,
            int scaleY,
            int maxHeight,
            int noiseMinY
    ) {
        if (largeIslands == null || mediumIslands == null || smallIslands == null) {
            return noiseMinY;
        }
        final int alignedX = Math.floorDiv(blockX, scaleXZ) * scaleXZ;
        final int alignedZ = Math.floorDiv(blockZ, scaleXZ) * scaleXZ;
        final double[] buffer = new double[Math.max(1, maxHeight / scaleY + 1)];
        fillTerrainDensity(buffer, alignedX, alignedZ, scaleXZ, scaleY, maxHeight);
        for (int y = buffer.length - 1; y >= 0; y--) {
            if (buffer[y] > 0) {
                return noiseMinY + y * scaleY;
            }
        }
        return noiseMinY;
    }

    private static float getAverageDepth(int x, int z) {
        if (biomeSource == null) {
            return 0;
        }
        WoverBiomeData biome = getBiomeData(biomeSource, x, z);
        if (biome != null && biome.terrainHeight < 0.1F) {
            return 0F;
        }
        float depth = 0F;
        for (int i = 0; i < OFFS.length; i++) {
            int px = x + OFFS[i].x;
            int pz = z + OFFS[i].y;
            biome = getBiomeData(biomeSource, px, pz);
            depth += biome == null ? 0 : (biome.terrainHeight * COEF[i]);
        }
        return depth;
    }

    private static @Nullable WoverBiomeData getBiomeData(BiomeSource biomeSource, int x, int z) {
        if (BiomeManager.biomeDataForHolder(biomeResolver.getNoiseBiome(x, 0, z)) instanceof WoverBiomeData biome) {
            return biome;
        }
        return null;
    }

    static {
        float sum = 0;
        List<Float> coef = Lists.newArrayList();
        List<Point> pos = Lists.newArrayList();
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                float dist = MHelper.length(x, z) / 3F;
                if (dist <= 1) {
                    sum += dist;
                    coef.add(dist);
                    pos.add(new Point(x, z));
                }
            }
        }
        OFFS = pos.toArray(new Point[]{});
        COEF = new float[coef.size()];
        for (int i = 0; i < COEF.length; i++) {
            COEF[i] = coef.get(i) / sum;
        }
    }

    public static Boolean isLand(int x, int z, int maxHeight) {
        int sectionX = TerrainBoolCache.scaleCoordinate(x);
        int sectionZ = TerrainBoolCache.scaleCoordinate(z);
        final int stepY = (int) Math.ceil(maxHeight / SCALE_Y);
        LOCKER.lock();
        // try/finally so an exception below can never orphan the static LOCKER (see fillTerrainDensity).
        try {
        POS.setLocation(sectionX, sectionZ);

        TerrainBoolCache section = TERRAIN_BOOL_CACHE_MAP.get(POS);
        if (section == null) {
            if (TERRAIN_BOOL_CACHE_MAP.size() > 64) {
                TERRAIN_BOOL_CACHE_MAP.clear();
            }
            section = new TerrainBoolCache();
            TERRAIN_BOOL_CACHE_MAP.put(new Point(POS.x, POS.y), section);
        }
        byte value = section.getData(x, z);
        if (value > 0) {
            return value > 1;
        }

        double px = (x >> 1) + 0.5;
        double pz = (z >> 1) + 0.5;

        double distortion1 = noise1.eval(px * 0.1, pz * 0.1) * 20 + noise2.eval(px * 0.2, pz * 0.2) * 10 + noise1.eval(
                px * 0.4,
                pz * 0.4
        ) * 5;
        double distortion2 = noise2.eval(px * 0.1, pz * 0.1) * 20 + noise1.eval(px * 0.2, pz * 0.2) * 10 + noise2.eval(
                px * 0.4,
                pz * 0.4
        ) * 5;
        px = px * SCALE_XZ + distortion1;
        pz = pz * SCALE_XZ + distortion2;

        largeIslands.updatePositions(px, pz, maxHeight);
        mediumIslands.updatePositions(px, pz, maxHeight);
        smallIslands.updatePositions(px, pz, maxHeight);

        boolean result = false;
        for (int y = 0; y < stepY; y++) {
            double py = (double) y * SCALE_Y;
            float dist = largeIslands.getDensity(px, py, pz);
            dist = dist > 1 ? dist : MHelper.max(dist, mediumIslands.getDensity(px, py, pz));
            dist = dist > 1 ? dist : MHelper.max(dist, smallIslands.getDensity(px, py, pz));
            if (dist > -0.5F) {
                dist += (float) (noise1.eval(px * 0.01, py * 0.01, pz * 0.01) * 0.02 + 0.02);
                dist += (float) (noise2.eval(px * 0.05, py * 0.05, pz * 0.05) * 0.01 + 0.01);
                dist += (float) (noise1.eval(px * 0.1, py * 0.1, pz * 0.1) * 0.005 + 0.005);
            }
            if (dist > -0.01) {
                result = true;
                break;
            }
        }

        section.setData(x, z, (byte) (result ? 2 : 1));

        return result;
        } finally {
            LOCKER.unlock();
        }
    }

    public static void onServerLevelInit(ServerLevel level, LevelStem levelStem, long seed) {
        if (level.dimension() == Level.END) {
            final ChunkGenerator chunkGenerator = levelStem.generator();
            if (chunkGenerator instanceof NoiseBasedChunkGenerator) {
                Holder<NoiseGeneratorSettings> sHolder = ((NoiseBasedChunkGeneratorAccessor) chunkGenerator)
                        .be_getSettings();
                WoverEndConfig endConfig = resolveEndConfig(chunkGenerator.getBiomeSource());
                if (endConfig != null) {
                    BETargetChecker.class
                            .cast(sHolder.value())
                            .be_setTarget(endConfig.generatorVersion == WoverEndConfig.EndBiomeGeneratorType.PAULEVS);
                } else {
                    BETargetChecker.class
                            .cast(sHolder.value())
                            .be_setTarget(false);
                    return;
                }

            }
            initNoise(
                    seed,
                    chunkGenerator.getBiomeSource(),
                    chunkGenerator.getBiomeSource().createUncachedResolver(level.getChunkSource().randomState())
            );
        }
    }

    public static void makeObsidianPlatform(ServerLevelAccessor serverLevel, CallbackInfo info) {
        if (!GeneratorOptions.generateObsidianPlatform()) {
            info.cancel();
        } else if (GeneratorOptions.changeSpawn()) {
            BlockPos blockPos = GeneratorOptions.getSpawn();
            int i = blockPos.getX();
            int j = blockPos.getY() - 2;
            int k = blockPos.getZ();

            BlockPos
                    .betweenClosed(i - 2, j + 1, k - 2, i + 2, j + 3, k + 2)
                    .forEach((blockPosx) -> serverLevel.setBlock(blockPosx, Blocks.AIR.defaultBlockState(), BlockHelper.SET_OBSERV));

            BlockPos
                    .betweenClosed(i - 2, j, k - 2, i + 2, j, k + 2)
                    .forEach((blockPosx) -> serverLevel.setBlock(blockPosx, Blocks.OBSIDIAN.defaultBlockState(), BlockHelper.SET_OBSERV));
            info.cancel();
        }
    }

    public static final ScopedValue<NoiseSettings> ACTIVE_TERRAIN_SETTINGS = ScopedValue.newInstance();

    public static void fillDensityVolume(DensityBuffer output, DensityVolume volume, NoiseSettings noiseSettings) {
        final int cellWidth = 4;
        final int cellHeight = 8;
        final int cellsX = Math.floorDiv(volume.sizeX() - 1, cellWidth) + 2;
        final int cellsZ = Math.floorDiv(volume.sizeZ() - 1, cellWidth) + 2;
        final int cellsY = Math.floorDiv(volume.sizeY() - 1, cellHeight) + 2;
        final double[][][] lattice = new double[cellsZ][cellsX][cellsY];

        for (int cellZ = 0; cellZ < cellsZ; cellZ++) {
            final int blockZ = volume.minBlockZ() + cellZ * cellWidth;
            for (int cellX = 0; cellX < cellsX; cellX++) {
                final int blockX = volume.minBlockX() + cellX * cellWidth;
                fillTerrainDensity(
                        lattice[cellZ][cellX],
                        blockX,
                        blockZ,
                        cellWidth,
                        cellHeight,
                        noiseSettings.height()
                );
            }
        }

        for (int z = 0; z < volume.sizeZ(); z++) {
            final int cellZ = z / cellWidth;
            final double dz = (double) (z % cellWidth) / cellWidth;
            for (int x = 0; x < volume.sizeX(); x++) {
                final int cellX = x / cellWidth;
                final double dx = (double) (x % cellWidth) / cellWidth;
                for (int y = 0; y < volume.sizeY(); y++) {
                    final int cellY = y / cellHeight;
                    final double dy = (double) (y % cellHeight) / cellHeight;

                    final double x00 = Mth.lerp(dx, lattice[cellZ][cellX][cellY], lattice[cellZ][cellX + 1][cellY]);
                    final double x10 = Mth.lerp(dx, lattice[cellZ + 1][cellX][cellY], lattice[cellZ + 1][cellX + 1][cellY]);
                    final double x01 = Mth.lerp(dx, lattice[cellZ][cellX][cellY + 1], lattice[cellZ][cellX + 1][cellY + 1]);
                    final double x11 = Mth.lerp(dx, lattice[cellZ + 1][cellX][cellY + 1], lattice[cellZ + 1][cellX + 1][cellY + 1]);
                    final double lower = Mth.lerp(dz, x00, x10);
                    final double upper = Mth.lerp(dz, x01, x11);
                    output.set(volume.indexUnchecked(x, y, z), (float) Mth.lerp(dy, lower, upper));
                }
            }
        }
    }

    private static final class BlueprintCompat {
        private static final String CLASS_NAME = "com.teamabnormals.blueprint.common.world.modification.ModdedBiomeSource";
        private static final String FIELD_NAME = "originalSource";
        private static volatile boolean initialized;
        private static volatile Class<?> moddedBiomeSourceClass;
        private static volatile Field originalSourceField;

        private BlueprintCompat() {
        }

        @Nullable
        static BiomeSource unwrapOriginalSource(BiomeSource source) {
            ensureInitialized();
            if (moddedBiomeSourceClass == null || originalSourceField == null) {
                return null;
            }
            if (!moddedBiomeSourceClass.isInstance(source)) {
                return null;
            }
            try {
                Object original = originalSourceField.get(source);
                return original instanceof BiomeSource biomeSource ? biomeSource : null;
            } catch (IllegalAccessException ignored) {
                return null;
            }
        }

        private static void ensureInitialized() {
            if (initialized) {
                return;
            }
            initialized = true;
            try {
                Class<?> clazz = Class.forName(CLASS_NAME, false, BlueprintCompat.class.getClassLoader());
                Field field = clazz.getDeclaredField(FIELD_NAME);
                field.setAccessible(true);
                moddedBiomeSourceClass = clazz;
                originalSourceField = field;
            } catch (ClassNotFoundException | NoSuchFieldException ignored) {
                moddedBiomeSourceClass = null;
                originalSourceField = null;
            }
        }
    }
}
