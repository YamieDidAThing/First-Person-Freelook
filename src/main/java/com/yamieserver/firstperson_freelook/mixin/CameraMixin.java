package com.yamieserver.firstperson_freelook.mixin;

import com.yamieserver.firstperson_freelook.FreeLook;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(DDD)V", ordinal = 0))
    private void freelook$rotate(BlockGetter level, Entity entity, boolean detached, boolean mirrored, float partialTick, CallbackInfo ci) {
        if (FreeLook.update()) {
            setRotation(
                entity.getViewYRot(partialTick) + FreeLook.yawOffset(),
                Mth.clamp(entity.getViewXRot(partialTick) + FreeLook.pitchOffset(), -90f, 90f)
            );
        }
    }
}
