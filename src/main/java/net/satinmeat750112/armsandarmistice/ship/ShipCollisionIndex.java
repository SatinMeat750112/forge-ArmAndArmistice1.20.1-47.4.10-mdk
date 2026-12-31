package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;
import net.minecraft.world.phys.AABB;
/** Exact AABB tests after a coarse lookup. Large custom shapes use a bounded fallback. */
final class ShipCollisionIndex {
 private record Cell(int x,int y,int z){}
 private final Map<Cell,List<AABB>> cells=new HashMap<>();
 private final List<AABB> large=new ArrayList<>(),all;
 ShipCollisionIndex(List<AABB> boxes){all=List.copyOf(boxes);for(AABB b:all){
  int ax=cell(b.minX),ay=cell(b.minY),az=cell(b.minZ),bx=cell(b.maxX),by=cell(b.maxY),bz=cell(b.maxZ);
  if(volume(ax,ay,az,bx,by,bz)>4096){large.add(b);continue;}
  for(int x=ax;x<=bx;x++)for(int y=ay;y<=by;y++)for(int z=az;z<=bz;z++)cells.computeIfAbsent(new Cell(x,y,z),k->new ArrayList<>()).add(b);
 }}
 private static int cell(double v){return (int)Math.floor(v/4);}
 private static long volume(int ax,int ay,int az,int bx,int by,int bz){return (long)(bx-ax+1)*(by-ay+1)*(bz-az+1);}
 boolean intersects(AABB query){
  int ax=cell(query.minX),ay=cell(query.minY),az=cell(query.minZ),bx=cell(query.maxX),by=cell(query.maxY),bz=cell(query.maxZ);
  if(volume(ax,ay,az,bx,by,bz)>4096)return all.stream().anyMatch(query::intersects);
  for(AABB b:large)if(b.intersects(query))return true;
  for(int x=ax;x<=bx;x++)for(int y=ay;y<=by;y++)for(int z=az;z<=bz;z++){
   var bucket=cells.get(new Cell(x,y,z));if(bucket!=null)for(AABB b:bucket)if(b.intersects(query))return true;
  }return false;
 }
}
