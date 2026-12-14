package org.betterx.betterend.config;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

public final class FarmersDelightConfig {
    private static final String KEY = "farmers_delight";
    private static final boolean ENABLED = load(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir()
            .resolve("betterend").resolve("integrations.properties"));

    private FarmersDelightConfig() {
    }

    public static boolean isEnabled() {
        return ENABLED;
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
