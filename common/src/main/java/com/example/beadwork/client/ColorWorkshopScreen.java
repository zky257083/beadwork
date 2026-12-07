package com.example.beadwork.client;

import com.example.beadwork.block.ColorWorkshopBlockEntity;
import com.example.beadwork.menu.ColorWorkshopMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class ColorWorkshopScreen extends AbstractContainerScreen<ColorWorkshopMenu> {
    public ColorWorkshopScreen(ColorWorkshopMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = ColorWorkshopMenu.PANEL_WIDTH;
        this.imageHeight = ColorWorkshopMenu.PANEL_HEIGHT;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        GuiStyle.drawPanel(gui, x, y, this.imageWidth, this.imageHeight);

        for (Slot slot : this.menu.slots) {
            GuiStyle.drawSlot(gui, x + slot.x - 1, y + slot.y - 1);
        }
        gui.drawString(this.font, Component.translatable("container.inventory"), x + 8, y + 74, 0x404040, false);

        int barX = x + 8;
        int barY = y + 66;
        int barW = 90;
        int barH = 5;
        gui.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF373737);
        gui.fill(barX, barY, barX + barW, barY + barH, 0xFF8B8B8B);
        int filled = (int) (barW * Math.min(1.0F, this.menu.getProgress() / (float) ColorWorkshopBlockEntity.PROCESS_TIME));
        if (filled > 0) {
            gui.fill(barX, barY, barX + filled, barY + barH, 0xFF4CAF50);
        }

        gui.drawString(this.font, Component.translatable("gui.beadwork.color_workshop_dye"), x + 116, y + 52, 0x404040, false);
    }

    private static void drawBorder(GuiGraphics gui, int x, int y, int width, int height, int color) {
        gui.fill(x, y, x + width, y + 1, color);
        gui.fill(x, y + height - 1, x + width, y + height, color);
        gui.fill(x, y, x + 1, y + height, color);
        gui.fill(x + width - 1, y, x + width, y + height, color);
    }

    @Override
    protected void renderLabels(GuiGraphics gui, int mouseX, int mouseY) {
        gui.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
    }
}
