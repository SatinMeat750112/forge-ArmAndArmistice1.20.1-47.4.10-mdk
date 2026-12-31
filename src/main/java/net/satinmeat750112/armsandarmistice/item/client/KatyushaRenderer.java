package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.item.KatyushaItem;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class KatyushaRenderer extends GeoItemRenderer<KatyushaItem> {
    public KatyushaRenderer() { super(new GeoModel<KatyushaItem>() {
        private ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("arms_and_armistice", path); }
    @Override public net.minecraft.client.renderer.RenderType getRenderType(KatyushaItem object,ResourceLocation texture) {return net.minecraft.client.renderer.RenderType.entityTranslucent(texture);}
        @Override public ResourceLocation getModelResource(KatyushaItem item) { return id("geo/katyusha.geo.json"); }
        @Override public ResourceLocation getTextureResource(KatyushaItem item) { return id("textures/entity/katyusha.png"); }
        @Override public ResourceLocation getAnimationResource(KatyushaItem item) { return id("animations/shell_projectile.animation.json"); }
    }); }
}
