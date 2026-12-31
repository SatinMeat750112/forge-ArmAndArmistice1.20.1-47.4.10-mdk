package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.item.Zis5Item;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class Zis5Renderer extends GeoItemRenderer<Zis5Item> {
    public Zis5Renderer() { super(new GeoModel<Zis5Item>() {
        private ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("arms_and_armistice", path); }
        @Override public ResourceLocation getModelResource(Zis5Item item) { return id("geo/zis5.geo.json"); }
        @Override public ResourceLocation getTextureResource(Zis5Item item) { return id("textures/entity/zis5.png"); }
        @Override public ResourceLocation getAnimationResource(Zis5Item item) { return id("animations/shell_projectile.animation.json"); }
    }); }
}
