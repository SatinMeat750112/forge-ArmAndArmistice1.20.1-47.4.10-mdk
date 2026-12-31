package net.satinmeat750112.armsandarmistice.naval;
import net.minecraft.resources.ResourceLocation;import software.bernie.geckolib.model.GeoModel;import software.bernie.geckolib.renderer.GeoBlockRenderer;import software.bernie.geckolib.core.animation.AnimationState;
public final class NavalRenderer extends GeoBlockRenderer<NavalNode>{
 public NavalRenderer(){super(new GeoModel<NavalNode>(){
 private ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("arms_and_armistice",p);}
 public ResourceLocation getModelResource(NavalNode n){return id("geo/"+n.asset()+".geo.json");}public ResourceLocation getTextureResource(NavalNode n){return id("textures/entity/"+n.asset()+(n.asset().equals("artillery_marker")&&n.getLevel()!=null&&n.getLevel().getGameTime()<NavalClient.firingUntil?"_firing":"")+".png");}public ResourceLocation getAnimationResource(NavalNode n){return id("animations/"+n.asset()+".animation.json");}
 @Override public void setCustomAnimations(NavalNode n,long id,AnimationState<NavalNode> state){super.setCustomAnimations(n,id,state);if(n.visualOverride!=null||!n.gun())return;var update=NavalClient.poses.get(n.id);float yaw=update==null?n.yaw:update.yaw(),pitch=update==null?n.pitch:update.pitch();long[] shots=update==null?n.barrelShot:new long[]{update.leftShot(),update.rightShot(),update.thirdShot(),update.fourthShot()};
 getBone("turret").ifPresent(b->b.setRotY(yaw));double now=n.getLevel()==null?1000:n.getLevel().getGameTime()+state.getPartialTick();
 for(int i=0;i<n.kind().barrels;i++){final int barrel=i;getBone(n.kind().bone(i)).ifPresent(b->{b.setRotX(pitch);b.setPosZ(recoil(now-shots[barrel]));});}
 }
 });}
 private static float recoil(double age){return age>=0&&age<24?(float)(2*Math.sin(Math.PI*age/24)):0;}
 @Override public net.minecraft.client.renderer.RenderType getRenderType(NavalNode n,ResourceLocation texture,net.minecraft.client.renderer.MultiBufferSource buffers,float partialTick){
  // Preserve the authored partial alpha in both aiming and firing marker textures.
  return n.asset().equals("artillery_marker")?net.minecraft.client.renderer.RenderType.entityTranslucent(texture):getGeoModel().getRenderType(n,texture);
 }
 @Override public boolean shouldRenderOffScreen(NavalNode n){return true;}
}
