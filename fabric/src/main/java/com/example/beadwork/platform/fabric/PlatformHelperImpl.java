package com.example.beadwork.platform.fabric;

import com.example.beadwork.item.BeadArtItem;
import net.minecraft.world.item.Item;

public final class PlatformHelperImpl {
    public static BeadArtItem createBeadArtItem(Item.Properties properties) {
        return new BeadArtItem(properties);
    }

    private PlatformHelperImpl() {
    }
}
