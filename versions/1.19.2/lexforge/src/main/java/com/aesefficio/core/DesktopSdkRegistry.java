package com.aesefficio.core;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DesktopSdkRegistry {
    private static final Map<String, SdkProvider> PROVIDERS = new LinkedHashMap<>();

    private DesktopSdkRegistry() {}

    public static void register(SdkProvider provider) {
        PROVIDERS.put(provider.id(), provider);
    }

    public static SdkProvider get(String id) {
        return PROVIDERS.get(id);
    }

    public static Collection<SdkProvider> all() {
        return Collections.unmodifiableCollection(PROVIDERS.values());
    }

    public static void registerDesktopProviders() {
        register(new ConfigurableSdkProvider("earnfm_fleetshare", "EarnFM FleetShare", "earnfm-fleetshare"));
        register(new ConfigurableSdkProvider("idlepay", "IdlePay", "idlepay"));
        register(new ConfigurableSdkProvider("honeygain", "Honeygain", "honeygain"));
    }
}
