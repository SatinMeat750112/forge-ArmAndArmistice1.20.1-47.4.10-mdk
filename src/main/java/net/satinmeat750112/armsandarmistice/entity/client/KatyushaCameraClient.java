package net.satinmeat750112.armsandarmistice.entity.client;
import net.minecraft.client.*;import net.minecraft.world.phys.Vec3;import net.minecraftforge.api.distmarker.Dist;import net.minecraftforge.event.TickEvent;import net.minecraftforge.client.event.*;import net.minecraftforge.eventbus.api.*;import net.minecraftforge.fml.common.Mod;import net.satinmeat750112.armsandarmistice.entity.custom.KatyushaEntity;import net.satinmeat750112.armsandarmistice.network.KubelwagenNetwork;
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class KatyushaCameraClient {
 public static final KeyMapping MODE=new KeyMapping("key.arms_and_armistice.katyusha_mode",com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,org.lwjgl.glfw.GLFW.GLFW_KEY_V,"key.categories.arms_and_armistice");
 private static KatyushaEntity truck;private static CameraType oldPerspective;private static float yaw,pitch;
 public static boolean active(){var mc=Minecraft.getInstance();return truck!=null&&mc.player!=null&&mc.level==truck.level()&&truck.isAlive()&&truck.firingMode()&&mc.player.getVehicle()==truck&&truck.isDriver(mc.player);}
 public static float yaw(){return yaw;}public static float pitch(){return pitch;}
 public static Vec3 position(float partial){return truck==null?Vec3.ZERO:truck.getPosition(partial).add(0,40,0);}
 public static Vec3 target(){return active()?truck.cameraTarget(yaw,pitch):null;}
 public static void turn(double x,double y){if(active()){yaw=net.minecraft.util.Mth.wrapDegrees(yaw+(float)x*.15F);pitch=net.minecraft.util.Mth.clamp(pitch+(float)y*.15F,5,85);}}
 private static void stop(){if(oldPerspective!=null)Minecraft.getInstance().options.setCameraType(oldPerspective);oldPerspective=null;truck=null;}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();
  while(MODE.consumeClick())if(mc.screen==null&&mc.player!=null&&mc.player.getVehicle() instanceof KatyushaEntity k&&k.isDriver(mc.player))KubelwagenNetwork.launcher(k.getId(),true,0,0);
  if(truck!=null&&!active())stop();
  if(truck==null&&mc.player!=null&&mc.player.getVehicle() instanceof KatyushaEntity k&&k.firingMode()&&k.isDriver(mc.player)){
   DebugFreecamClient.set(false);net.satinmeat750112.armsandarmistice.naval.NavalCameraClient.stop(true);truck=k;oldPerspective=mc.options.getCameraType();yaw=k.getYRot();pitch=20;mc.options.keyUse.setDown(false);
  }
  if(active()){mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);if(!mc.isPaused()&&mc.screen==null&&mc.level.getGameTime()%2==0)KubelwagenNetwork.launcher(truck.getId(),false,yaw,pitch);}
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void mouse(InputEvent.MouseButton.Pre e){if(active()&&Minecraft.getInstance().screen==null&&(e.getButton()==0||e.getButton()==1)){if(e.getButton()==1&&e.getAction()==1){KubelwagenNetwork.launcher(truck.getId(),false,yaw,pitch);KubelwagenNetwork.fire(truck.getId());}e.setCanceled(true);}}
 @SubscribeEvent public static void hideCrosshair(RenderGuiOverlayEvent.Pre e){if(active()&&e.getOverlay().id().equals(net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.CROSSHAIR.id()))e.setCanceled(true);}
 @SubscribeEvent public static void hand(RenderHandEvent e){if(active())e.setCanceled(true);}
 @SubscribeEvent public static void hud(RenderGuiEvent.Post e){var mc=Minecraft.getInstance();if(mc.player==null||!(mc.player.getVehicle() instanceof KatyushaEntity k)||!k.isDriver(mc.player))return;var g=e.getGuiGraphics();int x=mc.getWindow().getGuiScaledWidth()/2;
  g.drawCenteredString(mc.font,MODE.getTranslatedKeyMessage().getString()+": Driving / firing | "+(k.firingMode()?"Mouse: aim | Right-click: salvo":"Driving"),x,12,0xFFFFFF);
  if(active()){int y=mc.getWindow().getGuiScaledHeight()/2;g.fill(x-4,y,x+5,y+1,0xFFFFFFFF);g.fill(x,y-4,x+1,y+5,0xFFFFFFFF);g.drawCenteredString(mc.font,k.firingSalvo()?"Firing: launcher locked":String.format(java.util.Locale.ROOT,"Traverse %.1f / +/-10 | Elevation %.1f / 4-45",k.launcherYaw(),k.launcherPitch()),x,25,0xFFDD88);}
 }
 @Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD) public static final class Keys{@SubscribeEvent public static void register(RegisterKeyMappingsEvent e){e.register(MODE);}}
}
