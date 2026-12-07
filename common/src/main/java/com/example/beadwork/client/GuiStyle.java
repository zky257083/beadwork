package com.example.beadwork.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class GuiStyle {
    private static final ResourceLocation SLOT_TEXTURE =
            new ResourceLocation("textures/gui/container/inventory.png");

    public static void drawPanel(GuiGraphics gui, int x, int y, int width, int height) {
        gui.fill(x, y, x + width, y + height, 0xFFC6C6C6);
        gui.fill(x, y, x + width, y + 1, 0xFFFFFFFF);
        gui.fill(x, y, x + 1, y + height, 0xFFFFFFFF);
        gui.fill(x, y + height - 1, x + width, y + height, 0xFF555555);
        gui.fill(x + width - 1, y, x + width, y + height, 0xFF555555);
        gui.fill(x + 1, y + 1, x + width - 1, y + 2, 0xFFE8E8E8);
        gui.fill(x + 1, y + 1, x + 2, y + height - 1, 0xFFE8E8E8);
        gui.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, 0xFF8B8B8B);
        gui.fill(x + width - 2, y + 1, x + width - 1, y + height - 1, 0xFF8B8B8B);
    }

    public static void drawSlot(GuiGraphics gui, int x, int y) {
        gui.blit(SLOT_TEXTURE, x, y, 7, 83, 18, 18);
    }

    public static void drawButton(GuiGraphics gui, int x, int y, int width, int height, boolean hover) {
        gui.fill(x, y, x + width, y + height, hover ? 0xFFCFCFCF : 0xFFC6C6C6);
        gui.fill(x, y, x + width, y + 1, 0xFFFFFFFF);
        gui.fill(x, y, x + 1, y + height, 0xFFFFFFFF);
        gui.fill(x, y + height - 1, x + width, y + height, 0xFF555555);
        gui.fill(x + width - 1, y, x + width, y + height, 0xFF555555);
    }

    public static int buttonTextColor(boolean hover) {
        return hover ? 0xFFFFA0 : 0x404040;
    }

    private GuiStyle() {
    }
}
