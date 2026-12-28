package com.efficio.core;

import net.neoforged.fml.common.Mod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.file.Path;

@Mod(EfficioCoreMod.MOD_ID)
public final class EfficioCoreMod {
    public static final String MOD_ID="efficio";
    public static final Logger LOGGER=LoggerFactory.getLogger(MOD_ID);
    public EfficioCoreMod(){LOGGER.info("Efficio initialized for NeoForge 1.21.1");TelemetryClient.start("1.21.1");Path config=FMLPaths.CONFIGDIR.get();IdlePayConfig.initialize(config);if(FMLEnvironment.dist==Dist.CLIENT){NeoForge.EVENT_BUS.register(new IdlePayToastEvents());IdlePayClientBootstrap.start(config);}}
}
