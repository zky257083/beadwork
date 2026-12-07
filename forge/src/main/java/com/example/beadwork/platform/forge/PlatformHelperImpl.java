package com.example.beadwork.platform.forge;

import com.example.beadwork.item.BeadArtItem;
import com.example.beadwork.item.ForgeBeadArtItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

public final class PlatformHelperImpl {
    public static BeadArtItem createBeadArtItem(Item.Properties properties) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            return new ForgeBeadArtItem(properties);
        }
        return new BeadArtItem(properties);
    }

    private PlatformHelperImpl() {
    }
}
