package net.satinmeat750112.armsandarmistice.entity.client;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
public final class KubelwagenRenderer extends GeoEntityRenderer<KubelwagenEntity> {
    @Override
    public void renderCubesOfBone(com.mojang.blaze3d.vertex.PoseStack stack,
            software.bernie.geckolib.cache.object.GeoBone bone,
            com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay,
            float red, float green, float blue, float alpha) {
        VehicleBoneMesh.render(stack, bone, buffer, light, overlay, red, green, blue, alpha);
    }

    public KubelwagenRenderer(EntityRendererProvider.Context context){super(context,new KubelwagenModel());shadowRadius=1.4F;}
    @Override protected void applyRotations(KubelwagenEntity car,com.mojang.blaze3d.vertex.PoseStack pose,float age,float bodyYaw,float partial){
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180-net.minecraft.util.Mth.rotLerp(partial,car.yRotO,car.getYRot())));
    }
}
