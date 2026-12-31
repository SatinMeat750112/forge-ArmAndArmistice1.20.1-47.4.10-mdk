package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.entity.custom.TemplateTankEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class TemplateTankRenderer extends GeoEntityRenderer<TemplateTankEntity> {
    @Override
    public void renderCubesOfBone(com.mojang.blaze3d.vertex.PoseStack stack,
            software.bernie.geckolib.cache.object.GeoBone bone,
            com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay,
            float red, float green, float blue, float alpha) {
        VehicleBoneMesh.render(stack, bone, buffer, light, overlay, red, green, blue, alpha);
    }

    public TemplateTankRenderer(EntityRendererProvider.Context context) {
        super(context, new TemplateTankModel());
        this.shadowRadius = 1.5F;
    }

    @Override
    public ResourceLocation getTextureLocation(TemplateTankEntity tank) {
        return new ResourceLocation("arms_and_armistice", "textures/entity/" + tank.getTextureName() + ".png");
    }
}
