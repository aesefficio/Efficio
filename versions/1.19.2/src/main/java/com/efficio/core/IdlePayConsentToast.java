package com.efficio.core;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public final class IdlePayConsentToast {
    private static final int WIDTH=320,HEIGHT=164;
    private static boolean visible;
    private IdlePayConsentToast(){}
    public static void show(){visible=true;}
    public static boolean isVisible(){return visible;}
    public static void render(PoseStack pose,int mouseX,int mouseY){if(!visible)return;Minecraft mc=Minecraft.getInstance();int x=Math.max(8,mc.getWindow().getGuiScaledWidth()-WIDTH-10),y=10;GuiComponent.fill(pose,x-2,y-2,x+WIDTH+2,y+HEIGHT+2,0xff87a8cf);GuiComponent.fill(pose,x,y,x+WIDTH,y+HEIGHT,0xff202832);GuiComponent.fill(pose,x,y,x+WIDTH,y+24,0xff344b63);mc.font.draw(pose,"Efficio Core - IdlePay bandwidth sharing",x+10,y+8,0xffffffff);String text="With your permission, IdlePay may route vetted business customers' requests to public websites through your unused internet connection. Aes Efficio may earn per device-hour; this mod does not pay you. IdlePay receives your public IP and basic device information. It does not access your files or home network. Data limits may apply.";int ty=y+32;for(FormattedCharSequence line:mc.font.split(Component.literal(text),WIDTH-20)){mc.font.draw(pose,line,x+10,ty,0xffe7edf4);ty+=10;}int by=y+HEIGHT-24;button(pose,x+10,by,145,"Enable",mouseX,mouseY,0xff3b7953);button(pose,x+165,by,145,"Not now",mouseX,mouseY,0xff68434a);}
    private static void button(PoseStack p,int x,int y,int w,String label,int mx,int my,int color){boolean hover=mx>=x&&mx<x+w&&my>=y&&my<y+20;GuiComponent.fill(p,x,y,x+w,y+20,hover?0xff526579:color);Minecraft.getInstance().font.draw(p,label,x+(w-Minecraft.getInstance().font.width(label))/2,y+6,0xffffffff);}
    public static boolean click(double mx,double my,int button){if(!visible||button!=0)return false;Minecraft mc=Minecraft.getInstance();int x=Math.max(8,mc.getWindow().getGuiScaledWidth()-WIDTH-10),by=10+HEIGHT-24;if(my<by||my>=by+20)return false;if(mx>=x+10&&mx<x+155){IdlePayConfig.setConsent(true);visible=false;return true;}if(mx>=x+165&&mx<x+310){IdlePayConfig.setConsent(false);IdlePaySdkClient.stop();visible=false;return true;}return false;}
}
