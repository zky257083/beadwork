package com.example.beadwork.block;

import com.example.beadwork.palette.BeadPalette;
import com.example.beadwork.registry.ModBlockEntities;
import com.example.beadwork.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ColorWorkshopBlockEntity extends BlockEntity {
    public static final int INPUT_SLOTS = 6;
    public static final int DYE_SLOT = 6;
    public static final int OUTPUT_START = 7;
    public static final int SLOT_COUNT = 13;
    public static final int PROCESS_TIME = 200;

    private final SimpleContainer items = new SimpleContainer(SLOT_COUNT);
    private int progress;
    private boolean lighten;
    private boolean processing;
    private int activeLane = -1;

    public ColorWorkshopBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COLOR_WORKSHOP.get(), pos, state);
        this.items.addListener(container -> this.setChanged());
    }

    public SimpleContainer getItems() {
        return items;
    }

    public int getProgress() {
        return progress;
    }

    public boolean isLighten() {
        return lighten;
    }

    public boolean isProcessing() {
        return processing;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ColorWorkshopBlockEntity be) {
        be.tick();
    }

    private void tick() {
        if (progress > 0) {
            progress++;
            if (progress >= PROCESS_TIME) {
                finishOperation();
                progress = 0;
                processing = false;
                setChanged();
            }
            return;
        }
        if (tryStart()) {
            progress = 1;
        }
    }

    private boolean tryStart() {
        ItemStack dye = items.getItem(DYE_SLOT);
        boolean direction;
        if (dye.is(Items.WHITE_DYE)) {
            direction = true;
        } else if (dye.is(Items.BLACK_DYE)) {
            direction = false;
        } else {
            return false;
        }

        for (int i = 0; i < INPUT_SLOTS; i++) {
            if (!canProcess(i, direction)) {
                continue;
            }
            dye.shrink(1);
            if (dye.isEmpty()) {
                items.setItem(DYE_SLOT, ItemStack.EMPTY);
            }
            lighten = direction;
            activeLane = i;
            processing = true;
            setChanged();
            return true;
        }
        return false;
    }

    private boolean canProcess(int lane, boolean direction) {
        ItemStack input = items.getItem(lane);
        if (input.isEmpty()) {
            return false;
        }
        int color = ModItems.colorOfUnfiredBead(input);
        if (color < 0) {
            return false;
        }
        int target = direction ? BeadPalette.lighten(color) : BeadPalette.darken(color);
        if (target == color) {
            return false;
        }
        return canAccept(items.getItem(OUTPUT_START + lane), ModItems.UNFIRED_BEADS[target].get(), input.getCount());
    }

    private void finishOperation() {
        int lane = activeLane;
        activeLane = -1;
        if (lane < 0 || lane >= INPUT_SLOTS) {
            return;
        }
        ItemStack input = items.getItem(lane);
        if (input.isEmpty()) {
            return;
        }
        int color = ModItems.colorOfUnfiredBead(input);
        if (color < 0) {
            return;
        }
        int target = lighten ? BeadPalette.lighten(color) : BeadPalette.darken(color);
        if (target == color) {
            return;
        }
        ItemStack output = items.getItem(OUTPUT_START + lane);
        if (!canAccept(output, ModItems.UNFIRED_BEADS[target].get(), input.getCount())) {
            return;
        }
        if (output.isEmpty()) {
            items.setItem(OUTPUT_START + lane, new ItemStack(ModItems.UNFIRED_BEADS[target].get(), input.getCount()));
        } else {
            output.grow(input.getCount());
        }
        items.setItem(lane, ItemStack.EMPTY);
    }

    private static boolean canAccept(ItemStack output, Item item, int count) {
        if (output.isEmpty()) {
            return count <= 64;
        }
        return output.is(item) && output.getCount() + count <= output.getMaxStackSize();
    }

    public void dropContents(Level level, BlockPos pos) {
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = items.getItem(i);
            if (!stack.isEmpty()) {
                net.minecraft.world.level.block.Block.popResource(level, pos, stack);
                items.setItem(i, ItemStack.EMPTY);
            }
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        progress = tag.getInt("Progress");
        lighten = tag.getBoolean("Lighten");
        activeLane = tag.contains("ActiveLane") ? tag.getInt("ActiveLane") : -1;
        processing = progress > 0;
        if (tag.contains("Inventory")) {
            NonNullList<ItemStack> list = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tag.getCompound("Inventory"), list);
            for (int i = 0; i < SLOT_COUNT; i++) {
                items.setItem(i, list.get(i));
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        NonNullList<ItemStack> list = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        for (int i = 0; i < SLOT_COUNT; i++) {
            list.set(i, items.getItem(i));
        }
        tag.put("Inventory", ContainerHelper.saveAllItems(new CompoundTag(), list));
        tag.putInt("Progress", progress);
        tag.putBoolean("Lighten", lighten);
        tag.putInt("ActiveLane", activeLane);
    }
}
