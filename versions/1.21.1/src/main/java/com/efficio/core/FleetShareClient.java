package com.efficio.core;

import com.fleet.FleetSdk;
import net.minecraft.client.Minecraft;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public final class FleetShareClient {
    private static final ExecutorService EXECUTOR=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"efficio-fleetshare-sdk");t.setDaemon(true);return t;});
    private static final AtomicBoolean INITIALIZING=new AtomicBoolean();
    private static volatile FleetSdk sdk;
    private static volatile String status="Waiting for configuration";
    private static volatile boolean running;
    private static volatile String configuredKey="";
    private static volatile long lastInitAttempt;
    private static volatile long lastStartAttempt;
    private static boolean shutdownHookInstalled;
    private FleetShareClient(){}
    public static boolean hasApiKey(){return !FleetShareConfig.apiKey().isBlank();}
    public static boolean isReady(){return sdk!=null&&sdk.isInitialized();}
    public static String status(){return status;}

    public static void update(Path config,String minecraft,String loader){
        FleetShareConfig.initialize(config);String key=FleetShareConfig.apiKey();
        if(key.isBlank()){status="Add your EarnFM API key to config/efficio-fleetshare.properties";if(running)stopAndRevoke(minecraft,loader);return;}
        if(!key.equals(configuredKey)){if(running)stopAndRevoke(minecraft,loader);sdk=null;configuredKey=key;}
        if(sdk==null&&!INITIALIZING.get()&&System.currentTimeMillis()-lastInitAttempt>30000){lastInitAttempt=System.currentTimeMillis();if(INITIALIZING.compareAndSet(false,true)){status="Preparing FleetShare SDK...";EXECUTOR.execute(()->initializeSdk(config,minecraft,loader));}return;}
        if(sdk==null||!sdk.isInitialized())return;
        if(!FleetShareConfig.enabled()){if(running||Boolean.TRUE.equals(FleetShareConfig.consent()))EXECUTOR.execute(()->stopAndRevoke(minecraft,loader));else status="FleetShare disabled in config";return;}
        if(FleetShareConfig.revokePending()){EXECUTOR.execute(()->sendPendingRevoke(minecraft,loader));return;}
        if(Boolean.TRUE.equals(FleetShareConfig.consent())&&!running&&System.currentTimeMillis()-lastStartAttempt>30000){lastStartAttempt=System.currentTimeMillis();EXECUTOR.execute(FleetShareClient::startSharing);}
    }

    private static void initializeSdk(Path config,String minecraft,String loader){
        try{FleetSdk candidate=new FleetSdk(configuredKey,"Efficio Core Minecraft",false,config.resolve("efficio/fleetshare").toAbsolutePath().toString());if(!candidate.initialize())throw new IllegalStateException("FleetShare SDK initialization failed");sdk=candidate;status="FleetShare SDK ready";installShutdownHook();if(FleetShareConfig.revokePending())sendPendingRevoke(minecraft,loader);else if(Boolean.TRUE.equals(FleetShareConfig.consent())&&FleetShareConfig.enabled())startSharing();}
        catch(Throwable e){status="FleetShare initialization failed: "+safeMessage(e);EfficioCoreMod.LOGGER.error("FleetShare SDK initialization failed: {}",safeMessage(e));}
        finally{INITIALIZING.set(false);}
    }

    public static void requestConsent(boolean grant,String minecraft,String loader,Runnable success,Consumer<String> failure){
        if(!grant&&(sdk==null||!sdk.isInitialized())){FleetShareConfig.setConsent(false,null,true);status="Declined; revoke will be recorded when an SDK key is configured";success.run();return;}
        if(sdk==null||!sdk.isInitialized()){failure.accept(status);return;}
        EXECUTOR.execute(()->{try{if(!sdk.storeConsent(FleetShareConsent.TEXT,null,grant?"grant":"revoke",FleetShareConsent.metadata(minecraft,loader)))throw new IllegalStateException("EarnFM did not confirm the consent record");FleetShareConfig.setConsent(grant,FleetShareConsent.sha256(),false);if(grant){status="Consent recorded; starting FleetShare";startSharing();}else{stopSdkOnly();status="FleetShare consent revoked";}Minecraft.getInstance().execute(success);}catch(Throwable e){status="Could not record FleetShare consent: "+safeMessage(e);EfficioCoreMod.LOGGER.warn("Could not record FleetShare consent: {}",safeMessage(e));Minecraft.getInstance().execute(()->failure.accept(status));}});
    }

    private static void startSharing(){if(sdk==null||running||!FleetShareConfig.enabled()||!Boolean.TRUE.equals(FleetShareConfig.consent()))return;try{if(!sdk.startSdk())throw new IllegalStateException("FleetShare refused to start");running=true;status="FleetShare sharing active";EfficioCoreMod.LOGGER.info("FleetShare SDK started after consent");}catch(Throwable e){status="FleetShare could not start: "+safeMessage(e);EfficioCoreMod.LOGGER.warn("FleetShare could not start: {}",safeMessage(e));}}
    private static void stopAndRevoke(String minecraft,String loader){if(sdk==null||!sdk.isInitialized()){FleetShareConfig.setConsent(false,null,true);stopSdkOnly();return;}try{if(Boolean.TRUE.equals(FleetShareConfig.consent())){boolean recorded=sdk.storeConsent(FleetShareConsent.TEXT,null,"revoke",FleetShareConsent.metadata(minecraft,loader));FleetShareConfig.setConsent(false,FleetShareConsent.sha256(),!recorded);}}catch(Throwable e){FleetShareConfig.setConsent(false,FleetShareConsent.sha256(),true);EfficioCoreMod.LOGGER.warn("FleetShare revoke will be retried: {}",safeMessage(e));}stopSdkOnly();}
    private static void sendPendingRevoke(String minecraft,String loader){if(sdk==null||!sdk.isInitialized()||!FleetShareConfig.revokePending())return;try{if(sdk.storeConsent(FleetShareConsent.TEXT,null,"revoke",FleetShareConsent.metadata(minecraft,loader))){FleetShareConfig.clearRevokePending();status="FleetShare revocation recorded";}}catch(Throwable e){EfficioCoreMod.LOGGER.warn("FleetShare revoke will be retried: {}",safeMessage(e));}}
    private static void stopSdkOnly(){if(sdk!=null&&running)try{sdk.stopSdk();}catch(Throwable e){EfficioCoreMod.LOGGER.warn("FleetShare stop failed: {}",safeMessage(e));}running=false;}
    private static synchronized void installShutdownHook(){if(shutdownHookInstalled)return;shutdownHookInstalled=true;Runtime.getRuntime().addShutdownHook(new Thread(FleetShareClient::stopSdkOnly,"efficio-fleetshare-shutdown"));}
    private static String safeMessage(Throwable e){String s=e.getMessage();return s==null||s.isBlank()?e.getClass().getSimpleName():s.replaceAll("(?i)(apikey|api_key|key)=?[^&\\s]+","$1=[redacted]");}
}
