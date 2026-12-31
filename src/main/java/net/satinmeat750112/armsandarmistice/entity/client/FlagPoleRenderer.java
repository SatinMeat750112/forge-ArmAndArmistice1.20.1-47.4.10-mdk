package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.satinmeat750112.armsandarmistice.entity.custom.FlagPoleEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class FlagPoleRenderer extends GeoEntityRenderer<FlagPoleEntity> {
    @Override protected void applyRotations(FlagPoleEntity pole, com.mojang.blaze3d.vertex.PoseStack pose,
                                            float age, float ignoredBodyYaw, float partialTick) {
        // Non-living GeoEntity renderers otherwise receive zero body yaw.
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180F - pole.getYRot()));
    }
    public FlagPoleRenderer(EntityRendererProvider.Context context) { super(context, new FlagPoleModel()); shadowRadius = .4F; }
}
