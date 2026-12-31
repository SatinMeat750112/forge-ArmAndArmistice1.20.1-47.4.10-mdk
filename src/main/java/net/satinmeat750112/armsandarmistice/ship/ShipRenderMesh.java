package net.satinmeat750112.armsandarmistice.ship;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraftforge.client.model.data.ModelData;
import java.util.*;

/** Ship-local static vertices. Animation stays in the ordinary renderer. No GPU resources retained. */
final class ShipRenderMesh {
 private record Batch(RenderType type,int[] vertices) {}
 // BufferBuilder uses native allocations: reuse a bounded scratch pool across rebuilds.
 private static final List<BufferBuilder> scratch=new ArrayList<>();
 private final List<Batch> batches;
 private ShipRenderMesh(List<Batch> batches){this.batches=batches;}
 static boolean eligible(BuiltShipEntity.Part p){return p.state().getRenderShape()==RenderShape.MODEL
  && !(p.state().getBlock() instanceof ShipPartBlock)
  && !(p.state().getBlock() instanceof WallHatch) && !(p.state().getBlock() instanceof FloorHatch);}
 static ShipRenderMesh build(List<BuiltShipEntity.Part> parts,Map<BlockPos,ModelData> data){
  Map<RenderType,BufferBuilder> builders=new LinkedHashMap<>();
  MultiBufferSource target=type->builders.computeIfAbsent(type,t->{
   if(!t.format().equals(DefaultVertexFormat.NEW_ENTITY))throw new IllegalArgumentException("Unsupported ship vertex format");
   int index=builders.size();if(index==scratch.size())scratch.add(new BufferBuilder(4096));
   BufferBuilder b=scratch.get(index);b.begin(t.mode(),t.format());return b;
  });
  PoseStack pose=new PoseStack();
  for(var p:parts)if(eligible(p)){
   pose.pushPose();pose.translate(p.offset().getX()-.5,p.offset().getY(),p.offset().getZ()-.5);
   Minecraft.getInstance().getBlockRenderer().renderSingleBlock(p.state(),pose,target,0,OverlayTexture.NO_OVERLAY,data.get(p.offset()),null);pose.popPose();
  }
  List<Batch> result=new ArrayList<>();
  for(var e:builders.entrySet()){
   var rendered=e.getValue().end();try{
    var bytes=rendered.vertexBuffer().order(java.nio.ByteOrder.nativeOrder());int[] words=new int[bytes.remaining()/4];bytes.asIntBuffer().get(words);result.add(new Batch(e.getKey(),words));
   }finally{rendered.release();}
  }
  return new ShipRenderMesh(List.copyOf(result));
 }
 void draw(PoseStack pose,MultiBufferSource buffers,int light){
  var matrix=pose.last().pose();var normal=pose.last().normal();
  for(var batch:batches){var out=buffers.getBuffer(batch.type);int[] v=batch.vertices;
   // NEW_ENTITY: xyz, rgba, uv, overlay, light, normal/padding (36 bytes).
   for(int i=0;i<v.length;i+=9){int color=v[i+3],n=v[i+8],baked=v[i+7];
    int combined=Math.max(light&65535,baked&65535)|(Math.max(light>>>16,baked>>>16)<<16);
    float x=Float.intBitsToFloat(v[i]),y=Float.intBitsToFloat(v[i+1]),z=Float.intBitsToFloat(v[i+2]);
    float nx=(byte)n/127F,ny=(byte)(n>>>8)/127F,nz=(byte)(n>>>16)/127F;
    out.vertex(matrix.m00()*x+matrix.m10()*y+matrix.m20()*z+matrix.m30(),
     matrix.m01()*x+matrix.m11()*y+matrix.m21()*z+matrix.m31(),
     matrix.m02()*x+matrix.m12()*y+matrix.m22()*z+matrix.m32(),
     (color&255)/255F,((color>>>8)&255)/255F,((color>>>16)&255)/255F,((color>>>24)&255)/255F,
     Float.intBitsToFloat(v[i+4]),Float.intBitsToFloat(v[i+5]),v[i+6],combined,
     normal.m00()*nx+normal.m10()*ny+normal.m20()*nz,
     normal.m01()*nx+normal.m11()*ny+normal.m21()*nz,
     normal.m02()*nx+normal.m12()*ny+normal.m22()*nz);
   }
  }
 }
}
