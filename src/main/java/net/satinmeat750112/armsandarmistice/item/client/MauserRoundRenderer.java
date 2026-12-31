package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.item.MauserRoundItem;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class MauserRoundRenderer extends GeoItemRenderer<MauserRoundItem> {
    public MauserRoundRenderer() { super(new GeoModel<MauserRoundItem>() {
        private ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("arms_and_armistice", path); }
        @Override public ResourceLocation getModelResource(MauserRoundItem item) { return id("geo/round_792_mauser.geo.json"); }
        @Override public ResourceLocation getTextureResource(MauserRoundItem item) { return id("textures/entity/kar98k_scoped.png"); }
        @Override public ResourceLocation getAnimationResource(MauserRoundItem item) { return id("animations/shell_projectile.animation.json"); }
    }); }
}
