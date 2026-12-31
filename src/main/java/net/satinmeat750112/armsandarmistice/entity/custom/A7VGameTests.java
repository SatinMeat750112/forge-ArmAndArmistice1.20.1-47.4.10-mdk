package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.item.Moditems;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class A7VGameTests {
 private static A7VEntity tank(GameTestHelper h){return (A7VEntity)ModEntities.A7V.get().create(h.getLevel());}
 private static net.minecraftforge.common.util.FakePlayer player(GameTestHelper h){return new net.minecraftforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"a7v_test"));}
 @GameTest(batch="a7v",template="ship_test_empty",timeoutTicks=20) public static void runningGearLoops(GameTestHelper h){
  var t=tank(h);var m=t.getTrackMotion();h.assertTrue(m.count(false)==37&&m.count(true)==37&&m.BONES.size()==134,"Both renamed belts and all 60 independently pivoted wheel/sprocket assemblies imported");
  for(var e:m.BONES.entrySet()){var b=e.getValue();if(b.link()){for(int sign:new int[]{-1,1})h.assertTrue(m.point(e.getKey(),b.center(),sign*m.length(b.right())).distanceTo(b.center())<1e-6,"Forward/reverse belt closes");}else h.assertTrue(m.point(e.getKey(),b.pivot(),.5).distanceTo(b.pivot())<1e-6,"Wheel rotates on its axle");}
  var before=PanzerIVHitboxes.boxes(t);t.advanceTracks(.1,0);var after=PanzerIVHitboxes.boxes(t);h.assertTrue(before.size()==1711&&before!=after,"All elements have animated hitboxes");
  h.assertTrue(PanzerIVHitboxes.boxes(t)==after,"Stopped pose is cached");t.discard();h.succeed();
 }
 @GameTest(batch="a7v",template="ship_test_empty",timeoutTicks=20) public static void gunLimitsAndCollision(GameTestHelper h){
  var t=tank(h);t.setYRot(0);t.setTurretYaw(80);h.assertTrue(t.getTurretRelativeYaw()==25,"Front cannon has bounded traverse");
  Vec3 d=t.getGunDirection(80,10);h.assertTrue(d.x<0&&d.y>0&&d.z>0,"Cannon aims up/left within front arc");
  for(var box:PanzerIVHitboxes.boxes(t))if(box.element().motion().equals("gun")){Vec3 expected=t.bodyVector(t.transformGunLocal("gun",box.element().center())).add(t.position());h.assertTrue(expected.distanceTo(box.center())<1e-6,"Gun elements follow barrel traverse");}
  t.setTurretYaw(-80);h.assertTrue(t.getTurretRelativeYaw()==-25,"Opposite limit works");t.discard();h.succeed();
 }
 @GameTest(batch="a7v",template="ship_test_empty",timeoutTicks=20) public static void directionalMachineGuns(GameTestHelper h){
  var t=tank(h);t.setNoAi(true);t.setNoGravity(true);t.setPos(0,200,0);t.setYRot(0);var p=player(h);p.startRiding(t,true);p.setYRot(90);p.setXRot(0);t.tick();
  t.getTankInventory().setItem(1,new ItemStack(Moditems.ROUND_792_MG.get(),8));t.fireMachineGun(p);h.assertTrue(t.getTankInventory().getItem(1).getCount()==6,"Looking left fires both left MGs only");
  t.fireMachineGun(p);h.assertTrue(t.getTankInventory().getItem(1).getCount()==6,"Repeated packets cannot bypass cooldown");
  var before=PanzerIVHitboxes.boxes(t);p.setYRot(180);t.tick();var after=PanzerIVHitboxes.boxes(t);h.assertTrue(before!=after,"MG aim invalidates cached gun boxes");t.fireMachineGun(p);h.assertTrue(t.getTankInventory().getItem(1).getCount()==4,"Rear MG pair has its own cooldown");
  for(int i=0;i<2;i++)h.assertTrue(t.machineGunDirection(i).z<-.99,"Rear pair points out the rear");
  p.stopRiding();t.fireMachineGun(p);h.assertTrue(t.getTankInventory().getItem(1).getCount()==4,"Unseated players cannot fire");t.discard();h.succeed();
 }
 @GameTest(batch="a7v",template="ship_test_empty",timeoutTicks=20) public static void noFuelMovement(GameTestHelper h){
  var t=tank(h);t.setNoGravity(true);t.setPos(0,200,0);Vec3 start=t.position();t.setDeltaMovement(.3,0,.3);t.travel(new Vec3(1,0,1));h.assertTrue(start.subtract(t.position()).horizontalDistance()<1e-6,"Empty tank cannot coast or drive");h.assertTrue(t.getMainGunAmmunition()==Moditems.SHELL_6_POUNDER.get(),"57 mm ammo item is available");t.discard();h.succeed();
 }

 @GameTest(batch="a7v",template="ship_test_empty",timeoutTicks=20) public static void authoredWheelAxesStayFixed(GameTestHelper h) throws Exception {
  var t=tank(h);var motion=t.getTrackMotion();int checked=0;
  try(var in=A7VGameTests.class.getResourceAsStream("/assets/arms_and_armistice/geo/a7v.geo.json");var reader=new java.io.InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8)){
   var bones=com.google.gson.JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
   for(var entry:bones){var bone=entry.getAsJsonObject();String name=bone.get("name").getAsString();var moving=motion.BONES.get(name);if(moving==null||moving.link())continue;
    if(bone.has("parent"))h.assertTrue(!motion.BONES.containsKey(bone.get("parent").getAsString()),"Wheel must not inherit another animated axle");
    for(var shape:bone.getAsJsonArray("cubes")){var cube=shape.getAsJsonObject();if(!cube.has("pivot"))continue;var p=cube.getAsJsonArray("pivot");Vec3 axle=new Vec3(-p.get(0).getAsDouble()/16,p.get(1).getAsDouble()/16,-p.get(2).getAsDouble()/16);
     for(int sign:new int[]{-1,1})h.assertTrue(motion.point(name,axle,sign*moving.radius()*Math.PI/2).distanceTo(axle)<1e-6,"Authored circular axle cannot orbit under forward/reverse rotation: "+name);checked++;
    }
   }
  }
  h.assertTrue(checked>500,"Validate actual wheel/spoke/tooth cube axes rather than only the generated group pivots");t.discard();h.succeed();
 }
}
