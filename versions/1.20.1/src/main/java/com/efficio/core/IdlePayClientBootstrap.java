package com.efficio.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;

import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class IdlePayClientBootstrap {
    private static final ScheduledExecutorService EXECUTOR = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "efficio-sharing-watch");
        thread.setDaemon(true);
        return thread;
    });
    private static boolean idlePayPromptShown;
    private static boolean fleetSharePromptShown;

    private IdlePayClientBootstrap() { }

    public static void start(Path config) {
        EXECUTOR.scheduleAtFixedRate(() -> {
            try { Minecraft.getInstance().execute(() -> tick(config)); }
            catch (Throwable ignored) { }
        }, 3, 1, TimeUnit.SECONDS);
    }

    private static void tick(Path config) {
        Minecraft minecraft = Minecraft.getInstance();
        IdlePayConfig.Settings idlePay = IdlePayConfig.read();
        IdlePaySdkClient.update(config, idlePay);
        FleetShareClient.update(config, "1.20.1", "forge");

        if (!(minecraft.screen instanceof TitleScreen)) return;
        if (!idlePayPromptShown && idlePay.enabled && idlePay.consent == null) {
            idlePayPromptShown = true;
            IdlePayConsentToast.show();
            return;
        }
        boolean idlePayDecisionKnown = idlePay.consent != null || !idlePay.enabled;
        if (idlePayDecisionKnown && FleetShareConfig.enabled() && !fleetSharePromptShown && FleetShareConfig.consent() == null) {
            fleetSharePromptShown = true;
            FleetShareConsentToast.show();
        }
    }
}
