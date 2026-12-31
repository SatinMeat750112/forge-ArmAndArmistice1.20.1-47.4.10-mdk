package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;
import net.minecraft.core.*;
/** Face-connected components are found once per edit, never per movement tick. */
public final class ShipStructure {
 public static List<List<BuiltShipEntity.Part>> groups(List<BuiltShipEntity.Part> parts){Map<BlockPos,BuiltShipEntity.Part> remaining=new HashMap<>();for(var p:parts)remaining.put(p.offset(),p);List<List<BuiltShipEntity.Part>> out=new ArrayList<>();ArrayDeque<BlockPos> queue=new ArrayDeque<>();while(!remaining.isEmpty()){queue.add(remaining.keySet().iterator().next());List<BuiltShipEntity.Part> group=new ArrayList<>();while(!queue.isEmpty()){var p=remaining.remove(queue.removeFirst());if(p==null)continue;group.add(p);for(Direction d:Direction.values())if(remaining.containsKey(p.offset().relative(d)))queue.add(p.offset().relative(d));}out.add(group);}return out;}
}
