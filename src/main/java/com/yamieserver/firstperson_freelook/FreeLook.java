package com.yamieserver.firstperson_freelook;

import net.minecraft.Util;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class FreeLook {
    private static float yawOffset;
    private static float pitchOffset;

    private static float startYaw;
    private static float startPitch;
    private static long releasedAt = -1;

    private FreeLook() {}

    public static boolean isHeld() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.screen == null
                && FreeLookConfig.ENABLED.get() && allowedInView() && FirstPersonFreelook.FREE_LOOK_KEY.isDown();
    }

    public static boolean update() {
        if (Minecraft.getInstance().player == null || !FreeLookConfig.ENABLED.get() || !allowedInView()) {
            yawOffset = pitchOffset = 0f;
            releasedAt = -1;
            return false;
        }
        if (isHeld()) {
            releasedAt = -1;
            applyLimits();
            return true;
        }
        if (yawOffset == 0f && pitchOffset == 0f) return false;

        long now = Util.getNanos();
        if (releasedAt < 0) {
            releasedAt = now;
            startYaw = yawOffset;
            startPitch = pitchOffset;
        }

        double duration = FreeLookConfig.RETURN_TIME.get();
        float progress = duration <= 0 ? 1f : (float) Math.min(1.0, (now - releasedAt) / 1.0e9 / duration);
        float remaining = 1f - progress * progress * (3f - 2f * progress);

        yawOffset = startYaw * remaining;
        pitchOffset = startPitch * remaining;
        return progress < 1f;
    }

    public static void addMouseMovement(double yaw, double pitch) {
        yawOffset += (float) yaw * 0.15f;
        pitchOffset += (float) pitch * 0.15f;
        applyLimits();
    }

    private static boolean allowedInView() {
        CameraType view = Minecraft.getInstance().options.getCameraType();
        if (view.isFirstPerson()) return true;
        return view == CameraType.THIRD_PERSON_BACK && FreeLookConfig.THIRD_PERSON_OMNI_LOOK.get();
    }

    private static void applyLimits() {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.getCameraType().isFirstPerson() || FreeLookConfig.OMNI_LOOK.get()) {
            yawOffset = Mth.wrapDegrees(yawOffset);
            assert mc.player != null;
            float bodyPitch = mc.player.getXRot();
            pitchOffset = Mth.clamp(pitchOffset, -90f - bodyPitch, 90f - bodyPitch);
        } else {
            yawOffset = Mth.clamp(yawOffset,
                    -FreeLookConfig.MAX_LEFT.get().floatValue(), FreeLookConfig.MAX_RIGHT.get().floatValue());
            pitchOffset = Mth.clamp(pitchOffset,
                    -FreeLookConfig.MAX_UP.get().floatValue(), FreeLookConfig.MAX_DOWN.get().floatValue());
        }
    }

    public static float yawOffset() {
        return yawOffset;
    }

    public static float pitchOffset() {
        return pitchOffset;
    }
}
