package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.item.ChevyG506Item;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class ChevyG506Renderer extends GeoItemRenderer<ChevyG506Item> {
    public ChevyG506Renderer() { super(new GeoModel<ChevyG506Item>() {
        private ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("arms_and_armistice", path); }
        @Override public ResourceLocation getModelResource(ChevyG506Item item) { return id("geo/chevy_g506.geo.json"); }
        @Override public ResourceLocation getTextureResource(ChevyG506Item item) { return id("textures/entity/chevy_g506.png"); }
        @Override public ResourceLocation getAnimationResource(ChevyG506Item item) { return id("animations/shell_projectile.animation.json"); }
    }); }
}
