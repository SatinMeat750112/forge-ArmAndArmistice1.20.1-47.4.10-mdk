package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class M4ShermanModel extends GeoModel<M4ShermanEntity> {
    private static final String TURRET_BONE = "turret";
    private static final String GUN_BONE = "gun";
    private static final String ROOT_BONE = "m4_sherman";

    @Override
    public ResourceLocation getModelResource(M4ShermanEntity animatable) {
        return new ResourceLocation(
                "arms_and_armistice",
                "geo/m4_sherman.geo.json"
        );
    }

    @Override
    public ResourceLocation getTextureResource(M4ShermanEntity animatable) {
        return new ResourceLocation(
                "arms_and_armistice",
                "textures/entity/m4_sherman.png"
        );
    }

    @Override
    public ResourceLocation getAnimationResource(M4ShermanEntity animatable) {
        return new ResourceLocation(
                "arms_and_armistice",
                "animations/m4_sherman.animation.json"
        );
    }

    @Override
    public void setCustomAnimations(
            M4ShermanEntity animatable,
            long instanceId,
            AnimationState<M4ShermanEntity> animationState
    ) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        this.getBone(ROOT_BONE).ifPresent(root -> {
            root.setRotX(animatable.getChassisPitch() * Mth.DEG_TO_RAD);
            root.setRotZ(animatable.getChassisRoll() * Mth.DEG_TO_RAD);
        });

        this.getBone(TURRET_BONE).ifPresent(turret -> {
            float relativeYaw = animatable.getRenderedTurretRelativeYaw(animationState.getPartialTick());
            turret.setRotY(-relativeYaw * Mth.DEG_TO_RAD);
        });

        this.getBone(GUN_BONE).ifPresent(gun -> {
            gun.setRotX(animatable.getRenderedGunPitch(animationState.getPartialTick()) * Mth.DEG_TO_RAD);
        });
    }
}
