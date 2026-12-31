package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class ShipEditingClient {
 private static net.minecraft.world.entity.player.Player cachedPlayer;
 private static int cachedTick;private static net.minecraft.world.phys.Vec3 cachedEye,cachedLook,cachedShipPosition;private static float cachedShipYaw;
 private static ShipEditing.Hit cachedHit;private static java.util.List<BuiltShipEntity.Part> cachedParts;
 private static ShipEditing.Hit target(){var p=Minecraft.getInstance().player;var eye=p.getEyePosition();var look=p.getLookAngle();
  if(cachedPlayer==p&&cachedTick==p.tickCount&&eye.equals(cachedEye)&&look.equals(cachedLook)&&(cachedHit==null||!cachedHit.ship().isRemoved()&&cachedHit.ship().position().equals(cachedShipPosition)&&cachedHit.ship().sinkPitch()==0&&cachedHit.ship().sinkRoll()==0&&cachedHit.ship().getYRot()==cachedShipYaw&&cachedHit.ship().parts()==cachedParts))return cachedHit;
  cachedPlayer=p;cachedTick=p.tickCount;cachedEye=eye;cachedLook=look;cachedHit=ShipEditing.pick(p);if(cachedHit!=null){cachedParts=cachedHit.ship().parts();cachedShipPosition=cachedHit.ship().position();cachedShipYaw=cachedHit.ship().getYRot();}return cachedHit;
 }
 public static boolean attackTarget(){return available()&&target()!=null;}
 private static boolean available(){var mc=Minecraft.getInstance();return mc.player!=null&&mc.screen==null&&!mc.isPaused()&&mc.isWindowActive()&&!net.satinmeat750112.armsandarmistice.entity.client.DebugFreecamClient.active();}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void interact(InputEvent.InteractionKeyMappingTriggered e){if(!available())return;var mc=Minecraft.getInstance();var hit=target();if(hit==null)return;
  if(e.isAttack()){e.setCanceled(true);e.setSwingHand(false);}
  else if(e.isUseItem()&&!mc.player.isShiftKeyDown()&&hit.part().state().is(net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.SHIP_ENGINE.get())){e.setCanceled(true);e.setSwingHand(false);ShipNetwork.engine(hit.ship().getId());}
  else if(e.isUseItem()&&(!mc.player.isShiftKeyDown()||hit.part().state().getBlock() instanceof SignalLightBlock)&&ShipInteractions.interactive(hit.part().state())&&!(hit.part().state().getBlock() instanceof ArmorFrameBlock&&mc.player.getMainHandItem().getItem() instanceof net.minecraft.world.item.BlockItem held&&held.getBlock() instanceof ArmorFrameBlock)){e.setCanceled(true);e.setSwingHand(false);ShipNetwork.use(hit.ship().getId());}
  else if(e.isUseItem()&&mc.player.getMainHandItem().getItem() instanceof net.minecraft.world.item.BlockItem){e.setCanceled(true);e.setSwingHand(false);ShipNetwork.edit(hit.ship().getId(),true);}
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END)return;if(!available()){cachedPlayer=null;cachedHit=null;cachedParts=null;return;}var mc=Minecraft.getInstance();if(mc.options.keyAttack.isDown()&&mc.player.tickCount%4==0){var hit=target();if(hit!=null){ShipNetwork.edit(hit.ship().getId(),false);mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);}}}
}
