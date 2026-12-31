package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.item.KubelwagenSpareTireItem;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class KubelwagenSpareTireRenderer extends GeoItemRenderer<KubelwagenSpareTireItem> {
    public KubelwagenSpareTireRenderer() { super(new GeoModel<KubelwagenSpareTireItem>() {
        private ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("arms_and_armistice", path); }
        @Override public ResourceLocation getModelResource(KubelwagenSpareTireItem item) { return id("geo/kubelwagen_spare_tire.geo.json"); }
        @Override public ResourceLocation getTextureResource(KubelwagenSpareTireItem item) { return id("textures/entity/kubelwagen.png"); }
        @Override public ResourceLocation getAnimationResource(KubelwagenSpareTireItem item) { return id("animations/shell_projectile.animation.json"); }
    }); }
}
