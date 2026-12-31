package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.nbt.CompoundTag;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.item.Moditems;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class Gaz64GameTests {
 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void fourSeatsRotateWithChassis(GameTestHelper h){
  var car=ModEntities.GAZ64.get().create(h.getLevel());car.setPos(0,100,0);car.setYRot(90);h.getLevel().addFreshEntity(car);
  var riders=new java.util.ArrayList<net.minecraft.world.entity.npc.Villager>();
  for(int i=0;i<5;i++){var rider=EntityType.VILLAGER.create(h.getLevel());h.getLevel().addFreshEntity(rider);riders.add(rider);h.assertTrue(rider.startRiding(car)==(i<4),"Only four riders fit");}
  var first=riders.get(0);double[] seat=car.seatPositions()[0];var expected=new net.minecraft.world.phys.Vec3(seat[0]/16,seat[1]/16,-seat[2]/16).yRot((float)-Math.PI/2).add(car.position());
  car.positionRider(first,(e,x,y,z)->h.assertTrue(Math.abs(x-expected.x)<1e-6&&Math.abs(z-expected.z)<1e-6,"Driver anchor rotates with chassis"));
  h.assertTrue(car.vehicleItem()==Moditems.GAZ64.get(),"Pickup uses GAZ-64 item");
  for(var rider:riders)rider.discard();car.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void gasolineAndStoragePersist(GameTestHelper h) throws Exception{
  var car=ModEntities.GAZ64.get().create(h.getLevel());car.getStorage().setItem(0,Moditems.Gas_Jerry_Can.get().getDefaultInstance());
  var fuel=KubelwagenEntity.class.getDeclaredMethod("processFuel",double.class);fuel.setAccessible(true);fuel.invoke(car,0D);
  h.assertTrue(car.getFuelPercent()==1&&car.getStorage().getItem(0).getDamageValue()==1,"Gasoline refuels in portions");
  CompoundTag tag=new CompoundTag();car.addAdditionalSaveData(tag);tag.putBoolean("CanopyVisible",false);
  var loaded=ModEntities.GAZ64.get().create(h.getLevel());loaded.readAdditionalSaveData(tag);
  h.assertTrue(loaded.getFuelPercent()==1&&!loaded.canopyVisible()&&loaded.getStorage().getItem(0).getDamageValue()==1,"Fuel, canopy, and inventory survive saving");
  h.assertTrue(!loaded.hasSpare(),"GAZ does not receive another vehicle's spare tire");
  for(var part:KubelwagenHitboxes.Part.values()){var b=loaded.componentBox(part);h.assertTrue(b.getXsize()>0&&b.getYsize()>0&&b.getZsize()>0,"Component bounds are valid: "+part);}
  car.discard();loaded.discard();h.succeed();
 }
}
