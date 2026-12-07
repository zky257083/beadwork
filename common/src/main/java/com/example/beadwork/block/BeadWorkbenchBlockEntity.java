package com.example.beadwork.block;

import com.example.beadwork.palette.BeadPalette;
import com.example.beadwork.registry.ModBlockEntities;
import com.example.beadwork.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;

public class BeadWorkbenchBlockEntity extends BlockEntity {
    public static final int MAX_SIZE = 128;
    public static final int SIZE = MAX_SIZE;
    public static final int PIXEL_COUNT = MAX_SIZE * MAX_SIZE;
    public static final byte EMPTY = -1;

    private final byte[] pixels = new byte[PIXEL_COUNT];
    private final int[] beadCounts = new int[BeadPalette.COUNT];
    private final int[] defaultShades = new int[BeadPalette.SIZE];
    private int boardSize;

    public BeadWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BEAD_WORKBENCH.get(), pos, state);
        Arrays.fill(pixels, EMPTY);
        Arrays.fill(defaultShades, 2);
    }

    public int getDefaultShade(int base) {
        return base >= 0 && base < defaultShades.length ? defaultShades[base] : 2;
    }

    public void setDefaultShade(int base, int shade) {
        if (base < 0 || base >= defaultShades.length || shade < 0 || shade >= BeadPalette.SHADES) {
            return;
        }
        defaultShades[base] = shade;
        markUpdated();
    }

    public int getBoardSize() {
        return boardSize;
    }

    public void setBoardSize(int size) {
        if (size != 0 && !isValidSize(size)) {
            return;
        }
        boardSize = size;
        markUpdated();
    }

    public void resetForBoard(int size) {
        if (!isValidSize(size)) {
            return;
        }
        boardSize = size;
        Arrays.fill(pixels, EMPTY);
        markUpdated();
    }

    public void loadBoard(int size, byte[] data) {
        if (!isValidSize(size)) {
            return;
        }
        boardSize = size;
        loadPixels(data, size);
        markUpdated();
    }

    private void loadPixels(byte[] data, int size) {
        Arrays.fill(pixels, EMPTY);
        if (data == null || size <= 0) {
            return;
        }
        int stride = sourceStride(data, size);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int source = y * stride + x;
                if (source >= 0 && source < data.length) {
                    pixels[y * SIZE + x] = data[source];
                }
            }
        }
    }

    public static int sourceStride(byte[] data, int size) {
        if (data.length >= MAX_SIZE * MAX_SIZE) {
            return MAX_SIZE;
        }
        if (data.length >= 64 * 64) {
            return 64;
        }
        return size;
    }

    public byte getPixel(int x, int y) {
        if (!isInside(x, y)) {
            return EMPTY;
        }
        return pixels[y * SIZE + x];
    }

    public void setPixel(int x, int y, byte paletteIndex) {
        if (!isInside(x, y)) {
            return;
        }
        if (paletteIndex < EMPTY || paletteIndex >= BeadPalette.COUNT) {
            return;
        }
        pixels[y * SIZE + x] = paletteIndex;
        markUpdated();
    }

    public byte[] copyPixels() {
        return pixels.clone();
    }

    public int removePixel(int x, int y) {
        if (!isInside(x, y)) {
            return EMPTY;
        }
        int index = y * SIZE + x;
        byte value = pixels[index];
        if (value == EMPTY) {
            return EMPTY;
        }
        pixels[index] = EMPTY;
        if (value >= 0 && value < beadCounts.length) {
            beadCounts[value]++;
        }
        markUpdated();
        return value;
    }

    public void clear() {
        Arrays.fill(pixels, EMPTY);
        markUpdated();
    }

    public void clearBoard() {
        boolean changed = false;
        for (int i = 0; i < pixels.length; i++) {
            byte value = pixels[i];
            if (value == EMPTY) {
                continue;
            }
            pixels[i] = EMPTY;
            if (value >= 0 && value < beadCounts.length) {
                beadCounts[value]++;
            }
            changed = true;
        }
        if (changed) {
            markUpdated();
        }
    }

    public int getBeadCount(int color) {
        if (color < 0 || color >= beadCounts.length) {
            return 0;
        }
        return beadCounts[color];
    }

    public void addBead(int color, int amount) {
        if (color < 0 || color >= beadCounts.length || amount <= 0) {
            return;
        }
        beadCounts[color] = Math.min(Integer.MAX_VALUE, beadCounts[color] + amount);
        markUpdated();
    }

    public boolean consumeBead(int color) {
        if (color < 0 || color >= beadCounts.length || beadCounts[color] <= 0) {
            return false;
        }
        beadCounts[color]--;
        markUpdated();
        return true;
    }

    public int consumeBeads(int color, int amount) {
        if (color < 0 || color >= beadCounts.length || amount <= 0) {
            return 0;
        }
        int consumed = Math.min(amount, beadCounts[color]);
        if (consumed <= 0) {
            return 0;
        }
        beadCounts[color] -= consumed;
        markUpdated();
        return consumed;
    }

    public void dropBeads(Level level, BlockPos pos) {
        for (int color = 0; color < beadCounts.length; color++) {
            int amount = beadCounts[color];
            beadCounts[color] = 0;
            while (amount > 0) {
                int stackSize = Math.min(amount, 64);
                Block.popResource(level, pos, new ItemStack(ModItems.FIRED_BEADS[color].get(), stackSize));
                amount -= stackSize;
            }
        }
        markUpdated();
    }

    public static boolean isValidSize(int size) {
        return size == 16 || size == 32 || size == 48 || size == 64 || size == 128;
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && x < boardSize && y >= 0 && y < boardSize;
    }

    private void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        Arrays.fill(pixels, EMPTY);
        Arrays.fill(beadCounts, 0);
        Arrays.fill(defaultShades, 2);
        byte[] pixelData = tag.contains("Pixels") ? tag.getByteArray("Pixels") : null;
        if (tag.contains("BeadCounts")) {
            int[] data = tag.getIntArray("BeadCounts");
            System.arraycopy(data, 0, beadCounts, 0, Math.min(data.length, beadCounts.length));
        }
        if (tag.contains("DefaultShades")) {
            int[] data = tag.getIntArray("DefaultShades");
            System.arraycopy(data, 0, defaultShades, 0, Math.min(data.length, defaultShades.length));
        }
        int size;
        if (tag.contains("BoardSize")) {
            size = tag.getInt("BoardSize");
        } else if (pixelData != null) {
            size = pixelData.length >= MAX_SIZE * MAX_SIZE ? MAX_SIZE : 64;
        } else {
            size = 0;
        }
        if (size != 0 && !isValidSize(size)) {
            size = pixelData != null && pixelData.length >= MAX_SIZE * MAX_SIZE ? MAX_SIZE : 64;
        }
        boardSize = size;
        if (pixelData != null) {
            loadPixels(pixelData, size);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putByteArray("Pixels", pixels);
        tag.putIntArray("BeadCounts", beadCounts);
        tag.putIntArray("DefaultShades", defaultShades);
        tag.putInt("BoardSize", boardSize);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
