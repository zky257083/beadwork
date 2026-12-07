package com.example.beadwork.forge;

import com.example.beadwork.Beadwork;
import com.example.beadwork.client.pegboard.BeadArmorLayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Beadwork.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class BeadworkForgeClientEvents {
    private BeadworkForgeClientEvents() {
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        event.getSkins().forEach(skin -> add(event.getSkin(skin)));
        add(event.getRenderer(EntityType.ARMOR_STAND));
    }

    private static void add(EntityRenderer<?> renderer) {
        if (renderer instanceof LivingEntityRenderer<?, ?> living) {
            addLiving(living);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addLiving(LivingEntityRenderer<?, ?> renderer) {
        ((LivingEntityRenderer) renderer).addLayer(new BeadArmorLayer((LivingEntityRenderer) renderer));
    }
}
