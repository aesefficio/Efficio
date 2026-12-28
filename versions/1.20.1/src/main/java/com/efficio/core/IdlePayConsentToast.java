package com.efficio.core;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;

public final class IdlePayConsentToast {
    private static final int WIDTH = 320;
    private static final int HEIGHT = 156;
    private static boolean visible;

    private IdlePayConsentToast() { }

    public static void show() { visible = true; }
    public static boolean isVisible() { return visible; }

    public static void render(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!visible) return;
        int x = Math.max(8, Minecraft.getInstance().getWindow().getGuiScaledWidth() - WIDTH - 10);
        int y = 10;
        graphics.fill(x - 2, y - 2, x + WIDTH + 2, y + HEIGHT + 2, 0xff87a8cf);
        graphics.fill(x, y, x + WIDTH, y + HEIGHT, 0xff202832);
        graphics.fill(x, y, x + WIDTH, y + 24, 0xff344b63);
        graphics.drawString(Minecraft.getInstance().font, "Efficio Core - Connection sharing", x + 10, y + 8, 0xffffffff);

        int dailyLimit = IdlePayConfig.read().maxDailyMB;
        String disclosure = "IdlePay routes approved business customers' requests to public websites through your internet connection. "
                + "Aes Efficio may earn per device-hour; this mod does not pay you. IdlePay receives your public IP and basic "
                + "device information. IdlePay says customer traffic cannot reach your files or local network. Disable sharing "
                + "any time in config. Daily limit: " + dailyLimit + " MB. "
                + "Details: idlepay.io/sharing-agreement";
        int textY = y + 32;
        for (var line : Minecraft.getInstance().font.split(net.minecraft.network.chat.Component.literal(disclosure), WIDTH - 20)) {
            graphics.drawString(Minecraft.getInstance().font, line, x + 10, textY, 0xffe7edf4);
            textY += 9;
        }

        int buttonY = y + HEIGHT - 25;
        drawButton(graphics, x + 10, buttonY, 145, "Agree & enable", mouseX, mouseY, 0xff3b7953);
        drawButton(graphics, x + 165, buttonY, 145, "Disagree", mouseX, mouseY, 0xff68434a);
    }

    private static void drawButton(GuiGraphics graphics, int x, int y, int width, String label,
                                   int mouseX, int mouseY, int color) {
        boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + 20;
        graphics.fill(x, y, x + width, y + 20, hovered ? 0xff526579 : color);
        graphics.drawString(Minecraft.getInstance().font, label,
                x + (width - Minecraft.getInstance().font.width(label)) / 2, y + 6, 0xffffffff);
    }

    public static boolean click(double mouseX, double mouseY, int button) {
        if (!visible || button != 0) return false;
        int x = Math.max(8, Minecraft.getInstance().getWindow().getGuiScaledWidth() - WIDTH - 10);
        int buttonY = 10 + HEIGHT - 25;
        if (mouseY < buttonY || mouseY >= buttonY + 20) return false;
        if (mouseX >= x + 10 && mouseX < x + 155) {
            IdlePayConfig.setConsent(true);
            visible = false;
            return true;
        }
        if (mouseX >= x + 165 && mouseX < x + 310) {
            IdlePayConfig.setConsent(false);
            IdlePaySdkClient.stop();
            visible = false;
            return true;
        }
        return false;
    }
}
