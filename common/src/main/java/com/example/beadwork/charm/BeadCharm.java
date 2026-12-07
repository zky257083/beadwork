package com.example.beadwork.charm;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class BeadCharm {
    public static final String TAG = "BeadCharm";
    public static final int SLOT_MAINHAND = 0;
    public static final int SLOT_OFFHAND = 1;
    public static final int SLOT_HEAD = 2;
    public static final int SLOT_CHEST = 3;
    public static final int SLOT_LEGS = 4;
    public static final int SLOT_FEET = 5;
    public static final int SLOT_COUNT = 6;

    public static final int ANCHOR_HEAD = 0;
    public static final int ANCHOR_BODY = 1;
    public static final int ANCHOR_BACK = 2;
    public static final int ANCHOR_RIGHT_ARM = 3;
    public static final int ANCHOR_LEFT_ARM = 4;
    public static final int ANCHOR_RIGHT_LEG = 5;
    public static final int ANCHOR_LEFT_LEG = 6;

    public static final String ART = "Art";
    public static final String MODE = "Mode";
    public static final String SCALE = "Scale";
    public static final String X = "X";
    public static final String Y = "Y";
    public static final String Z = "Z";
    public static final String RX = "RX";
    public static final String RY = "RY";
    public static final String RZ = "RZ";
    public static final String ANCHOR = "Anchor";
    public static final String START_X = "StartX";
    public static final String START_Y = "StartY";
    public static final String START_Z = "StartZ";

    public static final String TMP_SCALE = "CharmScale";
    public static final String TMP_X = "CharmX";
    public static final String TMP_Y = "CharmY";
    public static final String TMP_Z = "CharmZ";
    public static final String TMP_RX = "CharmRX";
    public static final String TMP_RY = "CharmRY";
    public static final String TMP_RZ = "CharmRZ";
    public static final String TMP_ANCHOR = "CharmAnchor";
    public static final String TMP_START_X = "CharmStartX";
    public static final String TMP_START_Y = "CharmStartY";
    public static final String TMP_START_Z = "CharmStartZ";

    private static final float DEFAULT_SCALE = 1.0F;
    private static final float DEFAULT_START_Y = 8.0F;

    public record Pose(float scale, float x, float y, float z, float rx, float ry, float rz,
                       int anchor, float startX, float startY, float startZ) {
        public boolean valid() {
            return Float.isFinite(scale) && scale >= 0.05F && scale <= 4.0F
                    && position(x) && position(y) && position(z)
                    && position(startX) && position(startY) && position(startZ)
                    && angle(rx) && angle(ry) && angle(rz)
                    && anchor >= 0 && anchor <= 6;
        }

        private static boolean position(float value) {
            return Float.isFinite(value) && Math.abs(value) <= 32.0F;
        }

        private static boolean angle(float value) {
            return Float.isFinite(value) && Math.abs(value) <= 180.0F;
        }
    }

    public static Pose defaultPose(ItemStack equipment) {
        int anchor = ANCHOR_BODY;
        if (!equipment.isEmpty()) {
            EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(equipment);
            if (slot == EquipmentSlot.HEAD) {
                anchor = ANCHOR_HEAD;
            } else if (slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET) {
                anchor = ANCHOR_RIGHT_LEG;
            }
        }
        return new Pose(DEFAULT_SCALE, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
                anchor, 0.0F, DEFAULT_START_Y, 0.0F);
    }

    public static boolean has(ItemStack stack) {
        return stack.hasTag() && stack.getTag().contains(TAG);
    }

    public static CompoundTag get(ItemStack stack) {
        return has(stack) ? stack.getTag().getCompound(TAG) : new CompoundTag();
    }

    public static Pose pose(ItemStack stack) {
        CompoundTag tag = get(stack);
        if (!tag.contains(SCALE)) {
            return defaultPose(stack);
        }
        float startY = tag.contains(START_Y) ? tag.getFloat(START_Y) : DEFAULT_START_Y;
        Pose pose = new Pose(tag.getFloat(SCALE), tag.getFloat(X), tag.getFloat(Y), tag.getFloat(Z),
                tag.getFloat(RX), tag.getFloat(RY), tag.getFloat(RZ), tag.getInt(ANCHOR),
                tag.getFloat(START_X), startY, tag.getFloat(START_Z));
        return pose.valid() ? pose : defaultPose(stack);
    }

    public static Pose readPose(ItemStack art, ItemStack equipment) {
        CompoundTag tag = art.getTag();
        if (tag == null || !tag.contains(TMP_SCALE)) {
            return defaultPose(equipment);
        }
        Pose pose = new Pose(tag.getFloat(TMP_SCALE), tag.getFloat(TMP_X), tag.getFloat(TMP_Y), tag.getFloat(TMP_Z),
                tag.getFloat(TMP_RX), tag.getFloat(TMP_RY), tag.getFloat(TMP_RZ), tag.getInt(TMP_ANCHOR),
                tag.getFloat(TMP_START_X), tag.getFloat(TMP_START_Y), tag.getFloat(TMP_START_Z));
        return pose.valid() ? pose : defaultPose(equipment);
    }

    public static void writePose(ItemStack art, Pose pose) {
        CompoundTag tag = art.getOrCreateTag();
        tag.putFloat(TMP_SCALE, pose.scale());
        tag.putFloat(TMP_X, pose.x());
        tag.putFloat(TMP_Y, pose.y());
        tag.putFloat(TMP_Z, pose.z());
        tag.putFloat(TMP_RX, pose.rx());
        tag.putFloat(TMP_RY, pose.ry());
        tag.putFloat(TMP_RZ, pose.rz());
        tag.putInt(TMP_ANCHOR, pose.anchor());
        tag.putFloat(TMP_START_X, pose.startX());
        tag.putFloat(TMP_START_Y, pose.startY());
        tag.putFloat(TMP_START_Z, pose.startZ());
    }

    public static void attach(ItemStack equipment, ItemStack art, boolean slime) {
        attach(equipment, art, slime, readPose(art, equipment));
    }

    public static void attach(ItemStack equipment, ItemStack art, boolean slime, Pose pose) {
        ItemStack artCopy = art.copy();
        artCopy.setCount(1);
        CompoundTag artTag = artCopy.getTag();
        if (artTag != null) {
            removeTemp(artTag);
            if (artTag.isEmpty()) {
                artCopy.setTag(null);
            }
        }
        CompoundTag charm = new CompoundTag();
        charm.put(ART, artCopy.save(new CompoundTag()));
        charm.putString(MODE, slime ? "slime" : "string");
        charm.putFloat(SCALE, pose.scale());
        charm.putFloat(X, pose.x());
        charm.putFloat(Y, pose.y());
        charm.putFloat(Z, pose.z());
        charm.putFloat(RX, pose.rx());
        charm.putFloat(RY, pose.ry());
        charm.putFloat(RZ, pose.rz());
        charm.putInt(ANCHOR, pose.anchor());
        charm.putFloat(START_X, pose.startX());
        charm.putFloat(START_Y, pose.startY());
        charm.putFloat(START_Z, pose.startZ());
        equipment.getOrCreateTag().put(TAG, charm);
    }

    public static void copyPoseToArt(ItemStack charmStack, ItemStack art) {
        Pose pose = pose(charmStack);
        writePose(art, pose);
    }

    public static ItemStack getArt(ItemStack stack) {
        CompoundTag tag = get(stack);
        return tag.contains(ART) ? ItemStack.of(tag.getCompound(ART)) : ItemStack.EMPTY;
    }

    public static String getMode(ItemStack stack) {
        return get(stack).getString(MODE);
    }

    public static ItemStack getSlotStack(Player player, int slot) {
        return switch (slot) {
            case SLOT_MAINHAND -> player.getMainHandItem();
            case SLOT_OFFHAND -> player.getOffhandItem();
            case SLOT_HEAD -> player.getItemBySlot(EquipmentSlot.HEAD);
            case SLOT_CHEST -> player.getItemBySlot(EquipmentSlot.CHEST);
            case SLOT_LEGS -> player.getItemBySlot(EquipmentSlot.LEGS);
            case SLOT_FEET -> player.getItemBySlot(EquipmentSlot.FEET);
            default -> ItemStack.EMPTY;
        };
    }

    public static void setSlotStack(Player player, int slot, ItemStack stack) {
        switch (slot) {
            case SLOT_MAINHAND -> player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            case SLOT_OFFHAND -> player.setItemInHand(InteractionHand.OFF_HAND, stack);
            case SLOT_HEAD -> player.setItemSlot(EquipmentSlot.HEAD, stack);
            case SLOT_CHEST -> player.setItemSlot(EquipmentSlot.CHEST, stack);
            case SLOT_LEGS -> player.setItemSlot(EquipmentSlot.LEGS, stack);
            case SLOT_FEET -> player.setItemSlot(EquipmentSlot.FEET, stack);
            default -> {
            }
        }
    }

    public static int findCharmSlot(Player player) {
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (has(getSlotStack(player, slot))) {
                return slot;
            }
        }
        return -1;
    }

    private static void removeTemp(CompoundTag tag) {
        tag.remove(TMP_SCALE);
        tag.remove(TMP_X);
        tag.remove(TMP_Y);
        tag.remove(TMP_Z);
        tag.remove(TMP_RX);
        tag.remove(TMP_RY);
        tag.remove(TMP_RZ);
        tag.remove(TMP_ANCHOR);
        tag.remove(TMP_START_X);
        tag.remove(TMP_START_Y);
        tag.remove(TMP_START_Z);
    }

    private BeadCharm() {
    }
}
