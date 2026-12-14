package org.betterx.betterend.config;

import com.mojang.serialization.MapCodec;

import org.betterx.betterend.BetterEnd;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

public final class FarmersDelightConfig {
    private static final String KEY = "farmers_delight";
    private static final boolean ENABLED = load(net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get()
            .resolve("betterend").resolve("integrations.properties"));

    private FarmersDelightConfig() {
    }

    public static boolean isEnabled() {
        return ENABLED;
    }

    public static void registerCondition(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.CONDITION_CODECS, BetterEnd.C.mk("farmers_delight_enabled"), () -> EnabledCondition.CODEC);
    }

    private record EnabledCondition() implements ICondition {
        private static final MapCodec<EnabledCondition> CODEC = MapCodec.unit(new EnabledCondition());

        @Override
        public boolean test(IContext context) {
            return isEnabled() && ModList.get().isLoaded("farmersdelight");
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }
    }

    static boolean load(Path config) {
        try {
            if (Files.notExists(config)) {
                Files.createDirectories(config.getParent());
                try {
                    Files.writeString(config, """
                            # Registers BetterEnd cabinets and knives when Farmer's Delight is installed.
                            # Restart the game or server after changing this setting.
                            # Disabling it removes those blocks and items from existing worlds.
                            farmers_delight=true
                            """, StandardOpenOption.CREATE_NEW);
                } catch (FileAlreadyExistsException ignored) {
                    // Another instance created the config first.
                }
            }

            Properties values = new Properties();
            try (var reader = Files.newBufferedReader(config)) {
                values.load(reader);
            }
            String value = values.getProperty(KEY, "true").strip();
            if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
                throw new IllegalStateException(KEY + " must be true or false in " + config);
            }
            return Boolean.parseBoolean(value);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + config, e);
        }
    }
}
