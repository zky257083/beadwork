package com.example.beadwork.client;

import com.example.beadwork.block.BeadWorkbenchBlockEntity;
import com.example.beadwork.item.BeadArtItem;
import com.example.beadwork.palette.BeadPalette;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public final class BeadArtRenderHelper {
    private static final float Z = 0.5F;

    public static void render(ItemStack stack, PoseStack poseStack, MultiBufferSource buffers) {
        int size = BeadArtItem.getSize(stack);
        byte[] pixels = getPixels(stack, size);
        if (pixels == null) {
            return;
        }
        int stride = BeadArtItem.pixelStride(pixels, size);
        VertexConsumer consumer = buffers.getBuffer(RenderType.debugQuads());
        Matrix4f matrix = poseStack.last().pose();
        for (int row = 0; row < size; row++) {
            int col = 0;
            while (col < size) {
                byte value = pixel(pixels, stride, col, row);
                if (value == BeadWorkbenchBlockEntity.EMPTY) {
                    col++;
                    continue;
                }
                int start = col;
                while (col < size && pixel(pixels, stride, col, row) == value) {
                    col++;
                }
                int rgb = BeadPalette.color(value);
                float red = ((rgb >> 16) & 0xFF) / 255.0F;
                float green = ((rgb >> 8) & 0xFF) / 255.0F;
                float blue = (rgb & 0xFF) / 255.0F;
                float x1 = start / (float) size;
                float x2 = col / (float) size;
                float y1 = 1.0F - (row + 1) / (float) size;
                float y2 = 1.0F - row / (float) size;
                addQuad(consumer, matrix, x1, y1, x2, y2, red, green, blue);
            }
        }
    }

    private static void addQuad(VertexConsumer consumer, Matrix4f matrix, float x1, float y1, float x2, float y2,
                                float red, float green, float blue) {
        consumer.vertex(matrix, x1, y1, Z).color(red, green, blue, 1.0F).endVertex();
        consumer.vertex(matrix, x1, y2, Z).color(red, green, blue, 1.0F).endVertex();
        consumer.vertex(matrix, x2, y2, Z).color(red, green, blue, 1.0F).endVertex();
        consumer.vertex(matrix, x2, y1, Z).color(red, green, blue, 1.0F).endVertex();
    }

    private static byte[] getPixels(ItemStack stack, int size) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(BeadArtItem.PATTERN_TAG)) {
            return null;
        }
        byte[] pixels = tag.getByteArray(BeadArtItem.PATTERN_TAG);
        int stride = BeadArtItem.pixelStride(pixels, size);
        return pixels.length >= size * stride ? pixels : null;
    }

    private static byte pixel(byte[] pixels, int stride, int x, int y) {
        int index = y * stride + x;
        return index < pixels.length ? pixels[index] : BeadWorkbenchBlockEntity.EMPTY;
    }

    private BeadArtRenderHelper() {
    }
}
