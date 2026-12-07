package com.example.beadwork.mixin;

import com.example.beadwork.charm.BeadCharm;
import com.example.beadwork.client.pegboard.BeadDecorationMotion;
import com.example.beadwork.client.pegboard.BeadDecorationRender;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @Inject(method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At("HEAD"))
    private void template$decorate(ItemStack stack, ItemDisplayContext context, boolean leftHand,
                                   PoseStack pose, MultiBufferSource buffers, int light, int overlay,
                                   BakedModel model, CallbackInfo ci) {
        if (!BeadCharm.has(stack) || model == null) {
            return;
        }
        pose.pushPose();
        ForgeHooksClient.handleCameraTransforms(pose, model, context, leftHand);
        pose.translate(0.0F, 0.0F, 0.06F);
        BeadDecorationRender.item(stack, pose, buffers, light, model, context, leftHand);
        pose.popPose();
    }

    @Inject(method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
            at = @At("HEAD"))
    private void template$pushOwner(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
                                           boolean leftHand, PoseStack pose, MultiBufferSource buffers,
                                           Level level, int light, int overlay, int seed, CallbackInfo ci) {
        BeadDecorationMotion.pushRenderOwner(entity);
    }

    @Inject(method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
            at = @At("RETURN"))
    private void template$popOwner(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
                                          boolean leftHand, PoseStack pose, MultiBufferSource buffers,
                                          Level level, int light, int overlay, int seed, CallbackInfo ci) {
        BeadDecorationMotion.popRenderOwner();
    }
}
