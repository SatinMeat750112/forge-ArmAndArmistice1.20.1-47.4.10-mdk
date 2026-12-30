package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.blockentity.BarrelBlockEntity;
import software.bernie.geckolib.model.GeoModel;

public class BarrelBlockModel extends GeoModel<BarrelBlockEntity> {
    @Override
    public ResourceLocation getModelResource(BarrelBlockEntity animatable) {
        return new ResourceLocation("arms_and_armistice", "geo/barrel.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(BarrelBlockEntity animatable) {
        return new ResourceLocation("arms_and_armistice", "textures/block/barrel.png");
    }

    @Override
    public ResourceLocation getAnimationResource(BarrelBlockEntity animatable) {
        return new ResourceLocation("arms_and_armistice", "animations/barrel.animation.json");
    }
}
