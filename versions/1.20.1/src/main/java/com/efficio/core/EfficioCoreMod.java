package com.efficio.core;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.file.Path;

@Mod(EfficioCoreMod.MOD_ID)
public final class EfficioCoreMod {
    public static final String MOD_ID="efficio";
    public static final Logger LOGGER=LoggerFactory.getLogger(MOD_ID);
    public EfficioCoreMod(){LOGGER.info("Efficio initialized for Forge 1.20.1");TelemetryClient.start("1.20.1");Path config=FMLPaths.CONFIGDIR.get();IdlePayConfig.initialize(config);if(FMLEnvironment.dist==Dist.CLIENT)IdlePayClientBootstrap.start(config);}
}
