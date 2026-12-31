package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.satinmeat750112.armsandarmistice.entity.custom.PolishWz37Entity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PolishWz37Renderer extends GeoEntityRenderer<PolishWz37Entity> {
    @Override
    public void renderCubesOfBone(com.mojang.blaze3d.vertex.PoseStack stack,
            software.bernie.geckolib.cache.object.GeoBone bone,
            com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay,
            float red, float green, float blue, float alpha) {
        VehicleBoneMesh.render(stack, bone, buffer, light, overlay, red, green, blue, alpha);
    }

    public PolishWz37Renderer(EntityRendererProvider.Context context) {
        super(context, new PolishWz37Model());
        shadowRadius = 1.1F;
    }
}
