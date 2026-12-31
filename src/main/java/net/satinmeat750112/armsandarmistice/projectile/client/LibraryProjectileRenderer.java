package net.satinmeat750112.armsandarmistice.projectile.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.satinmeat750112.armsandarmistice.projectile.LibraryProjectileEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class LibraryProjectileRenderer extends GeoEntityRenderer<LibraryProjectileEntity> {
    public LibraryProjectileRenderer(EntityRendererProvider.Context context) {
        super(context, new LibraryProjectileModel());
        shadowRadius = 0.0F;
    }
    @Override protected int getBlockLightLevel(LibraryProjectileEntity shell, net.minecraft.core.BlockPos pos) {
        return shell.isDebugFrozen() ? 15 : super.getBlockLightLevel(shell, pos);
    }
    @Override protected void applyRotations(LibraryProjectileEntity shell, PoseStack pose,
                                            float age, float yaw, float partialTick) {
        // All exported projectile noses point along model-local -Z. The launch velocity
        // comes from the gun's world-space muzzle/barrel transform, not the player's yaw.
        // Use that exact vector, avoiding both packet angle quantization and model offsets.
        var velocity = shell.getDeltaMovement();
        if (velocity.lengthSqr() > 1.0E-12D) {
            var direction = velocity.normalize();
            pose.mulPose(new org.joml.Quaternionf().rotationTo(0.0F, 0.0F, -1.0F,
                    (float) direction.x, (float) direction.y, (float) direction.z));
        }
    }
}
