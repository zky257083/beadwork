package com.example.beadwork.client.pegboard;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Pushes the hanging artwork out of the item/armor triangles.
 * A sphere is used for the artwork because it is cheap and always stable for a rope.
 */
public final class BeadRopeCollision {
    private final List<Triangle> mesh;
    private final List<Capsule> capsules;

    public BeadRopeCollision(List<Triangle> mesh) {
        this(mesh, List.of());
    }

    public BeadRopeCollision(List<Triangle> mesh, List<Capsule> capsules) {
        this.mesh = mesh;
        this.capsules = capsules;
    }

    public Vec3 resolve(Vec3 center, double radius) {
        Vec3 point = center;
        for (int iteration = 0; iteration < 3; iteration++) {
            for (Triangle triangle : mesh) {
                Vec3 closest = closestPoint(point, triangle.a, triangle.b, triangle.c);
                point = pushOut(point, closest, radius);
            }
            for (Capsule capsule : capsules) {
                Vec3 closest = closestPointOnSegment(point, capsule.a, capsule.b);
                point = pushOut(point, closest, radius + capsule.radius);
            }
        }
        return point;
    }

    private static Vec3 pushOut(Vec3 point, Vec3 closest, double radius) {
        Vec3 delta = point.subtract(closest);
        double distance = delta.length();
        if (distance >= radius) {
            return point;
        }
        if (distance < 1.0E-6D) {
            delta = new Vec3(0.0D, 1.0D, 0.0D);
            distance = 1.0D;
        }
        return closest.add(delta.scale(radius / distance));
    }

