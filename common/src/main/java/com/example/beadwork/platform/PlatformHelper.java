package com.example.beadwork.platform;

import com.example.beadwork.item.BeadArtItem;
import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.world.item.Item;

public final class PlatformHelper {
    @ExpectPlatform
    public static BeadArtItem createBeadArtItem(Item.Properties properties) {
        throw new AssertionError();
    }

    private PlatformHelper() {
    }
}
