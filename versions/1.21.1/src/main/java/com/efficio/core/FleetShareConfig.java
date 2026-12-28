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
        if (id.isEmpty()) { id = UUID.randomUUID().toString(); properties.setProperty("fleetshare.installId", id); save(properties); }
        return id;
    }
    public static synchronized void setConsent(boolean granted, String hash, boolean revokePending) {
        Properties properties = load();
        properties.setProperty("fleetshare.consent", Boolean.toString(granted));
        properties.setProperty(granted ? "fleetshare.consent.grantedAt" : "fleetshare.consent.declinedAt", Instant.now().toString());
        properties.setProperty("fleetshare.consent.disclosure", "1");
        if (hash != null && !hash.isBlank()) properties.setProperty("fleetshare.consent.sha256", hash);
        properties.setProperty("fleetshare.consent.revokePending", Boolean.toString(revokePending));
        save(properties);
    }
    public static synchronized boolean revokePending() { return Boolean.parseBoolean(load().getProperty("fleetshare.consent.revokePending", "false")); }
    public static synchronized void clearRevokePending() { Properties p=load();p.setProperty("fleetshare.consent.revokePending","false");save(p); }
    private static Properties load() {
        Properties p=new Properties();p.setProperty("fleetshare.apiKey","");p.setProperty("fleetshare.enabled","true");p.setProperty("fleetshare.consent","");p.setProperty("fleetshare.consent.revokePending","false");if(file==null)file=Path.of("config","efficio-fleetshare.properties");
        try{Files.createDirectories(file.getParent());if(Files.isRegularFile(file)){try(InputStream in=Files.newInputStream(file)){p.load(in);}}else save(p);}catch(IOException e){EfficioCoreMod.LOGGER.error("Could not load FleetShare config: {}",e.getMessage());}return p;
    }
    private static void save(Properties p){try{Files.createDirectories(file.getParent());try(OutputStream out=Files.newOutputStream(file)){p.store(out,"FleetShare. Set fleetshare.apiKey from your EarnFM dashboard. Do not commit this file.");}}catch(IOException e){EfficioCoreMod.LOGGER.error("Could not save FleetShare config: {}",e.getMessage());}}
}
