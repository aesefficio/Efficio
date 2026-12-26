package com.efficio.core;

import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(EfficioCoreMod.MOD_ID)
public final class EfficioCoreMod {
    public static final String MOD_ID = "efficio_core";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public EfficioCoreMod() {
        LOGGER.info("Efficio Core initialized on {} ({})", Platform.current(), Platform.current().architecture());
        TelemetryClient.start("1.19.2");
    }
}
