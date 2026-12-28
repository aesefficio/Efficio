package com.efficio.core;

import com.fleet.FleetSdk;
import net.minecraft.client.Minecraft;

import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public final class FleetShareClient {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "efficio-fleetshare-sdk");
        thread.setDaemon(true);
        return thread;
    });
    private static final AtomicBoolean INITIALIZING = new AtomicBoolean();
    private static volatile FleetSdk sdk;
    private static volatile String status = "Waiting for configuration";
    private static volatile boolean running;
    private static volatile String configuredKey = "";
    private static boolean shutdownHookInstalled;

    private FleetShareClient() { }

    public static boolean hasApiKey() { return !FleetShareConfig.apiKey().isBlank(); }
    public static boolean isReady() { return sdk != null && sdk.isInitialized(); }
    public static String status() { return status; }

    public static void update(Path configDirectory, String minecraftVersion, String loader) {
        FleetShareConfig.initialize(configDirectory);
        String key = FleetShareConfig.apiKey();
        if (key.isBlank()) {
            status = "Add your EarnFM API key to config/efficio-fleetshare.properties";
            if (running) stopAndRevoke();
            return;
        }
        if (!key.equals(configuredKey)) {
            if (running) stopAndRevoke();
            sdk = null;
            configuredKey = key;
        }
        if (sdk == null && INITIALIZING.compareAndSet(false, true)) {
            status = "Preparing FleetShare SDK...";
            EXECUTOR.execute(() -> initializeSdk(configDirectory, minecraftVersion, loader));
            return;
        }
        if (sdk == null || !sdk.isInitialized()) return;

        if (!FleetShareConfig.enabled()) {
            if (running || Boolean.TRUE.equals(FleetShareConfig.consent())) stopAndRevoke();
            else status = "FleetShare is disabled in config";
            return;
        }
        if (FleetShareConfig.revokePending()) {
            EXECUTOR.execute(() -> sendPendingRevoke(minecraftVersion, loader));
            return;
        }
        if (Boolean.TRUE.equals(FleetShareConfig.consent()) && !running) {
            EXECUTOR.execute(FleetShareClient::startSharing);
        }
    }

    private static void initializeSdk(Path configDirectory, String minecraftVersion, String loader) {
        try {
            Path dataDirectory = configDirectory.resolve("efficio/fleetshare");
            FleetSdk candidate = new FleetSdk(configuredKey, "Efficio Core Minecraft", false, dataDirectory.toAbsolutePath().toString());
            if (!candidate.initialize()) throw new IllegalStateException("FleetShare SDK initialization failed");
            sdk = candidate;
            status = "FleetShare SDK ready";
            installShutdownHook();
            if (FleetShareConfig.revokePending()) sendPendingRevoke(minecraftVersion, loader);
            else if (Boolean.TRUE.equals(FleetShareConfig.consent()) && FleetShareConfig.enabled()) startSharing();
        } catch (Throwable exception) {
            status = "FleetShare initialization failed: " + safeMessage(exception);
            EfficioCoreMod.LOGGER.error("FleetShare SDK initialization failed: {}", safeMessage(exception));
        } finally {
            INITIALIZING.set(false);
        }
    }

    public static void requestConsent(boolean grant, String minecraftVersion, String loader, Runnable success, java.util.function.Consumer<String> failure) {
        if (!grant && (sdk == null || !sdk.isInitialized())) {
            FleetShareConfig.setConsent(false, null, true);
            status = "Declined; revoke will be recorded when the SDK key is configured";
            success.run();
            return;
        }
        if (sdk == null || !sdk.isInitialized()) {
            failure.accept(status);
            return;
        }
        EXECUTOR.execute(() -> {
            try {
                String action = grant ? "grant" : "revoke";
                boolean recorded = sdk.storeConsent(FleetShareConsent.TEXT, null, action,
                        FleetShareConsent.metadata(minecraftVersion, loader));
                if (!recorded) throw new IllegalStateException("EarnFM did not confirm the consent record");
                FleetShareConfig.setConsent(grant, FleetShareConsent.sha256(), false);
                if (grant) {
                    status = "Consent recorded; starting FleetShare";
                    startSharing();
                } else {
                    stopSdkOnly();
                    status = "FleetShare consent revoked";
                }
                Minecraft.getInstance().execute(success);
            } catch (Throwable exception) {
                status = "Could not record FleetShare consent: " + safeMessage(exception);
                EfficioCoreMod.LOGGER.warn("Could not record FleetShare consent: {}", safeMessage(exception));
                Minecraft.getInstance().execute(() -> failure.accept(status));
            }
        });
    }

    private static void startSharing() {
        if (sdk == null || running || !FleetShareConfig.enabled() || !Boolean.TRUE.equals(FleetShareConfig.consent())) return;
        try {
            if (!sdk.startSdk()) throw new IllegalStateException("FleetShare refused to start");
            running = true;
            status = "FleetShare bandwidth sharing is active";
            EfficioCoreMod.LOGGER.info("FleetShare SDK started after recorded user consent");
        } catch (Throwable exception) {
            status = "FleetShare could not start: " + safeMessage(exception);
            EfficioCoreMod.LOGGER.warn("FleetShare could not start: {}", safeMessage(exception));
        }
    }

    private static void stopAndRevoke() {
        if (sdk == null || !sdk.isInitialized()) {
            FleetShareConfig.setConsent(false, null, true);
            stopSdkOnly();
            return;
        }
        try {
            if (Boolean.TRUE.equals(FleetShareConfig.consent())) {
                boolean recorded = sdk.storeConsent(FleetShareConsent.TEXT, null, "revoke",
                        FleetShareConsent.metadata("unknown", "unknown"));
                FleetShareConfig.setConsent(false, FleetShareConsent.sha256(), !recorded);
            }
        } catch (Throwable exception) {
            FleetShareConfig.setConsent(false, FleetShareConsent.sha256(), true);
            EfficioCoreMod.LOGGER.warn("FleetShare revoke will be retried: {}", safeMessage(exception));
        }
        stopSdkOnly();
    }

    private static void sendPendingRevoke(String minecraftVersion, String loader) {
        if (sdk == null || !sdk.isInitialized() || !FleetShareConfig.revokePending()) return;
        try {
            if (sdk.storeConsent(FleetShareConsent.TEXT, null, "revoke", FleetShareConsent.metadata(minecraftVersion, loader))) {
                FleetShareConfig.clearRevokePending();
                status = "FleetShare consent revocation recorded";
            }
        } catch (Throwable exception) {
            EfficioCoreMod.LOGGER.warn("FleetShare revoke will be retried: {}", safeMessage(exception));
        }
    }

    private static void stopSdkOnly() {
        if (sdk != null && running) {
            try { sdk.stopSdk(); }
            catch (Throwable exception) { EfficioCoreMod.LOGGER.warn("FleetShare stop failed: {}", safeMessage(exception)); }
        }
        running = false;
    }

    private static synchronized void installShutdownHook() {
        if (shutdownHookInstalled) return;
        shutdownHookInstalled = true;
        Runtime.getRuntime().addShutdownHook(new Thread(FleetShareClient::stopSdkOnly, "efficio-fleetshare-shutdown"));
    }

    private static String safeMessage(Throwable exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? exception.getClass().getSimpleName() : message.replaceAll("(?i)(apikey|api_key|key)=?[^&\\s]+", "$1=[redacted]");
    }
}
