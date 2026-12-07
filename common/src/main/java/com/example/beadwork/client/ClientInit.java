package com.example.beadwork.client;

import com.example.beadwork.client.pegboard.BeadDecorationMotion;
import com.example.beadwork.menu.BeadWorkbenchMenu;
import com.example.beadwork.menu.ColorWorkshopMenu;
import com.example.beadwork.registry.ModMenus;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.registry.menu.MenuRegistry;

public final class ClientInit {
    public static void init() {
        ClientTickEvent.CLIENT_POST.register(client -> BeadDecorationMotion.tick());
        MenuRegistry.<BeadWorkbenchMenu, BeadWorkbenchScreen>registerScreenFactory(ModMenus.BEAD_WORKBENCH.get(),
                BeadWorkbenchScreen::new);
        MenuRegistry.<ColorWorkshopMenu, ColorWorkshopScreen>registerScreenFactory(ModMenus.COLOR_WORKSHOP.get(),
                ColorWorkshopScreen::new);
        SmithingCharmOverlay.register();
    }

    private ClientInit() {
    }
}
