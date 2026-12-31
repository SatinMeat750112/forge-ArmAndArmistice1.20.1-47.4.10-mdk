package net.satinmeat750112.armsandarmistice.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method="shouldRender",at=@At("HEAD"),cancellable=true)
    private void vehicleVisibility(Entity entity, net.minecraft.client.renderer.culling.Frustum frustum,
            double cameraX,double cameraY,double cameraZ,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        if(net.satinmeat750112.armsandarmistice.entity.VehicleVisibility.extended(entity.getType())) {
            double range=net.satinmeat750112.armsandarmistice.entity.VehicleVisibility.RANGE;
            // Frustum culling still removes vehicles when looking away; include model overhang.
            var bounds=entity.getBoundingBox().inflate(4D);
            if(entity instanceof M4ShermanEntity tank)bounds=bounds.minmax(tank.getVehicleHitbox());
            cir.setReturnValue(entity.distanceToSqr(cameraX,cameraY,cameraZ)<=range*range
                    && frustum.isVisible(bounds));
        }
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void armsAndArmistice$hideGunnerAndSightTank(
            Entity entity, double x, double y, double z, float yaw, float partialTicks,
            PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers,
            int packedLight, CallbackInfo ci) {
        if (entity == net.minecraft.client.Minecraft.getInstance().player
                && net.satinmeat750112.armsandarmistice.entity.client.ShermanSightClient.isDebugThirdPerson()) return;
        if ((entity.getVehicle() instanceof M4ShermanEntity tank && tank.isEnclosedCrew(entity))
                || entity == net.satinmeat750112.armsandarmistice.entity.client.ShermanSightClient.getSightTank()) {
            // Hide the entire gunner render, including armor, held items, name and shadow.
            ci.cancel();
        }
    }

    @Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
    private static void armsAndArmistice$hideShermanVanillaHitbox(
            PoseStack poseStack, VertexConsumer buffer, Entity entity,
            float partialTicks, CallbackInfo callback
    ) {
        if (entity instanceof M4ShermanEntity || entity instanceof net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity) {
            callback.cancel();
        }
    }
}
