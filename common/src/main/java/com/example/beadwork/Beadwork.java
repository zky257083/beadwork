package com.example.beadwork;

import com.example.beadwork.registry.ModBlockEntities;
import com.example.beadwork.registry.ModCreativeTabs;
import com.example.beadwork.registry.ModBlocks;
import com.example.beadwork.registry.ModItems;
import com.example.beadwork.network.CharmOffsetPacket;
import com.example.beadwork.registry.ModMenus;
import com.example.beadwork.registry.ModRecipes;

public final class Beadwork {
    public static final String MOD_ID = "beadwork";

    public static void init() {
        ModBlocks.BLOCKS.register();
        ModItems.ITEMS.register();
        ModCreativeTabs.TABS.register();
        ModBlockEntities.BLOCK_ENTITY_TYPES.register();
        ModMenus.MENUS.register();
        ModRecipes.SERIALIZERS.register();
        CharmOffsetPacket.register();
    }

    private Beadwork() {
    }
}
