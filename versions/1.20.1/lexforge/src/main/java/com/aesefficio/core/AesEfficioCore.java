package com.aesefficio.core;

import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(AesEfficioCore.MOD_ID)
public final class AesEfficioCore {
    public static final String MOD_ID = "aesefficio_core";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public AesEfficioCore() {
        LOGGER.info("Aes Efficio Core initialized on {} ({})", Platform.current(), Platform.current().architecture());
        SdkRegistry.PROVIDERS.forEach((id, name) -> LOGGER.info("Provider {} ({}) is registered but requires its official SDK/configuration", name, id));
    }
}
