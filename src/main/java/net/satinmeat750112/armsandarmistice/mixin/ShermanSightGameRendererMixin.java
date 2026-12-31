package net.satinmeat750112.armsandarmistice.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.satinmeat750112.armsandarmistice.entity.client.ShermanSightClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class ShermanSightGameRendererMixin {
    @Inject(method = "getProjectionMatrix", at = @At("RETURN"))
    private void armsAndArmistice$offsetSight(double fov,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<org.joml.Matrix4f> ci) {
        if (ShermanSightClient.isActive()) {
            // Move the optical axis together with the artwork: the shell still
            // hits the zero cross even though it is slightly left of screen center.
            org.joml.Matrix4f projection = ci.getReturnValue();
            projection.m20(projection.m20() + ShermanSightClient.getProjectionShift());
        }
    }

    // Camera bob would move the world away from the fixed sight's firing line.
    @Inject(method = {"bobView", "bobHurt"}, at = @At("HEAD"), cancellable = true)
    private void armsAndArmistice$steadySight(PoseStack pose, float partialTick, CallbackInfo ci) {
        if (ShermanSightClient.isActive() || net.satinmeat750112.armsandarmistice.item.client.Kar98kScope.active(partialTick)) ci.cancel();
    }
}
