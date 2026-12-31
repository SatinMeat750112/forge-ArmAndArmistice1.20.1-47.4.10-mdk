package net.satinmeat750112.armsandarmistice.item.client;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
/** Renders the same geometry and texture used in-world, without spawning an entity. */
public final class ModelPreviewRenderer<T extends Item & GeoItem> extends GeoItemRenderer<T> {
    public ModelPreviewRenderer(String name, boolean armor) { super(new GeoModel<T>() {
        private ResourceLocation id(String path) { return new ResourceLocation("arms_and_armistice", path); }
        @Override public ResourceLocation getModelResource(T item) { return id("geo/" + name + ".geo.json"); }
        @Override public ResourceLocation getTextureResource(T item) { return id("textures/" + (armor ? "armor/" : "entity/") + name + ".png"); }
        @Override public ResourceLocation getAnimationResource(T item) { return id("animations/shell_projectile.animation.json"); }
    }); }
}
