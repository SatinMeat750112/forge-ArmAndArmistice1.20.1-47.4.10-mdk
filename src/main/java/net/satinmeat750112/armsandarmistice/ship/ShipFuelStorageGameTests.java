package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.gametest.*;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.Blocks.ModBlocks;
import net.satinmeat750112.armsandarmistice.item.*;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class ShipFuelStorageGameTests {
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void requirements(GameTestHelper h){
  h.assertTrue(!ShipAssembly.hasRequirements(31,false),"Engine-powered boats require storage");h.assertTrue(ShipAssembly.hasRequirements(159,false),"Regular boat accepts engine and storage");h.assertTrue(!ShipAssembly.hasRequirements(191,true),"Ballast alone does not replace U-boat hatch");h.assertTrue(ShipAssembly.hasRequirements(255,true),"Fully equipped U-boat accepted");
  for(var b:List.of(ShipConstruction.HATCH.get(),ShipConstruction.FLOOR.get()))h.assertTrue((ShipAssembly.checks(List.of(b.defaultBlockState()))&64)!=0,"Either hatch style qualifies");
  var engine=new ShipEngineBlockEntity(BlockPos.ZERO,ModBlocks.SHIP_ENGINE.get().defaultBlockState());h.assertTrue(!((Object)engine instanceof MenuProvider),"Engine has no inventory menu");h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void storageAndExpansion(GameTestHelper h){
  var level=h.getLevel();var player=FakePlayerFactory.getMinecraft(level);var ship=ModEntities.BUILT_SHIP.get().create(level);ship.setPos(h.absoluteVec(new Vec3(2.5,3,2.5)));var state=ShipConstruction.FUEL_STORAGE.get().defaultBlockState();ship.initialize(player.getUUID(),Direction.NORTH,List.of(new BuiltShipEntity.Part(BlockPos.ZERO,state,new CompoundTag())));var access=ship.blockAccess();player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Moditems.Diesel_Jerry_Can.get()));
  access.run(()->{var p=access.position(BlockPos.ZERO);state.use(level,player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(p),Direction.UP,p,false));return null;});
  h.assertTrue(ship.fuelRemainingTicks()==5000,"Right-click transfers diesel into moving storage");h.assertTrue(FuelCans.emptyDiesel(player.getMainHandItem()),"Refueling returns the empty can");
  player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.DIRT,4));access.run(()->{var p=access.position(BlockPos.ZERO);state.use(level,player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(p),Direction.UP,p,false));return null;});h.assertTrue(ship.fuelRemainingTicks()==5000&&player.getMainHandItem().getCount()==4,"Storage rejects unrelated items");
  var next=new ArrayList<>(ship.parts());next.add(new BuiltShipEntity.Part(new BlockPos(1,0,0),state,new CompoundTag()));ship.replaceParts(next,null,state);h.assertTrue(ship.fuelCapacity()==1350&&ship.fuelRemainingTicks()==5000,"Added storage expands capacity without changing fuel");var first=ship.fuelStorage(ship.parts().get(0));first.addFuel(ShipFuelStorageBlockEntity.MAX_TICKS);h.assertTrue(ship.fuelPercent()==50,"Helm percentage uses combined capacity");
  var drops=Block.getDrops(state,level,ship.blockPosition(),first);h.assertTrue(drops.size()==1&&drops.get(0).getTagElement("BlockEntityTag").getInt("FuelTicks")==ShipFuelStorageBlockEntity.MAX_TICKS,"Broken storage retains its own fuel without duplication");
  ship.replaceParts(List.of(ship.parts().get(1)),state,null);h.assertTrue(ship.fuelCapacity()==675&&ship.fuelRemainingTicks()==0,"Removing a tank removes only its capacity and fuel");ship.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void hatchesAboard(GameTestHelper h){
  var level=h.getLevel();var player=FakePlayerFactory.getMinecraft(level);player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
  for(Direction facing:Direction.Plane.HORIZONTAL){
   var lower=ShipConstruction.HATCH.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,facing);var upper=lower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER);var floor=ShipConstruction.FLOOR.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,facing);var ship=ModEntities.BUILT_SHIP.get().create(level);ship.setPos(h.absoluteVec(new Vec3(2.5,4,2.5)));ship.setYRot(37);ship.initialize(player.getUUID(),Direction.NORTH,List.of(new BuiltShipEntity.Part(BlockPos.ZERO,lower,new CompoundTag()),new BuiltShipEntity.Part(BlockPos.ZERO.above(),upper,new CompoundTag()),new BuiltShipEntity.Part(new BlockPos(2,0,0),floor,new CompoundTag())));var access=ship.blockAccess();
   for(var target:List.of(BlockPos.ZERO.above(),BlockPos.ZERO)){access.run(()->{var p=access.position(target);access.state(p).use(level,player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(p),Direction.NORTH,p,false));return null;});boolean open=target.getY()==1;h.assertTrue(access.state(access.position(BlockPos.ZERO)).getValue(BlockStateProperties.OPEN)==open&&access.state(access.position(BlockPos.ZERO.above())).getValue(BlockStateProperties.OPEN)==open,"Either half toggles both door halves on rotated craft");h.assertTrue(ShipSeals.sealed(access.state(access.position(BlockPos.ZERO)),level,BlockPos.ZERO)!=open,"Door seal follows open state");}
   var fp=access.position(new BlockPos(2,0,0));access.run(()->{access.state(fp).use(level,player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(fp),Direction.UP,fp,false));return null;});h.assertTrue(access.state(fp).getValue(BlockStateProperties.OPEN)&&!ShipSeals.sealed(access.state(fp),level,fp),"Floor hatch opens and updates sealing aboard ship");ship.discard();
  }h.succeed();
 }
}
