package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.blockentity.OilRefineryBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import software.bernie.geckolib.model.GeoModel;

public class OilRefineryBlockModel extends GeoModel<OilRefineryBlockEntity> {
    @Override
    public ResourceLocation getModelResource(OilRefineryBlockEntity animatable) {
        return new ResourceLocation("arms_and_armistice", "geo/oil_refinery.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(OilRefineryBlockEntity animatable) {
        return new ResourceLocation("arms_and_armistice",
                animatable.getBlockState().hasProperty(BlockStateProperties.LIT) && animatable.getBlockState().getValue(BlockStateProperties.LIT)
                        ? "textures/block/oil_refinery_on.png" : "textures/block/oil_refinery.png");
    }

    @Override
    public ResourceLocation getAnimationResource(OilRefineryBlockEntity animatable) {
        return new ResourceLocation("arms_and_armistice", "animations/oil_refinery.animation.json");
    }
}
