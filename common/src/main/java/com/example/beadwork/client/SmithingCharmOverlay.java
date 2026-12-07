package com.example.beadwork.client;

import com.example.beadwork.charm.BeadCharm;
import com.example.beadwork.client.pegboard.BeadDecorationMotion;
import com.example.beadwork.client.pegboard.BeadDecorationRender;
import com.example.beadwork.network.CharmOffsetPacket;
import com.example.beadwork.registry.ModItems;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientScreenInputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Locale;

public final class SmithingCharmOverlay {
    private static final int GUI_W = 176;
    private static final int GUI_H = 166;
    private static final int PANEL_W = 132;
    private static final int PANEL_H = 160;
    private static final float PREVIEW_SCALE = 46.0F;
    private static final float AXIS_LEN = 22.0F;

    private static final int TARGET_START = 0;
    private static final int TARGET_ART = 1;
    private static final int MODE_POSITION = 0;
    private static final int MODE_ROTATION = 1;
    private static final int MODE_SCALE = 2;

    private static int target = TARGET_ART;
    private static int mode = MODE_POSITION;
    private static float yaw = -25.0F;
    private static float pitch = 12.0F;
    private static int axisDrag = -1;
    private static int viewDrag = -1;
    private static double lastMouseX;
    private static double lastMouseY;
    private static Matrix4f previewMatrix;
    private static Vector3f gizmoOrigin;

    public static void register() {
        ClientGuiEvent.RENDER_POST.register(SmithingCharmOverlay::render);
        ClientScreenInputEvent.MOUSE_CLICKED_PRE.register(SmithingCharmOverlay::mouseClicked);
        ClientScreenInputEvent.MOUSE_DRAGGED_PRE.register(SmithingCharmOverlay::mouseDragged);
        ClientScreenInputEvent.MOUSE_RELEASED_PRE.register(SmithingCharmOverlay::mouseReleased);
    }

    private static boolean isActive(SmithingScreen screen) {
        SmithingMenu menu = screen.getMenu();
        if (menu == null) {
            return false;
        }
        ItemStack template = menu.getSlot(0).getItem();
        ItemStack base = menu.getSlot(1).getItem();
        ItemStack addition = menu.getSlot(2).getItem();
        return template.is(ModItems.BEAD_ART.get())
                && !base.isEmpty() && base.isDamageableItem()
                && (addition.is(Items.STRING) || addition.is(Items.SLIME_BALL));
    }

    private static int panelX(Screen screen) {
        int x = (screen.width + GUI_W) / 2 + 6;
        return Math.min(x, screen.width - PANEL_W - 2);
    }

    private static int panelY(Screen screen) {
        return (screen.height - GUI_H) / 2 + 4;
    }

    private static int previewX(Screen screen) {
        return panelX(screen) + PANEL_W / 2;
    }

    private static int previewY(Screen screen) {
        return panelY(screen) + 95;
    }

    private static void render(Screen screen, GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        if (!(screen instanceof SmithingScreen smithing) || !isActive(smithing)) {
            return;
        }
        SmithingMenu menu = smithing.getMenu();
        ItemStack art = menu.getSlot(0).getItem();
        ItemStack base = menu.getSlot(1).getItem();
        boolean slime = menu.getSlot(2).getItem().is(Items.SLIME_BALL);
        BeadCharm.Pose pose = BeadCharm.readPose(art, base);
        int px = panelX(screen);
        int py = panelY(screen);
        int cx = previewX(screen);
        int cy = previewY(screen);

        GuiStyle.drawPanel(gui, px, py, PANEL_W, PANEL_H);
        gui.drawCenteredString(Minecraft.getInstance().font,
                Component.translatable("gui.beadwork.charm_editor"), px + PANEL_W / 2, py + 6, 0x404040);
        Component modeText = Component.translatable("gui.beadwork.charm_mode",
                Component.translatable("gui.beadwork.charm_mode." + (slime ? "slime" : "string")));
        gui.drawString(Minecraft.getInstance().font, modeText, px + 8, py + 18, 0x404040, false);

        drawButton(gui, px + 6, py + 28, 58, 14, mouseX, mouseY,
                Component.translatable(target == TARGET_START
                        ? "gui.beadwork.charm_target_start" : "gui.beadwork.charm_target_art"));
        drawButton(gui, px + 68, py + 28, 58, 14, mouseX, mouseY,
                Component.translatable(switch (mode) {
                    case MODE_ROTATION -> "gui.beadwork.charm_axis_rotation";
                    case MODE_SCALE -> "gui.beadwork.charm_axis_scale";
                    default -> "gui.beadwork.charm_axis_position";
                }));
        drawButton(gui, px + 6, py + 44, 58, 14, mouseX, mouseY,
                Component.translatable("gui.beadwork.charm_anchor_short", pose.anchor()));
        drawButton(gui, px + 68, py + 44, 58, 14, mouseX, mouseY,
                Component.translatable("gui.beadwork.charm_reset"));

        gui.flush();
        gui.enableScissor(cx - 60, cy - 35, cx + 60, cy + 35);
        previewMatrix = null;
        gizmoOrigin = null;
        renderPreview(gui, cx, cy, base, art, pose, slime);
        renderGizmo(gui, cx, cy, pose, mouseX, mouseY);
        gui.flush();
        gui.disableScissor();

        gui.drawString(Minecraft.getInstance().font,
                Component.translatable("gui.beadwork.charm_scale_value",
                        String.format(Locale.ROOT, "%.2f", pose.scale())),
                px + 8, py + 134, 0x404040, false);
        gui.drawString(Minecraft.getInstance().font,
                Component.translatable("gui.beadwork.charm_hint"), px + 76, py + 134, 0x606060, false);
    }

