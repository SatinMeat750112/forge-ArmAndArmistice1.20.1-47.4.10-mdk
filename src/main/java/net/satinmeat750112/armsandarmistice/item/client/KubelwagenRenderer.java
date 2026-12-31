package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.item.KubelwagenItem;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class KubelwagenRenderer extends GeoItemRenderer<KubelwagenItem> {
    @Override public ResourceLocation getTextureLocation(KubelwagenItem item) {
        boolean desert=currentItemStack!=null&&currentItemStack.hasTag()&&currentItemStack.getTag().getInt("Paint")==1;
        return ResourceLocation.fromNamespaceAndPath("arms_and_armistice",desert?"textures/entity/kubelwagen_desert.png":"textures/entity/kubelwagen.png");
    }
    public KubelwagenRenderer() { super(new GeoModel<KubelwagenItem>() {
        private ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("arms_and_armistice", path); }
        @Override public ResourceLocation getModelResource(KubelwagenItem item) { return id("geo/kubelwagen.geo.json"); }
        @Override public ResourceLocation getTextureResource(KubelwagenItem item) { return id("textures/entity/kubelwagen.png"); }
        @Override public ResourceLocation getAnimationResource(KubelwagenItem item) { return id("animations/shell_projectile.animation.json"); }
    }); }
}
