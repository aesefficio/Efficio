package com.efficio.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public final class FleetShareConsentToast {
    private static final int WIDTH = 360;
    private static final int COLLAPSED_HEIGHT = 172;
    private static final int EXPANDED_HEIGHT = 388;
    private static boolean visible;
    private static boolean expanded;
    private static boolean requestPending;
    private static String status = "";

    private FleetShareConsentToast() { }

    public static void show() { visible = true; }
    public static boolean isVisible() { return visible; }

    public static void render(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!visible) return;
        Minecraft minecraft = Minecraft.getInstance();
        int x = Math.max(8, minecraft.getWindow().getGuiScaledWidth() - WIDTH - 10);
        int y = 10;
        int height = expanded ? Math.min(EXPANDED_HEIGHT, minecraft.getWindow().getGuiScaledHeight() - 20) : COLLAPSED_HEIGHT;
        int buttonY = y + height - 26;

        graphics.fill(x - 2, y - 2, x + WIDTH + 2, y + height + 2, 0xff87a8cf);
        graphics.fill(x, y, x + WIDTH, y + height, 0xff202832);
        graphics.fill(x, y, x + WIDTH, y + 25, 0xff344b63);
        graphics.drawString(minecraft.font, "Efficio Core - EarnFM FleetShare", x + 10, y + 8, 0xffffffff);

        if (expanded) {
            int textY = y + 33;
            int bodyBottom = buttonY - 7;
            graphics.enableScissor(x + 8, y + 29, x + WIDTH - 8, bodyBottom);
            List<FormattedCharSequence> lines = minecraft.font.split(Component.literal(FleetShareConsent.TEXT), WIDTH - 20);
            for (FormattedCharSequence line : lines) {
                if (textY + 9 > bodyBottom) break;
                graphics.drawString(minecraft.font, line, x + 10, textY, 0xffe7edf4);
                textY += 9;
            }
            graphics.disableScissor();
        } else {
            String summary = "EarnFM may route encrypted business traffic through your unused connection. "
                    + "This can use your data plan and mobile data. Aes Efficio may earn; you are not paid by this mod. "
                    + "You must be 18+ and authorized to share this connection.";
            int textY = y + 34;
            for (FormattedCharSequence line : minecraft.font.split(Component.literal(summary), WIDTH - 20)) {
                graphics.drawString(minecraft.font, line, x + 10, textY, 0xffe7edf4);
                textY += 10;
            }
            if (!FleetShareClient.hasApiKey()) {
                graphics.drawString(minecraft.font, "SDK key required in config/efficio-fleetshare.properties", x + 10, textY + 2, 0xffffcc7a);
            } else if (!FleetShareClient.isReady()) {
                graphics.drawString(minecraft.font, FleetShareClient.status(), x + 10, textY + 2, 0xffffcc7a);
            }
        }

        if (!status.isBlank()) {
            graphics.drawString(minecraft.font, status, x + 10, buttonY - 12, 0xffffcc7a);
        }
        if (!expanded) {
            drawButton(graphics, x + 8, buttonY, 105, "Enable", mouseX, mouseY, 0xff3b7953, requestPending);
            drawButton(graphics, x + 119, buttonY, 112, "Read more", mouseX, mouseY, 0xff40576e, false);
            drawButton(graphics, x + 237, buttonY, 115, "Not now", mouseX, mouseY, 0xff68434a, requestPending);
        } else {
            drawButton(graphics, x + 8, buttonY, 105, "Enable", mouseX, mouseY, 0xff3b7953, requestPending);
            drawButton(graphics, x + 119, buttonY, 112, "Disagree", mouseX, mouseY, 0xff68434a, requestPending);
            drawButton(graphics, x + 237, buttonY, 115, "Back", mouseX, mouseY, 0xff40576e, requestPending);
        }
    }

    private static void drawButton(GuiGraphics graphics, int x, int y, int width, String label,
                                   int mouseX, int mouseY, int color, boolean disabled) {
        boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + 20;
        graphics.fill(x, y, x + width, y + 20, disabled ? 0xff45484c : hovered ? 0xff526579 : color);
        graphics.drawString(Minecraft.getInstance().font, label,
                x + (width - Minecraft.getInstance().font.width(label)) / 2, y + 6,
                disabled ? 0xffaaaaaa : 0xffffffff);
    }

    public static boolean click(double mouseX, double mouseY, int button) {
        if (!visible || button != 0 || requestPending) return false;
        Minecraft minecraft = Minecraft.getInstance();
        int x = Math.max(8, minecraft.getWindow().getGuiScaledWidth() - WIDTH - 10);
        int height = expanded ? Math.min(EXPANDED_HEIGHT, minecraft.getWindow().getGuiScaledHeight() - 20) : COLLAPSED_HEIGHT;
        int buttonY = 10 + height - 26;
        if (mouseY < buttonY || mouseY >= buttonY + 20) return false;

        int enableRight = x + 113;
        int secondLeft = x + 119;
        int secondRight = x + 231;
        int thirdLeft = x + 237;
        int thirdRight = x + 352;
        if (mouseX >= x + 8 && mouseX < enableRight) {
            requestPending = true;
            status = "Recording consent with EarnFM...";
            FleetShareClient.requestConsent(true, "1.20.1", "forge",
                    () -> finishRequest("FleetShare enabled after consent"), FleetShareConsentToast::finishRequest);
            return true;
        }
        if (mouseX >= secondLeft && mouseX < secondRight) {
            if (!expanded) {
                expanded = true;
            } else {
                requestPending = true;
                status = "Recording your choice with EarnFM...";
                FleetShareClient.requestConsent(false, "1.20.1", "forge",
                        () -> finishRequest("FleetShare declined"), FleetShareConsentToast::finishRequest);
            }
            return true;
        }
        if (mouseX >= thirdLeft && mouseX < thirdRight && expanded) {
            expanded = false;
            status = "";
            return true;
        }
        if (mouseX >= thirdLeft && mouseX < thirdRight) {
            requestPending = true;
            status = "Recording your choice with EarnFM...";
            FleetShareClient.requestConsent(false, "1.20.1", "forge",
                    () -> finishRequest("FleetShare declined"), FleetShareConsentToast::finishRequest);
            return true;
        }
        return false;
    }

    private static void finishRequest(String result) {
        requestPending = false;
        status = result;
        if ("FleetShare enabled after consent".equals(result) || "FleetShare declined".equals(result)) {
            visible = false;
            expanded = false;
        }
    }
}
