package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.item.Rifle556RoundItem;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class Rifle556RoundRenderer extends GeoItemRenderer<Rifle556RoundItem> {
    public Rifle556RoundRenderer() { super(new GeoModel<Rifle556RoundItem>() {
        private ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("arms_and_armistice", path); }
        @Override public ResourceLocation getModelResource(Rifle556RoundItem item) { return id("geo/round_556.geo.json"); }
        @Override public ResourceLocation getTextureResource(Rifle556RoundItem item) { return id("textures/entity/m16.png"); }
        @Override public ResourceLocation getAnimationResource(Rifle556RoundItem item) { return id("animations/shell_projectile.animation.json"); }
    }); }
}
