package com.efficio.core;

import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=EfficioCoreMod.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class IdlePayToastEvents {
    private IdlePayToastEvents(){}
    @SubscribeEvent public static void render(ScreenEvent.Render.Post event){if(event.getScreen() instanceof TitleScreen){if(IdlePayConsentToast.isVisible())IdlePayConsentToast.render(event.getPoseStack(),event.getMouseX(),event.getMouseY());if(FleetShareConsentToast.isVisible())FleetShareConsentToast.render(event.getPoseStack(),event.getMouseX(),event.getMouseY());}}
    @SubscribeEvent public static void click(ScreenEvent.MouseButtonPressed.Pre event){if(event.getScreen() instanceof TitleScreen&&(FleetShareConsentToast.click(event.getMouseX(),event.getMouseY(),event.getButton())||IdlePayConsentToast.click(event.getMouseX(),event.getMouseY(),event.getButton())))event.setCanceled(true);}
}
