package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class L3FlameGameTests {
 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void flameHitsTargetsButNotThroughWalls(GameTestHelper h){
  var tank=(L333FlamethrowerEntity)ModEntities.L3_33_FLAMETHROWER.get().create(h.getLevel());
  var origin=Vec3.atCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(1,3,1)));
  var target=EntityType.COW.create(h.getLevel());target.setPos(origin.add(0,-.5,4));h.getLevel().addFreshEntity(target);
  float health=target.getHealth();tank.launchMainGunProjectile(origin,new Vec3(0,0,1));
  h.assertTrue(target.getHealth()<health&&target.isOnFire(),"Flame damages and ignites unobstructed targets");
  target.setRemainingFireTicks(0);target.invulnerableTime=0;health=target.getHealth();
  var wall=net.minecraft.core.BlockPos.containing(origin.add(0,0,2));h.getLevel().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
  tank.launchMainGunProjectile(origin,new Vec3(0,0,1));
  h.assertTrue(target.getHealth()==health&&!target.isOnFire(),"Solid wall blocks flame damage and ignition");
  h.getLevel().removeBlock(wall,false);target.discard();tank.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void gasolineIsConsumedInPortionsAndReturnsCan(GameTestHelper h){
  var tank=(L333FlamethrowerEntity)ModEntities.L3_33_FLAMETHROWER.get().create(h.getLevel());
  var inv=new net.minecraft.world.SimpleContainer(1);
  var items=java.util.List.of(net.satinmeat750112.armsandarmistice.item.Moditems.Gas_Jerry_Can.get(),net.satinmeat750112.armsandarmistice.item.Moditems.METAL_GAS_JERRY_CAN.get());
  for(var item:items){
   var stack=item.getDefaultInstance();var empty=net.satinmeat750112.armsandarmistice.item.FuelCans.emptyFor(stack);inv.setItem(0,stack); h.assertTrue(tank.acceptsMainGunAmmo(stack),"Both gasoline can types fit ammunition slots");
   h.assertTrue(tank.consumeGasoline(inv)&&stack.getDamageValue()==1,"One burst uses one fuel portion");
   stack.setDamageValue(stack.getMaxDamage()-1);h.assertTrue(tank.consumeGasoline(inv)&&inv.getItem(0).is(empty),"Last portion returns matching empty can");
   h.assertTrue(!tank.consumeGasoline(inv),"Empty can cannot fire");
  }
  inv.setItem(0,net.minecraft.world.item.Items.FIRE_CHARGE.getDefaultInstance());h.assertTrue(!tank.consumeGasoline(inv),"Fire charges are not fuel");
  inv.setItem(0,net.satinmeat750112.armsandarmistice.item.Moditems.Diesel_Jerry_Can.get().getDefaultInstance());h.assertTrue(!tank.consumeGasoline(inv),"Diesel is not flamethrower fuel");
  tank.discard();h.succeed();
 }
}
