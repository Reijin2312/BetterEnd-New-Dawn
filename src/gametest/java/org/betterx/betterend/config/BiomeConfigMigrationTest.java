package org.betterx.betterend.config;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BiomeConfigMigrationTest {
    public static void run() throws IOException {
        Path directory = Files.createTempDirectory("betterx-biomes-");
        Path file = directory.resolve("biomes_toggle.json");
        var disabled = ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("betterend", "disabled"));
        var enabled = ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("betterend", "enabled"));
        try {
            Files.writeString(file, """
                    {"biomes": {"disabled": false, "enabled": true}}
                    """);
            var config = new BiomeToggleConfig(directory.toString());
            config.registerBiomes(disabled, enabled);
            check(!config.isEnabled(disabled) && config.isEnabled(enabled), "The existing toggles must be loaded");
            check(config.frequency(disabled) == 1.0f && config.size(disabled) == 1.0f,
                    "Old config files must use neutral multipliers");
            config.save();
            var reopened = new BiomeToggleConfig(directory.toString());
            reopened.registerBiomes(disabled, enabled);
            check(!reopened.isEnabled(disabled) && reopened.isEnabled(enabled), "Saving must keep disabled biomes disabled");

            Files.writeString(file, """
                    {
                      "biomes": {"disabled": false, "enabled": true},
                      "frequency": {"disabled": 5, "enabled": "broken"},
                      "size": {"disabled": 2.5, "enabled": 20}
                    }
                    """);
            var customized = new BiomeToggleConfig(directory.toString());
            customized.registerBiomes(disabled, enabled);
            check(!customized.isEnabled(disabled) && customized.frequency(disabled) == 5.0f
                    && customized.size(disabled) == 2.5f, "Multipliers must load independently of the toggle");
            check(customized.frequency(enabled) == 1.0f && customized.size(enabled) == 4.0f,
                    "Invalid values must be neutral and out-of-range values must be bounded");
        } finally {
            Files.deleteIfExists(file);
            Files.delete(directory);
        }
    }

    private static void check(boolean passed, String message) {
        if (!passed) throw new AssertionError(message);
    }
}
