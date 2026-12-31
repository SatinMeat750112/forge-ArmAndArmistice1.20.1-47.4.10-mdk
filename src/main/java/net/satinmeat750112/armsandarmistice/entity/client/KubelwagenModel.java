package net.satinmeat750112.armsandarmistice.entity.client;
import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
public final class KubelwagenModel extends GeoModel<KubelwagenEntity> {
    private static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("arms_and_armistice",p);}
    @Override public ResourceLocation getModelResource(KubelwagenEntity car){return id("geo/kubelwagen.geo.json");}
    @Override public ResourceLocation getTextureResource(KubelwagenEntity car){return id(car.paint()==1?"textures/entity/kubelwagen_desert.png":"textures/entity/kubelwagen.png");}
    @Override public ResourceLocation getAnimationResource(KubelwagenEntity car){return id("animations/kubelwagen.animation.json");}
    @Override public void setCustomAnimations(KubelwagenEntity car,long id,AnimationState<KubelwagenEntity> state){
        super.setCustomAnimations(car,id,state);
        getBone("canopy_raised").ifPresent(b->b.setHidden(!car.canopyVisible()));
        getBone("spare").ifPresent(b->b.setHidden(!car.hasSpare()));
        getBone("left_wheel").ifPresent(b->b.setRotY(net.minecraft.util.Mth.clamp(car.steer(),-1F,1F)*(float)Math.toRadians(12)));
        getBone("right_wheel").ifPresent(b->b.setRotY(net.minecraft.util.Mth.clamp(car.steer(),-1F,1F)*(float)Math.toRadians(12)));
        getBone("steering_wheel").ifPresent(b->b.setRotZ(car.steer()*1.1F));
    }
}
