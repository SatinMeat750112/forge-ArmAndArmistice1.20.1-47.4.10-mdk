package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.entity.custom.PolishWz37Entity;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class PolishWz37Model extends GeoModel<PolishWz37Entity> {
    @Override
    public ResourceLocation getModelResource(PolishWz37Entity entity) {
        return new ResourceLocation(ArmsAndArmistice.MODID, "geo/polish_wz_37.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(PolishWz37Entity entity) {
        return new ResourceLocation(ArmsAndArmistice.MODID, "textures/entity/polish_wz_37.png");
    }

    @Override
    public ResourceLocation getAnimationResource(PolishWz37Entity entity) {
        return new ResourceLocation(ArmsAndArmistice.MODID, "animations/polish_wz_37.animation.json");
    }

    @Override
    public void setCustomAnimations(PolishWz37Entity entity, long instanceId,
                                    AnimationState<PolishWz37Entity> animationState) {
        super.setCustomAnimations(entity, instanceId, animationState);
        getBone("polish_wz._37mm").ifPresent(root -> {
            // Steering rotates the complete Blockbench hierarchy. The entity
            // yaw remains the renderer's placement heading, so only apply the
            // carriage's relative turn here.
            float relativeYaw = Mth.wrapDegrees(entity.getCarriageYaw() - entity.getYRot());
            root.setRotY(-relativeYaw * Mth.DEG_TO_RAD);
        });
        getBone("gun").ifPresent(gun -> {
            // GeckoLib's model-space yaw runs opposite Minecraft's world yaw.
            // Keep the entity/fire heading in world space and invert it only
            // when applying the rotation to the Blockbench gun bone.
            gun.setRotY(-entity.getGunYaw() * Mth.DEG_TO_RAD);
            gun.setRotX(entity.getGunPitch() * Mth.DEG_TO_RAD);
        });
    }
}
