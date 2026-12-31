package net.satinmeat750112.armsandarmistice.claims;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class BorderToolClient {
    private static Object markerSnapshot;private static Territories.Kind markerKind;private static long[] markers=new long[0];
    private static void cacheMarkers(Territories.Kind kind){if(markerSnapshot==ClaimNetwork.client&&markerKind==kind)return;markerSnapshot=ClaimNetwork.client;markerKind=kind;var list=new java.util.ArrayList<Long>();
        for(String group:java.util.List.of("Claims","Layouts"))for(var entry:ClaimNetwork.client.getList(group,10)){var tag=(net.minecraft.nbt.CompoundTag)entry;if(tag.getBoolean("Editing")||!kind.name().equals(tag.getString("Kind")))continue;for(long v:tag.getLongArray("Markers"))list.add(v);}markers=list.stream().mapToLong(Long::longValue).toArray();}
    private static boolean wasUse,wasAttack;private static int ticks;private static BlockPos target;
    @SubscribeEvent public static void input(InputEvent.InteractionKeyMappingTriggered e){var mc=Minecraft.getInstance();if(mc.player!=null&&mc.level!=null&&mc.player.getMainHandItem().getItem() instanceof BorderItem&&e.isAttack()){
            var hit=markerTarget(mc,BorderBlocks.heldKind(mc.player),6);
            if(hit!=null){e.setCanceled(true);e.setSwingHand(false);BorderToolNetwork.send("break_marker",hit);return;}
        }if(mc.player!=null&&mc.player.getMainHandItem().getItem() instanceof BorderEditItem){if(e.isUseItem()||e.isAttack()){e.setCanceled(true);e.setSwingHand(false);}}}
    private static double visibleRayLength(Minecraft mc,Vec3 eye,Vec3 direction){
        // Use all terrain the client has loaded, not Minecraft's ordinary interaction reach.
        double distance=60000000D;double span=(mc.options.renderDistance().get()+2)*16D;
        if(Math.abs(direction.x)>1e-9)distance=Math.min(distance,span/Math.abs(direction.x));
        if(Math.abs(direction.z)>1e-9)distance=Math.min(distance,span/Math.abs(direction.z));
        if(Math.abs(direction.y)>1e-9){double bound=direction.y>0?mc.level.getMaxBuildHeight()+1:mc.level.getMinBuildHeight()-1;double exit=(bound-eye.y)/direction.y;if(exit>0)distance=Math.min(distance,exit);}
        return distance;
    }
    private static BlockPos target(Minecraft mc,BorderEditItem item){
        var eye=mc.player.getEyePosition();var direction=mc.player.getLookAngle();
        if(item.eraser){
            return markerTarget(mc,BorderBlocks.offhandKind(mc.player),128000000D);
        }
        var hit=mc.level.clip(new ClipContext(eye,eye.add(direction.scale(visibleRayLength(mc,eye,direction))),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mc.player));
        return hit.getType()==HitResult.Type.BLOCK&&mc.level.hasChunkAt(hit.getBlockPos())?hit.getBlockPos():null;
    }
    private static BlockPos markerTarget(Minecraft mc,Territories.Kind kind,double reach){
        var eye=mc.player.getEyePosition();var direction=mc.player.getLookAngle();
            if(kind==null)return null;
            if(!mc.level.dimension().location().toString().equals(ClaimNetwork.client.getString("Dimension")))return null;
            // Saved border markers can be selected at any distance, including outside chunk render range.
            cacheMarkers(kind);var end=eye.add(direction.scale(reach));double nearest=reach*reach;BlockPos chosen=null;
            for(long v:markers){double dx=BlockPos.getX(v)+.5-eye.x,dy=BlockPos.getY(v)+.5-eye.y,dz=BlockPos.getZ(v)+.5-eye.z;double along=dx*direction.x+dy*direction.y+dz*direction.z;
                if(along<-.9||dx*dx+dy*dy+dz*dz-along*along>1)continue;
                var pos=BlockPos.of(v);var hit=new AABB(pos).clip(eye,end);if(hit.isPresent()){double distance=eye.distanceToSqr(hit.get());if(distance<nearest){nearest=distance;chosen=pos;}}
            }return chosen;
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();ticks++;
        if(mc.player==null||mc.level==null||mc.screen!=null||!(mc.player.getMainHandItem().getItem() instanceof BorderEditItem item)){
            if(wasUse&&mc.player!=null&&mc.getConnection()!=null)BorderToolNetwork.send("end",BlockPos.ZERO);wasUse=wasAttack=false;target=null;return;
        }
        boolean use=mc.options.keyUse.isDown(),attack=mc.options.keyAttack.isDown();
        target=target(mc,item);
        if(attack&&!wasAttack)BorderToolNetwork.send("cancel",BlockPos.ZERO);
        if(use&&!wasUse&&mc.player.isShiftKeyDown()&&!item.eraser)BorderToolNetwork.send("mode",BlockPos.ZERO);
        else if(use&&!mc.player.isShiftKeyDown()){
            boolean line=mc.player.getMainHandItem().hasTag()&&mc.player.getMainHandItem().getTag().getBoolean("BorderLineMode");
            if(target!=null&&(!wasUse||(!line||item.eraser)&&ticks%4==0))BorderToolNetwork.send("use",target);
        }
        if(!use&&wasUse)BorderToolNetwork.send("end",BlockPos.ZERO);
        wasUse=use;wasAttack=attack;
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        var mc=Minecraft.getInstance();if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS||mc.player==null||mc.level==null||!(mc.player.getMainHandItem().getItem() instanceof BorderEditItem item))return;
        BlockPos preview=null;if(target!=null)try{preview=item.eraser?target:Territories.surface(mc.level,target.getX(),target.getZ());}catch(IllegalArgumentException ignored){}
        var pose=e.getPoseStack();var camera=e.getCamera().getPosition();var buffers=mc.renderBuffers().bufferSource();pose.pushPose();pose.translate(-camera.x,-camera.y,-camera.z);
        if(preview!=null){var p=preview;LevelRenderer.renderLineBox(pose,buffers.getBuffer(RenderType.lines()),new AABB(p).inflate(.01),item.eraser?1:.2F,item.eraser?.2F:1,.2F,1);}
        var stack=mc.player.getMainHandItem();if(stack.hasTag()&&stack.getTag().contains("BorderLineStart")&&mc.level.dimension().location().toString().equals(stack.getTag().getString("BorderLineDimension"))){var start=BlockPos.of(stack.getTag().getLong("BorderLineStart"));LevelRenderer.renderLineBox(pose,buffers.getBuffer(RenderType.lines()),new AABB(start).inflate(.03),.2F,.7F,1,1);}
        pose.popPose();buffers.endBatch(RenderType.lines());
    }
}
