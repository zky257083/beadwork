package com.example.beadwork.fabric;

import com.example.beadwork.Beadwork;
import net.fabricmc.api.ModInitializer;

public class BeadworkFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Beadwork.init();
    }
}
