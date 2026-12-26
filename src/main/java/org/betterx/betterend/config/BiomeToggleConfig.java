package org.betterx.betterend.config;

import de.ambertation.wunderlib.configs.ConfigFile;
import org.betterx.betterend.BetterEnd;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

import com.google.gson.JsonElement;

import java.util.LinkedHashMap;
import java.util.Map;

public class BiomeToggleConfig extends ConfigFile {
    public static final Group BIOMES = new Group(BetterEnd.C.namespace, "biomes", 2600);
    private final Map<ResourceKey<Biome>, BooleanValue> biomes = new LinkedHashMap<>();
    private final Map<ResourceKey<Biome>, FloatValue> frequencies = new LinkedHashMap<>();
    private final Map<ResourceKey<Biome>, FloatValue> sizes = new LinkedHashMap<>();

    public BiomeToggleConfig() {
        this(BetterEnd.C.getNamespace());
    }

    BiomeToggleConfig(String directory) {
        super(BetterEnd.C, directory, "biomes_toggle");
    }

    @SafeVarargs
    public final void registerBiomes(ResourceKey<Biome>... biomeKeys) {
        for (ResourceKey<Biome> biomeKey : biomeKeys) {
            registerBiome(biomeKey);
        }
    }

    public BooleanValue registerBiome(ResourceKey<Biome> biomeKey) {
        frequencies.computeIfAbsent(biomeKey,
                key -> new BiomeMultiplier("frequency", key.identifier().getPath()).min(0.01f).max(100.0f).hideInUI());
        sizes.computeIfAbsent(biomeKey,
                key -> new BiomeMultiplier("size", key.identifier().getPath()).min(0.25f).max(4.0f).hideInUI());
        return biomes.computeIfAbsent(
                biomeKey,
                key -> new BooleanValue("biomes", key.identifier().getPath(), true).setGroup(BIOMES)
        );
    }

    public boolean isEnabled(ResourceKey<Biome> biomeKey) {
        BooleanValue value = biomes.get(biomeKey);
        return value == null || value.get();
    }

    public float frequency(ResourceKey<Biome> biomeKey) {
        return multiplier(frequencies.get(biomeKey), 0.01f, 100.0f);
    }

    public float size(ResourceKey<Biome> biomeKey) {
        return multiplier(sizes.get(biomeKey), 0.25f, 4.0f);
    }

    private static float multiplier(FloatValue setting, float min, float max) {
        float value = setting == null ? 1.0f : setting.get();
        return Float.isFinite(value) ? Math.max(min, Math.min(max, value)) : 1.0f;
    }

    private final class BiomeMultiplier extends FloatValue {
        BiomeMultiplier(String path, String key) {
            super(path, key, 1.0f);
        }

        @Override
        protected Float convert(JsonElement element) {
            if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
                return 1.0f;
            }
            float value = element.getAsFloat();
            return Float.isFinite(value) ? value : 1.0f;
        }
    }
}
