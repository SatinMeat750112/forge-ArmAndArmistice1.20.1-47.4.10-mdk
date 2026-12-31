package net.satinmeat750112.armsandarmistice.claims;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class ClaimRenderer {
    private record Visible(net.minecraft.core.BlockPos pos,Territories.Kind kind,boolean draft,double distance){}
    private static Object snapshot;private static int cellX=Integer.MIN_VALUE,cellY,cellZ;private static java.util.List<Visible> visible=java.util.List.of();
    private static final java.util.Map<Territories.Kind,ItemStack> icons=new java.util.EnumMap<>(Territories.Kind.class);
    private static void refresh(Minecraft mc){int x=mc.player.getBlockX()>>3,y=mc.player.getBlockY()>>3,z=mc.player.getBlockZ()>>3;if(snapshot==ClaimNetwork.client&&x==cellX&&y==cellY&&z==cellZ)return;snapshot=ClaimNetwork.client;cellX=x;cellY=y;cellZ=z;var candidates=new java.util.ArrayList<Visible>();
        for(String group:java.util.List.of("Claims","Layouts"))for(var entry:ClaimNetwork.client.getList(group,10)){var tag=(net.minecraft.nbt.CompoundTag)entry;if(tag.getBoolean("Editing"))continue;var kind=Territories.Kind.valueOf(tag.getString("Kind"));for(long v:tag.getLongArray("Markers")){var pos=net.minecraft.core.BlockPos.of(v);double d=mc.player.distanceToSqr(pos.getX(),pos.getY(),pos.getZ());if(d<=4096)candidates.add(new Visible(pos,kind,group.equals("Layouts"),d));}}
        candidates.sort(java.util.Comparator.comparingDouble(Visible::distance));visible=java.util.List.copyOf(candidates.subList(0,Math.min(512,candidates.size())));
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e){var mc=Minecraft.getInstance();if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS||mc.player==null||mc.level==null||!BorderBlocks.held(mc.player)||!mc.level.dimension().location().toString().equals(ClaimNetwork.client.getString("Dimension")))return;refresh(mc);
        var camera=e.getCamera().getPosition();var pose=e.getPoseStack();var buffers=mc.renderBuffers().bufferSource();pose.pushPose();pose.translate(-camera.x,-camera.y,-camera.z);int count=0;
        for(var v:visible){var p=v.pos;float r=v.draft?1:v.kind==Territories.Kind.CAPITAL?1:.2F,g=v.draft?1:.7F,b=v.kind==Territories.Kind.CAPITAL?.2F:1;LevelRenderer.renderLineBox(pose,buffers.getBuffer(RenderType.lines()),p.getX(),p.getY(),p.getZ(),p.getX()+1,p.getY()+1,p.getZ()+1,r,g,b,.85F);if(count++<96)marker(mc,pose,buffers,p,v.kind);}
        pose.popPose();buffers.endBatch();
    }
    private static void marker(Minecraft mc,com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,net.minecraft.core.BlockPos pos,Territories.Kind kind){if(mc.player.distanceToSqr(pos.getX(),pos.getY(),pos.getZ())>65536)return;pose.pushPose();pose.translate(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5);pose.mulPose(mc.gameRenderer.getMainCamera().rotation());mc.getItemRenderer().renderStatic(icons.computeIfAbsent(kind,k->new ItemStack(BorderBlocks.TOOLS.get(k).get())),ItemDisplayContext.FIXED,15728880,OverlayTexture.NO_OVERLAY,pose,buffers,mc.level,0);pose.popPose();}
}
