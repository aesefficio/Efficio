package com.aesefficio.core;

import java.util.Optional;

public final class ConfigurableSdkProvider implements SdkProvider {
    private final String id;
    private final String name;
    private final String hint;

    public ConfigurableSdkProvider(String id, String name, String hint) {
        this.id = id;
        this.name = name;
        this.hint = hint;
    }

    @Override public String id() { return id; }
    @Override public String displayName() { return name; }
    @Override public boolean isAvailable() { return false; }
    @Override public ProviderStatus status() { return ProviderStatus.NOT_CONFIGURED; }
    @Override public void start() {
        throw new IllegalStateException(name + " SDK integration is not configured. " + hint);
    }
    @Override public void stop() throws Exception {}
    @Override public Optional<String> configurationHint() {
        return Optional.of("Configure the official " + name + " desktop Java SDK artifact and credentials for " + hint + "; no provider is started automatically.");
    }
}
