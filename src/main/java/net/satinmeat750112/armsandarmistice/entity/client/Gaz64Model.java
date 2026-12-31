package net.satinmeat750112.armsandarmistice.entity.client;
import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
public final class Gaz64Model extends GeoModel<KubelwagenEntity> {
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("arms_and_armistice",path);}
    @Override public ResourceLocation getModelResource(KubelwagenEntity car){return id("geo/gaz64.geo.json");}
    @Override public ResourceLocation getTextureResource(KubelwagenEntity car){return id("textures/entity/gaz64.png");}
    @Override public ResourceLocation getAnimationResource(KubelwagenEntity car){return id("animations/gaz64.animation.json");}
    @Override public void setCustomAnimations(KubelwagenEntity car,long id,AnimationState<KubelwagenEntity> state){
        super.setCustomAnimations(car,id,state);
        getBone("canopy").ifPresent(b->b.setHidden(!car.canopyVisible()));
        float turn=net.minecraft.util.Mth.clamp(car.steer(),-1,1)*(float)Math.toRadians(18);
        getBone("left_front_wheel").ifPresent(b->b.setRotY(turn));
        getBone("right_front_wheel").ifPresent(b->b.setRotY(turn));
        getBone("steering_wheel").ifPresent(b->b.setRotZ(car.steer()*1.1F));
    }
}
