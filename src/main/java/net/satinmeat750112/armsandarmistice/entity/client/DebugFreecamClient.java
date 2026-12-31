package net.satinmeat750112.armsandarmistice.entity.client;
import net.minecraft.client.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class DebugFreecamClient {
 private static boolean active;private static Vec3 position=Vec3.ZERO,previous=Vec3.ZERO,anchor=Vec3.ZERO;
 private static float yaw,pitch;private static CameraType perspective;private static net.minecraft.client.multiplayer.ClientLevel level;
 public static boolean active(){return active;}
 public static float yaw(){return yaw;}public static float pitch(){return pitch;}
 public static Vec3 position(float partial){return previous.lerp(position,partial);}
 public static void set(boolean enabled){var mc=Minecraft.getInstance();
  if(enabled && mc.player!=null && !active){anchor=mc.player.getEyePosition();position=anchor;previous=position;yaw=mc.player.getYRot();pitch=mc.player.getXRot();perspective=mc.options.getCameraType();level=mc.level;active=true;mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);}
  else if(!enabled){active=false;if(perspective!=null)mc.options.setCameraType(perspective);perspective=null;level=null;}
 }
 public static void turn(double x,double y){yaw+=(float)(x*.15);pitch=net.minecraft.util.Mth.clamp(pitch+(float)(y*.15),-89.9F,89.9F);}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END||!active)return;var mc=Minecraft.getInstance();
  if(mc.player==null||mc.level!=level||!mc.player.isAlive()){set(false);return;}
  previous=position;mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
  if(mc.screen!=null||mc.isPaused()||!mc.isWindowActive())return;
  double forward=(mc.options.keyUp.isDown()?1:0)-(mc.options.keyDown.isDown()?1:0),side=(mc.options.keyRight.isDown()?1:0)-(mc.options.keyLeft.isDown()?1:0);
  double up=(mc.options.keyJump.isDown()?1:0)-(mc.options.keyShift.isDown()?1:0);
  Vec3 look=Vec3.directionFromRotation(pitch,yaw),right=Vec3.directionFromRotation(0,yaw+90);
  Vec3 movement=look.scale(forward).add(right.scale(side)).add(0,up,0);
  if(movement.lengthSqr()>0){movement=movement.normalize().scale(mc.options.keySprint.isDown()?1.5:.35);Vec3 next=position.add(movement);if(next.distanceToSqr(anchor)<=128*128)position=next;}
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void movement(MovementInputUpdateEvent e){if(active){var i=e.getInput();i.forwardImpulse=0;i.leftImpulse=0;i.jumping=false;i.shiftKeyDown=false;i.up=false;i.down=false;i.left=false;i.right=false;}}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void interaction(InputEvent.InteractionKeyMappingTriggered e){if(active){e.setCanceled(true);e.setSwingHand(false);}}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void mouse(InputEvent.MouseButton.Pre e){if(active && (e.getButton()==0||e.getButton()==1))e.setCanceled(true);}
 @SubscribeEvent public static void hand(RenderHandEvent e){if(active)e.setCanceled(true);}
}
