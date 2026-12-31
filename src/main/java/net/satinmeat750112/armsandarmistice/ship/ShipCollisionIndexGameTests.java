package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.minecraft.world.phys.*;
import net.minecraft.core.*;
import net.minecraft.world.level.block.Blocks;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class ShipCollisionIndexGameTests {
 @GameTest(template="ship_test_empty",timeoutTicks=40) public static void indexedCollisionsMatchFullScan(GameTestHelper h){
  var random=new Random(731);var boxes=new ArrayList<AABB>();
  for(int i=0;i<2000;i++){double x=random.nextDouble()*100-50,y=random.nextDouble()*20-10,z=random.nextDouble()*100-50;boxes.add(new AABB(x,y,z,x+1.5,y+1.5,z+1.5));}
  boxes.add(new AABB(-200,-200,-200,-199,200,200));var index=new ShipCollisionIndex(boxes);
  for(int i=0;i<1000;i++){double x=random.nextDouble()*120-60,y=random.nextDouble()*30-15,z=random.nextDouble()*120-60;var q=new AABB(x,y,z,x+2,y+2,z+2);h.assertTrue(index.intersects(q)==boxes.stream().anyMatch(q::intersects),"Index must match exact full scan");}
  h.assertTrue(index.intersects(new AABB(-201,0,0,-199.5,1,1)),"Large shape fallback stays collidable");
  h.assertTrue(index.intersects(new AABB(-300,-300,-300,300,300,300)),"Large query fallback stays collidable");h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=40) public static void cacheTracksTransformAndEdits(GameTestHelper h){
  var ship=ModEntities.BUILT_SHIP.get().create(h.getLevel());
  try{ship.initialize(UUID.randomUUID(),Direction.NORTH,List.of(new BuiltShipEntity.Part(new BlockPos(2,0,0),Blocks.STONE.defaultBlockState(),null)));
   var a=ship.worldCollisionBoxes();h.assertTrue(a==ship.worldCollisionBoxes(),"Unchanged transform reuses boxes");
   ship.setPos(10,10,10);var b=ship.worldCollisionBoxes();h.assertTrue(a!=b&&Math.abs(b.get(0).minX-a.get(0).minX-10)<.0001,"Translation invalidates cache");
   ship.setYRot(90);var c=ship.worldCollisionBoxes();h.assertTrue(c!=b,"Rotation invalidates cache");
   ship.replaceParts(List.of(new BuiltShipEntity.Part(BlockPos.ZERO,Blocks.STONE.defaultBlockState(),null)),null,null);
   h.assertTrue(ship.worldCollisionBoxes()!=c,"Geometry changes invalidate cache");
  }finally{ship.discard();}h.succeed();
 }
}