    private static void renderPreview(GuiGraphics gui, int cx, int cy, ItemStack base, ItemStack art,
                                      BeadCharm.Pose pose, boolean slime) {
        ItemStack preview = base.copy();
        BeadCharm.attach(preview, art, slime, pose);
        Minecraft minecraft = Minecraft.getInstance();
        previewMatrix = null;
        BeadDecorationMotion.setPreview(true);
        BeadDecorationRender.previewTransform = matrix -> previewMatrix = new Matrix4f(matrix);
        try {
            gui.pose().pushPose();
            gui.pose().translate(cx, cy, 150.0F);
            gui.pose().scale(PREVIEW_SCALE, -PREVIEW_SCALE, PREVIEW_SCALE);
            gui.pose().mulPose(new Quaternionf().rotationXYZ(
                    (float) Math.toRadians(pitch), (float) Math.toRadians(yaw), 0.0F));
            minecraft.getItemRenderer().renderStatic(preview, ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY, gui.pose(), gui.bufferSource(), minecraft.level, 0);
            gui.pose().popPose();
        } finally {
            BeadDecorationRender.previewTransform = null;
            BeadDecorationMotion.setPreview(false);
        }
        gui.flush();
    }

    private static void renderGizmo(GuiGraphics gui, int cx, int cy, BeadCharm.Pose pose, int mouseX, int mouseY) {
        if (previewMatrix == null) {
            return;
        }
        Vector3f origin = new Vector3f(
                target == TARGET_START ? pose.startX() : pose.x(),
                target == TARGET_START ? pose.startY() : pose.y(),
                target == TARGET_START ? pose.startZ() : pose.z()).div(16.0F);
        gizmoOrigin = previewMatrix.transformPosition(origin, new Vector3f());
        int[] colors = {0xFFE04040, 0xFF40C040, 0xFF4060E0};
        gui.pose().pushPose();
        gui.pose().translate(0.0F, 0.0F, 400.0F);
        for (int axis = 0; axis < 3; axis++) {
            Vector3f step = new Vector3f();
            step.setComponent(axis, 0.0625F);
            Vector3f unit = previewMatrix.transformDirection(step, new Vector3f());
            unit.z = 0.0F;
            float length = unit.length();
            if (length < 0.2F) {
                continue;
            }
            Vector3f end = new Vector3f(gizmoOrigin).add(new Vector3f(unit).mul(AXIS_LEN / length));
            int color = axisDrag == axis || hitAxis(mouseX, mouseY) == axis ? 0xFFFFFFFF : colors[axis];
            for (int stepIndex = 0; stepIndex <= 20; stepIndex++) {
                float t = stepIndex / 20.0F;
                int x = Math.round(gizmoOrigin.x + (end.x - gizmoOrigin.x) * t);
                int y = Math.round(gizmoOrigin.y + (end.y - gizmoOrigin.y) * t);
                gui.fill(x - 1, y - 1, x + 1, y + 1, color);
            }
            gui.fill(Math.round(end.x) - 2, Math.round(end.y) - 2,
                    Math.round(end.x) + 3, Math.round(end.y) + 3, color);
        }
        gui.fill(Math.round(gizmoOrigin.x) - 2, Math.round(gizmoOrigin.y) - 2,
                Math.round(gizmoOrigin.x) + 3, Math.round(gizmoOrigin.y) + 3, 0xFFFFFFFF);
        gui.pose().popPose();
        gui.flush();
    }

