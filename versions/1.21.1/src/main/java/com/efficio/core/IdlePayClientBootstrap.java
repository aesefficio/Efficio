package com.efficio.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class IdlePayClientBootstrap {
    private static final ScheduledExecutorService EXECUTOR=Executors.newSingleThreadScheduledExecutor(r->{Thread t=new Thread(r,"efficio-sharing-watch");t.setDaemon(true);return t;});
    private static boolean idlePromptShown,fleetPromptShown;
    private IdlePayClientBootstrap(){}
    public static void start(Path config){EXECUTOR.scheduleAtFixedRate(()->{try{Minecraft.getInstance().execute(()->tick(config));}catch(Throwable ignored){}},3,1,TimeUnit.SECONDS);}
    private static void tick(Path config){Minecraft mc=Minecraft.getInstance();IdlePayConfig.Settings idle=IdlePayConfig.read();IdlePaySdkClient.update(config,idle);FleetShareClient.update(config,"1.21.1","neoforge");if(!(mc.screen instanceof TitleScreen))return;if(!idlePromptShown&&idle.enabled&&idle.consent==null){idlePromptShown=true;IdlePayConsentToast.show();return;}if((idle.consent!=null||!idle.enabled)&&FleetShareConfig.enabled()&&!fleetPromptShown&&FleetShareConfig.consent()==null){fleetPromptShown=true;FleetShareConsentToast.show();}}
}
