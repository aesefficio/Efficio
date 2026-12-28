package com.efficio.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Properties;
import java.util.UUID;

public final class FleetShareConfig {
    private static Path file;
    private FleetShareConfig() { }

    public static synchronized void initialize(Path configDirectory) {
        file = configDirectory.resolve("efficio-fleetshare.properties");
        Properties properties = load();
        if (properties.getProperty("fleetshare.installId", "").isBlank()) {
            properties.setProperty("fleetshare.installId", UUID.randomUUID().toString());
            save(properties);
        }
    }

    public static synchronized String apiKey() { return load().getProperty("fleetshare.apiKey", "").trim(); }
    public static synchronized boolean enabled() { return Boolean.parseBoolean(load().getProperty("fleetshare.enabled", "true")); }
    public static synchronized Boolean consent() {
        String value = load().getProperty("fleetshare.consent", "").trim();
        return value.equalsIgnoreCase("true") ? Boolean.TRUE : value.equalsIgnoreCase("false") ? Boolean.FALSE : null;
    }
    public static synchronized String installId() {
        Properties properties = load();
        String id = properties.getProperty("fleetshare.installId", "").trim();
        if (id.isEmpty()) {
            id = UUID.randomUUID().toString();
            properties.setProperty("fleetshare.installId", id);
            save(properties);
        }
        return id;
    }

    public static synchronized void setConsent(boolean granted, String consentHash, boolean revokePending) {
        Properties properties = load();
        properties.setProperty("fleetshare.consent", Boolean.toString(granted));
        properties.setProperty(granted ? "fleetshare.consent.grantedAt" : "fleetshare.consent.declinedAt", Instant.now().toString());
        properties.setProperty("fleetshare.consent.disclosure", "1");
        if (consentHash != null && !consentHash.isBlank()) properties.setProperty("fleetshare.consent.sha256", consentHash);
        properties.setProperty("fleetshare.consent.revokePending", Boolean.toString(revokePending));
        save(properties);
    }

    public static synchronized boolean revokePending() {
        return Boolean.parseBoolean(load().getProperty("fleetshare.consent.revokePending", "false"));
    }

    public static synchronized void clearRevokePending() {
        Properties properties = load();
        properties.setProperty("fleetshare.consent.revokePending", "false");
        save(properties);
    }

    private static Properties load() {
        Properties properties = new Properties();
        properties.setProperty("fleetshare.apiKey", "");
        properties.setProperty("fleetshare.enabled", "true");
        properties.setProperty("fleetshare.consent", "");
        properties.setProperty("fleetshare.consent.revokePending", "false");
        if (file == null) file = Path.of("config", "efficio-fleetshare.properties");
        try {
            Files.createDirectories(file.getParent());
            if (Files.isRegularFile(file)) {
                try (InputStream input = Files.newInputStream(file)) { properties.load(input); }
            } else {
                save(properties);
            }
        } catch (IOException exception) {
            EfficioCoreMod.LOGGER.error("Could not load FleetShare config: {}", exception.getMessage());
        }
        return properties;
    }

    private static void save(Properties properties) {
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream output = Files.newOutputStream(file)) {
                properties.store(output, "FleetShare. Set fleetshare.apiKey from your EarnFM dashboard. Do not commit this file.");
            }
        } catch (IOException exception) {
            EfficioCoreMod.LOGGER.error("Could not save FleetShare config: {}", exception.getMessage());
        }
    }
}
