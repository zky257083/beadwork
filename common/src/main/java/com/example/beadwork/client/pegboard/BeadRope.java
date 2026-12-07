package com.example.beadwork.client.pegboard;

import com.example.beadwork.charm.BeadCharm;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * A small Verlet rope. The first node is pinned to the string start on the item,
 * the last node is the top of the artwork. Segment lengths are fixed, so the rope
 * can bend and swing but can never stretch.
 */
public final class BeadRope {
    public static final int NODES = 11;
    private static final int SUBSTEPS = 6;
    private static final double DAMPING = 0.99D;
    private static final double GRAVITY = 18.0D;
    private static final double MAX_SPEED = 3.0D;
    private static final double END_MASS = 0.45D;

    private final Vec3[] position = new Vec3[NODES];
    private final Vec3[] previous = new Vec3[NODES];
    private Vec3 start = Vec3.ZERO;
    private BeadCharm.Pose pose;
    private double artRadius = 0.2D;
    private double segmentLength = 0.03D;
    private BeadRopeCollision collision;
    private Vec3 gravityDown = new Vec3(0.0D, -1.0D, 0.0D);
    private boolean initialized;

    public void configure(Vec3 start, double artRadius, BeadCharm.Pose pose) {
        if (initialized && start.equals(this.start) && Math.abs(artRadius - this.artRadius) < 1.0E-6D
                && pose.equals(this.pose)) {
            return;
        }
        this.start = start;
        this.artRadius = artRadius;
        this.pose = pose;
        reset();
    }

    public void reset() {
        if (pose == null) {
            return;
        }
        Vec3 top = artTop();
        double length = Math.max(0.02D, top.distanceTo(start));
        this.segmentLength = length / (NODES - 1);
        for (int i = 0; i < NODES; i++) {
            double t = i / (double) (NODES - 1);
            Vec3 point = start.add(top.subtract(start).scale(t));
            position[i] = point;
            previous[i] = point;
        }
        initialized = true;
    }

    public void setCollision(BeadRopeCollision collision) {
        this.collision = collision;
    }

    public void setGravity(Vec3 gravityDown) {
        double length = gravityDown.length();
        this.gravityDown = length < 1.0E-6D ? new Vec3(0.0D, -1.0D, 0.0D) : gravityDown.scale(1.0D / length);
    }

    public void tick(double sideAcceleration, double forwardAcceleration, double verticalAcceleration) {
        if (!initialized) {
            return;
        }
        double h = 1.0D / 20.0D / SUBSTEPS;
        double gravity = GRAVITY + verticalAcceleration;
        double ax = gravityDown.x * gravity - sideAcceleration;
        double ay = gravityDown.y * gravity;
        double az = gravityDown.z * gravity - forwardAcceleration;
        for (int step = 0; step < SUBSTEPS; step++) {
            for (int i = 1; i < NODES; i++) {
                double massScale = i == NODES - 1 ? END_MASS : 1.0D;
                Vec3 velocity = position[i].subtract(previous[i]).scale(DAMPING);
                previous[i] = position[i];
                position[i] = position[i].add(velocity).add(
                        ax * h * h * massScale, ay * h * h * massScale, az * h * h * massScale);
                Vec3 move = position[i].subtract(previous[i]);
                double distance = move.length();
                if (distance > MAX_SPEED * h) {
                    position[i] = previous[i].add(move.scale(MAX_SPEED * h / distance));
                }
            }
            position[0] = start;
            previous[0] = start;
            solve(8);
            collide();
        }
    }

    private void solve(int iterations) {
        for (int iteration = 0; iteration < iterations; iteration++) {
            for (int i = 0; i < NODES - 1; i++) {
                Vec3 delta = position[i + 1].subtract(position[i]);
                double length = delta.length();
                if (length < 1.0E-6D) {
                    continue;
                }
                double difference = (length - segmentLength) / length;
                if (i == 0) {
                    position[i + 1] = position[i + 1].subtract(delta.scale(difference));
                } else if (i == NODES - 2) {
                    position[i] = position[i].add(delta.scale(0.75D * difference));
                    position[i + 1] = position[i + 1].subtract(delta.scale(0.25D * difference));
                } else {
                    position[i] = position[i].add(delta.scale(0.5D * difference));
                    position[i + 1] = position[i + 1].subtract(delta.scale(0.5D * difference));
                }
            }
            position[0] = start;
        }
    }

    private void collide() {
        if (collision == null) {
            return;
        }
        Vec3 end = position[NODES - 1];
        Vec3 up = lastUp();
        Vec3 center = end.subtract(up.scale(artRadius));
        Vec3 pushed = collision.resolve(center, artRadius * 1.15D);
        if (pushed.distanceToSqr(center) > 1.0E-10D) {
            position[NODES - 1] = pushed.add(up.scale(artRadius));
            solve(6);
        }
    }

    private Vec3 lastUp() {
        Vec3 delta = position[NODES - 2].subtract(position[NODES - 1]);
        double length = delta.length();
        return length < 1.0E-6D ? new Vec3(0.0D, 1.0D, 0.0D) : delta.scale(1.0D / length);
    }

    private Vec3 artTop() {
        if (pose == null) {
            return start;
        }
        Quaternionf rotation = poseRotation(pose);
        Vector3f offset = rotation.transform(new Vector3f(0.0F, (float) artRadius, 0.0F));
        return new Vec3(pose.x() / 16.0D, pose.y() / 16.0D, pose.z() / 16.0D)
                .add(offset.x, offset.y, offset.z);
    }

    public Vec3[] nodes(float partialTick) {
        double t = Math.max(0.0D, Math.min(1.0D, partialTick));
        Vec3[] result = new Vec3[NODES];
        for (int i = 0; i < NODES; i++) {
            result[i] = previous[i].add(position[i].subtract(previous[i]).scale(t));
        }
        return result;
    }

    public double artRadius() {
        return artRadius;
    }

    public Vec3 start() {
        return start;
    }

    public BeadCharm.Pose pose() {
        return pose;
    }

    public static Quaternionf poseRotation(BeadCharm.Pose pose) {
        return new Quaternionf().rotationZYX((float) Math.toRadians(pose.rz()),
                (float) Math.toRadians(pose.ry()), (float) Math.toRadians(pose.rx()));
    }
}
