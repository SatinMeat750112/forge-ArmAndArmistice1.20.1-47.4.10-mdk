package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.item.Sdkfz751Item;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class Sdkfz751Renderer extends GeoItemRenderer<Sdkfz751Item> {
    public Sdkfz751Renderer() { super(new GeoModel<Sdkfz751Item>() {
        private ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("arms_and_armistice", path); }
    @Override public net.minecraft.client.renderer.RenderType getRenderType(Sdkfz751Item object,ResourceLocation texture) {return net.minecraft.client.renderer.RenderType.entityTranslucent(texture);}
        @Override public ResourceLocation getModelResource(Sdkfz751Item item) { return id("geo/sdkfz751.geo.json"); }
        @Override public ResourceLocation getTextureResource(Sdkfz751Item item) { return id("textures/entity/sdkfz751.png"); }
        @Override public ResourceLocation getAnimationResource(Sdkfz751Item item) { return id("animations/shell_projectile.animation.json"); }
    }); }
}
