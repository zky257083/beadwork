package com.example.beadwork.network;

import com.example.beadwork.Beadwork;
import com.example.beadwork.charm.BeadCharm;
import com.example.beadwork.registry.ModItems;
import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;

public final class CharmOffsetPacket {
    public static final ResourceLocation ID = new ResourceLocation(Beadwork.MOD_ID, "charm_offset");

    public static void register() {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, ID, (buf, context) -> {
            float scale = buf.readFloat();
            float x = buf.readFloat();
            float y = buf.readFloat();
            float z = buf.readFloat();
            float rx = buf.readFloat();
            float ry = buf.readFloat();
            float rz = buf.readFloat();
            int anchor = buf.readInt();
            float startX = buf.readFloat();
            float startY = buf.readFloat();
            float startZ = buf.readFloat();
            context.queue(() -> {
                Player player = context.getPlayer();
                if (player == null || !(player.containerMenu instanceof SmithingMenu menu)) {
                    return;
                }
                ItemStack art = menu.getSlot(0).getItem();
                if (!art.is(ModItems.BEAD_ART.get())) {
                    return;
                }
                BeadCharm.Pose pose = new BeadCharm.Pose(scale, x, y, z, rx, ry, rz, anchor, startX, startY, startZ);
                if (!pose.valid()) {
                    return;
                }
                BeadCharm.writePose(art, pose);
                menu.getSlot(0).set(art);
                menu.slotsChanged(menu.getSlot(0).container);
            });
        });
    }

    public static void send(BeadCharm.Pose pose) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeFloat(pose.scale());
        buf.writeFloat(pose.x());
        buf.writeFloat(pose.y());
        buf.writeFloat(pose.z());
        buf.writeFloat(pose.rx());
        buf.writeFloat(pose.ry());
        buf.writeFloat(pose.rz());
        buf.writeInt(pose.anchor());
        buf.writeFloat(pose.startX());
        buf.writeFloat(pose.startY());
        buf.writeFloat(pose.startZ());
        NetworkManager.sendToServer(ID, buf);
    }

    private CharmOffsetPacket() {
    }
}
