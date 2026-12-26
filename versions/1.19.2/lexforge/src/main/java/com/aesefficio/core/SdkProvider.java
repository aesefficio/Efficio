package com.aesefficio.core;

import java.util.Optional;

public interface SdkProvider {
    String id();
    String displayName();
    boolean isAvailable();
    ProviderStatus status();
    void start() throws Exception;
    void stop() throws Exception;
    Optional<String> configurationHint();
}
