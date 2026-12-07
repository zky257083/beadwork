package com.example.beadwork.registry;

import com.example.beadwork.Beadwork;
import com.example.beadwork.block.BeadWorkbenchBlockEntity;
import com.example.beadwork.block.ColorWorkshopBlockEntity;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Beadwork.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<BeadWorkbenchBlockEntity>> BEAD_WORKBENCH =
            BLOCK_ENTITY_TYPES.register("bead_workbench",
                    () -> BlockEntityType.Builder.of(BeadWorkbenchBlockEntity::new, ModBlocks.BEAD_WORKBENCH.get()).build(null));

    public static final RegistrySupplier<BlockEntityType<ColorWorkshopBlockEntity>> COLOR_WORKSHOP =
            BLOCK_ENTITY_TYPES.register("color_workshop",
                    () -> BlockEntityType.Builder.of(ColorWorkshopBlockEntity::new, ModBlocks.COLOR_WORKSHOP.get()).build(null));

    private ModBlockEntities() {
    }
}
