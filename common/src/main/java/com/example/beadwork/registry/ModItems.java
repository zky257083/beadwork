package com.example.beadwork.registry;

import com.example.beadwork.Beadwork;
import com.example.beadwork.item.BeadArtItem;
import com.example.beadwork.item.InfiniteBeadBagItem;
import com.example.beadwork.palette.BeadPalette;
import com.example.beadwork.platform.PlatformHelper;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Beadwork.MOD_ID, Registries.ITEM);

    public static final RegistrySupplier<Item> BEAD = ITEMS.register("bead",
            () -> new Item(new Item.Properties()));

    public static final RegistrySupplier<BlockItem> BEAD_WORKBENCH = ITEMS.register("bead_workbench",
            () -> new BlockItem(ModBlocks.BEAD_WORKBENCH.get(), new Item.Properties()));

    public static final RegistrySupplier<BlockItem> COLOR_WORKSHOP = ITEMS.register("color_workshop",
            () -> new BlockItem(ModBlocks.COLOR_WORKSHOP.get(), new Item.Properties()));

    public static final RegistrySupplier<BeadArtItem> BEAD_ART = ITEMS.register("bead_art",
            () -> PlatformHelper.createBeadArtItem(new Item.Properties().stacksTo(1)));

    public static final RegistrySupplier<Item> BEAD_BOARD = ITEMS.register("bead_board",
            () -> new Item(new Item.Properties()));

    public static final RegistrySupplier<Item> BEAD_BOX = ITEMS.register("bead_box",
            () -> new Item(new Item.Properties()));

    public static final RegistrySupplier<Item> TWEEZERS = ITEMS.register("tweezers",
            () -> new Item(new Item.Properties()));

    public static final RegistrySupplier<Item> BEAD_PEN = ITEMS.register("bead_pen",
            () -> new Item(new Item.Properties()));

    public static final RegistrySupplier<InfiniteBeadBagItem> INFINITE_BEAD_BAG = ITEMS.register("infinite_bead_bag",
            () -> new InfiniteBeadBagItem(new Item.Properties().stacksTo(1)));

    public static final RegistrySupplier<Item> BEAD_BOARD_16 = ITEMS.register("bead_board_16",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistrySupplier<Item> BEAD_BOARD_32 = ITEMS.register("bead_board_32",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistrySupplier<Item> BEAD_BOARD_48 = ITEMS.register("bead_board_48",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistrySupplier<Item> BEAD_BOARD_64 = ITEMS.register("bead_board_64",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistrySupplier<Item> BEAD_BOARD_128 = ITEMS.register("bead_board_128",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistrySupplier<Item>[] UNFIRED_BEADS = createUnfiredBeads();
    public static final RegistrySupplier<Item>[] FIRED_BEADS = createFiredBeads();

    @SuppressWarnings("unchecked")
    private static RegistrySupplier<Item>[] createUnfiredBeads() {
        RegistrySupplier<Item>[] items = new RegistrySupplier[BeadPalette.COUNT];
        for (int base = 0; base < BeadPalette.SIZE; base++) {
            items[base] = ITEMS.register("unfired_" + BeadPalette.name(base) + "_beads",
                    () -> new Item(new Item.Properties()));
        }
        for (int color = BeadPalette.SIZE; color < BeadPalette.COUNT; color++) {
            int base = BeadPalette.baseOf(color);
            String suffix = BeadPalette.shadeSuffix(BeadPalette.shadeOf(color));
            items[color] = ITEMS.register("unfired_" + BeadPalette.name(base) + "_beads_" + suffix,
                    () -> new Item(new Item.Properties()));
        }
        return items;
    }

    @SuppressWarnings("unchecked")
    private static RegistrySupplier<Item>[] createFiredBeads() {
        RegistrySupplier<Item>[] items = new RegistrySupplier[BeadPalette.COUNT];
        for (int base = 0; base < BeadPalette.SIZE; base++) {
            items[base] = ITEMS.register(BeadPalette.name(base) + "_beads",
                    () -> new Item(new Item.Properties()));
        }
        for (int color = BeadPalette.SIZE; color < BeadPalette.COUNT; color++) {
            int base = BeadPalette.baseOf(color);
            String suffix = BeadPalette.shadeSuffix(BeadPalette.shadeOf(color));
            items[color] = ITEMS.register(BeadPalette.name(base) + "_beads_" + suffix,
                    () -> new Item(new Item.Properties()));
        }
        return items;
    }

    public static int boardSizeOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        Item item = stack.getItem();
        if (item == BEAD_BOARD_16.get()) {
            return 16;
        }
        if (item == BEAD_BOARD_32.get()) {
            return 32;
        }
        if (item == BEAD_BOARD_48.get()) {
            return 48;
        }
        if (item == BEAD_BOARD_64.get()) {
            return 64;
        }
        if (item == BEAD_BOARD_128.get()) {
            return 128;
        }
        return 0;
    }

    public static boolean isSizeBoard(ItemStack stack) {
        return boardSizeOf(stack) > 0;
    }

    public static int colorOfFiredBead(ItemStack stack) {
        if (stack.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < FIRED_BEADS.length; i++) {
            if (stack.getItem() == FIRED_BEADS[i].get()) {
                return i;
            }
        }
        return -1;
    }

    public static int colorOfUnfiredBead(ItemStack stack) {
        if (stack.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < UNFIRED_BEADS.length; i++) {
            if (stack.getItem() == UNFIRED_BEADS[i].get()) {
                return i;
            }
        }
        return -1;
    }

    public static ItemStack firedStack(int color, int count) {
        return new ItemStack(FIRED_BEADS[color].get(), count);
    }

    public static ItemStack unfiredStack(int color, int count) {
        return new ItemStack(UNFIRED_BEADS[color].get(), count);
    }

    private ModItems() {
    }
}
