package com.yamieserver.firstperson_freelook;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Vector3f;

public final class CenterDot {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(FirstPersonFreelook.MOD_ID, "textures/gui/body_dot.png");
    private static final int SIZE = 2;
    private static double fov = 70;

    private CenterDot() {}

    public static void captureFov(ViewportEvent.ComputeFov event) {
        if (event.usedConfiguredFov()) fov = event.getFOV();
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!FreeLook.update() || mc.options.hideGui || !mc.options.getCameraType().isFirstPerson()) return;

        if (Math.abs(FreeLook.yawOffset()) < 1f && Math.abs(FreeLook.pitchOffset()) < 1f) return;

        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 facing = mc.player.getViewVector(delta.getGameTimeDeltaPartialTick(true));
        Vector3f dir = new Vector3f((float) facing.x, (float) facing.y, (float) facing.z);

        float forward = dir.dot(camera.getLookVector());
        if (forward <= 0f) return;

        double scale = graphics.guiHeight() / 2.0 / Math.tan(Math.toRadians(fov) / 2.0);
        double x = graphics.guiWidth() / 2.0 - dir.dot(camera.getLeftVector()) / forward * scale;
        double y = graphics.guiHeight() / 2.0 - dir.dot(camera.getUpVector()) / forward * scale;

        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        graphics.blit(TEXTURE, -SIZE / 2, -SIZE / 2, 0f, 0f, SIZE, SIZE, SIZE, SIZE);
        RenderSystem.disableBlend();
        graphics.pose().popPose();
    }
}
