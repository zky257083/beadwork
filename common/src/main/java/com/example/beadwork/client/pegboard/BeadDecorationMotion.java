package com.example.beadwork.client.pegboard;

import com.example.beadwork.charm.BeadCharm;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Per-entity movement sampling and per-slot rope state.
 * The rope is driven by the entity's local acceleration, yaw rate and walking gait,
 * which is what makes a hanging artwork lag behind the item when it is swung around.
 */
public final class BeadDecorationMotion {
    private static final Movement STILL = new Movement(Vec3.ZERO, Vec3.ZERO, false);
    private static final WeakHashMap<LivingEntity, Owner> OWNERS = new WeakHashMap<>();
    private static final List<LivingEntity> RENDER_OWNERS = new ArrayList<>();
    private static final double MOTION_SCALE = 0.35D;
    private static final double MAX_ACCELERATION = 12.0D;
    private static Level world;
    private static int ticks;
    private static boolean preview;

    public static void setPreview(boolean value) {
        preview = value;
    }

    public static void pushRenderOwner(LivingEntity owner) {
        RENDER_OWNERS.add(owner);
    }

    public static void popRenderOwner() {
        if (!RENDER_OWNERS.isEmpty()) {
            RENDER_OWNERS.remove(RENDER_OWNERS.size() - 1);
        }
    }

    public static LivingEntity renderOwner() {
        return RENDER_OWNERS.isEmpty() ? null : RENDER_OWNERS.get(RENDER_OWNERS.size() - 1);
    }

    public static BeadRope sample(LivingEntity owner, String channel, BeadCharm.Pose pose,
                                  Vec3 start, double artRadius) {
        if (preview || owner == null) {
            return null;
        }
        Owner o = OWNERS.computeIfAbsent(owner, key -> new Owner());
        Attachment attachment = o.attachments.computeIfAbsent(channel, key -> new Attachment());
        attachment.rope.configure(start, artRadius, pose);
        attachment.seen = ticks;
        return attachment.rope;
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level != world) {
            world = level;
            OWNERS.clear();
            RENDER_OWNERS.clear();
            ticks = 0;
        }
        if (level == null || minecraft.isPaused()) {
            return;
        }
        ticks++;
        if (minecraft.player != null) {
            OWNERS.computeIfAbsent(minecraft.player, key -> new Owner());
        }
        Iterator<Map.Entry<LivingEntity, Owner>> iterator = OWNERS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<LivingEntity, Owner> entry = iterator.next();
            LivingEntity entity = entry.getKey();
            Owner owner = entry.getValue();
            if (entity.isRemoved() || entity.level() != level) {
                iterator.remove();
                continue;
            }
            Vec3 position = entity.position();
            Vec3 velocity = owner.initialized ? position.subtract(owner.position).scale(20.0D) : Vec3.ZERO;
            boolean jump = !owner.initialized || !Double.isFinite(velocity.lengthSqr())
                    || velocity.lengthSqr() > 25600.0D;
            Vec3 acceleration = jump ? Vec3.ZERO : velocity.subtract(owner.velocity).scale(20.0D);
            owner.movement = new Movement(jump ? Vec3.ZERO : velocity, acceleration, jump);
            float yaw = entity.getYRot();
            double radians = Math.toRadians(yaw);
            double yawRate = owner.initialized ? Mth.wrapDegrees(yaw - owner.yaw) * 20.0D : 0.0D;

            owner.position = position;
            owner.velocity = jump ? Vec3.ZERO : velocity;
            owner.yaw = yaw;
            owner.initialized = true;
            owner.attachments.values().removeIf(attachment -> ticks - attachment.seen > 60);
            for (Attachment attachment : owner.attachments.values()) {
                if (jump) {
                    attachment.rope.reset();
                    continue;
                }
                double side = acceleration.x * Math.cos(radians) + acceleration.z * Math.sin(radians)
                        + Math.toRadians(yawRate) * 0.6D;
                double forward = -acceleration.x * Math.sin(radians) + acceleration.z * Math.cos(radians);
                double gait = entity.onGround()
                        ? Math.sin(entity.tickCount * 0.9D) * Math.min(owner.movement.horizontalSpeed(), 6.0D) * 0.35D
                        : 0.0D;
                side = clamp(side * MOTION_SCALE, -MAX_ACCELERATION, MAX_ACCELERATION);
                forward = clamp((forward + gait) * MOTION_SCALE, -MAX_ACCELERATION, MAX_ACCELERATION);
                double vertical = clamp(acceleration.y * MOTION_SCALE, -MAX_ACCELERATION, MAX_ACCELERATION);
                attachment.rope.tick(side, forward, vertical);
            }
            if (!owner.attachments.isEmpty() || entity == minecraft.player) {
                continue;
            }
            iterator.remove();
        }
    }

    public record Movement(Vec3 velocity, Vec3 acceleration, boolean discontinuity) {
        public double horizontalSpeed() {
            return Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        }
    }

    private static final class Owner {
        private Vec3 position = Vec3.ZERO;
        private Vec3 velocity = Vec3.ZERO;
        private float yaw;
        private boolean initialized;
        private Movement movement = STILL;
        private final Map<String, Attachment> attachments = new HashMap<>();
    }

    private static final class Attachment {
        private final BeadRope rope = new BeadRope();
        private int seen;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private BeadDecorationMotion() {
    }
}
