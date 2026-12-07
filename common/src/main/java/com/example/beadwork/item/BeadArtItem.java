package com.example.beadwork.item;

import com.example.beadwork.block.BeadWorkbenchBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BeadArtItem extends Item {
    public static final String PATTERN_TAG = "Pixels";
    public static final String SIZE_TAG = "Size";

    public BeadArtItem(Properties properties) {
        super(properties);
    }

    public static int getSize(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(SIZE_TAG)) {
            return BeadWorkbenchBlockEntity.MAX_SIZE;
        }
        int size = tag.getInt(SIZE_TAG);
        return size >= 16 && size <= BeadWorkbenchBlockEntity.MAX_SIZE ? size : BeadWorkbenchBlockEntity.MAX_SIZE;
    }

    public static int pixelStride(byte[] pixels, int size) {
        if (pixels.length >= BeadWorkbenchBlockEntity.MAX_SIZE * BeadWorkbenchBlockEntity.MAX_SIZE) {
            return BeadWorkbenchBlockEntity.MAX_SIZE;
        }
        if (pixels.length >= 64 * 64) {
            return 64;
        }
        return size;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(PATTERN_TAG)) {
            int size = getSize(stack);
            int count = 0;
            byte[] pixels = tag.getByteArray(PATTERN_TAG);
            int stride = pixelStride(pixels, size);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    int index = y * stride + x;
                    if (index < pixels.length && pixels[index] != BeadWorkbenchBlockEntity.EMPTY) {
                        count++;
                    }
                }
            }
            tooltip.add(Component.translatable("tooltip.beadwork.bead_art_size", size, size).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.beadwork.bead_art", count).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.beadwork.bead_art_charm").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
