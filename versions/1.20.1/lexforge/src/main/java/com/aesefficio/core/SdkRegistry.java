package com.aesefficio.core;

import java.util.Map;
import java.util.LinkedHashMap;

public final class SdkRegistry {
    public static final Map<String, String> PROVIDERS = new LinkedHashMap<>();
    static {
        PROVIDERS.put("earnfm_fleetshare", "EarnFM FleetShare");
        PROVIDERS.put("idlepay", "IdlePay");
        PROVIDERS.put("honeygain", "Honeygain");
    }
    private SdkRegistry() {}
}
