package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.item.Gaz64Item;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class Gaz64Renderer extends GeoItemRenderer<Gaz64Item> {
    public Gaz64Renderer() { super(new GeoModel<Gaz64Item>() {
        private ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("arms_and_armistice", path); }
        @Override public ResourceLocation getModelResource(Gaz64Item item) { return id("geo/gaz64.geo.json"); }
        @Override public ResourceLocation getTextureResource(Gaz64Item item) { return id("textures/entity/gaz64.png"); }
        @Override public ResourceLocation getAnimationResource(Gaz64Item item) { return id("animations/shell_projectile.animation.json"); }
    }); }
}
