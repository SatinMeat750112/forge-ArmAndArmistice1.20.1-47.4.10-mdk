package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.entity.custom.FlagPoleEntity;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public final class FlagPoleModel extends GeoModel<FlagPoleEntity> {
    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("arms_and_armistice", path); }
    @Override public ResourceLocation getModelResource(FlagPoleEntity entity) { return id("geo/flag_pole.geo.json"); }
    @Override public ResourceLocation getTextureResource(FlagPoleEntity entity) {
        return id("textures/entity/flag_" + Moditems.FLAG_NAMES.get(entity.flag() < 0 ? 1 : entity.flag()) + ".png");
    }
    @Override public ResourceLocation getAnimationResource(FlagPoleEntity entity) { return id("animations/flag_pole.animation.json"); }
    @Override public void setCustomAnimations(FlagPoleEntity entity, long instance, AnimationState<FlagPoleEntity> state) {
        super.setCustomAnimations(entity, instance, state);
        getBone("flag").ifPresent(b -> {
            b.setHidden(entity.flag() < 0);
            // The authored linear hoist is synchronized for late viewers and chunk reloads.
            b.setPosY(entity.flagHeight(state.getPartialTick()));
        });
    }
}
