package com.efficio.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import java.util.List;

public final class FleetShareConsentToast {
    private static final int WIDTH=360,COLLAPSED=172,EXPANDED=388;
    private static boolean visible,expanded,pending;
    private static String status="";
    private FleetShareConsentToast(){}
    public static void show(){visible=true;}
    public static boolean isVisible(){return visible;}
    public static void render(GuiGraphics g,int mx,int my){if(!visible)return;Minecraft mc=Minecraft.getInstance();int x=Math.max(8,mc.getWindow().getGuiScaledWidth()-WIDTH-10),y=10,h=expanded?Math.min(EXPANDED,mc.getWindow().getGuiScaledHeight()-20):COLLAPSED,by=y+h-26;g.fill(x-2,y-2,x+WIDTH+2,y+h+2,0xff87a8cf);g.fill(x,y,x+WIDTH,y+h,0xff202832);g.fill(x,y,x+WIDTH,y+25,0xff344b63);g.drawString(mc.font,"Efficio Core - EarnFM FleetShare",x+10,y+8,0xffffffff);
        if(expanded){int ty=y+33,bb=by-7;g.enableScissor(x+8,y+29,x+WIDTH-8,bb);List<FormattedCharSequence> lines=mc.font.split(Component.literal(FleetShareConsent.TEXT),WIDTH-20);for(FormattedCharSequence line:lines){if(ty+9>bb)break;g.drawString(mc.font,line,x+10,ty,0xffe7edf4);ty+=9;}g.disableScissor();}
        else{String text="EarnFM may route encrypted business traffic through your unused connection. This may use your data plan and mobile data. Aes Efficio may earn; this mod does not pay you. You must be 18+ and authorized to share this connection.";int ty=y+34;for(FormattedCharSequence line:mc.font.split(Component.literal(text),WIDTH-20)){g.drawString(mc.font,line,x+10,ty,0xffe7edf4);ty+=10;}if(!FleetShareClient.hasApiKey())g.drawString(mc.font,"API key needed in config/efficio-fleetshare.properties",x+10,ty+2,0xffffcc7a);else if(!FleetShareClient.isReady())g.drawString(mc.font,FleetShareClient.status(),x+10,ty+2,0xffffcc7a);}
        if(!status.isBlank())g.drawString(mc.font,status,x+10,by-12,0xffffcc7a);if(!expanded){button(g,x+8,by,105,"Enable",mx,my,0xff3b7953,pending);button(g,x+119,by,112,"Read more",mx,my,0xff40576e,false);button(g,x+237,by,115,"Not now",mx,my,0xff68434a,pending);}else{button(g,x+8,by,105,"Enable",mx,my,0xff3b7953,pending);button(g,x+119,by,112,"Disagree",mx,my,0xff68434a,pending);button(g,x+237,by,115,"Back",mx,my,0xff40576e,pending);}}
    private static void button(GuiGraphics g,int x,int y,int w,String label,int mx,int my,int color,boolean disabled){boolean hover=mx>=x&&mx<x+w&&my>=y&&my<y+20;g.fill(x,y,x+w,y+20,disabled?0xff45484c:hover?0xff526579:color);g.drawString(Minecraft.getInstance().font,label,x+(w-Minecraft.getInstance().font.width(label))/2,y+6,disabled?0xffaaaaaa:0xffffffff);}
    public static boolean click(double mx,double my,int button){if(!visible||button!=0||pending)return false;Minecraft mc=Minecraft.getInstance();int x=Math.max(8,mc.getWindow().getGuiScaledWidth()-WIDTH-10),h=expanded?Math.min(EXPANDED,mc.getWindow().getGuiScaledHeight()-20):COLLAPSED,by=10+h-26;if(my<by||my>=by+20)return false;if(mx>=x+8&&mx<x+113){pending=true;status="Recording consent with EarnFM...";FleetShareClient.requestConsent(true,"1.21.1","neoforge",()->finish("FleetShare enabled after consent"),FleetShareConsentToast::finish);return true;}if(mx>=x+119&&mx<x+231){if(!expanded)expanded=true;else{pending=true;status="Recording choice with EarnFM...";FleetShareClient.requestConsent(false,"1.21.1","neoforge",()->finish("FleetShare declined"),FleetShareConsentToast::finish);}return true;}if(mx>=x+237&&mx<x+352){if(expanded){expanded=false;status="";}else{pending=true;status="Recording choice with EarnFM...";FleetShareClient.requestConsent(false,"1.21.1","neoforge",()->finish("FleetShare declined"),FleetShareConsentToast::finish);}return true;}return false;}
    private static void finish(String result){pending=false;status=result;if(result.equals("FleetShare enabled after consent")||result.equals("FleetShare declined")){visible=false;expanded=false;}}
}
