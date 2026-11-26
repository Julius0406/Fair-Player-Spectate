package com.advancedspectate.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class SpectateConfig {
    private static final String FILE_NAME = "advancedspectate.properties";
    private static volatile double maxDistance = 0.0;

    private SpectateConfig() {}

    public static double maxDistance() {
        return maxDistance;
    }

    public static void load(Path configDirectory) {
        Path file = configDirectory.resolve(FILE_NAME);
        Properties properties = new Properties();
        try {
            Files.createDirectories(configDirectory);
            if (Files.exists(file)) {
                try (var input = Files.newInputStream(file)) {
                    properties.load(input);
                }
            } else {
                properties.setProperty("maxSpectateDistance", "0.0");
                try (var output = Files.newOutputStream(file)) {
                    properties.store(output, "Fair Player Spectate configuration");
                }
            }
            double parsed = Double.parseDouble(properties.getProperty("maxSpectateDistance", "0.0").trim());
            maxDistance = Double.isFinite(parsed) ? Math.max(0.0, Math.min(1_000_000.0, parsed)) : 0.0;
        } catch (IOException | NumberFormatException exception) {
            maxDistance = 0.0;
            System.err.println("[Fair Player Spectate] Could not load config; using unlimited distance: " + exception.getMessage());
        }
    }
}
