package com.example.beadwork.client;

import com.example.beadwork.block.BeadWorkbenchBlockEntity;
import com.example.beadwork.menu.BeadActions;
import com.example.beadwork.menu.BeadWorkbenchMenu;
import com.example.beadwork.palette.BeadPalette;
import com.example.beadwork.registry.ModItems;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BeadWorkbenchScreen extends AbstractContainerScreen<BeadWorkbenchMenu> {
    private static final int CELL = 3;
    private static final int GRID_PIXELS = 64 * CELL;
    private static final int PANEL_WIDTH = 288;
    private static final int PANEL_HEIGHT = 262;
    private static final int GRID_X = 8;
    private static final int GRID_Y = 24;
    private static final int PALETTE_X = 212;
    private static final int PALETTE_Y = 24;
    private static final int PALETTE_COLUMNS = 4;
    private static final int SWATCH = 12;
    private static final int PALETTE_CELL_WIDTH = 18;
    private static final int PALETTE_CELL_HEIGHT = 22;
    private static final int SHADE_PANEL_X = GRID_X + 36;
    private static final int SHADE_PANEL_Y = GRID_Y + 33;
    private static final int SHADE_PANEL_WIDTH = 120;
    private static final int SHADE_PANEL_HEIGHT = 126;
    private static final int SHADE_ROW_HEIGHT = 20;
    private static final int IMAGE_BUTTON_X = 226;
    private static final int IMAGE_BUTTON_Y = 4;
    private static final int IMAGE_BUTTON_SIZE = 18;
    private static final int IMAGE_CONFIRM_X = 212;
    private static final int IMAGE_ACTION_Y = 200;
    private static final int IMAGE_ACTION_W = 34;
    private static final int IMAGE_ACTION_H = 18;
    private static final int IMAGE_REMOVE_X = 250;
    private static final int TOOL_X = 212;
    private static final int TOOL_Y_TWEEZERS = 150;
    private static final int TOOL_Y_PEN = 174;
    private static final int TOOL_SIZE = 18;
    private static final int BUTTON_Y = 220;
    private static final int BUTTON_WIDTH = 80;
    private static final int BUTTON_HEIGHT = 18;
    private static final int FINISH_X = 8;
    private static final int DEPOSIT_X = 96;
    private static final int CLEAR_X = 184;
    private static final int ZOOM_BUTTON_X = 250;
    private static final int ZOOM_BUTTON_Y = 4;
    private static final int ZOOM_BUTTON_SIZE = 18;
    private static final int ZOOM_CELLS = 16;
    private static final int ZOOM_CELL_PIXELS = 12;

    private int openShadeBase = -1;
    private boolean imageMenuOpen;
    private final List<File> imageFiles = new ArrayList<>();
    private boolean imageLoaded;
    private boolean imageConfirmed;
    private boolean imageDragging;
    private double imageDragOffsetX;
    private double imageDragOffsetY;
    private ResourceLocation imageTexture;
    private int imagePixelW;
    private int imagePixelH;
    private int[] imagePixels;
    private float imageX;
    private float imageY;
    private float imageW;
    private float imageH;
    private DynamicTexture boardTexture;
    private ResourceLocation boardTextureLoc;
    private int boardTexturePixelSize;
    private int boardTextureBoardSize = -1;
    private byte[] boardTexturePixels;
    private int lastHeldTool;
    private long toolRaiseStart;
    private boolean zoomPickMode;
    private boolean zoomed;
    private int zoomStartX;
    private int zoomStartY;
    private boolean confirmClear;
    private boolean penDragging;
    private int lastPenCellX = -1;
    private int lastPenCellY = -1;

    public BeadWorkbenchScreen(BeadWorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = PANEL_WIDTH;
        this.imageHeight = PANEL_HEIGHT;
        this.titleLabelX = 8;
        this.titleLabelY = 8;
    }

    @Override
    public void removed() {
        super.removed();
        releaseImageTexture();
        releaseBoardTexture();
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        if (imageMenuOpen) {
            renderImageMenu(gui, mouseX, mouseY);
            gui.flush();
            return;
        }
        super.render(gui, mouseX, mouseY, partialTick);
        gui.flush();
        if (confirmClear) {
            renderConfirm(gui, mouseX, mouseY);
        } else {
            drawHeldTool(gui, mouseX, mouseY);
        }
        gui.flush();
    }

    private void drawHeldTool(GuiGraphics gui, int mouseX, int mouseY) {
        int held = this.menu.getHeldTool();
        if (held != this.lastHeldTool) {
            if (held != 0) {
                this.toolRaiseStart = System.currentTimeMillis();
            }
            this.lastHeldTool = held;
        }
        if (held == 0) {
            return;
        }
        ItemStack stack = new ItemStack(held == BeadWorkbenchMenu.TOOL_TWEEZERS
                ? ModItems.TWEEZERS.get() : ModItems.BEAD_PEN.get());
        float t = Math.min(1.0F, (System.currentTimeMillis() - this.toolRaiseStart) / 180.0F);
        float scale = 0.55F + 0.45F * t;
        float lift = (1.0F - t) * 6.0F;
        gui.pose().pushPose();
        gui.pose().translate(mouseX, mouseY + lift, 0.0F);
        gui.pose().scale(scale, scale, 1.0F);
        gui.pose().translate(-8.0F, -8.0F, 0.0F);
        gui.renderItem(stack, 0, 0);
        gui.pose().popPose();
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        BeadWorkbenchBlockEntity blockEntity = this.menu.getBlockEntity();
        boolean active = blockEntity != null && !this.menu.getBoardSlotStack().isEmpty()
                && blockEntity.getBoardSize() > 0;
        int boardSize = active ? blockEntity.getBoardSize() : 0;
        if (boardSize <= 0) {
            zoomed = false;
            zoomPickMode = false;
        } else if (zoomed) {
            zoomStartX = clamp(zoomStartX, 0, Math.max(0, boardSize - ZOOM_CELLS));
            zoomStartY = clamp(zoomStartY, 0, Math.max(0, boardSize - ZOOM_CELLS));
        }

        GuiStyle.drawPanel(gui, x, y, this.imageWidth, this.imageHeight);

        renderGrid(gui, x + GRID_X, y + GRID_Y, blockEntity, boardSize, mouseX, mouseY);

        if (zoomPickMode && boardSize > 0) {
            int hintX = x + GRID_X;
            int hintY = y + GRID_Y;
            gui.fill(hintX, hintY, hintX + 132, hintY + 11, 0xAA000000);
            gui.drawString(this.font, Component.translatable("gui.beadwork.zoom_hint"), hintX + 3, hintY + 2, 0xFFFFFF, false);
        }

        for (Slot slot : this.menu.slots) {
            if (slot.x >= 1000) {
                continue;
            }
            GuiStyle.drawSlot(gui, x + slot.x - 1, y + slot.y - 1);
        }
        gui.drawString(this.font, Component.translatable("container.inventory"),
                x + 4, y + 246, 0x404040, false);

        int slotX = x + BeadWorkbenchMenu.BOARD_SLOT_X;
        int slotY = y + BeadWorkbenchMenu.BOARD_SLOT_Y;
        gui.drawString(this.font, Component.translatable("gui.beadwork.board_slot"), slotX + 22, slotY + 2, 0x404040, false);
        if (boardSize > 0) {
            gui.drawString(this.font, Component.literal(boardSize + "×" + boardSize), slotX + 22, slotY + 12, 0x606060, false);
        }

        renderPalette(gui, x, y, blockEntity, mouseX, mouseY);

        drawToolSlot(gui, x + TOOL_X, y + TOOL_Y_TWEEZERS);
        drawToolSlot(gui, x + TOOL_X, y + TOOL_Y_PEN);
        gui.drawString(this.font, Component.translatable("gui.beadwork.tweezers"),
                x + TOOL_X + TOOL_SIZE + 4, y + TOOL_Y_TWEEZERS + 5, 0x404040, false);
        gui.drawString(this.font, Component.translatable("gui.beadwork.bead_pen"),
                x + TOOL_X + TOOL_SIZE + 4, y + TOOL_Y_PEN + 5, 0x404040, false);

        if (this.menu.getHeldTool() == BeadWorkbenchMenu.TOOL_TWEEZERS) {
            drawHighlight(gui, x + TOOL_X - 1, y + TOOL_Y_TWEEZERS - 1, TOOL_SIZE + 2, TOOL_SIZE + 2);
        } else if (this.menu.getHeldTool() == BeadWorkbenchMenu.TOOL_PEN) {
            drawHighlight(gui, x + TOOL_X - 1, y + TOOL_Y_PEN - 1, TOOL_SIZE + 2, TOOL_SIZE + 2);
            gui.drawString(this.font, Component.literal(this.menu.getBeadCount() + "/" + BeadWorkbenchMenu.BEAD_CAPACITY),
                    x + TOOL_X + TOOL_SIZE + 4, y + TOOL_Y_PEN + 15, 0x404040, false);
        }

        drawButton(gui, x + FINISH_X, y + BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT, mouseX, mouseY,
                Component.translatable("gui.beadwork.finish"));
        drawButton(gui, x + DEPOSIT_X, y + BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT, mouseX, mouseY,
                Component.translatable("gui.beadwork.deposit"));
        drawButton(gui, x + CLEAR_X, y + BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT, mouseX, mouseY,
                Component.translatable("gui.beadwork.clear_all"));

        if (boardSize > 0) {
            renderZoomButton(gui, mouseX, mouseY);
        }
        renderImageButtons(gui, mouseX, mouseY);
    }

    private void renderImageButtons(GuiGraphics gui, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        if (!imageConfirmed) {
            int bx = x + IMAGE_BUTTON_X;
            int by = y + IMAGE_BUTTON_Y;
            boolean hover = mouseX >= bx && mouseX < bx + IMAGE_BUTTON_SIZE
                    && mouseY >= by && mouseY < by + IMAGE_BUTTON_SIZE;
            GuiStyle.drawButton(gui, bx, by, IMAGE_BUTTON_SIZE, IMAGE_BUTTON_SIZE, hover);
            gui.drawCenteredString(this.font, Component.translatable("gui.beadwork.image_button"),
                    bx + IMAGE_BUTTON_SIZE / 2, by + 5, GuiStyle.buttonTextColor(hover));
        }
        if (imageLoaded) {
            if (!imageConfirmed) {
                drawButton(gui, x + IMAGE_CONFIRM_X, y + IMAGE_ACTION_Y, IMAGE_ACTION_W, IMAGE_ACTION_H,
                        mouseX, mouseY, Component.translatable("gui.beadwork.image_confirm"));
                gui.drawString(this.font, Component.translatable("gui.beadwork.image_hint"),
                        x + GRID_X + 4, y + GRID_Y + 4, 0xFFFFFFFF, true);
            }
            drawButton(gui, x + IMAGE_REMOVE_X, y + IMAGE_ACTION_Y, IMAGE_ACTION_W, IMAGE_ACTION_H,
                    mouseX, mouseY, Component.translatable("gui.beadwork.image_remove"));
        }
    }

    private void renderGrid(GuiGraphics gui, int gridX, int gridY, BeadWorkbenchBlockEntity blockEntity,
                            int boardSize, int mouseX, int mouseY) {
        gui.fill(gridX, gridY, gridX + GRID_PIXELS, gridY + GRID_PIXELS, 0xFFE8E8E8);
        if (this.imageLoaded) {
            drawReferenceImage(gui, gridX, gridY, boardSize);
        }
        if (boardSize <= 0) {
            drawBorder(gui, gridX, gridY, GRID_PIXELS, GRID_PIXELS, 0xFF888888);
            gui.drawCenteredString(this.font, Component.translatable("gui.beadwork.insert_board"),
                    gridX + GRID_PIXELS / 2, gridY + GRID_PIXELS / 2 - 4, 0x808080);
            return;
        }
        updateBoardTexture(blockEntity, boardSize);
        drawBoardLayer(gui, gridX, gridY, boardSize);
        if (zoomed) {
            int size = ZOOM_CELLS * ZOOM_CELL_PIXELS;
            drawBorder(gui, gridX, gridY, size, size, 0xFF888888);
            drawHover(gui, gridX, gridY, ZOOM_CELL_PIXELS, mouseX, mouseY, ZOOM_CELLS);
            if (imageConfirmed) {
                renderZoomCodes(gui, gridX, gridY, boardSize);
            }
            renderHoverCode(gui, gridX, gridY, ZOOM_CELL_PIXELS, zoomStartX, zoomStartY,
                    ZOOM_CELLS, boardSize, mouseX, mouseY);
            return;
        }
        float cellSize = GRID_PIXELS / (float) boardSize;
        drawBorder(gui, gridX, gridY, GRID_PIXELS, GRID_PIXELS, 0xFF888888);
        drawHover(gui, gridX, gridY, cellSize, mouseX, mouseY, boardSize);
        renderHoverCode(gui, gridX, gridY, cellSize, 0, 0, boardSize, boardSize, mouseX, mouseY);
    }

    private void updateBoardTexture(BeadWorkbenchBlockEntity be, int boardSize) {
        if (be == null || boardSize <= 0) {
            return;
        }
        byte[] pixels = be.copyPixels();
        int pixelSize = boardSize * 4;
        if (boardTexture == null || boardTexturePixelSize != pixelSize) {
            releaseBoardTexture();
            NativeImage image = new NativeImage(pixelSize, pixelSize, true);
            boardTexture = new DynamicTexture(image);
            boardTexturePixelSize = pixelSize;
            boardTextureLoc = new ResourceLocation("beadwork", "bead_board_view");
            Minecraft.getInstance().getTextureManager().register(boardTextureLoc, boardTexture);
            boardTextureBoardSize = -1;
            boardTexturePixels = null;
        }
        if (boardTextureBoardSize == boardSize && boardTexturePixels != null
                && Arrays.equals(pixels, boardTexturePixels)) {
            return;
        }
        NativeImage image = boardTexture.getPixels();
        if (image == null) {
            return;
        }
        image.fillRect(0, 0, pixelSize, pixelSize, 0);
        int peg = 0xFF3A3A3A;
        for (int gy = 0; gy < boardSize; gy++) {
            for (int gx = 0; gx < boardSize; gx++) {
                int bx = gx * 4;
                int by = gy * 4;
                image.setPixelRGBA(bx + 1, by + 1, peg);
                image.setPixelRGBA(bx + 2, by + 1, peg);
                image.setPixelRGBA(bx + 1, by + 2, peg);
                image.setPixelRGBA(bx + 2, by + 2, peg);
                byte value = pixels[gy * BeadWorkbenchBlockEntity.MAX_SIZE + gx];
                if (value == BeadWorkbenchBlockEntity.EMPTY) {
                    continue;
                }
                int rgb = BeadPalette.color(value);
                int abgr = 0xFF000000 | ((rgb & 0xFF) << 16) | (((rgb >> 8) & 0xFF) << 8) | ((rgb >> 16) & 0xFF);
                for (int dy = 0; dy < 4; dy++) {
                    for (int dx = 0; dx < 4; dx++) {
                        boolean ring = ((dx == 1 || dx == 2) && (dy == 0 || dy == 3))
                                || ((dy == 1 || dy == 2) && (dx == 0 || dx == 3));
                        if (ring) {
                            image.setPixelRGBA(bx + dx, by + dy, abgr);
                        }
                    }
                }
            }
        }
        boardTexture.upload();
        boardTexturePixels = pixels;
        boardTextureBoardSize = boardSize;
    }

    private void releaseBoardTexture() {
        if (boardTextureLoc != null) {
            Minecraft.getInstance().getTextureManager().release(boardTextureLoc);
            boardTextureLoc = null;
        }
        boardTexture = null;
        boardTexturePixelSize = 0;
        boardTextureBoardSize = -1;
        boardTexturePixels = null;
    }

    private void drawBoardLayer(GuiGraphics gui, int gridX, int gridY, int boardSize) {
        if (boardTextureLoc == null || boardTexturePixelSize <= 0) {
            return;
        }
        int drawX;
        int drawY;
        int drawW;
        int drawH;
        float cellSize = GRID_PIXELS / (float) boardSize;
        if (zoomed && boardSize > 0) {
            float factor = ZOOM_CELL_PIXELS / cellSize;
            drawW = Math.round(GRID_PIXELS * factor);
            drawH = drawW;
            drawX = gridX - Math.round(zoomStartX * cellSize * factor);
            drawY = gridY - Math.round(zoomStartY * cellSize * factor);
        } else {
            drawX = gridX;
            drawY = gridY;
            drawW = GRID_PIXELS;
            drawH = GRID_PIXELS;
        }
        gui.enableScissor(gridX, gridY, gridX + GRID_PIXELS, gridY + GRID_PIXELS);
        gui.blit(boardTextureLoc, drawX, drawY, drawW, drawH, 0.0F, 0.0F,
                boardTexturePixelSize, boardTexturePixelSize, boardTexturePixelSize, boardTexturePixelSize);
        gui.disableScissor();
    }

    private void drawReferenceImage(GuiGraphics gui, int gridX, int gridY, int boardSize) {
        if (!imageLoaded || imageTexture == null || imagePixelW <= 0 || imagePixelH <= 0) {
            return;
        }
        float rx;
        float ry;
        float rw;
        float rh;
        if (zoomed && boardSize > 0) {
            float cellSize = GRID_PIXELS / (float) boardSize;
            float factor = ZOOM_CELL_PIXELS / cellSize;
            rx = (imageX - zoomStartX * cellSize) * factor;
            ry = (imageY - zoomStartY * cellSize) * factor;
            rw = imageW * factor;
            rh = imageH * factor;
        } else {
            rx = imageX;
            ry = imageY;
            rw = imageW;
            rh = imageH;
        }
        int ix = Math.round(gridX + rx);
        int iy = Math.round(gridY + ry);
        int iw = Math.max(1, Math.round(rw));
        int ih = Math.max(1, Math.round(rh));
        gui.enableScissor(gridX, gridY, gridX + GRID_PIXELS, gridY + GRID_PIXELS);
        gui.blit(this.imageTexture, ix, iy, iw, ih, 0.0F, 0.0F,
                this.imagePixelW, this.imagePixelH, this.imagePixelW, this.imagePixelH);
        gui.disableScissor();
        if (!imageConfirmed) {
            drawBorder(gui, ix - 1, iy - 1, iw + 2, ih + 2, 0xFF00BCD4);
        }
    }

    private void renderZoomCodes(GuiGraphics gui, int gridX, int gridY, int boardSize) {
        BeadWorkbenchBlockEntity blockEntity = this.menu.getBlockEntity();
        for (int row = 0; row < ZOOM_CELLS; row++) {
            for (int col = 0; col < ZOOM_CELLS; col++) {
                int gx = zoomStartX + col;
                int gy = zoomStartY + row;
                if (blockEntity == null || blockEntity.getPixel(gx, gy) != BeadWorkbenchBlockEntity.EMPTY) {
                    continue;
                }
                int color = nearestColorForCell(gx, gy, boardSize);
                if (color < 0) {
                    continue;
                }
                gui.drawString(this.font, Component.literal(BeadPalette.code(color)),
                        gridX + col * ZOOM_CELL_PIXELS + 1, gridY + row * ZOOM_CELL_PIXELS + 1, 0xFFFFFFFF, true);
            }
        }
    }

    private void renderHoverCode(GuiGraphics gui, int gridX, int gridY, float cellSize, int startX, int startY,
                                 int cells, int boardSize, int mouseX, int mouseY) {
        if (!imageConfirmed) {
            return;
        }
        int lx = mouseX - gridX;
        int ly = mouseY - gridY;
        if (lx < 0 || ly < 0) {
            return;
        }
        int col = (int) (lx / cellSize);
        int row = (int) (ly / cellSize);
        if (col >= cells || row >= cells) {
            return;
        }
        int gx = startX + col;
        int gy = startY + row;
        BeadWorkbenchBlockEntity blockEntity = this.menu.getBlockEntity();
        if (blockEntity == null || blockEntity.getPixel(gx, gy) != BeadWorkbenchBlockEntity.EMPTY) {
            return;
        }
        int color = nearestColorForCell(gx, gy, boardSize);
        if (color < 0) {
            return;
        }
        String code = BeadPalette.code(color);
        int rgb = BeadPalette.color(color);
        int width = this.font.width(code);
        gui.fill(mouseX + 6, mouseY - 15, mouseX + 26 + width, mouseY - 2, 0xCC000000);
        gui.fill(mouseX + 8, mouseY - 12, mouseX + 19, mouseY - 4, 0xFF000000 | rgb);
        gui.drawString(this.font, Component.literal(code), mouseX + 22, mouseY - 11, 0xFFFFFF, false);
    }

    private int nearestColorForCell(int gx, int gy, int boardSize) {
        if (!imageConfirmed || imagePixels == null || imageW <= 0 || imageH <= 0) {
            return -1;
        }
        float cellSize = GRID_PIXELS / (float) boardSize;
        float cx = (gx + 0.5F) * cellSize;
        float cy = (gy + 0.5F) * cellSize;
        float u = (cx - imageX) / imageW;
        float v = (cy - imageY) / imageH;
        if (u < 0 || u >= 1 || v < 0 || v >= 1) {
            return -1;
        }
        int px = Math.min(imagePixelW - 1, Math.max(0, (int) (u * imagePixelW)));
        int py = Math.min(imagePixelH - 1, Math.max(0, (int) (v * imagePixelH)));
        int argb = imagePixels[py * imagePixelW + px];
        if (((argb >>> 24) & 0xFF) < 64) {
            return -1;
        }
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        int best = -1;
        int bestDist = Integer.MAX_VALUE;
        for (int i = 0; i < BeadPalette.COUNT; i++) {
            int c = BeadPalette.color(i);
            int dr = r - ((c >> 16) & 0xFF);
            int dg = g - ((c >> 8) & 0xFF);
            int db = b - (c & 0xFF);
            int dist = dr * dr + dg * dg + db * db;
            if (dist < bestDist) {
                bestDist = dist;
                best = i;
            }
        }
        return best;
    }

    private void renderZoomButton(GuiGraphics gui, int mouseX, int mouseY) {
        int x = this.leftPos + ZOOM_BUTTON_X;
        int y = this.topPos + ZOOM_BUTTON_Y;
        boolean hover = mouseX >= x && mouseX < x + ZOOM_BUTTON_SIZE
                && mouseY >= y && mouseY < y + ZOOM_BUTTON_SIZE;
        if (hover || zoomPickMode) {
            gui.fill(x, y, x + ZOOM_BUTTON_SIZE, y + ZOOM_BUTTON_SIZE, 0x33FFFFFF);
        }
        int cx = x + ZOOM_BUTTON_SIZE / 2;
        int cy = y + ZOOM_BUTTON_SIZE / 2;
        drawCircle(gui, cx, cy, 7, 0xFF555555);
        drawCircle(gui, cx, cy, 6, 0xFFE8E8E8);
        gui.fill(cx + 4, cy + 4, cx + 6, cy + 6, 0xFF555555);
        gui.fill(cx + 5, cy + 5, cx + 7, cy + 7, 0xFF555555);
        gui.fill(cx + 6, cy + 6, cx + 8, cy + 8, 0xFF555555);
        int icon = 0xFF404040;
        gui.fill(cx - 3, cy, cx + 4, cy + 1, icon);
        if (!zoomed) {
            gui.fill(cx, cy - 3, cx + 1, cy + 4, icon);
        }
    }

    private void renderPalette(GuiGraphics gui, int x, int y, BeadWorkbenchBlockEntity blockEntity,
                               int mouseX, int mouseY) {
        int lx = (int) (mouseX - x);
        int ly = (int) (mouseY - y);
        int hovered = hitPalette(lx, ly);
        int top = this.menu.getTopBeadColor();
        int topBase = top >= 0 ? BeadPalette.baseOf(top) : -1;
        boolean infinite = this.menu.hasInfiniteBag();

        for (int b = 0; b < BeadPalette.SIZE; b++) {
            int cellX = x + paletteCellX(b);
            int cellY = y + paletteCellY(b);
            int shade = blockEntity != null ? blockEntity.getDefaultShade(b) : 2;
            int color = BeadPalette.variant(b, shade);
            gui.fill(cellX, cellY, cellX + SWATCH, cellY + SWATCH, 0xFF000000 | BeadPalette.color(color));
            drawBorder(gui, cellX, cellY, SWATCH, SWATCH, 0xFF555555);
            int count = blockEntity != null ? blockEntity.getBeadCount(color) : 0;
            Component countText = infinite ? Component.literal("∞") : Component.literal(Integer.toString(count));
            gui.drawString(this.font, countText, cellX, cellY + SWATCH + 1,
                    infinite ? 0x8E24AA : (count > 0 ? 0x404040 : 0x909090), false);
            if (topBase == b) {
                drawHighlight(gui, cellX - 1, cellY - 1, SWATCH + 2, SWATCH + 2);
            }
        }

        if (openShadeBase >= 0) {
            gui.fill(x + PALETTE_X - 1, y + PALETTE_Y - 1,
                    x + PALETTE_X + PALETTE_COLUMNS * PALETTE_CELL_WIDTH,
                    y + PALETTE_Y + 4 * PALETTE_CELL_HEIGHT, 0x88000000);
            drawArrow(gui, x + paletteCellX(openShadeBase) + SWATCH + 1,
                    y + paletteCellY(openShadeBase) + 2, 0xFFFFFFFF);
            renderShadePopup(gui, x, y, blockEntity, mouseX, mouseY);
            return;
        }

        if (hovered >= 0) {
            drawArrow(gui, x + paletteCellX(hovered) + SWATCH + 1, y + paletteCellY(hovered) + 2, 0xFF404040);
            Component name = Component.translatable("color.beadwork." + BeadPalette.name(hovered));
            int nameX = x + paletteCellX(hovered) - this.font.width(name) - 4;
            gui.drawString(this.font, name, Math.max(2, nameX), y + paletteCellY(hovered) + 2, 0xFFFFFF, true);
        }
    }

    private void renderShadePopup(GuiGraphics gui, int x, int y, BeadWorkbenchBlockEntity blockEntity,
                                  int mouseX, int mouseY) {
        int px = x + SHADE_PANEL_X;
        int py = y + SHADE_PANEL_Y;
        gui.fill(px, py, px + SHADE_PANEL_WIDTH, py + SHADE_PANEL_HEIGHT, 0xFFE0E0E0);
        drawBorder(gui, px, py, SHADE_PANEL_WIDTH, SHADE_PANEL_HEIGHT, 0xFF555555);

        Component baseName = Component.translatable("color.beadwork." + BeadPalette.name(openShadeBase));
        String letter = String.valueOf((char) ('A' + openShadeBase));
        gui.drawString(this.font, Component.literal(letter + "  ").append(baseName), px + 8, py + 6, 0x404040, false);

        int lx = (int) (mouseX - x);
        int ly = (int) (mouseY - y);
        int top = this.menu.getTopBeadColor();
        boolean infinite = this.menu.hasInfiniteBag();
        for (int s = 0; s < BeadPalette.SHADES; s++) {
            int color = BeadPalette.variant(openShadeBase, s);
            int rowY = py + 20 + s * SHADE_ROW_HEIGHT;
            int sx = px + 8;
            gui.fill(sx, rowY, sx + 16, rowY + 16, 0xFF000000 | BeadPalette.color(color));
            drawBorder(gui, sx, rowY, 16, 16, 0xFF555555);
            gui.drawString(this.font, Component.literal(BeadPalette.code(color)), sx + 22, rowY + 4, 0x404040, false);
            int count = blockEntity != null ? blockEntity.getBeadCount(color) : 0;
            Component countText = infinite ? Component.literal("∞") : Component.literal(Integer.toString(count));
            gui.drawString(this.font, countText, sx + 70, rowY + 4,
                    infinite ? 0x8E24AA : (count > 0 ? 0x404040 : 0x909090), false);
            if (blockEntity != null && blockEntity.getDefaultShade(openShadeBase) == s) {
                drawBorder(gui, sx - 2, rowY - 2, 20, 20, 0xFF4CAF50);
            }
            if (top == color) {
                drawHighlight(gui, sx - 1, rowY - 1, 18, 18);
            }
            if (inRect(lx, ly, sx - x, rowY - y, 16, 16)) {
                gui.drawString(this.font, Component.literal(BeadPalette.code(color)),
                        mouseX + 8, mouseY - 12, 0xFFFFFF, true);
            }
        }
    }

    private void handleShadePopupClick(int lx, int ly, int button) {
        if (button == 0) {
            if (isArrow(lx, ly, openShadeBase)) {
                openShadeBase = -1;
                return;
            }
            for (int s = 0; s < BeadPalette.SHADES; s++) {
                int rowY = SHADE_PANEL_Y + 20 + s * SHADE_ROW_HEIGHT;
                if (inRect(lx, ly, SHADE_PANEL_X + 8, rowY, 16, 16)) {
                    send(BeadActions.pack(BeadActions.SET_DEFAULT_SHADE, openShadeBase, s));
                    openShadeBase = -1;
                    return;
                }
            }
        }
        openShadeBase = -1;
    }

    private static boolean isArrow(int lx, int ly, int base) {
        return inRect(lx, ly, paletteCellX(base) + SWATCH + 1, paletteCellY(base) + 2, 4, 7);
    }

    private static void drawArrow(GuiGraphics gui, int x, int y, int color) {
        for (int i = 0; i < 4; i++) {
            gui.fill(x + i, y + i, x + i + 1, y + 7 - i, color);
        }
    }

    private static File imageFolder() {
        File dir = new File(Minecraft.getInstance().gameDirectory, "bead_images");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    private void openImageMenu() {
        File dir = imageFolder();
        File[] files = dir.listFiles((d, name) -> {
            String lower = name.toLowerCase(java.util.Locale.ROOT);
            return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg");
        });
        imageFiles.clear();
        if (files != null) {
            Arrays.sort(files, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
            imageFiles.addAll(Arrays.asList(files));
        }
        if (imageFiles.isEmpty() && Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    Component.literal("Bead images folder: " + dir.getAbsolutePath()), false);
        }
        imageMenuOpen = true;
    }

    private void renderImageMenu(GuiGraphics gui, int mouseX, int mouseY) {
        gui.fill(0, 0, this.width, this.height, 0xFF202020);
        int panelW = 280;
        int panelH = 170;
        int x1 = (this.width - panelW) / 2;
        int y1 = (this.height - panelH) / 2;
        int x2 = x1 + panelW;
        int y2 = y1 + panelH;
        GuiStyle.drawPanel(gui, x1, y1, panelW, panelH);
        gui.drawCenteredString(this.font, Component.translatable("gui.beadwork.image_menu_title"),
                (x1 + x2) / 2, y1 + 8, 0x404040);
        if (imageFiles.isEmpty()) {
            gui.drawString(this.font, Component.translatable("gui.beadwork.image_empty"),
                    x1 + 10, y1 + 32, 0x404040, false);
        } else {
            int count = Math.min(imageFiles.size(), 8);
            for (int i = 0; i < count; i++) {
                int rowY = y1 + 26 + i * 15;
                boolean hover = mouseX >= x1 + 8 && mouseX < x2 - 8 && mouseY >= rowY && mouseY < rowY + 14;
                if (hover) {
                    gui.fill(x1 + 8, rowY, x2 - 8, rowY + 14, 0xFFB0B0B0);
                }
                gui.drawString(this.font, Component.literal(imageFiles.get(i).getName()),
                        x1 + 12, rowY + 3, 0x404040, false);
            }
        }
        String path = imageFolder().getAbsolutePath();
        List<String> lines = wrapText(path, this.width - 20);
        int pathY = y2 + 6;
        if (pathY + lines.size() * 10 > this.height - 2) {
            pathY = Math.max(2, this.height - lines.size() * 10 - 2);
        }
        for (int i = 0; i < lines.size(); i++) {
            gui.drawCenteredString(this.font, Component.literal(lines.get(i)), this.width / 2, pathY + i * 10, 0xFFFFFF);
        }
    }

    private List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (this.font.width(current.toString() + c) > maxWidth && current.length() > 0) {
                lines.add(current.toString());
                current.setLength(0);
            }
            current.append(c);
        }
        if (current.length() > 0) {
            lines.add(current.toString());
        }
        if (lines.isEmpty()) {
            lines.add("");
        }
        return lines;
    }

    private void handleImageMenuClick(double mouseX, double mouseY) {
        int panelW = 280;
        int panelH = 170;
        int x1 = (this.width - panelW) / 2;
        int y1 = (this.height - panelH) / 2;
        int x2 = x1 + panelW;
        int count = Math.min(imageFiles.size(), 8);
        for (int i = 0; i < count; i++) {
            int rowY = y1 + 26 + i * 15;
            if (mouseX >= x1 + 8 && mouseX < x2 - 8 && mouseY >= rowY && mouseY < rowY + 14) {
                loadImage(imageFiles.get(i));
                imageMenuOpen = false;
                return;
            }
        }
        imageMenuOpen = false;
    }

    private void loadImage(File file) {
        try {
            BufferedImage source = ImageIO.read(file);
            if (source == null) {
                return;
            }
            int max = 256;
            float scale = Math.min(1.0F, Math.min(max / (float) source.getWidth(), max / (float) source.getHeight()));
            int w = Math.max(1, Math.round(source.getWidth() * scale));
            int h = Math.max(1, Math.round(source.getHeight() * scale));
            BufferedImage scaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D graphics = scaled.createGraphics();
            graphics.drawImage(source, 0, 0, w, h, null);
            graphics.dispose();
            this.imagePixelW = w;
            this.imagePixelH = h;
            this.imagePixels = scaled.getRGB(0, 0, w, h, null, 0, w);
            NativeImage nativeImage = new NativeImage(w, h, false);
            for (int py = 0; py < h; py++) {
                for (int px = 0; px < w; px++) {
                    int argb = this.imagePixels[py * w + px];
                    int a = (argb >>> 24) & 0xFF;
                    int r = (argb >> 16) & 0xFF;
                    int g = (argb >> 8) & 0xFF;
                    int b = argb & 0xFF;
                    int bakedAlpha = Math.round(a * 0.62F);
                    int abgr = (bakedAlpha << 24) | (b << 16) | (g << 8) | r;
                    nativeImage.setPixelRGBA(px, py, abgr);
                }
            }
            releaseImageTexture();
            DynamicTexture texture = new DynamicTexture(nativeImage);
            this.imageTexture = new ResourceLocation("beadwork", "bead_ref/" + System.nanoTime());
            Minecraft.getInstance().getTextureManager().register(this.imageTexture, texture);
            this.imageLoaded = true;
            this.imageConfirmed = false;
            this.imageDragging = false;
            BeadWorkbenchBlockEntity blockEntity = this.menu.getBlockEntity();
            int boardSize = blockEntity != null ? blockEntity.getBoardSize() : 0;
            float grid = GRID_PIXELS;
            float fit = Math.min(grid / w, grid / h);
            this.imageW = w * fit;
            this.imageH = h * fit;
            this.imageX = (grid - this.imageW) / 2.0F;
            this.imageY = (grid - this.imageH) / 2.0F;
        } catch (Exception exception) {
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.displayClientMessage(
                        Component.literal("Failed to load image: " + file.getName() + " (" + exception.getMessage() + ")"), false);
            }
        }
    }

    private void releaseImageTexture() {
        if (this.imageTexture != null) {
            Minecraft.getInstance().getTextureManager().release(this.imageTexture);
            this.imageTexture = null;
        }
    }

    private void removeImage() {
        releaseImageTexture();
        this.imageLoaded = false;
        this.imageConfirmed = false;
        this.imageDragging = false;
        this.imagePixels = null;
    }

    private void renderConfirm(GuiGraphics gui, int mouseX, int mouseY) {
        gui.fill(0, 0, this.width, this.height, 0x99000000);
        int cx = this.width / 2;
        int cy = this.height / 2;
        int x1 = cx - 90;
        int y1 = cy - 40;
        int x2 = cx + 90;
        int y2 = cy + 40;
        GuiStyle.drawPanel(gui, x1, y1, x2 - x1, y2 - y1);
        gui.drawCenteredString(this.font, Component.translatable("gui.beadwork.confirm_clear"),
                cx, y1 + 16, 0x404040);
        drawButton(gui, cx - 70, y1 + 48, 60, 18, mouseX, mouseY,
                Component.translatable("gui.beadwork.yes"));
        drawButton(gui, cx + 10, y1 + 48, 60, 18, mouseX, mouseY,
                Component.translatable("gui.beadwork.no"));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (imageMenuOpen) {
            if (button == 0) {
                handleImageMenuClick(mouseX, mouseY);
            } else {
                imageMenuOpen = false;
            }
            return true;
        }
        if (confirmClear) {
            if (button == 0) {
                int cx = this.width / 2;
                int y1 = this.height / 2 - 40;
                if (inRect((int) mouseX, (int) mouseY, cx - 70, y1 + 48, 60, 18)) {
                    send(BeadActions.pack(BeadActions.CLEAR_BOARD, 0, 0));
                    confirmClear = false;
                    return true;
                }
                if (inRect((int) mouseX, (int) mouseY, cx + 10, y1 + 48, 60, 18)) {
                    confirmClear = false;
                    return true;
                }
            }
            return true;
        }

        int lx = (int) (mouseX - this.leftPos);
        int ly = (int) (mouseY - this.topPos);
        BeadWorkbenchBlockEntity blockEntity = this.menu.getBlockEntity();
        boolean active = blockEntity != null && !this.menu.getBoardSlotStack().isEmpty()
                && blockEntity.getBoardSize() > 0;
        int boardSize = active ? blockEntity.getBoardSize() : 0;

        if (openShadeBase >= 0) {
            handleShadePopupClick(lx, ly, button);
            return true;
        }

        if (button == 0) {
            if (!imageConfirmed && inRect(lx, ly, IMAGE_BUTTON_X, IMAGE_BUTTON_Y,
                    IMAGE_BUTTON_SIZE, IMAGE_BUTTON_SIZE)) {
                openImageMenu();
                return true;
            }
            if (imageLoaded) {
                if (!imageConfirmed && inRect(lx, ly, IMAGE_CONFIRM_X, IMAGE_ACTION_Y,
                        IMAGE_ACTION_W, IMAGE_ACTION_H)) {
                    imageConfirmed = true;
                    imageDragging = false;
                    return true;
                }
                if (inRect(lx, ly, IMAGE_REMOVE_X, IMAGE_ACTION_Y, IMAGE_ACTION_W, IMAGE_ACTION_H)) {
                    removeImage();
                    return true;
                }
                if (!imageConfirmed && inRect(lx, ly, GRID_X, GRID_Y, GRID_PIXELS, GRID_PIXELS)) {
                    imageDragging = true;
                    imageDragOffsetX = (lx - GRID_X) - imageX;
                    imageDragOffsetY = (ly - GRID_Y) - imageY;
                    return true;
                }
            }
        }

        if (button == 0) {
            int hoveredBase = hitPalette(lx, ly);
            if (hoveredBase >= 0 && isArrow(lx, ly, hoveredBase)) {
                openShadeBase = hoveredBase;
                return true;
            }
            if (active && inRect(lx, ly, ZOOM_BUTTON_X, ZOOM_BUTTON_Y, ZOOM_BUTTON_SIZE, ZOOM_BUTTON_SIZE)) {
                if (zoomed) {
                    zoomed = false;
                } else {
                    zoomPickMode = !zoomPickMode;
                }
                return true;
            }
            if (inRect(lx, ly, FINISH_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
                send(BeadActions.pack(BeadActions.FINISH, 0, 0));
                return true;
            }
            if (inRect(lx, ly, DEPOSIT_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
                send(BeadActions.pack(BeadActions.DEPOSIT, 0, 0));
                return true;
            }
            if (inRect(lx, ly, CLEAR_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
                confirmClear = true;
                return true;
            }
            int tool = hitToolSlot(lx, ly);
            if (tool != -1) {
                send(BeadActions.pack(BeadActions.PICK_TOOL, tool, 0));
                return true;
            }
            int base = hitPalette(lx, ly);
            if (base != -1) {
                int shade = blockEntity != null ? blockEntity.getDefaultShade(base) : 2;
                int color = BeadPalette.variant(base, shade);
                int action = hasShiftDown() ? BeadActions.PICK_COLOR_FILL : BeadActions.PICK_COLOR;
                send(BeadActions.pack(action, color, 0));
                return true;
            }
            if (active && inRect(lx, ly, GRID_X, GRID_Y, GRID_PIXELS, GRID_PIXELS)) {
                if (zoomPickMode) {
                    float cellSize = GRID_PIXELS / (float) boardSize;
                    int gridX = (int) ((lx - GRID_X) / cellSize);
                    int gridY = (int) ((ly - GRID_Y) / cellSize);
                    int maxStart = Math.max(0, boardSize - ZOOM_CELLS);
                    zoomStartX = clamp(gridX - ZOOM_CELLS / 2, 0, maxStart);
                    zoomStartY = clamp(gridY - ZOOM_CELLS / 2, 0, maxStart);
                    zoomed = true;
                    zoomPickMode = false;
                    return true;
                }
                int gridX;
                int gridY;
                boolean valid;
                if (zoomed) {
                    int cellSize = ZOOM_CELL_PIXELS;
                    gridX = zoomStartX + (lx - GRID_X) / cellSize;
                    gridY = zoomStartY + (ly - GRID_Y) / cellSize;
                    valid = gridX >= zoomStartX && gridX < Math.min(zoomStartX + ZOOM_CELLS, boardSize)
                            && gridY >= zoomStartY && gridY < Math.min(zoomStartY + ZOOM_CELLS, boardSize);
                } else {
                    float cellSize = GRID_PIXELS / (float) boardSize;
                    gridX = (int) ((lx - GRID_X) / cellSize);
                    gridY = (int) ((ly - GRID_Y) / cellSize);
                    valid = gridX >= 0 && gridX < boardSize && gridY >= 0 && gridY < boardSize;
                }
                if (valid) {
                    send(BeadActions.pack(BeadActions.GRID_LEFT_CLICK, gridX, gridY));
                    if (this.menu.getHeldTool() == BeadWorkbenchMenu.TOOL_PEN) {
                        penDragging = true;
                        lastPenCellX = gridX;
                        lastPenCellY = gridY;
                    }
                }
                return true;
            }
        } else if (button == 1) {
            send(BeadActions.pack(hasShiftDown() ? BeadActions.SHIFT_RIGHT_CLICK : BeadActions.RIGHT_CLICK, 0, 0));
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && imageLoaded && !imageConfirmed && imageDragging) {
            int lx = (int) (mouseX - this.leftPos);
            int ly = (int) (mouseY - this.topPos);
            imageX = (float) ((lx - GRID_X) - imageDragOffsetX);
            imageY = (float) ((ly - GRID_Y) - imageDragOffsetY);
            return true;
        }
        if (button == 0 && penDragging && !confirmClear) {
            BeadWorkbenchBlockEntity blockEntity = this.menu.getBlockEntity();
            boolean active = blockEntity != null && !this.menu.getBoardSlotStack().isEmpty()
                    && blockEntity.getBoardSize() > 0;
            if (active && this.menu.getHeldTool() == BeadWorkbenchMenu.TOOL_PEN) {
                int boardSize = blockEntity.getBoardSize();
                int lx = (int) (mouseX - this.leftPos);
                int ly = (int) (mouseY - this.topPos);
                if (inRect(lx, ly, GRID_X, GRID_Y, GRID_PIXELS, GRID_PIXELS)) {
                    int gridX;
                    int gridY;
                    boolean valid;
                    if (zoomed) {
                        int cellSize = ZOOM_CELL_PIXELS;
                        gridX = zoomStartX + (lx - GRID_X) / cellSize;
                        gridY = zoomStartY + (ly - GRID_Y) / cellSize;
                        valid = gridX >= zoomStartX && gridX < Math.min(zoomStartX + ZOOM_CELLS, boardSize)
                                && gridY >= zoomStartY && gridY < Math.min(zoomStartY + ZOOM_CELLS, boardSize);
                    } else {
                        float cellSize = GRID_PIXELS / (float) boardSize;
                        gridX = (int) ((lx - GRID_X) / cellSize);
                        gridY = (int) ((ly - GRID_Y) / cellSize);
                        valid = gridX >= 0 && gridX < boardSize && gridY >= 0 && gridY < boardSize;
                    }
                    if (valid) {
                        if (gridX != lastPenCellX || gridY != lastPenCellY) {
                            send(BeadActions.pack(BeadActions.GRID_LEFT_CLICK, gridX, gridY));
                            lastPenCellX = gridX;
                            lastPenCellY = gridY;
                        }
                        return true;
                    }
                }
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (!imageMenuOpen && !confirmClear) {
            int lx = (int) (mouseX - this.leftPos);
            int ly = (int) (mouseY - this.topPos);
            boolean overGrid = inRect(lx, ly, GRID_X, GRID_Y, GRID_PIXELS, GRID_PIXELS);
            if (zoomed && overGrid) {
                BeadWorkbenchBlockEntity blockEntity = this.menu.getBlockEntity();
                int boardSize = blockEntity != null ? blockEntity.getBoardSize() : 0;
                if (boardSize > 0) {
                    int maxStart = Math.max(0, boardSize - ZOOM_CELLS);
                    int step = (delta > 0 ? -1 : 1) * 2;
                    if (hasShiftDown()) {
                        zoomStartX = clamp(zoomStartX + step, 0, maxStart);
                    } else {
                        zoomStartY = clamp(zoomStartY + step, 0, maxStart);
                    }
                    return true;
                }
            }
            if (imageLoaded && !imageConfirmed && overGrid) {
                boolean shift = hasShiftDown();
                boolean control = hasControlDown();
                float factor = (float) Math.pow(1.1D, delta);
                float scaleX = (shift && !control) ? factor : (control && !shift ? 1.0F : factor);
                float scaleY = (control && !shift) ? factor : (shift && !control ? 1.0F : factor);
                float newW = imageW * scaleX;
                float newH = imageH * scaleY;
                if (newW >= 8.0F && newH >= 8.0F && newW <= GRID_PIXELS * 6.0F && newH <= GRID_PIXELS * 6.0F) {
                    float gx = lx - GRID_X;
                    float gy = ly - GRID_Y;
                    imageX = gx - (gx - imageX) * scaleX;
                    imageY = gy - (gy - imageY) * scaleY;
                    imageW = newW;
                    imageH = newH;
                }
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        imageDragging = false;
        penDragging = false;
        lastPenCellX = -1;
        lastPenCellY = -1;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (confirmClear && keyCode == GLFW.GLFW_KEY_ESCAPE) {
            confirmClear = false;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void send(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null && this.minecraft.player != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int hitToolSlot(int lx, int ly) {
        if (inRect(lx, ly, TOOL_X, TOOL_Y_TWEEZERS, TOOL_SIZE, TOOL_SIZE)) {
            return BeadWorkbenchMenu.TOOL_TWEEZERS;
        }
        if (inRect(lx, ly, TOOL_X, TOOL_Y_PEN, TOOL_SIZE, TOOL_SIZE)) {
            return BeadWorkbenchMenu.TOOL_PEN;
        }
        return -1;
    }

    private static int hitPalette(int lx, int ly) {
        for (int i = 0; i < BeadPalette.SIZE; i++) {
            if (inRect(lx, ly, paletteCellX(i), paletteCellY(i), PALETTE_CELL_WIDTH, PALETTE_CELL_HEIGHT)) {
                return i;
            }
        }
        return -1;
    }

    private static int paletteCellX(int index) {
        return PALETTE_X + (index % PALETTE_COLUMNS) * PALETTE_CELL_WIDTH;
    }

    private static int paletteCellY(int index) {
        return PALETTE_Y + (index / PALETTE_COLUMNS) * PALETTE_CELL_HEIGHT;
    }

    private static boolean inRect(int x, int y, int rectX, int rectY, int width, int height) {
        return x >= rectX && x < rectX + width && y >= rectY && y < rectY + height;
    }

    private void drawButton(GuiGraphics gui, int x, int y, int width, int height, int mouseX, int mouseY,
                            Component label) {
        boolean hover = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        GuiStyle.drawButton(gui, x, y, width, height, hover);
        gui.drawCenteredString(this.font, label, x + width / 2, y + 5, GuiStyle.buttonTextColor(hover));
    }

    private static void drawGridLines(GuiGraphics gui, int x, int y, int pixels, int cells, int cellSize) {
        int color = 0x33000000;
        for (int i = 0; i <= cells; i++) {
            int px = x + i * cellSize;
            gui.fill(px, y, px + 1, y + pixels, color);
            int py = y + i * cellSize;
            gui.fill(x, py, x + pixels, py + 1, color);
        }
    }

    private static void drawHover(GuiGraphics gui, int gridX, int gridY, float cellSize,
                                  int mouseX, int mouseY, int cells) {
        int lx = mouseX - gridX;
        int ly = mouseY - gridY;
        if (lx < 0 || ly < 0) {
            return;
        }
        int col = (int) (lx / cellSize);
        int row = (int) (ly / cellSize);
        if (col >= cells || row >= cells) {
            return;
        }
        int cx = Math.round(gridX + col * cellSize + cellSize / 2.0F);
        int cy = Math.round(gridY + row * cellSize + cellSize / 2.0F);
        int radius = Math.max(2, Math.round(cellSize / 2.0F));
        int color = 0xFFFFD54F;
        for (int dy = -radius; dy <= radius; dy++) {
            int dx = (int) Math.sqrt(radius * radius - dy * dy);
            gui.fill(cx - dx, cy + dy, cx - dx + 1, cy + dy + 1, color);
            gui.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
        }
        gui.fill(cx, cy - radius, cx + 1, cy - radius + 1, color);
        gui.fill(cx, cy + radius, cx + 1, cy + radius + 1, color);
    }

    private static void drawCircle(GuiGraphics gui, int cx, int cy, int radius, int color) {
        for (int dy = -radius; dy <= radius; dy++) {
            int dx = (int) Math.sqrt(radius * radius - dy * dy);
            gui.fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
        }
    }

    private static void drawToolSlot(GuiGraphics gui, int x, int y) {
        GuiStyle.drawSlot(gui, x, y);
    }

    private static void drawHighlight(GuiGraphics gui, int x, int y, int width, int height) {
        int color = 0xFFFFC107;
        gui.fill(x, y, x + width, y + 1, color);
        gui.fill(x, y + height - 1, x + width, y + height, color);
        gui.fill(x, y, x + 1, y + height, color);
        gui.fill(x + width - 1, y, x + width, y + height, color);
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