    private static EventResult mouseClicked(Minecraft client, Screen screen, double mouseX, double mouseY, int button) {
        if (button != 0 || !(screen instanceof SmithingScreen smithing) || !isActive(smithing)) {
            return EventResult.pass();
        }
        int px = panelX(screen);
        int py = panelY(screen);
        if (inRect(mouseX, mouseY, px + 6, py + 28, 58, 14)) {
            target = target == TARGET_START ? TARGET_ART : TARGET_START;
            if (target == TARGET_START) {
                mode = MODE_POSITION;
            }
            return EventResult.interruptTrue();
        }
        if (inRect(mouseX, mouseY, px + 68, py + 28, 58, 14)) {
            if (target == TARGET_ART) {
                mode = (mode + 1) % 3;
            }
            return EventResult.interruptTrue();
        }
        if (inRect(mouseX, mouseY, px + 6, py + 44, 58, 14)) {
            SmithingMenu menu = smithing.getMenu();
            ItemStack art = menu.getSlot(0).getItem();
            ItemStack base = menu.getSlot(1).getItem();
            BeadCharm.Pose pose = BeadCharm.readPose(art, base);
            BeadCharm.Pose next = new BeadCharm.Pose(pose.scale(), pose.x(), pose.y(), pose.z(),
                    pose.rx(), pose.ry(), pose.rz(), (pose.anchor() + 1) % 7,
                    pose.startX(), pose.startY(), pose.startZ());
            write(menu, art, next);
            return EventResult.interruptTrue();
        }
        if (inRect(mouseX, mouseY, px + 68, py + 44, 58, 14)) {
            SmithingMenu menu = smithing.getMenu();
            ItemStack art = menu.getSlot(0).getItem();
            ItemStack base = menu.getSlot(1).getItem();
            write(menu, art, BeadCharm.defaultPose(base));
            return EventResult.interruptTrue();
        }
        int cx = previewX(screen);
        int cy = previewY(screen);
        if (inRect(mouseX, mouseY, cx - 60, cy - 35, 120, 70)) {
            int axis = hitAxis(mouseX, mouseY);
            if (axis >= 0) {
                axisDrag = axis;
            } else {
                viewDrag = button;
            }
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return EventResult.interruptTrue();
        }
        return EventResult.pass();
    }

    private static EventResult mouseDragged(Minecraft client, Screen screen, double mouseX, double mouseY,
                                            int button, double dragX, double dragY) {
        if (!(screen instanceof SmithingScreen smithing) || !isActive(smithing)) {
            axisDrag = -1;
            viewDrag = -1;
            return EventResult.pass();
        }
        double dx = mouseX - lastMouseX;
        double dy = mouseY - lastMouseY;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        SmithingMenu menu = smithing.getMenu();
        ItemStack art = menu.getSlot(0).getItem();
        ItemStack base = menu.getSlot(1).getItem();
        BeadCharm.Pose pose = BeadCharm.readPose(art, base);
        if (axisDrag >= 0) {
            Vector3f unit = axisUnit(axisDrag);
            if (unit != null && unit.lengthSquared() >= 0.04F) {
                float amount = (float) ((dx * unit.x + dy * unit.y) / unit.lengthSquared());
                write(menu, art, move(pose, axisDrag, amount));
            }
            return EventResult.interruptTrue();
        }
        if (viewDrag >= 0) {
            yaw += (float) dx;
            pitch = Math.max(-85.0F, Math.min(85.0F, pitch + (float) dy));
            return EventResult.interruptTrue();
        }
        return EventResult.pass();
    }

    private static EventResult mouseReleased(Minecraft client, Screen screen, double mouseX, double mouseY, int button) {
        if (axisDrag >= 0 || viewDrag >= 0) {
            axisDrag = -1;
            viewDrag = -1;
            return EventResult.interruptTrue();
        }
        return EventResult.pass();
    }

