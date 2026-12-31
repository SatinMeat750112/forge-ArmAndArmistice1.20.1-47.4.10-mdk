package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.item.Shell12GaugeItem;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class Shell12GaugeRenderer extends GeoItemRenderer<Shell12GaugeItem> {
    public Shell12GaugeRenderer() { super(new GeoModel<Shell12GaugeItem>() {
        private ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("arms_and_armistice", path); }
        @Override public ResourceLocation getModelResource(Shell12GaugeItem item) { return id("geo/shell_12_gauge.geo.json"); }
        @Override public ResourceLocation getTextureResource(Shell12GaugeItem item) { return id("textures/entity/model10.png"); }
        @Override public ResourceLocation getAnimationResource(Shell12GaugeItem item) { return id("animations/shell_projectile.animation.json"); }
    }); }
}
