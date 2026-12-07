package com.example.beadwork.client.pegboard;

import com.example.beadwork.charm.BeadCharm;
import com.example.beadwork.client.BeadArtRenderHelper;
import com.example.beadwork.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Renders a hanging bead artwork on a held item or a worn armor piece.
 * The pose is stored in 1/16 block units, like a vanilla model.
 */
public final class BeadDecorationRender {
    public static final float ART_BASE = 0.4F;
    public static Consumer<Matrix4f> previewTransform;

    public static void item(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light,
                            BakedModel model, ItemDisplayContext context, boolean leftHand) {
        if (!BeadCharm.has(stack)) {
            return;
        }
        ItemStack art = BeadCharm.getArt(stack);
        if (art.isEmpty() || !art.is(ModItems.BEAD_ART.get())) {
            return;
        }
        LivingEntity owner = BeadDecorationMotion.renderOwner();
        if (owner == null && context.firstPerson()) {
            owner = Minecraft.getInstance().player;
        }
        List<BeadRopeCollision.Triangle> mesh = owner == null
                ? List.of() : BeadRopeCollision.item(model);
        String channel = leftHand ? "hand:left" : "hand:right";
        draw(stack, pose, buffers, light, owner, channel, mesh, List.of());
    }

    public static void worn(ItemStack stack, HumanoidModel<?> model, PoseStack pose, MultiBufferSource buffers,
                            int light, LivingEntity owner, String channel) {
        if (!BeadCharm.has(stack)) {
            return;
        }
        BeadCharm.Pose p = BeadCharm.pose(stack);
        ModelPart part = switch (p.anchor()) {
            case BeadCharm.ANCHOR_HEAD -> model.head;
            case BeadCharm.ANCHOR_RIGHT_ARM -> model.rightArm;
            case BeadCharm.ANCHOR_LEFT_ARM -> model.leftArm;
            case BeadCharm.ANCHOR_RIGHT_LEG -> model.rightLeg;
            case BeadCharm.ANCHOR_LEFT_LEG -> model.leftLeg;
            default -> model.body;
        };
        pose.pushPose();
        part.translateAndRotate(pose);
        if (p.anchor() == BeadCharm.ANCHOR_HEAD) {
            pose.translate(0.0F, -0.25F, -0.29F);
        } else if (p.anchor() == BeadCharm.ANCHOR_BACK) {
            pose.translate(0.0F, 0.25F, 0.22F);
        } else {
            pose.translate(0.0F, 0.25F, -0.19F);
        }
        pose.scale(1.0F, -1.0F, p.anchor() == BeadCharm.ANCHOR_BACK ? 1.0F : -1.0F);
        List<BeadRopeCollision.Triangle> body = new ArrayList<>();
        if (owner != null && Minecraft.getInstance().screen == null) {
            body.addAll(BeadRopeCollision.body(owner, pose.last().pose()));
        }
        draw(stack, pose, buffers, light, owner, channel, body, List.of());
        pose.popPose();
    }

