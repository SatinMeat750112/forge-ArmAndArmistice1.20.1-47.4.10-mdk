package net.satinmeat750112.armsandarmistice.claims;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Temporary explicit inspection is visible without holding border tools. */
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class ClaimInspectionClient {
    private static Object snapshot;private static Territories.Claim claim;
    private static boolean active(){var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null){claim=null;snapshot=null;ClaimNetwork.inspectionUntil=0;return false;}
        if(System.nanoTime()>ClaimNetwork.inspectionUntil||ClaimNetwork.inspection.isEmpty()||!mc.level.dimension().location().toString().equals(ClaimNetwork.inspection.getString("Dimension")))return false;
        if(snapshot!=ClaimNetwork.inspection){snapshot=ClaimNetwork.inspection;claim=Territories.Claim.load(ClaimNetwork.inspection);}return claim!=null;
    }
    public static void map(GuiGraphics g,int x,int y,int size,int centerX,int centerZ,int zoom){
        if(!active())return;
        // Merge horizontal highlight pixels to keep the overlay inexpensive at any zoom.
        for(int row=0;row<128;row++){int start=-1;for(int col=0;col<=128;col++){
            boolean inside=col<128&&claim.contains(centerX+(col-64)*zoom,centerZ+(row-64)*zoom);
            if(inside&&start<0)start=col;
            if(!inside&&start>=0){g.fill(x+start*size/128,y+row*size/128,x+(col*size+127)/128,y+((row+1)*size+127)/128,0x6655FFFF);start=-1;}
        }}
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS||!active())return;var mc=Minecraft.getInstance();var camera=e.getCamera().getPosition();var pose=e.getPoseStack();var buffers=mc.renderBuffers().bufferSource();pose.pushPose();pose.translate(-camera.x,-camera.y,-camera.z);
        int rendered=0;double range=(mc.options.renderDistance().get()+1)*16D;for(long v:claim.markers){var p=BlockPos.of(v);if(mc.player.distanceToSqr(p.getX(),p.getY(),p.getZ())>range*range)continue;LevelRenderer.renderLineBox(pose,buffers.getBuffer(RenderType.lines()),new AABB(p).inflate(.035),.2F,1,1,1);if(++rendered>=2048)break;}
        pose.popPose();buffers.endBatch(RenderType.lines());
    }
}
