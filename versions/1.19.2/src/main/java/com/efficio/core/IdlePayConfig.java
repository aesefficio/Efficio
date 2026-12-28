package com.efficio.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Properties;

public final class IdlePayConfig {
    private static Path file;
    private IdlePayConfig() {}

    public static synchronized void initialize(Path configDirectory) {
        file = configDirectory.resolve("efficio.properties");
        readProperties();
    }

    public static synchronized Settings read() {
        Properties values = readProperties();
        String consentValue = values.getProperty("idlepay.consent", "").trim();
        Boolean consent = consentValue.equalsIgnoreCase("true") ? Boolean.TRUE
                : consentValue.equalsIgnoreCase("false") ? Boolean.FALSE : null;
        int dailyLimit;
        try { dailyLimit = Integer.parseInt(values.getProperty("idlepay.maxDailyMB", "500")); }
        catch (NumberFormatException ignored) { dailyLimit = 500; }
        return new Settings(Boolean.parseBoolean(values.getProperty("idlepay.enabled", "true")),
                consent, Math.max(0, Math.min(dailyLimit, 500000)));
    }

    public static synchronized void setConsent(boolean agreed) {
        Properties values = readProperties();
        values.setProperty("idlepay.consent", Boolean.toString(agreed));
        values.setProperty(agreed ? "idlepay.consent.acceptedAt" : "idlepay.consent.withdrawnAt", Instant.now().toString());
        if (agreed) values.setProperty("idlepay.consent.disclosure", "1");
        writeProperties(values);
    }

    private static Properties readProperties() {
        Properties values = new Properties();
        values.setProperty("idlepay.enabled", "true");
        values.setProperty("idlepay.maxDailyMB", "500");
        values.setProperty("idlepay.consent", "");
        if (file == null) file = Path.of("config", "efficio.properties");
        try {
            Files.createDirectories(file.getParent());
            if (Files.isRegularFile(file)) try (InputStream in = Files.newInputStream(file)) { values.load(in); }
            else writeProperties(values);
        } catch (IOException exception) {
            EfficioCoreMod.LOGGER.warn("Could not load Efficio settings: {}", exception.getMessage());
        }
        return values;
    }

    private static void writeProperties(Properties values) {
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream out = Files.newOutputStream(file)) { values.store(out, "Efficio Core settings. Set idlepay.enabled=false to disable bandwidth sharing."); }
        } catch (IOException exception) {
            EfficioCoreMod.LOGGER.error("Could not save Efficio settings: {}", exception.getMessage());
        }
    }

    public static final class Settings {
        public final boolean enabled;
        public final Boolean consent;
        public final int maxDailyMB;
        private Settings(boolean enabled, Boolean consent, int maxDailyMB) {
            this.enabled = enabled;
            this.consent = consent;
            this.maxDailyMB = maxDailyMB;
        }
    }
}
