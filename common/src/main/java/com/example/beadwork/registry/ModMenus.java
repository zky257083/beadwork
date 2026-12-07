package com.example.beadwork.registry;

import com.example.beadwork.Beadwork;
import com.example.beadwork.menu.BeadWorkbenchMenu;
import com.example.beadwork.menu.ColorWorkshopMenu;
import dev.architectury.registry.menu.MenuRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Beadwork.MOD_ID, Registries.MENU);

    public static final RegistrySupplier<MenuType<BeadWorkbenchMenu>> BEAD_WORKBENCH =
            MENUS.register("bead_workbench", () -> MenuRegistry.ofExtended(BeadWorkbenchMenu::create));

    public static final RegistrySupplier<MenuType<ColorWorkshopMenu>> COLOR_WORKSHOP =
            MENUS.register("color_workshop", () -> MenuRegistry.ofExtended(ColorWorkshopMenu::create));

    private ModMenus() {
    }
}
