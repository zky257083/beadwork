package com.example.beadwork.menu;

import com.example.beadwork.block.BeadWorkbenchBlockEntity;
import com.example.beadwork.item.BeadArtItem;
import com.example.beadwork.palette.BeadPalette;
import com.example.beadwork.registry.ModBlocks;
import com.example.beadwork.registry.ModItems;
import com.example.beadwork.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class BeadWorkbenchMenu extends AbstractContainerMenu {
    public static final int TOOL_NONE = 0;
    public static final int TOOL_TWEEZERS = 1;
    public static final int TOOL_PEN = 2;
    public static final int BEAD_CAPACITY = 32;

    public static final int BOARD_SLOT_X = 212;
    public static final int BOARD_SLOT_Y = 122;

    public static final int INVENTORY_X = 63;
    public static final int HOTBAR_Y = 242;

    private static final int DATA_HELD_TOOL = 0;
    private static final int DATA_BEAD_COUNT = 1;
    private static final int DATA_BEAD_START = 2;

    private final BlockPos pos;
    private final Inventory inventory;
    private final SimpleContainer boardSlot = new SimpleContainer(1);
    private int heldTool;
    private int beadCount;
    private final int[] beadStack = new int[BEAD_CAPACITY];

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index == DATA_HELD_TOOL) {
                return heldTool;
            }
            if (index == DATA_BEAD_COUNT) {
                return beadCount;
            }
            int bead = index - DATA_BEAD_START;
            return bead >= 0 && bead < BEAD_CAPACITY ? beadStack[bead] : 0;
        }

        @Override
        public void set(int index, int value) {
            if (index == DATA_HELD_TOOL) {
                heldTool = value;
                return;
            }
            if (index == DATA_BEAD_COUNT) {
                beadCount = value;
                return;
            }
            int bead = index - DATA_BEAD_START;
            if (bead >= 0 && bead < BEAD_CAPACITY) {
                beadStack[bead] = value;
            }
        }

        @Override
        public int getCount() {
            return DATA_BEAD_START + BEAD_CAPACITY;
        }
    };

    public BeadWorkbenchMenu(int syncId, Inventory inventory, BlockPos pos) {
        super(ModMenus.BEAD_WORKBENCH.get(), syncId);
        this.pos = pos;
        this.inventory = inventory;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 10000, 10000));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, INVENTORY_X + col * 18, HOTBAR_Y));
        }
        this.boardSlot.addListener(this::slotsChanged);
        this.addSlot(new Slot(this.boardSlot, 0, BOARD_SLOT_X, BOARD_SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isBoardItem(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        this.addDataSlots(this.data);
        if (!inventory.player.level().isClientSide) {
            BeadWorkbenchBlockEntity be = getBlockEntity();
            if (be != null) {
                be.setBoardSize(0);
            }
        }
    }

    public static BeadWorkbenchMenu create(int syncId, Inventory inventory, FriendlyByteBuf buf) {
        return new BeadWorkbenchMenu(syncId, inventory, buf.readBlockPos());
    }

    public BlockPos getPos() {
        return pos;
    }

    public int getHeldTool() {
        return heldTool;
    }

    public int getBeadCount() {
        return beadCount;
    }

    public int getTopBeadColor() {
        return beadCount > 0 ? beadStack[beadCount - 1] : -1;
    }

    public ItemStack getBoardSlotStack() {
        return this.boardSlot.getItem(0);
    }

    public boolean hasInfiniteBag() {
        Inventory inv = this.inventory;
        int limit = Math.min(36, inv.getContainerSize());
        for (int i = 0; i < limit; i++) {
            if (inv.getItem(i).is(ModItems.INFINITE_BEAD_BAG.get())) {
                return true;
            }
        }
        return false;
    }

    public BeadWorkbenchBlockEntity getBlockEntity() {
        if (inventory.player.level().getBlockEntity(pos) instanceof BeadWorkbenchBlockEntity be) {
            return be;
        }
        return null;
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == this.boardSlot && !this.inventory.player.level().isClientSide) {
            syncBoardSlot();
        }
    }

    private void syncBoardSlot() {
        BeadWorkbenchBlockEntity be = getBlockEntity();
        if (be == null) {
            return;
        }
        ItemStack stack = this.boardSlot.getItem(0);
        if (stack.isEmpty()) {
            return;
        }
        if (stack.getItem() == ModItems.BEAD_ART.get()) {
            int size = BeadArtItem.getSize(stack);
            CompoundTag tag = stack.getTag();
            byte[] pixels = tag != null && tag.contains(BeadArtItem.PATTERN_TAG)
                    ? tag.getByteArray(BeadArtItem.PATTERN_TAG) : new byte[0];
            be.loadBoard(size, pixels);
            return;
        }
        int size = ModItems.boardSizeOf(stack);
        if (size > 0 && size != be.getBoardSize()) {
            be.resetForBoard(size);
        }
    }

    private static boolean isBoardItem(ItemStack stack) {
        return !stack.isEmpty() && (ModItems.isSizeBoard(stack) || stack.getItem() == ModItems.BEAD_ART.get());
    }

    private boolean hasActiveBoard() {
        return isBoardItem(this.boardSlot.getItem(0));
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (player.level().isClientSide) {
            return false;
        }
        BeadWorkbenchBlockEntity be = getBlockEntity();
        if (be == null) {
            return false;
        }
        switch (BeadActions.action(id)) {
            case BeadActions.PICK_TOOL -> pickTool(player, BeadActions.first(id));
            case BeadActions.PICK_COLOR -> pickColor(be, BeadActions.first(id));
            case BeadActions.PICK_COLOR_FILL -> pickColorFill(be, BeadActions.first(id));
            case BeadActions.SET_DEFAULT_SHADE -> be.setDefaultShade(BeadActions.first(id), BeadActions.second(id));
            case BeadActions.GRID_LEFT_CLICK -> gridClick(be, BeadActions.first(id), BeadActions.second(id));
            case BeadActions.RIGHT_CLICK -> rightClick(be);
            case BeadActions.SHIFT_RIGHT_CLICK -> shiftRightClick(be);
            case BeadActions.FINISH -> finish(be, player);
            case BeadActions.DEPOSIT -> deposit(be, player);
            case BeadActions.CLEAR_BOARD -> {
                if (hasActiveBoard()) {
                    be.clearBoard();
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private void pickTool(Player player, int tool) {
        if (tool != TOOL_TWEEZERS && tool != TOOL_PEN) {
            return;
        }
        if (heldTool == tool) {
            return;
        }
        if (beadCount > 0) {
            return;
        }
        Item required = tool == TOOL_TWEEZERS ? ModItems.TWEEZERS.get() : ModItems.BEAD_PEN.get();
        if (!hasHotbarItem(player, required)) {
            return;
        }
        heldTool = tool;
        beadCount = 0;
    }

    private static boolean hasHotbarItem(Player player, Item item) {
        Inventory inv = player.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            if (inv.getItem(slot).is(item)) {
                return true;
            }
        }
        return false;
    }

    private void pickColor(BeadWorkbenchBlockEntity be, int color) {
        if (heldTool == TOOL_NONE) {
            return;
        }
        if (color < 0 || color >= BeadPalette.COUNT) {
            return;
        }
        boolean infinite = hasInfiniteBag();
        if (heldTool == TOOL_TWEEZERS) {
            if (beadCount > 0 || (!infinite && !be.consumeBead(color))) {
                return;
            }
            beadStack[0] = color;
            beadCount = 1;
            return;
        }
        if (beadCount >= BEAD_CAPACITY || (!infinite && !be.consumeBead(color))) {
            return;
        }
        beadStack[beadCount++] = color;
    }

    private void pickColorFill(BeadWorkbenchBlockEntity be, int color) {
        if (heldTool == TOOL_NONE) {
            return;
        }
        if (color < 0 || color >= BeadPalette.COUNT) {
            return;
        }
        boolean infinite = hasInfiniteBag();
        if (heldTool == TOOL_TWEEZERS) {
            if (beadCount == 0 && (infinite || be.consumeBead(color))) {
                beadStack[0] = color;
                beadCount = 1;
            }
            return;
        }
        int want = BEAD_CAPACITY - beadCount;
        if (want <= 0) {
            return;
        }
        int got = infinite ? want : be.consumeBeads(color, want);
        for (int i = 0; i < got; i++) {
            beadStack[beadCount++] = color;
        }
    }

    private void gridClick(BeadWorkbenchBlockEntity be, int x, int y) {
        if (!hasActiveBoard()) {
            return;
        }
        int size = be.getBoardSize();
        if (x < 0 || x >= size || y < 0 || y >= size) {
            return;
        }
        if (be.getPixel(x, y) != BeadWorkbenchBlockEntity.EMPTY) {
            if (heldTool == TOOL_TWEEZERS) {
                be.removePixel(x, y);
            }
            return;
        }
        if (beadCount <= 0) {
            return;
        }
        be.setPixel(x, y, (byte) beadStack[beadCount - 1]);
        beadCount--;
    }

    private void rightClick(BeadWorkbenchBlockEntity be) {
        if (beadCount > 0) {
            be.addBead(beadStack[beadCount - 1], 1);
            beadCount--;
        } else if (heldTool != TOOL_NONE) {
            heldTool = TOOL_NONE;
        }
    }

    private void shiftRightClick(BeadWorkbenchBlockEntity be) {
        if (beadCount > 0) {
            for (int i = 0; i < beadCount; i++) {
                be.addBead(beadStack[i], 1);
            }
            beadCount = 0;
        } else if (heldTool != TOOL_NONE) {
            heldTool = TOOL_NONE;
        }
    }

    private void finish(BeadWorkbenchBlockEntity be, Player player) {
        if (!hasActiveBoard()) {
            return;
        }
        int size = be.getBoardSize();
        if (size <= 0) {
            return;
        }
        byte[] pixels = be.copyPixels();
        boolean empty = true;
        for (int y = 0; y < size && empty; y++) {
            for (int x = 0; x < size; x++) {
                if (be.getPixel(x, y) != BeadWorkbenchBlockEntity.EMPTY) {
                    empty = false;
                    break;
                }
            }
        }
        if (empty) {
            return;
        }
        ItemStack slotStack = this.boardSlot.getItem(0);
        if (slotStack.getItem() == ModItems.BEAD_ART.get()) {
            CompoundTag tag = slotStack.getOrCreateTag();
            tag.putByteArray(BeadArtItem.PATTERN_TAG, pixels);
            tag.putInt(BeadArtItem.SIZE_TAG, size);
            this.boardSlot.setChanged();
            return;
        }
        ItemStack art = new ItemStack(ModItems.BEAD_ART.get());
        CompoundTag tag = art.getOrCreateTag();
        tag.putByteArray(BeadArtItem.PATTERN_TAG, pixels);
        tag.putInt(BeadArtItem.SIZE_TAG, size);
        if (!player.getInventory().add(art)) {
            player.drop(art, false);
        }
        be.clear();
    }

    private void deposit(BeadWorkbenchBlockEntity be, Player player) {
        Inventory inv = player.getInventory();
        for (int slot = 0; slot < inv.getContainerSize(); slot++) {
            ItemStack stack = inv.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            int color = ModItems.colorOfFiredBead(stack);
            if (color < 0) {
                continue;
            }
            be.addBead(color, stack.getCount());
            inv.setItem(slot, ItemStack.EMPTY);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player.level().isClientSide) {
            return;
        }
        ItemStack board = this.boardSlot.removeItemNoUpdate(0);
        if (!board.isEmpty()) {
            if (!player.getInventory().add(board)) {
                player.drop(board, false);
            }
        }
        if (beadCount > 0) {
            BeadWorkbenchBlockEntity be = getBlockEntity();
            if (be != null) {
                for (int i = 0; i < beadCount; i++) {
                    be.addBead(beadStack[i], 1);
                }
            }
            beadCount = 0;
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().getBlockState(pos).is(ModBlocks.BEAD_WORKBENCH.get())
                && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }
}
