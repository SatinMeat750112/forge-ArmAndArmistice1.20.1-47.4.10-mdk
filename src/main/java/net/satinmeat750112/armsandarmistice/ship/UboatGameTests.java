package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.*;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.Blocks.ModBlocks;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class UboatGameTests {
 private static BuiltShipEntity ship(GameTestHelper h,List<BuiltShipEntity.Part> parts){var s=ModEntities.BUILT_SHIP.get().create(h.getLevel());s.setPos(h.absoluteVec(new Vec3(2.5,3,2.5)));s.initialize(FakePlayerFactory.getMinecraft(h.getLevel()).getUUID(),Direction.NORTH,parts);s.setUboat(true);return s;}
 private static ArrayList<BuiltShipEntity.Part> hull(){var parts=new ArrayList<BuiltShipEntity.Part>();for(int x=0;x<=6;x++)for(int y=0;y<=4;y++)for(int z=0;z<=4;z++)if(x==0||x==3||x==6||y==0||y==4||z==0||z==4)parts.add(new BuiltShipEntity.Part(new BlockPos(x,y,z),Blocks.IRON_BLOCK.defaultBlockState(),null));return parts;}
 private static ShipBuoyancy buoyancy(BuiltShipEntity s)throws Exception{var f=BuiltShipEntity.class.getDeclaredField("buoyancy");f.setAccessible(true);return (ShipBuoyancy)f.get(s);}
 private static float water(ShipBuoyancy b,BlockPos p){var tag=new CompoundTag();b.save(tag);for(var entry:tag.getList("CompartmentWater",Tag.TAG_COMPOUND)){var row=(CompoundTag)entry;if(row.getLong("P")==p.asLong())return row.getFloat("W");}return -1;}
 private static void ocean(GameTestHelper h,BuiltShipEntity s){for(int x=-1;x<=7;x++)for(int y=0;y<=5;y++)for(int z=-1;z<=5;z++)h.getLevel().setBlock(s.blockPosition().offset(x,y,z),Blocks.WATER.defaultBlockState(),2);}
 private static void steps(ShipBuoyancy b,int n){for(int i=0;i<n;i++)b.step();}
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void requirementsAndPersistence(GameTestHelper h){
  h.assertTrue(ShipAssembly.hasRequirements(159,false)&&!ShipAssembly.hasRequirements(159,true),"Regular boats need fuel storage; U-boats also need ballast and hatches");
  h.assertTrue(ShipAssembly.hasRequirements(255,true)&&ShipAssembly.hasRequirements(255,false),"Extra equipment does not disable regular boats");
  var tank=ShipConstruction.BALLAST.get().defaultBlockState();h.assertTrue(ShipConstruction.allowed(tank)&&ShipAssembly.checks(List.of(tank))==32,"Imported ballast is recognized as ship equipment");
  var s=ship(h,List.of(new BuiltShipEntity.Part(BlockPos.ZERO,tank,null)));var tag=new CompoundTag();s.addAdditionalSaveData(tag);var copy=ship(h,List.of(new BuiltShipEntity.Part(BlockPos.ZERO,tank,null)));copy.readAdditionalSaveData(tag);h.assertTrue(copy.isUboat(),"U-boat mode survives save/load");tag.getCompound("Ship").remove("Uboat");copy.readAdditionalSaveData(tag);h.assertTrue(!copy.isUboat(),"Older ships default to regular boats");
  var view=new ShipNetwork.CreateView(BlockPos.ZERO,63,"Test","Patrol","",true,"Sealed",new long[]{12},true);var buf=new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{ShipNetwork.CreateView.encode(view,buf);var restored=ShipNetwork.CreateView.decode(buf);h.assertTrue(restored.uboat()&&restored.checks()==63&&restored.name().equals("Test"),"Creation option and ballast check survive the network packet");}finally{buf.release();}copy.discard();s.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void ballastFlooding(GameTestHelper h)throws Exception{
  var parts=hull();var tank=new BuiltShipEntity.Part(new BlockPos(1,1,2),ShipConstruction.BALLAST.get().defaultBlockState(),null);parts.add(tank);var s=ship(h,parts);var b=buoyancy(s);ocean(h,s);steps(b,30);
  h.assertTrue(Math.abs(water(b,new BlockPos(2,1,2)))<.001,"Intact ballast stays dry underwater");
  s.destroyBlastParts(Set.of(tank.offset()));steps(b,420);
  h.assertTrue(water(b,new BlockPos(2,1,2))>.5,"Broken submerged ballast floods its compartment");
  h.assertTrue(Math.abs(water(b,new BlockPos(4,1,2)))<.001,"Separate sealed compartment stays dry");
  var saved=new CompoundTag();b.save(saved);var restored=new ShipBuoyancy(s);restored.load(saved);var check=new CompoundTag();restored.save(check);h.assertTrue(check.getLongArray("BallastLeaks").length==1,"Ballast leak survives save/load");
  var repaired=new ArrayList<>(s.parts());repaired.add(tank);s.replaceParts(repaired,null,tank.state());b.save(check);h.assertTrue(check.getLongArray("BallastLeaks").length==0,"Replacing ruptured tank stops its inlet");s.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void surfaceDamage(GameTestHelper h)throws Exception{
  var parts=hull();var tank=new BuiltShipEntity.Part(new BlockPos(1,1,2),ShipConstruction.BALLAST.get().defaultBlockState(),null);parts.add(tank);var s=ship(h,parts);var b=buoyancy(s);h.getLevel().setBlock(BlockPos.containing(s.localToWorld(new Vec3(1,1.5,2))),Blocks.AIR.defaultBlockState(),2);s.destroyBlastParts(Set.of(tank.offset()));var tag=new CompoundTag();b.save(tag);h.assertTrue(tag.getLongArray("BallastLeaks").length==0,"Above-water tank damage does not invent an underwater leak");s.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void exteriorHatch(GameTestHelper h)throws Exception{
  var parts=hull();var at=new BlockPos(1,4,2);parts.removeIf(p->p.offset().equals(at));parts.add(new BuiltShipEntity.Part(at,ShipConstruction.FLOOR.get().defaultBlockState(),new CompoundTag()));var s=ship(h,parts);var b=buoyancy(s);ocean(h,s);steps(b,100);h.assertTrue(Math.abs(water(b,new BlockPos(1,1,2)))<.001,"Closed exterior hatch remains airtight underwater");
  var access=s.blockAccess();access.run(()->{var p=access.position(at);access.set(p,access.state(p).setValue(BlockStateProperties.OPEN,true));return null;});steps(b,420);
  h.assertTrue(water(b,new BlockPos(1,1,2))>.5,"Open submerged exterior hatch floods connected room");h.assertTrue(Math.abs(water(b,new BlockPos(4,1,2)))<.001,"Hatch flooding respects sealed bulkhead");s.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void depthControls(GameTestHelper h)throws Exception{
  var parts=hull();var s=ship(h,parts);var b=buoyancy(s);ocean(h,s);steps(b,30);
  h.assertTrue(b.ballastMotion(.02F,-1)<0&&b.ballastMotion(.02F,1)>0,"Descend and rise inputs have correct direction");h.assertTrue(b.ballastMotion(.02F,0)==0,"Neutral ballast holds submerged depth");
  var tag=new CompoundTag();b.save(tag);for(var entry:tag.getList("CompartmentWater",Tag.TAG_COMPOUND))((CompoundTag)entry).putFloat("W",1);b.load(tag);steps(b,30);h.assertTrue(b.ballastMotion(-.04F,1)<0,"Fully flooded boat cannot defeat sinking with rise control");s.discard();
  var pilot=FakePlayerFactory.getMinecraft(h.getLevel());var controlled=ship(h,List.of(new BuiltShipEntity.Part(BlockPos.ZERO,ModBlocks.HELM.get().defaultBlockState(),null)));pilot.startRiding(controlled);controlled.input(pilot,0,0,-1);var field=BuiltShipEntity.class.getDeclaredField("vertical");field.setAccessible(true);h.assertTrue(field.getFloat(controlled)==-1,"Pilot can command descent");controlled.input(pilot,0,0,Float.NaN);h.assertTrue(field.getFloat(controlled)==-1,"Invalid input rejected");controlled.setUboat(false);controlled.input(pilot,0,0,1);h.assertTrue(field.getFloat(controlled)==0,"Regular boats ignore vertical input");pilot.stopRiding();controlled.discard();h.succeed();
 }
}