    private static BeadCharm.Pose move(BeadCharm.Pose pose, int axis, float amount) {
        if (target == TARGET_START) {
            float sx = pose.startX();
            float sy = pose.startY();
            float sz = pose.startZ();
            if (axis == 0) {
                sx = clamp(sx + amount, -32.0F, 32.0F);
            } else if (axis == 1) {
                sy = clamp(sy + amount, -32.0F, 32.0F);
            } else {
                sz = clamp(sz + amount, -32.0F, 32.0F);
            }
            return new BeadCharm.Pose(pose.scale(), pose.x(), pose.y(), pose.z(),
                    pose.rx(), pose.ry(), pose.rz(), pose.anchor(), sx, sy, sz);
        }
        if (mode == MODE_ROTATION) {
            float rx = pose.rx();
            float ry = pose.ry();
            float rz = pose.rz();
            if (axis == 0) {
                rx = wrap(rx + amount * 5.0F);
            } else if (axis == 1) {
                ry = wrap(ry + amount * 5.0F);
            } else {
                rz = wrap(rz + amount * 5.0F);
            }
            return new BeadCharm.Pose(pose.scale(), pose.x(), pose.y(), pose.z(),
                    rx, ry, rz, pose.anchor(), pose.startX(), pose.startY(), pose.startZ());
        }
        if (mode == MODE_SCALE) {
            return new BeadCharm.Pose(clamp(pose.scale() + amount * 0.02F, 0.05F, 4.0F),
                    pose.x(), pose.y(), pose.z(), pose.rx(), pose.ry(), pose.rz(), pose.anchor(),
                    pose.startX(), pose.startY(), pose.startZ());
        }
        float x = pose.x();
        float y = pose.y();
        float z = pose.z();
        if (axis == 0) {
            x = clamp(x + amount, -32.0F, 32.0F);
        } else if (axis == 1) {
            y = clamp(y + amount, -32.0F, 32.0F);
        } else {
            z = clamp(z + amount, -32.0F, 32.0F);
        }
        return new BeadCharm.Pose(pose.scale(), x, y, z,
                pose.rx(), pose.ry(), pose.rz(), pose.anchor(), pose.startX(), pose.startY(), pose.startZ());
    }

    private static Vector3f axisUnit(int axis) {
        // The sign of the movement is not important here; we convert the mouse delta
        // through the same screen-space axis the gizmo is drawn with.
        if (previewMatrix == null) {
            return null;
        }
        int current = axis;
        Vector3f step = new Vector3f();
        step.setComponent(current, 0.0625F);
        Vector3f unit = previewMatrix.transformDirection(step, new Vector3f());
        unit.z = 0.0F;
        return unit.lengthSquared() < 1.0E-6F ? null : unit;
    }

    private static void write(SmithingMenu menu, ItemStack art, BeadCharm.Pose pose) {
        BeadCharm.writePose(art, pose);
        menu.getSlot(0).set(art);
        menu.slotsChanged(menu.getSlot(0).container);
        CharmOffsetPacket.send(pose);
    }

    private static int hitAxis(double mouseX, double mouseY) {
        // Axis hit testing is done from the current gizmo geometry, rebuilt on render.
        int best = -1;
        double bestDistance = 7.0D * 7.0D;
        if (previewMatrix == null || gizmoOrigin == null) {
            return -1;
        }
        for (int axis = 0; axis < 3; axis++) {
            Vector3f unit = axisUnit(axis);
            if (unit == null) {
                continue;
            }
            Vector3f origin = gizmoOrigin;
            float length = unit.length();
            Vector3f end = new Vector3f(origin).add(new Vector3f(unit).mul(AXIS_LEN / length));
            double dx = end.x - origin.x;
            double dy = end.y - origin.y;
            double t = ((mouseX - origin.x) * dx + (mouseY - origin.y) * dy) / (dx * dx + dy * dy);
            t = Math.max(0.18D, Math.min(1.0D, t));
            double d = Math.pow(mouseX - origin.x - t * dx, 2.0D) + Math.pow(mouseY - origin.y - t * dy, 2.0D);
            if (d < bestDistance) {
                bestDistance = d;
                best = axis;
            }
        }
        return best;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float wrap(float angle) {
        float value = angle % 360.0F;
        if (value > 180.0F) {
            value -= 360.0F;
        } else if (value < -180.0F) {
            value += 360.0F;
        }
        return value;
    }

    private static boolean inRect(double x, double y, int rx, int ry, int width, int height) {
        return x >= rx && x < rx + width && y >= ry && y < ry + height;
    }

    private static void drawButton(GuiGraphics gui, int x, int y, int width, int height,
                                   int mouseX, int mouseY, Component label) {
        boolean hover = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        GuiStyle.drawButton(gui, x, y, width, height, hover);
        gui.drawCenteredString(Minecraft.getInstance().font, label, x + width / 2, y + (height - 8) / 2,
                GuiStyle.buttonTextColor(hover));
    }

    private SmithingCharmOverlay() {
    }
}
