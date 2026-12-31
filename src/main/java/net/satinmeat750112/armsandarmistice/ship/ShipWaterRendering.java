package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;import net.minecraft.client.Minecraft;import net.minecraft.core.*;import net.minecraft.world.phys.*;import net.minecraftforge.api.distmarker.Dist;import net.minecraftforge.fml.common.Mod;import net.minecraftforge.event.TickEvent;import net.minecraftforge.eventbus.api.SubscribeEvent;
/** Immutable snapshots for chunk-worker fluid tessellation. Never edits ocean blocks. */
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class ShipWaterRendering {
 private static final double[] SAMPLES={.001,.5,.999};
 private record Mask(Vec3 pos,float yaw,float pitch,float roll,Vec3 pivot,BitSet cells,AABB bounds,Object identity){boolean dry(BlockPos block){
 // Test the fluid cell's faces as well as its center: ocean quads cross rotated hulls.
 for(double x:SAMPLES)for(double y:SAMPLES)for(double z:SAMPLES){Vec3 v=new Vec3(block.getX()+x,block.getY()+y,block.getZ()+z).subtract(pos).yRot((float)Math.toRadians(yaw)).subtract(pivot).xRot((float)Math.toRadians(pitch)).zRot((float)Math.toRadians(roll)).add(pivot);int i=ShipDrySpace.index(BlockPos.containing(v.x+.5,v.y,v.z+.5));if(i>=0&&cells.get(i))return true;}return false;}}
 private static volatile Map<Long,List<Mask>> sections=Map.of();private static final Map<UUID,Mask> previous=new HashMap<>();private static final LinkedHashSet<Long> dirty=new LinkedHashSet<>();private static Object level;
 public static boolean hidden(BlockPos pos){var masks=sections.get(SectionPos.asLong(pos));if(masks!=null)for(var m:masks)if(m.dry(pos))return true;return false;}
 private static void visit(AABB box,java.util.function.LongConsumer action){for(int x=SectionPos.blockToSectionCoord((int)Math.floor(box.minX)-1);x<=SectionPos.blockToSectionCoord((int)Math.ceil(box.maxX)+1);x++)for(int y=SectionPos.blockToSectionCoord((int)Math.floor(box.minY)-1);y<=SectionPos.blockToSectionCoord((int)Math.ceil(box.maxY)+1);y++)for(int z=SectionPos.blockToSectionCoord((int)Math.floor(box.minZ)-1);z<=SectionPos.blockToSectionCoord((int)Math.ceil(box.maxZ)+1);z++)action.accept(SectionPos.asLong(x,y,z));}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();if(level!=mc.level){level=mc.level;sections=Map.of();previous.clear();dirty.clear();}if(mc.level==null||mc.player==null)return;
 if(mc.player.tickCount%4==0){var next=new HashMap<UUID,Mask>();var index=new HashMap<Long,List<Mask>>();double radius=mc.options.getEffectiveRenderDistance()*16+32;
 for(var ship:BuiltShipEntity.nearby(mc.level,mc.player.getBoundingBox().inflate(radius))){if(ship.wreck())continue;var old=previous.get(ship.getUUID());boolean changed=old==null||old.identity!=ship.dryIdentity()||old.pos.distanceToSqr(ship.position())>.015625||Math.abs(old.yaw-ship.getYRot())>.25||Math.abs(old.pitch-ship.sinkPitch())>.25||Math.abs(old.roll-ship.sinkRoll())>.25;Mask mask=old;
 if(changed){if(old!=null)visit(old.bounds,dirty::add);var cells=ship.drySnapshot();mask=cells.isEmpty()?null:new Mask(ship.position(),ship.getYRot(),ship.sinkPitch(),ship.sinkRoll(),ship.tiltPivot(),cells,ship.getBoundingBox(),ship.dryIdentity());if(mask!=null)visit(mask.bounds,dirty::add);}
 if(mask!=null){next.put(ship.getUUID(),mask);Mask m=mask;visit(mask.bounds,k->index.computeIfAbsent(k,key->new ArrayList<>()).add(m));}}
 for(var entry:previous.entrySet())if(!next.containsKey(entry.getKey()))visit(entry.getValue().bounds,dirty::add);previous.clear();previous.putAll(next);var published=new HashMap<Long,List<Mask>>();index.forEach((k,v)->published.put(k,List.copyOf(v)));sections=Map.copyOf(published);
 }
 // Coalesce movement edits and bound chunk rebuild requests per client tick.
 var it=dirty.iterator();for(int budget=0;budget<8&&it.hasNext();budget++){long key=it.next();it.remove();int x=SectionPos.x(key),y=SectionPos.y(key),z=SectionPos.z(key);if(mc.level.hasChunk(x,z))mc.levelRenderer.setSectionDirty(x,y,z);}
 }
}
