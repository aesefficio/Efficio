package com.aesefficio.core;

import java.util.Locale;

public enum Platform {
    WINDOWS,
    LINUX,
    MACOS,
    UNKNOWN;

    public static Platform current() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) return WINDOWS;
        if (os.contains("mac") || os.contains("darwin")) return MACOS;
        if (os.contains("nux") || os.contains("nix") || os.contains("aix")) return LINUX;
        return UNKNOWN;
    }

    public String architecture() {
        return System.getProperty("os.arch", "unknown");
    }
}
