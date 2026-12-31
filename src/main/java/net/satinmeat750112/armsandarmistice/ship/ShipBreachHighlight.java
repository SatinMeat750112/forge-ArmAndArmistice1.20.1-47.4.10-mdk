package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.client.Minecraft;import net.minecraft.client.renderer.*;import net.minecraft.core.BlockPos;import net.minecraft.world.phys.AABB;import net.minecraftforge.api.distmarker.Dist;import net.minecraftforge.client.event.RenderLevelStageEvent;import net.minecraftforge.eventbus.api.SubscribeEvent;import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT) public final class ShipBreachHighlight {
 private static long[] positions=new long[0];private static Object level;private static long until;
 public static void set(ShipNetwork.CreateView data){level=Minecraft.getInstance().level;positions=data.breaches();until=System.nanoTime()+120_000_000_000L;}
 @SubscribeEvent public static void render(RenderLevelStageEvent e){var mc=Minecraft.getInstance();if(mc.level!=level||System.nanoTime()>until||positions.length==0||e.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)return;
  var pose=e.getPoseStack();var camera=e.getCamera().getPosition();var buffers=mc.renderBuffers().bufferSource();pose.pushPose();pose.translate(-camera.x,-camera.y,-camera.z);
  for(long v:positions){var p=BlockPos.of(v);if(camera.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(p))<160*160)LevelRenderer.renderLineBox(pose,buffers.getBuffer(RenderType.lines()),new AABB(p).inflate(.025),1,1,0,1);}
  pose.popPose();buffers.endBatch(RenderType.lines());
 }
}