    private static Vec3 closestPointOnSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double lengthSqr = ab.lengthSqr();
        double t = lengthSqr < 1.0E-8D ? 0.0D : p.subtract(a).dot(ab) / lengthSqr;
        t = Math.max(0.0D, Math.min(1.0D, t));
        return a.add(ab.scale(t));
    }

    private static Vec3 closestPoint(Vec3 p, Vec3 a, Vec3 b, Vec3 c) {
        Vec3 ab = b.subtract(a);
        Vec3 ac = c.subtract(a);
        Vec3 ap = p.subtract(a);
        double d1 = ab.dot(ap);
        double d2 = ac.dot(ap);
        if (d1 <= 0.0D && d2 <= 0.0D) {
            return a;
        }
        Vec3 bp = p.subtract(b);
        double d3 = ab.dot(bp);
        double d4 = ac.dot(bp);
        if (d3 >= 0.0D && d4 <= d3) {
            return b;
        }
        double vc = d1 * d4 - d3 * d2;
        if (vc <= 0.0D && d1 >= 0.0D && d3 <= 0.0D) {
            double v = d1 / (d1 - d3);
            return a.add(ab.scale(v));
        }
        Vec3 cp = p.subtract(c);
        double d5 = ab.dot(cp);
        double d6 = ac.dot(cp);
        if (d6 >= 0.0D && d5 <= d6) {
            return c;
        }
        double vb = d5 * d2 - d1 * d6;
        if (vb <= 0.0D && d2 >= 0.0D && d6 <= 0.0D) {
            double w = d2 / (d2 - d6);
            return a.add(ac.scale(w));
        }
        double va = d3 * d6 - d5 * d4;
        if (va <= 0.0D && (d4 - d3) >= 0.0D && (d5 - d6) >= 0.0D) {
            double w = (d4 - d3) / ((d4 - d3) + (d5 - d6));
            return b.add(c.subtract(b).scale(w));
        }
        double denominator = 1.0D / (va + vb + vc);
        double v = vb * denominator;
        double w = vc * denominator;
        return a.add(ab.scale(v)).add(ac.scale(w));
    }

    public static List<Triangle> item(BakedModel model) {
        List<Triangle> triangles = new ArrayList<>();
        if (model != null) {
            RandomSource random = RandomSource.create(42L);
            for (int face = 0; face < 7; face++) {
                List<BakedQuad> quads = model.getQuads(null, face == 6 ? null : Direction.values()[face], random);
                for (BakedQuad quad : quads) {
                    int[] data = quad.getVertices();
                    int stride = data.length / 4;
                    Vec3[] points = new Vec3[4];
                    for (int i = 0; i < 4; i++) {
                        points[i] = new Vec3(
                                Float.intBitsToFloat(data[i * stride]) - 0.5D,
                                Float.intBitsToFloat(data[i * stride + 1]) - 0.5D,
                                Float.intBitsToFloat(data[i * stride + 2]) - 0.56D);
                    }
                    triangles.add(new Triangle(points[0], points[1], points[2]));
                    triangles.add(new Triangle(points[0], points[2], points[3]));
                }
            }
        }
        if (triangles.isEmpty()) {
            return box(-0.5D, -0.5D, -0.56D, 0.5D, 0.5D, -0.02D);
        }
        return triangles;
    }

    /**
     * The owner's collision box, transformed from world space into the decoration's local space.
     * This makes the artwork collide with the player's actual body instead of only the item.
     */
    public static Quaternionf cameraViewRotation() {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        return new Quaternionf().rotationZ(0.0F)
                .rotateX((float) Math.toRadians(camera.getXRot()))
                .rotateY((float) Math.toRadians(camera.getYRot() + 180.0F));
    }

    public static Matrix4f worldToLocal(Matrix4f localToView) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 cam = camera.getPosition();
        Matrix4f view = new Matrix4f().rotation(cameraViewRotation())
                .translate((float) -cam.x, (float) -cam.y, (float) -cam.z);
        return new Matrix4f(localToView).invert().mul(view);
    }

    public static List<Triangle> body(LivingEntity owner, Matrix4f localToView) {
        if (owner == null) {
            return List.of();
        }
        Matrix4f worldToLocal = worldToLocal(localToView);
        AABB box = owner.getBoundingBox();
        Vec3[] p = transformCorners(worldToLocal, box);
        double cx = 0.0D;
        double cy = 0.0D;
        double cz = 0.0D;
        for (Vec3 point : p) {
            cx += point.x;
            cy += point.y;
            cz += point.z;
        }
        cx /= 8.0D;
        cy /= 8.0D;
        cz /= 8.0D;
        if (cx * cx + cy * cy + cz * cz > 64.0D) {
            return List.of();
        }
        List<Triangle> result = new ArrayList<>();
        addBox(result, p, false);
        return result;
    }

    public static void blocks(Level level, Vec3 worldCenter, double radius,
                              Matrix4f worldToLocal, List<Triangle> out) {
        if (level == null) {
            return;
        }
        BlockPos center = BlockPos.containing(worldCenter);
        int r = (int) Math.ceil(radius);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
            if (shape.isEmpty()) {
                continue;
            }
            for (AABB box : shape.toAabbs()) {
                Vec3[] p = transformCorners(worldToLocal, box);
                addBox(out, p, true);
            }
        }
    }

    private static Vec3[] transformCorners(Matrix4f worldToLocal, AABB box) {
        Vec3[] p = new Vec3[8];
        for (int i = 0; i < 8; i++) {
            Vector3f transformed = worldToLocal.transformPosition(new Vector3f(
                    (float) ((i & 1) == 0 ? box.minX : box.maxX),
                    (float) ((i & 2) == 0 ? box.minY : box.maxY),
                    (float) ((i & 4) == 0 ? box.minZ : box.maxZ)));
            p[i] = new Vec3(transformed.x, transformed.y, transformed.z);
        }
        return p;
    }

    private static void addBox(List<Triangle> out, Vec3[] p, boolean includeTop) {
        int[][] faces = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};
        for (int[] f : faces) {
            if (!includeTop && f == faces[3]) {
                continue;
            }
            out.add(new Triangle(p[f[0]], p[f[1]], p[f[2]]));
            out.add(new Triangle(p[f[0]], p[f[2]], p[f[3]]));
        }
    }

    public static List<Triangle> box(double x0, double y0, double z0, double x1, double y1, double z1) {
        Vec3[] p = new Vec3[8];
        for (int i = 0; i < 8; i++) {
            p[i] = new Vec3((i & 1) == 0 ? x0 : x1, (i & 2) == 0 ? y0 : y1, (i & 4) == 0 ? z0 : z1);
        }
        List<Triangle> result = new ArrayList<>();
        addBox(result, p, true);
        return result;
    }

    public record Triangle(Vec3 a, Vec3 b, Vec3 c) {
    }

    public record Capsule(Vec3 a, Vec3 b, double radius) {
    }
}
