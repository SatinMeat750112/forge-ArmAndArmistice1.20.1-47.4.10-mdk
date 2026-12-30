package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class M4ShermanRenderer extends GeoEntityRenderer<M4ShermanEntity> {
    @Override
    public void renderCubesOfBone(com.mojang.blaze3d.vertex.PoseStack stack,
            software.bernie.geckolib.cache.object.GeoBone bone,
            com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay,
            float red, float green, float blue, float alpha) {
        VehicleBoneMesh.render(stack, bone, buffer, light, overlay, red, green, blue, alpha);
    }


    public M4ShermanRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new M4ShermanModel());
        this.shadowRadius = 1.5F;
    }

    @Override
    public ResourceLocation getTextureLocation(M4ShermanEntity entity) {
        return new ResourceLocation(
                "arms_and_armistice",
                "textures/entity/m4_sherman.png"
        );
    }
}
