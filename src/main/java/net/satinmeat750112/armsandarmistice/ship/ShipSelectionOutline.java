package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.client.Minecraft;import net.minecraft.client.renderer.*;import com.mojang.math.Axis;import net.minecraftforge.api.distmarker.Dist;import net.minecraftforge.client.event.RenderLevelStageEvent;import net.minecraftforge.eventbus.api.SubscribeEvent;import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class ShipSelectionOutline {
 @SubscribeEvent public static void render(RenderLevelStageEvent e){var mc=Minecraft.getInstance();if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS||mc.player==null||mc.options.hideGui||mc.screen!=null||net.satinmeat750112.armsandarmistice.entity.client.DebugFreecamClient.active())return;
 var hit=ShipEditing.pick(mc.player);if(hit==null)return;var ship=hit.ship();var p=hit.part();var camera=e.getCamera().getPosition();var pose=e.getPoseStack();var buffers=mc.renderBuffers().bufferSource();pose.pushPose();pose.translate(ship.getX()-camera.x,ship.getY()-camera.y,ship.getZ()-camera.z);pose.mulPose(Axis.YP.rotationDegrees(-ship.getYRot()));var pivot=ship.tiltPivot();pose.translate(pivot.x,pivot.y,pivot.z);pose.mulPose(Axis.XP.rotationDegrees(ship.sinkPitch()));pose.mulPose(Axis.ZP.rotationDegrees(ship.sinkRoll()));pose.translate(-pivot.x,-pivot.y,-pivot.z);pose.translate(p.offset().getX()-.5,p.offset().getY(),p.offset().getZ()-.5);
 for(var box:p.state().getShape(ship.level(),ship.blockPosition()).toAabbs())LevelRenderer.renderLineBox(pose,buffers.getBuffer(RenderType.lines()),box.inflate(.002),0,0,0,.4f);pose.popPose();buffers.endBatch(RenderType.lines());
 }
}
