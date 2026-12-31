package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class TankPushGameTests {
 @GameTest(template="ship_test_empty",timeoutTicks=20)
 public static void tankRosterResistsEntityShoving(GameTestHelper h){
  var types=java.util.List.of(ModEntities.M4_SHERMAN.get(),ModEntities.TIGER_H1_VAR2.get(),ModEntities.PANZER_IV_F2.get(),ModEntities.CHURCHILL_III.get(),ModEntities.PANTHER_G.get(),ModEntities.PANZER_2C.get(),ModEntities.STUG_III_G.get(),ModEntities.L3_35.get(),ModEntities.L3_33.get(),ModEntities.L3_33_FLAMETHROWER.get(),ModEntities.MATILDA_II.get(),ModEntities.CHAR_B1.get(),ModEntities.KV2.get(),ModEntities.M3_STUART.get(),ModEntities.T26.get(),ModEntities.T34_57.get(),ModEntities.TIGER_II.get(),ModEntities.T34_85.get());
  var other=EntityType.COW.create(h.getLevel());other.setPos(.2,100,0);
  for(var type:types){
   var tank=(M4ShermanEntity)type.create(h.getLevel());tank.setPos(0,100,0);
   h.assertTrue(!tank.isPushable(),"Tank is not eligible for entity shoving: "+type);
   for(Vec3 velocity:java.util.List.of(Vec3.ZERO,new Vec3(0,0,.15))){
    tank.setDeltaMovement(velocity);other.push(tank);tank.push(other);
    h.assertTrue(tank.getDeltaMovement().equals(velocity),"Collisions cannot add shove velocity or cancel driven momentum: "+type);
    h.assertTrue(tank.position().equals(new Vec3(0,100,0)),"Shoving cannot relocate hull: "+type);
   }
   tank.discard();
  }
  other.discard();h.succeed();
 }
}
