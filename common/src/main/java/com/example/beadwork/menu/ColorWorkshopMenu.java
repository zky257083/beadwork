package com.example.beadwork.menu;

import com.example.beadwork.block.ColorWorkshopBlockEntity;
import com.example.beadwork.registry.ModBlocks;
import com.example.beadwork.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ColorWorkshopMenu extends AbstractContainerMenu {
    public static final int PANEL_WIDTH = 176;
    public static final int PANEL_HEIGHT = 166;

    private final BlockPos pos;
    private final Inventory inventory;
    private final Container container;

    private int clientProgress;
    private int clientLighten;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (inventory.player.level().isClientSide) {
                return index == 0 ? clientProgress : clientLighten;
            }
            ColorWorkshopBlockEntity be = getBlockEntity();
            if (be == null) {
                return 0;
            }
            return index == 0 ? be.getProgress() : (be.isLighten() ? 1 : 0);
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                clientProgress = value;
            } else {
                clientLighten = value;
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public ColorWorkshopMenu(int syncId, Inventory inventory, BlockPos pos) {
        super(ModMenus.COLOR_WORKSHOP.get(), syncId);
        this.pos = pos;
        this.inventory = inventory;
        ColorWorkshopBlockEntity be = getBlockEntity();
        if (!inventory.player.level().isClientSide && be != null) {
            this.container = be.getItems();
        } else {
            this.container = new SimpleContainer(ColorWorkshopBlockEntity.SLOT_COUNT);
        }

        for (int i = 0; i < ColorWorkshopBlockEntity.INPUT_SLOTS; i++) {
            this.addSlot(new Slot(this.container, i, 8 + i * 18, 20));
        }
        for (int i = 0; i < ColorWorkshopBlockEntity.INPUT_SLOTS; i++) {
            this.addSlot(new Slot(this.container, ColorWorkshopBlockEntity.OUTPUT_START + i, 8 + i * 18, 44) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        this.addSlot(new Slot(this.container, ColorWorkshopBlockEntity.DYE_SLOT, 126, 32) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.WHITE_DYE) || stack.is(Items.BLACK_DYE);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
        this.addDataSlots(this.data);
    }

    public static ColorWorkshopMenu create(int syncId, Inventory inventory, FriendlyByteBuf buf) {
        return new ColorWorkshopMenu(syncId, inventory, buf.readBlockPos());
    }

    public BlockPos getPos() {
        return pos;
    }

    public int getProgress() {
        return clientProgress;
    }

    public boolean isLighten() {
        return clientLighten != 0;
    }

    public ColorWorkshopBlockEntity getBlockEntity() {
        if (inventory.player.level().getBlockEntity(pos) instanceof ColorWorkshopBlockEntity be) {
            return be;
        }
        return null;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().getBlockState(pos).is(ModBlocks.COLOR_WORKSHOP.get())
                && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }
}