    private static void draw(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light,
                             LivingEntity owner, String channel, List<BeadRopeCollision.Triangle> mesh,
                             List<BeadRopeCollision.Capsule> capsules) {
        ItemStack art = BeadCharm.getArt(stack);
        if (art.isEmpty() || !art.is(ModItems.BEAD_ART.get())) {
            return;
        }
        BeadCharm.Pose p = BeadCharm.pose(stack);
        if (previewTransform != null) {
            previewTransform.accept(new Matrix4f(pose.last().pose()));
        }
        boolean slime = "slime".equals(BeadCharm.getMode(stack));
        float artWorld = ART_BASE * p.scale();
        float artRadius = artWorld * 0.5F;
        Quaternionf poseRotation = BeadRope.poseRotation(p);
        Vec3 start = new Vec3(p.startX(), p.startY(), p.startZ()).scale(0.0625D);
        Vec3 top = new Vec3(p.x(), p.y(), p.z()).scale(0.0625D);
        Vector3f topOffset = poseRotation.transform(new Vector3f(0.0F, artRadius, 0.0F));
        Vec3 configuredTop = top.add(topOffset.x, topOffset.y, topOffset.z);

        if (slime) {
            drawArt(pose, buffers, art, top, poseRotation, artWorld);
            return;
        }

        float partialTick = Minecraft.getInstance().getFrameTime();
        boolean worldRender = Minecraft.getInstance().screen == null;
        BeadRope rope = owner == null ? null
                : BeadDecorationMotion.sample(owner, channel, p, start, artRadius);
        Vec3[] nodes;
        Vec3 artCenter;
        Quaternionf artRotation;
        if (rope != null) {
            nodes = rope.nodes(partialTick);
            Vec3 end = nodes[BeadRope.NODES - 1];
            Vec3 up = end.subtract(nodes[BeadRope.NODES - 2]).scale(-1.0D);
            if (up.lengthSqr() < 1.0E-8D) {
                up = new Vec3(0.0D, 1.0D, 0.0D);
            }
            up = up.normalize();
            artCenter = end.subtract(up.scale(artRadius));
            Vector3f poseUp = poseRotation.transform(new Vector3f(0.0F, 1.0F, 0.0F));
            Quaternionf align = new Quaternionf().rotationTo(poseUp, new Vector3f(
                    (float) up.x, (float) up.y, (float) up.z));
            artRotation = align.mul(poseRotation);
            if (worldRender) {
                rope.setGravity(localGravity(pose));
                List<BeadRopeCollision.Triangle> collisionMesh = mesh;
                if (owner != null) {
                    Matrix4f worldToLocal = BeadRopeCollision.worldToLocal(pose.last().pose());
                    Matrix4f localToWorld = new Matrix4f(worldToLocal).invert();
                    Vector3f world = localToWorld.transformPosition(new Vector3f(
                            (float) artCenter.x, (float) artCenter.y, (float) artCenter.z));
                    List<BeadRopeCollision.Triangle> combined = new ArrayList<>(mesh);
                    BeadRopeCollision.blocks(Minecraft.getInstance().level,
                            new Vec3(world.x, world.y, world.z), 2.0D, worldToLocal, combined);
                    collisionMesh = combined;
                }
                rope.setCollision(new BeadRopeCollision(collisionMesh, capsules));
            }
        } else {
            nodes = straightNodes(start, configuredTop);
            artCenter = top;
            artRotation = poseRotation;
        }
        drawRope(pose, buffers, nodes);
        drawArt(pose, buffers, art, artCenter, artRotation, artWorld);
    }

    private static Vec3 localGravity(PoseStack pose) {
        Quaternionf viewRotation = BeadRopeCollision.cameraViewRotation();
        Vector3f viewDown = viewRotation.transform(new Vector3f(0.0F, -1.0F, 0.0F));
        Vector3f local = new Matrix4f(pose.last().pose()).invert().transformDirection(viewDown);
        if (local.lengthSquared() < 1.0E-8F) {
            return new Vec3(0.0D, -1.0D, 0.0D);
        }
        local.normalize();
        return new Vec3(local.x, local.y, local.z);
    }

    private static Vec3[] straightNodes(Vec3 start, Vec3 top) {
        Vec3[] nodes = new Vec3[BeadRope.NODES];
        for (int i = 0; i < nodes.length; i++) {
            double t = i / (double) (nodes.length - 1);
            nodes[i] = start.add(top.subtract(start).scale(t));
        }
        return nodes;
    }

    private static void drawRope(PoseStack pose, MultiBufferSource buffers, Vec3[] nodes) {
        VertexConsumer line = buffers.getBuffer(RenderType.lines());
        Matrix4f matrix = pose.last().pose();
        for (int i = 1; i < nodes.length; i++) {
            Vec3 a = nodes[i - 1];
            Vec3 b = nodes[i];
            line.vertex(matrix, (float) a.x, (float) a.y, (float) a.z)
                    .color(210, 210, 210, 255).normal(0.0F, 0.0F, 1.0F).endVertex();
            line.vertex(matrix, (float) b.x, (float) b.y, (float) b.z)
                    .color(210, 210, 210, 255).normal(0.0F, 0.0F, 1.0F).endVertex();
        }
    }

    private static void drawArt(PoseStack pose, MultiBufferSource buffers, ItemStack art,
                                Vec3 center, Quaternionf rotation, float artWorld) {
        pose.pushPose();
        pose.translate(center.x, center.y, center.z);
        pose.mulPose(rotation);
        pose.scale(artWorld, artWorld, artWorld);
        pose.translate(-0.5F, -0.5F, -0.5F);
        BeadArtRenderHelper.render(art, pose, buffers);
        pose.popPose();
    }

    private BeadDecorationRender() {
    }
}
