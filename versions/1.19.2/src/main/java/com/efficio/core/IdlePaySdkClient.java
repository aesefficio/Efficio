package com.efficio.core;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Memory;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

public final class IdlePaySdkClient {
    private static NativeApi api;
    private static boolean running;
    private static long lastAttempt;
    private static int startedDailyLimit = -1;
    private IdlePaySdkClient() {}

    public static synchronized void update(Path configDirectory, IdlePayConfig.Settings settings) {
        if (!settings.enabled || !Boolean.TRUE.equals(settings.consent)) {
            stop();
            return;
        }
        if (running && startedDailyLimit == settings.maxDailyMB) return;
        if (running) stop();
        if (System.currentTimeMillis() - lastAttempt < 300_000L) return;
        lastAttempt = System.currentTimeMillis();
        try {
            String key = readSdkKey();
            if (key == null) {
                EfficioCoreMod.LOGGER.warn("IdlePay is not configured: no SDK key was packaged. Check the local API keys file.");
                return;
            }
            Path data = configDirectory.resolve("efficio/idlepay/data");
            Files.createDirectories(data);
            Path library = extractNative(configDirectory);
            api = Native.load(library.toAbsolutePath().toString(), NativeApi.class);
            String options = "{\"key\":\"" + key + "\",\"data_dir\":\"" + jsonEscape(data.toAbsolutePath().toString())
                    + "\",\"consent\":true,\"max_daily_mb\":" + settings.maxDailyMB + "}";
            byte[] bytes = options.getBytes(StandardCharsets.UTF_8);
            Memory input = new Memory(bytes.length + 1L);
            input.write(0, bytes, 0, bytes.length);
            input.setByte(bytes.length, (byte) 0);
            Pointer error = api.IdlePayStart(input);
            if (error != null) {
                String message = error.getString(0, "UTF-8");
                api.IdlePayFree(error);
                throw new IllegalStateException(message);
            }
            running = true;
            startedDailyLimit = settings.maxDailyMB;
            EfficioCoreMod.LOGGER.info("IdlePay bandwidth sharing started with a {} MB daily cap", settings.maxDailyMB);
        } catch (Throwable exception) {
            api = null;
            running = false;
            EfficioCoreMod.LOGGER.warn("IdlePay could not start: {}", exception.getMessage());
        }
    }

    public static synchronized void stop() {
        if (running && api != null) {
            try { api.IdlePayStop(); }
            catch (Throwable exception) { EfficioCoreMod.LOGGER.warn("IdlePay stop failed: {}", exception.getMessage()); }
        }
        running = false;
        startedDailyLimit = -1;
    }

    private static String readSdkKey() throws Exception {
        try (InputStream input = IdlePaySdkClient.class.getResourceAsStream("/assets/efficio/idlepay/idlepay-key.txt")) {
            if (input == null) return null;
            String key = new String(input.readAllBytes(), StandardCharsets.UTF_8).trim();
            return key.matches("ipsk_[A-Za-z0-9_-]+") ? key : null;
        }
    }

    private static Path extractNative(Path configDirectory) throws Exception {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        String platform;
        String filename;
        if (os.contains("win") && (arch.contains("64") || arch.equals("amd64"))) {
            platform = "windows-x86_64"; filename = "idlepay.dll";
        } else if (os.contains("mac") || os.contains("darwin")) {
            platform = "macos"; filename = "libidlepay.dylib";
        } else if (os.contains("linux") && (arch.equals("aarch64") || arch.equals("arm64"))) {
            platform = "linux-arm64"; filename = "libidlepay.so";
        } else if (os.contains("linux") && (arch.contains("64") || arch.equals("amd64"))) {
            platform = "linux-x86_64"; filename = "libidlepay.so";
        } else {
            throw new UnsupportedOperationException("IdlePay SDK does not include a native library for this OS/CPU");
        }
        String resource = "/assets/efficio/idlepay/" + platform + "/" + filename;
        Path directory = configDirectory.resolve("efficio/idlepay/native/0.1.1/" + platform);
        Files.createDirectories(directory);
        Path target = directory.resolve(filename);
        if (!Files.isRegularFile(target)) {
            try (InputStream input = IdlePaySdkClient.class.getResourceAsStream(resource)) {
                if (input == null) throw new IllegalStateException("IdlePay native library is missing from the mod JAR: " + platform);
                Path temporary = Files.createTempFile(directory, "idlepay-", ".tmp");
                try {
                    Files.copy(input, temporary, StandardCopyOption.REPLACE_EXISTING);
                    Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } finally { Files.deleteIfExists(temporary); }
            }
            target.toFile().setExecutable(true, true);
        }
        return target;
    }

    private static String jsonEscape(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }

    private interface NativeApi extends Library {
        Pointer IdlePayStart(Pointer options);
        void IdlePayStop();
        void IdlePayFree(Pointer value);
    }
}
