package com.example.beadwork.registry;

import com.example.beadwork.Beadwork;
import com.example.beadwork.block.BeadWorkbenchBlock;
import com.example.beadwork.block.ColorWorkshopBlock;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Beadwork.MOD_ID, Registries.BLOCK);

    public static final RegistrySupplier<BeadWorkbenchBlock> BEAD_WORKBENCH = BLOCKS.register("bead_workbench",
            () -> new BeadWorkbenchBlock(BlockBehaviour.Properties.of().strength(1.0F)));

    public static final RegistrySupplier<ColorWorkshopBlock> COLOR_WORKSHOP = BLOCKS.register("color_workshop",
            () -> new ColorWorkshopBlock(BlockBehaviour.Properties.of().strength(1.0F)));

    private ModBlocks() {
    }
}
