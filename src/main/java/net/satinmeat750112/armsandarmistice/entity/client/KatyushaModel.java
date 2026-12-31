package net.satinmeat750112.armsandarmistice.entity.client;
import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
public final class KatyushaModel extends GeoModel<KubelwagenEntity> {
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("arms_and_armistice",path);}
    @Override public net.minecraft.client.renderer.RenderType getRenderType(KubelwagenEntity object,ResourceLocation texture) {return net.minecraft.client.renderer.RenderType.entityTranslucent(texture);}
    @Override public ResourceLocation getModelResource(KubelwagenEntity car){return id("geo/katyusha.geo.json");}
    @Override public ResourceLocation getTextureResource(KubelwagenEntity car){return id("textures/entity/katyusha.png");}
    @Override public ResourceLocation getAnimationResource(KubelwagenEntity car){return id("animations/katyusha.animation.json");}
    @Override public void setCustomAnimations(KubelwagenEntity car,long id,AnimationState<KubelwagenEntity> state){
        super.setCustomAnimations(car,id,state);
        if(car instanceof net.satinmeat750112.armsandarmistice.entity.custom.KatyushaEntity truck){
            getBone("rocket_launcher").ifPresent(b->{b.setRotY(-truck.launcherYaw()*net.minecraft.util.Mth.DEG_TO_RAD);b.setRotX(-(truck.launcherPitch()-net.satinmeat750112.armsandarmistice.entity.custom.KatyushaEntity.AUTHORED_ELEVATION)*net.minecraft.util.Mth.DEG_TO_RAD);});
            for(int i=0;i<16;i++){final boolean hidden=i>=truck.loadedRockets();getBone("loaded_rocket_"+i).ifPresent(b->b.setHidden(hidden));}
        }
        getBone("steering_wheel").ifPresent(b->b.setRotZ(car.steer()*1.1F));
    }
}
