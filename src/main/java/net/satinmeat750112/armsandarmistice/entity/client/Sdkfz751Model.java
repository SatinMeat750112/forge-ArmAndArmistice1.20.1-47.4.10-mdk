package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraftforge.forgespi.locating.ForgeFeature;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.entity.custom.Sdkfz751Entity;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

import javax.annotation.Nullable;

public class Sdkfz751Model extends GeoModel<net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity> {

    @Override public net.minecraft.client.renderer.RenderType getRenderType(net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity vehicle,ResourceLocation texture){return net.minecraft.client.renderer.RenderType.entityTranslucent(texture);}
    @Override
    public ResourceLocation getModelResource(net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity car) {
        return ResourceLocation.fromNamespaceAndPath(ArmsAndArmistice.MODID, "geo/sdkfz751.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity car) {
        return ResourceLocation.fromNamespaceAndPath(ArmsAndArmistice.MODID, "textures/entity/sdkfz751.png");
    }

    @Override
    public ResourceLocation getAnimationResource(net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity car) {
        return ResourceLocation.fromNamespaceAndPath(ArmsAndArmistice.MODID, "animations/sdkfz751.animation.json");
    }

    @Override
    public void setCustomAnimations(net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity car, long instanceId, AnimationState<net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity> animationState) {
        super.setCustomAnimations(car, instanceId, animationState);
        if(!(car instanceof Sdkfz751Entity animatable))return;

        for(var entry:animatable.getTrackMotion().BONES.entrySet())getBone(entry.getKey()).ifPresent(bone->{
            var base=entry.getValue();double distance=animatable.trackDistance(base.right(),animationState.getPartialTick());
            var pose=animatable.getTrackMotion().pose(entry.getKey(),distance);
            var shift=animatable.getTrackMotion().point(entry.getKey(),base.pivot(),distance).subtract(base.pivot());
            bone.setPosX((float)(shift.x*16));bone.setPosY((float)(shift.y*16));bone.setPosZ((float)(-shift.z*16));bone.setRotX((float)(bone.getInitialSnapshot().getRotX()-pose.angle()));
        });
        float targetRotation = animatable.steer() * 0.6F;

        CoreGeoBone leftBone = this.getAnimationProcessor().getBone("front_wheel_left");
        if (leftBone != null) {
            leftBone.setRotY(targetRotation);
        }

        CoreGeoBone rightBone = this.getAnimationProcessor().getBone("front_wheel_right");
        if (rightBone != null) {
            rightBone.setRotY(targetRotation);
        }
    }
}
