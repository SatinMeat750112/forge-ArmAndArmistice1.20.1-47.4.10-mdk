package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.gametest.framework.*;import net.minecraftforge.gametest.*;import net.satinmeat750112.armsandarmistice.entity.ModEntities;import net.minecraft.world.entity.Entity;import net.minecraft.world.SimpleContainer;import net.minecraft.world.item.ItemStack;import net.minecraftforge.common.util.FakePlayerFactory;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false) public final class VehiclePerformanceGameTests {
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void collisionCaches(GameTestHelper h)throws Exception {
  var method=KubelwagenCollision.class.getDeclaredMethod("boxes",Entity.class);method.setAccessible(true);
  var tank=ModEntities.PANZER_IV_F2.get().create(h.getLevel());var car=ModEntities.KUBELWAGEN.get().create(h.getLevel());
  for(Entity e:new Entity[]{tank,car}){e.setPos(1,2,3);Object a=method.invoke(null,e);h.assertTrue(a==method.invoke(null,e),"Unchanged pose reuses boxes");e.setPos(2,2,3);Object b=method.invoke(null,e);h.assertTrue(a!=b,"Movement invalidates boxes");e.setYRot(40);h.assertTrue(b!=method.invoke(null,e),"Rotation invalidates boxes");e.discard();}h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void ammunitionCache(GameTestHelper h)throws Exception {
  var tank=ModEntities.PANZER_IV_F2.get().create(h.getLevel());var field=M4ShermanEntity.class.getDeclaredField("tankInventory");field.setAccessible(true);var inventory=(SimpleContainer)field.get(tank);var sync=M4ShermanEntity.class.getDeclaredMethod("syncMainGunStatus");sync.setAccessible(true);var flag=M4ShermanEntity.class.getDeclaredField("cachedHasAmmunition");flag.setAccessible(true);
  sync.invoke(tank);h.assertTrue(!flag.getBoolean(tank),"Empty inventory");inventory.setItem(0,new ItemStack(tank.getSelectedMainGunAmmunition()));sync.invoke(tank);h.assertTrue(flag.getBoolean(tank),"Inserted ammunition invalidates cache");inventory.removeItem(0,1);sync.invoke(tank);h.assertTrue(!flag.getBoolean(tank),"Consumed ammunition invalidates cache");tank.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void mapDoesNotLoadChunks(GameTestHelper h){var level=h.getLevel();int x=100000,z=100000;h.assertTrue(level.getChunkSource().getChunkNow(x,z)==null,"Target is initially unloaded");net.satinmeat750112.armsandarmistice.minimap.MiniMapServer.sampleLoaded(()->h.assertTrue(net.satinmeat750112.armsandarmistice.minimap.MiniMapServer.samplingChunk(level,x,z).isEmpty(),"Unloaded map sample is empty"));h.assertTrue(level.getChunkSource().getChunkNow(x,z)==null,"Map sampling did not load target");h.succeed();}
}
