package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.item.Moditems;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class MarkVGameTests {
 private static MarkVEntity tank(GameTestHelper h){return (MarkVEntity)ModEntities.MARK_V.get().create(h.getLevel());}
 private static net.minecraftforge.common.util.FakePlayer player(GameTestHelper h){return new net.minecraftforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"mark_v_test"));}
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void crewAndAmmo(GameTestHelper h){
  var t=tank(h);var driver=player(h);var rear=player(h);driver.startRiding(t,true);rear.startRiding(t,true);
  h.assertTrue(t.isDriver(driver)&&t.canOperateMainGun(driver)&&!t.canOperateMainGun(rear)&&!t.isDriver(rear)&&t.canOperateMachineGun(rear),"Rear crew can only control MG, not drive or fire cannons");
  t.getTankInventory().setItem(1,new ItemStack(Moditems.SHELL_6_POUNDER.get(),3));t.setYRot(0);t.setTurretYaw(0);
  h.assertTrue(t.consumeMainGunAmmunition(driver)&&t.getTankInventory().getItem(1).getCount()==1,"Forward pair consumes two shells");
  t.setTurretYaw(30);h.assertTrue(t.consumeMainGunAmmunition(driver)&&t.getTankInventory().getItem(1).isEmpty(),"Side cannon consumes one shell");
  h.assertTrue(!t.consumeMainGunAmmunition(driver),"Empty tank cannot fire");driver.stopRiding();rear.stopRiding();t.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void mountArcsAndDirections(GameTestHelper h){
  var t=tank(h);t.setYRot(0);t.setTurretYaw(-200);h.assertTrue(t.getTurretRelativeYaw()==85 && t.mountYaw(1)==38,"Traverse clamps wrapped angles");
  t.setTurretYaw(0);h.assertTrue(t.mountDirection(0).dot(t.mountDirection(1))>.9999&&Math.abs(t.mountMuzzle(0).x-t.mountMuzzle(1).x)>3,"Forward guns are parallel at distinct physical muzzles");
  h.assertTrue(MarkVEntity.cannonMask(0)==3&&MarkVEntity.cannonMask(-6)==1&&MarkVEntity.cannonMask(6)==2,"Forward and side firing masks");
  h.assertTrue(t.mountDirection(5).z<-.99,"Rear gun faces backwards");t.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void fuelAndAimAssist(GameTestHelper h){
  var t=tank(h);t.setNoGravity(true);t.setPos(0,200,0);t.setOnGround(true);t.setYRot(0);t.setTurretYaw(100);
  CompoundTag tag=new CompoundTag();t.addAdditionalSaveData(tag);tag.putBoolean("EngineRunning",true);tag.putInt("FuelLevel",0);t.readAdditionalSaveData(tag);
  t.assistHullAim(140);h.assertTrue(t.getYRot()==0,"Empty fuel blocks automatic pivot");t.setDeltaMovement(.2,0,.2);Vec3 p=t.position();t.travel(new Vec3(1,0,1));h.assertTrue(t.position().subtract(p).horizontalDistance()<1e-7,"Empty fuel prevents residual movement");
  tag.putInt("FuelLevel",50);t.readAdditionalSaveData(tag);t.setOnGround(true);t.setTurretYaw(100);t.assistHullAim(140);h.assertTrue(t.getYRot()>0&&t.getYRot()<=.351,"Fuel enables bounded automatic hull turn");
  t.setYRot(0);t.setTurretYaw(30);t.assistHullAim(140);h.assertTrue(t.getYRot()==0,"Hull does not turn before gun reaches its stop");t.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void tracksAndElementHitboxes(GameTestHelper h){
  var t=tank(h);var m=t.getTrackMotion();h.assertTrue(m.BONES.size()==138,"All 138 authored links imported");
  for(var entry:m.BONES.entrySet()){var b=entry.getValue();h.assertTrue(m.point(entry.getKey(),b.center(),m.length(b.right())).distanceTo(b.center())<1e-7,"Full track loop closes");h.assertTrue(m.point(entry.getKey(),b.center(),-m.length(b.right())).distanceTo(b.center())<1e-7,"Reverse loop closes");}
  var before=PanzerIVHitboxes.boxes(t);t.advanceTracks(.1,0);var after=PanzerIVHitboxes.boxes(t);h.assertTrue(before!=after&&before.size()==1350,"Every element has a moving hitbox");
  t.setTurretYaw(35);var aimed=PanzerIVHitboxes.boxes(t);
  for(var box:aimed)if(box.element().motion().contains("gun")){var expected=t.position().add(t.bodyVector(t.transformGunLocal(box.element().motion(),box.element().center())));h.assertTrue(box.center().distanceTo(expected)<1e-6,"Each gun uses its own pivot and rotation");}
  h.assertTrue(PanzerIVHitboxes.boxes(t)==aimed,"Stationary hitboxes use cached result");t.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void rearMachineGunPermissions(GameTestHelper h){
  var t=tank(h);var driver=player(h);var rear=player(h);driver.startRiding(t,true);rear.startRiding(t,true);t.setYRot(0);driver.setYRot(0);rear.setYRot(180);t.setTurretYaw(0);
  t.getTankInventory().setItem(1,new ItemStack(Moditems.ROUND_303.get(),5));t.fireMachineGun(driver);h.assertTrue(t.getTankInventory().getItem(1).getCount()==4,"Driver fires front MG only when looking forward");
  t.fireMachineGun(rear);h.assertTrue(t.getTankInventory().getItem(1).getCount()==3,"Rear crew has independent MG and cooldown");
  t.fireMachineGun(rear);h.assertTrue(t.getTankInventory().getItem(1).getCount()==3,"Duplicate requests cannot bypass cooldown");
  var outsider=player(h);t.fireMachineGun(outsider);h.assertTrue(t.getTankInventory().getItem(1).getCount()==3,"Unseated player cannot fire MG");
  driver.stopRiding();rear.stopRiding();t.discard();h.succeed();
 }

 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void markInternalEffects(GameTestHelper h){
  var t=tank(h);
  t.setYRot(35);
  t.setTurretYaw(160);
  h.assertTrue(Math.abs(t.mountYaw(1)-38)<.01,"Traverse stop");
  var refs=PanzerIVHitboxes.internalBoxes(t);
  h.assertTrue(refs.size()==5,"Internal references");
  CompoundTag tag=new CompoundTag();
  t.addAdditionalSaveData(tag);
  tag.putInt("FuelLevel",80);
  t.readAdditionalSaveData(tag);
  for(var b:refs){
   if(b.element().name().equals("ammo_storage"))continue;
   float hp=t.getComponentHealth(M4ShermanEntity.HitboxPart.ENGINE);
   int fuel=t.getFuelPercent();
   t.damageInternals(b.center(),new Vec3(0,0,1),10);
   switch(b.element().name()){
    case "engine" -> h.assertTrue(t.getComponentHealth(M4ShermanEntity.HitboxPart.ENGINE)<hp,"Engine damage");
    case "fuel_tank" -> h.assertTrue(t.getFuelPercent()==fuel-5,"Fuel loss");
   }
  }
  t.discard();h.succeed();
 }

 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void independentNozzleElevation(GameTestHelper h) {
  var t=tank(h);
  t.setYRot(0);
  for(int i=0;i<2;i++){
   t.setTurretYaw(i==0?-40:40);
   h.assertTrue(t.mountYaw(1-i)==0,"Opposite housing stops straight ahead");
   h.assertTrue(t.mountYaw(i)==(i==0?-38:38),"Outward housing stop");
   Vec3 tip=new Vec3(i==0?2.012291875:-2.012291875,1.6532897027550626,60.53/16);
   Vec3 level=t.transformMount(i,tip);
   Vec3 raised=t.transformNozzle(i,tip,90), lowered=t.transformNozzle(i,tip,-90);
   h.assertTrue(Math.abs(level.y-tip.y)<1e-6,"Housing stays level");
   h.assertTrue(raised.y>level.y && lowered.y<level.y,"Separate elevation on both sides");
   h.assertTrue(raised.distanceTo(t.transformNozzle(i,tip,12))<1e-6 &&
     lowered.distanceTo(t.transformNozzle(i,tip,-6))<1e-6,"Elevation stops");
   String child=MarkVEntity.NOZZLES[i];
   h.assertTrue(PanzerIVHitboxes.boxes(t).stream().filter(b->b.element().motion().equals(child)).count()==6,"Nozzle elements follow their own bone");
  }
  t.discard();h.succeed();
 }

 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void spawnAlignedWithChassis(GameTestHelper h) {
  for (float yaw : new float[]{-179,-90,-37,0,45,90,179}) {
   var t=tank(h);
   t.moveTo(0,100,0,yaw,0);
   h.assertTrue(t.mountYaw(0)==0 && t.mountYaw(1)==0,"Both housings spawn straight at "+yaw);
   for (int i=0;i<2;i++) {
    int side=i==0?1:-1;
    String bone=i==0?"gun_nozzle_left":"gun_nozle_right";
    t.setTurretYaw(yaw-side*38);
    var boxes=PanzerIVHitboxes.boxes(t).stream().filter(b->b.element().motion().equals(bone)).toList();
    h.assertTrue(boxes.size()==6,"Both visible nozzle groups mapped");
    for(var b:boxes){
     Vec3 local=b.center().subtract(t.position()).yRot((float)Math.toRadians(yaw));
     h.assertTrue(side*local.x>side*b.element().center().x,"Visible nozzle swings outward");
    }
   }
   t.discard();
  }
  h.succeed();
 }

 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void wwEnclosedCrew(GameTestHelper h){
  var tag=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("arms_and_armistice","ww1_tanks"));
  for(var type:java.util.List.of(ModEntities.MARK_V.get(),ModEntities.A7V.get())){
   var t=type.create(h.getLevel());
   h.assertTrue(t.getType().is(tag),"Missing WW optics tag");
   // Forge FakePlayer is always invulnerable. Exercise the real event bus
   // and record accepted attacks without relying on FakePlayer health.
   var driver=new net.minecraftforge.common.util.FakePlayer(h.getLevel(),
       new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ww_crew")){
    int accepted;
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource src,float amount){
     var event=new net.minecraftforge.event.entity.living.LivingAttackEvent(this,src,amount);
     if(net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event))return false;
     accepted++;
     return true;
    }
   };

   driver.startRiding(t,true);
   h.assertTrue(t.isEnclosedCrew(driver),"Enclosed on boarding");
   t.toggleCommanderHatch(driver);
   h.assertTrue(t.isEnclosedCrew(driver),"Hatch cannot expose crew");
   t.switchCrewPosition(driver);
   h.assertTrue(t.isEnclosedCrew(driver),"Enclosed in sight view");
   var rear=player(h);
   if(t instanceof MarkVEntity){
    rear.startRiding(t,true);
    h.assertTrue(t.isEnclosedCrew(rear),"Protected rear station");
    rear.stopRiding();
   }
   var source=t.damageSources().generic();

   driver.hurt(source,2);
   h.assertTrue(driver.accepted==0,"Direct damage bypassed hull");
   Vec3 center=driver.getBoundingBox().getCenter();
   net.satinmeat750112.armsandarmistice.event.TankGunnerEvents.afterPenetration(t,center.add(0,4,-2),new Vec3(0,0,1),2,source);
   h.assertTrue(driver.accepted==0,"Missed crew damaged");
   net.satinmeat750112.armsandarmistice.event.TankGunnerEvents.afterPenetration(t,center.add(0,0,-2),new Vec3(0,0,1),2,source);
   h.assertTrue(driver.accepted==1,"Confirmed crew hit did not damage rider");
   driver.stopRiding();
   h.assertTrue(!t.isEnclosedCrew(driver) && driver.hurt(source,2),"Protection after exit");
   t.discard();
  }
  h.succeed();
 }

 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void markedRacksOnly(GameTestHelper h){
  var other=ModEntities.TIGER_II.get().create(h.getLevel());
  h.assertTrue(PanzerIVHitboxes.internalBoxes(other).isEmpty(),"No inferred Tiger II rack");
  other.damageInternals(other.position(),new Vec3(0,0,1),100);
  h.assertTrue(other.isAlive(),"Unmarked tank survives internal check");
  other.discard();
  int tested=0;
  for(int i=0;i<5;i++){
   var t=tank(h);
   t.setPos(0,250,0);t.setYRot(35);
   var b=PanzerIVHitboxes.internalBoxes(t).get(i);
   if(b.element().name().equals("ammo_storage")){
    t.damageInternals(b.center(),new Vec3(0,0,1),1);
    h.assertTrue(!t.isAlive(),"A marked rack hit destroys the vehicle");
    tested++;
   }
   t.discard();
  }
  h.assertTrue(tested==2,"Both marked racks tested");
  h.succeed();
 }

 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void repairHullProtection(GameTestHelper h){
  var t=tank(h);
  var p=player(h);
  p.startRiding(t,true);
  var hull=M4ShermanEntity.HitboxPart.HULL;
  t.damageComponent(hull,100);
  h.assertTrue(t.isAlive()&&!net.satinmeat750112.armsandarmistice.event.TankGunnerEvents.protectedRider(p),"Broken hull exposes crew");
  t.repairSegment(3);
  h.assertTrue(net.satinmeat750112.armsandarmistice.event.TankGunnerEvents.protectedRider(p),"Repair restores protection");
  p.stopRiding();t.discard();h.succeed();
 }
}
