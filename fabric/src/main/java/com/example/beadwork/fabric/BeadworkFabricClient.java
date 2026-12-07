package com.example.beadwork.fabric;

import com.example.beadwork.client.BeadArtRenderHelper;
import com.example.beadwork.client.ClientInit;
import com.example.beadwork.client.pegboard.BeadArmorLayer;
import com.example.beadwork.registry.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;

public class BeadworkFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientInit.init();
        BuiltinItemRendererRegistry.INSTANCE.register(ModItems.BEAD_ART.get(),
                (stack, mode, matrices, vertexConsumers, light, overlay) ->
                        BeadArtRenderHelper.render(stack, matrices, vertexConsumers));
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
                (entityType, entityRenderer, registrationHelper, context) ->
                        registrationHelper.register(new BeadArmorLayer<>(entityRenderer)));
    }
}
