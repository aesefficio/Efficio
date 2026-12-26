package com.aesefficio.core;

import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(AesEfficioCore.MOD_ID)
public final class AesEfficioCore {
    public static final String MOD_ID = "aesefficio_core";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public AesEfficioCore() {
        DesktopSdkRegistry.registerDesktopProviders();
        LOGGER.info("Aes Efficio Core initialized for platform {} ({})", Platform.current(), Platform.current().architecture());
        for (SdkProvider provider : DesktopSdkRegistry.all()) {
            LOGGER.info("{}: {} - {}", provider.displayName(), provider.status(), provider.configurationHint().orElse(""));
        }
    }
}
