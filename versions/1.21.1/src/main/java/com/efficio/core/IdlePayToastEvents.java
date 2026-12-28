package com.efficio.core;

import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

public final class IdlePayToastEvents {
    @SubscribeEvent
    public void onScreenRender(ScreenEvent.Render.Post event) {
        if (event.getScreen() instanceof TitleScreen) {
            if (IdlePayConsentToast.isVisible()) IdlePayConsentToast.render(event.getGuiGraphics(), event.getMouseX(), event.getMouseY());
            if (FleetShareConsentToast.isVisible()) FleetShareConsentToast.render(event.getGuiGraphics(), event.getMouseX(), event.getMouseY());
        }
    }

    @SubscribeEvent
    public void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getScreen() instanceof TitleScreen) {
            if (FleetShareConsentToast.click(event.getMouseX(), event.getMouseY(), event.getButton())
                || IdlePayConsentToast.click(event.getMouseX(), event.getMouseY(), event.getButton())) event.setCanceled(true);
        }
    }
}
