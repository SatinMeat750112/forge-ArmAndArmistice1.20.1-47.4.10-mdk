package net.satinmeat750112.armsandarmistice.entity.client;
import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
public final class ChevyG506Model extends GeoModel<KubelwagenEntity> {
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("arms_and_armistice",path);}
    @Override public ResourceLocation getModelResource(KubelwagenEntity car){return id("geo/chevy_g506.geo.json");}
    @Override public ResourceLocation getTextureResource(KubelwagenEntity car){return id("textures/entity/chevy_g506.png");}
    @Override public ResourceLocation getAnimationResource(KubelwagenEntity car){return id("animations/chevy_g506.animation.json");}
    @Override public void setCustomAnimations(KubelwagenEntity car,long id,AnimationState<KubelwagenEntity> state){
        super.setCustomAnimations(car,id,state);
        getBone("Canopy").ifPresent(b->b.setHidden(!car.canopyVisible()));
        float turn=net.minecraft.util.Mth.clamp(car.steer(),-1,1)*(float)Math.toRadians(18);
        getBone("front_wheel_left").ifPresent(b->b.setRotY(turn));
        getBone("front_wheel_right").ifPresent(b->b.setRotY(turn));
        getBone("steering_wheel").ifPresent(b->b.setRotZ(car.steer()*1.1F));
    }
}
