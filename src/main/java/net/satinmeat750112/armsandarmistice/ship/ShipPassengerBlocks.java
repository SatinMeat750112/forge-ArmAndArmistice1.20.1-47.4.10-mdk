package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;import net.minecraft.core.BlockPos;import net.minecraft.tags.BlockTags;import net.minecraft.world.entity.Entity;import net.minecraft.world.phys.*;
public final class ShipPassengerBlocks {
 private record Cached(List<BuiltShipEntity.Part> source,List<BlockPos> ladders){}
 private static final Map<BuiltShipEntity,Cached> CACHE=Collections.synchronizedMap(new WeakHashMap<>());
 public static boolean climbing(BuiltShipEntity ship,Entity e){if(e.isPassenger()||e.isSpectator())return false;var c=CACHE.get(ship);if(c==null||c.source()!=ship.parts()){c=new Cached(ship.parts(),ship.parts().stream().filter(p->p.state().is(BlockTags.CLIMBABLE)).map(BuiltShipEntity.Part::offset).toList());CACHE.put(ship,c);}
  var at=ship.worldToLocal(e.position());double r=e.getBbWidth()/2+.08;for(var p:c.ladders())if(Math.abs(at.x-p.getX())<.5+r&&Math.abs(at.z-p.getZ())<.5+r&&at.y+e.getBbHeight()>p.getY()&&at.y<p.getY()+1)return true;return false;
 }
 public static boolean climbing(Entity e){for(var ship:BuiltShipEntity.nearby(e.level(),e.getBoundingBox().inflate(.2)))if(climbing(ship,e))return true;return false;}
}
