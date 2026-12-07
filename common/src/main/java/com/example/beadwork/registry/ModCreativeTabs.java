package com.example.beadwork.registry;

import com.example.beadwork.Beadwork;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Beadwork.MOD_ID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("itemGroup.beadwork"))
            .icon(() -> new ItemStack(ModItems.BEAD_BOARD_64.get()))
            .displayItems((parameters, output) -> {
                output.accept(ModItems.BEAD_WORKBENCH.get());
                output.accept(ModItems.COLOR_WORKSHOP.get());
                output.accept(ModItems.BEAD.get());
                output.accept(ModItems.BEAD_BOARD.get());
                output.accept(ModItems.BEAD_BOARD_16.get());
                output.accept(ModItems.BEAD_BOARD_32.get());
                output.accept(ModItems.BEAD_BOARD_48.get());
                output.accept(ModItems.BEAD_BOARD_64.get());
                output.accept(ModItems.BEAD_BOARD_128.get());
                output.accept(ModItems.BEAD_BOX.get());
                output.accept(ModItems.TWEEZERS.get());
                output.accept(ModItems.BEAD_PEN.get());
                output.accept(ModItems.BEAD_ART.get());
                output.accept(ModItems.INFINITE_BEAD_BAG.get());
                for (RegistrySupplier<Item> bead : ModItems.UNFIRED_BEADS) {
                    output.accept(bead.get());
                }
                for (RegistrySupplier<Item> bead : ModItems.FIRED_BEADS) {
                    output.accept(bead.get());
                }
            })
            .build());

    private ModCreativeTabs() {
    }
}
