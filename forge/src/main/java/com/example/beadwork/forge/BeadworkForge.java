package com.example.beadwork.forge;

import com.example.beadwork.Beadwork;
import dev.architectury.platform.forge.EventBuses;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Beadwork.MOD_ID)
public class BeadworkForge {
    public BeadworkForge() {
        EventBuses.registerModEventBus(Beadwork.MOD_ID, FMLJavaModLoadingContext.get().getModEventBus());
        Beadwork.init();
    }
}
