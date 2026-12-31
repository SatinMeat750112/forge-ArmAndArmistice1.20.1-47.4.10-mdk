package net.satinmeat750112.armsandarmistice.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.entity.client.ShermanSightClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class ShermanSightCameraMixin {
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "setup", at = @At("TAIL"))
    private void armsAndArmistice$sightCamera(BlockGetter level, Entity entity, boolean detached,
                                             boolean mirrored, float partialTick, CallbackInfo ci) {
        if (ShermanSightClient.isActive()) {
            setPosition(ShermanSightClient.updateCamera(partialTick));
            setRotation(ShermanSightClient.getCameraYaw(), -ShermanSightClient.getCameraPitch());
        }
    }
}
