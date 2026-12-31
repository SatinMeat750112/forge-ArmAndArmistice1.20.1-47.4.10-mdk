package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.gametest.framework.*;import net.minecraftforge.gametest.*;import net.minecraft.world.phys.*;import net.minecraft.core.*;import net.minecraft.world.level.*;import net.minecraft.world.level.block.Blocks;import net.minecraft.nbt.CompoundTag;import net.satinmeat750112.armsandarmistice.entity.ModEntities;import net.satinmeat750112.armsandarmistice.item.Moditems;import net.satinmeat750112.armsandarmistice.projectile.*;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class KatyushaGameTests {
 private static net.minecraftforge.common.util.FakePlayer survivalPlayer(net.minecraft.server.level.ServerLevel level,String name){
  return new net.minecraftforge.common.util.FakePlayer(level,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),name)){
   @Override public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source){return false;}
  };
 }

 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void dispersionAndTrajectory(GameTestHelper h){
  var random=net.minecraft.util.RandomSource.create(19);Vec3 aim=new Vec3(100,15,100);int[] quadrants=new int[4];
  for(int i=0;i<2000;i++){var target=KatyushaEntity.scatter(aim,random);var d=target.subtract(aim);h.assertTrue(Math.abs(d.x)<=25&&Math.abs(d.z)<=25&&d.y==0,"Dispersion stays inside 50 by 50 square");quadrants[(d.x>0?1:0)+(d.z>0?2:0)]++;var from=new Vec3(0,20,0);var v=KatyushaEntity.trajectory(from,target);h.assertTrue(v!=null,"Dispersed target has a valid trajectory");double t=target.subtract(from).horizontalDistance()/v.horizontalDistance();var impact=from.add(v.scale(t)).add(0,-.5*ProjectileLibrary.M13_ROCKET.gravity()*t*t,0);h.assertTrue(impact.distanceTo(target)<1e-6,"Ballistic flight reaches selected impact");}
  for(int n:quadrants)h.assertTrue(n>350,"All quadrants receive random impacts");h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void rackPersistenceAndCookoff(GameTestHelper h){
  var truck=ModEntities.KATYUSHA.get().create(h.getLevel());truck.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(1,220,1))));
  truck.hurt(h.getLevel().damageSources().generic(),1);h.assertTrue(!truck.isRemoved(),"Empty truck does not cook off");var stack=new net.minecraft.world.item.ItemStack(Moditems.M13_ROCKET.get(),17);
  for(int i=0;i<16;i++)h.assertTrue(truck.loadRocket(stack),"Each rocket loads");h.assertTrue(!truck.loadRocket(stack)&&stack.getCount()==1,"Rack holds exactly sixteen");
  var tag=new CompoundTag();truck.addAdditionalSaveData(tag);var restored=ModEntities.KATYUSHA.get().create(h.getLevel());restored.readAdditionalSaveData(tag);h.assertTrue(restored.loadedRockets()==16,"Loaded rockets survive saving");restored.discard();
  truck.hurt(h.getLevel().damageSources().generic(),1);h.assertTrue(truck.isRemoved()&&truck.loadedRockets()==0,"Damage detonates loaded truck once and consumes rack");h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void blastCoverAndCrater(GameTestHelper h){
  var level=h.getLevel();var center=Vec3.atCenterOf(h.absolutePos(new BlockPos(2,160,2)));var shell=ModEntities.LIBRARY_PROJECTILE.get().create(level);shell.setDefinition(ProjectileLibrary.M13_ROCKET);
  var open=survivalPlayer(level,"m13_open");open.setPos(center.add(5,0,0));open.getAbilities().invulnerable=false;
  var covered=survivalPlayer(level,"m13_cover");covered.setPos(center.add(0,0,5));covered.getAbilities().invulnerable=false;
  var far=survivalPlayer(level,"m13_far");far.setPos(center.add(16,0,0));far.getAbilities().invulnerable=false;
  var wall=BlockPos.containing(center.add(0,0,2));for(int x=-1;x<=1;x++)for(int y=-1;y<=2;y++)level.setBlockAndUpdate(wall.offset(x,y,0),Blocks.STONE.defaultBlockState());
  h.assertTrue(KatyushaBlast.exposed(level,center,open)&&!KatyushaBlast.exposed(level,center,covered),"Intact wall shields player");
  var blast=new Explosion(level,shell,center.x,center.y,center.z,7.5F,false,Explosion.BlockInteraction.DESTROY);
  var blocks=new java.util.ArrayList<BlockPos>();for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){var at=BlockPos.containing(center).offset(x,-1,z);level.setBlockAndUpdate(at,Blocks.DIRT.defaultBlockState());blocks.add(at);}blast.getToBlow().addAll(blocks);
  var event=new net.minecraftforge.event.level.ExplosionEvent.Detonate(level,blast,new java.util.ArrayList<>(java.util.List.of(open,covered,far)));KatyushaBlast.detonate(event);
  h.assertTrue(open.isDeadOrDying(),"Uncovered survival player dies immediately");h.assertTrue(!covered.isDeadOrDying()&&!far.isDeadOrDying(),"Cover and radius protect players");
  h.assertTrue(event.getAffectedBlocks().size()==9&&event.getAffectedBlocks().stream().allMatch(p->KatyushaBlast.insideCrater(center,p)),"Crater never exceeds three blocks in width");
  for(var b:blocks)level.removeBlock(b,false);for(int x=-1;x<=1;x++)for(int y=-1;y<=2;y++)level.removeBlock(wall.offset(x,y,0),false);shell.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void firingConsumesOneRocket(GameTestHelper h) throws Exception{
  var truck=ModEntities.KATYUSHA.get().create(h.getLevel());truck.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(2,180,2))));truck.loadRocket(new net.minecraft.world.item.ItemStack(Moditems.M13_ROCKET.get(),1));
  var target=truck.position().add(80,0,20);for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)h.getLevel().getChunk((net.minecraft.util.Mth.floor(target.x)>>4)+x,(net.minecraft.util.Mth.floor(target.z)>>4)+z);
  var f=KatyushaEntity.class.getDeclaredField("volleyTarget");f.setAccessible(true);f.set(truck,target);var n=KatyushaEntity.class.getDeclaredField("volleyRemaining");n.setAccessible(true);n.setInt(truck,1);
  var fire=KatyushaEntity.class.getDeclaredMethod("fireRocket");fire.setAccessible(true);float beforeYaw=truck.launcherYaw(),beforePitch=truck.launcherPitch();fire.invoke(truck);h.assertTrue(truck.launcherYaw()==beforeYaw&&truck.launcherPitch()==beforePitch,"Firing does not move the launcher to follow dispersed impacts");
  var shells=h.getLevel().getEntitiesOfClass(LibraryProjectileEntity.class,truck.getBoundingBox().inflate(20),e->e.getOwner()==truck);
  h.assertTrue(truck.loadedRockets()==0&&shells.size()==1,"One launch consumes one loaded rocket");h.assertTrue(shells.get(0).getDefinition()==ProjectileLibrary.M13_ROCKET&&Math.abs(shells.get(0).getDeltaMovement().length()-6)<.0001,"M13 uses synchronized ballistic launch speed");
  for(var shell:shells)shell.discard();truck.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void launcherModeAndLimits(GameTestHelper h){
  var truck=ModEntities.KATYUSHA.get().create(h.getLevel());truck.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(2,180,2))));
  var driver=survivalPlayer(h.getLevel(),"launcher_driver");var other=survivalPlayer(h.getLevel(),"launcher_other");driver.startRiding(truck,true);
  h.assertTrue(truck.isDriver(driver),"First rider is driver");truck.toggleFiringMode(other);h.assertTrue(!truck.firingMode(),"Non-driver cannot enter firing mode");
  truck.toggleFiringMode(driver);h.assertTrue(truck.firingMode(),"Stopped driver can enter firing mode");
  var before=truck.position();truck.drive(1,1,true);truck.tick();h.assertTrue(truck.position().subtract(before).horizontalDistance()<.00001,"Firing mode rejects driving input");
  h.assertTrue(truck.cameraPosition().equals(truck.position().add(0,40,0)),"Camera is exactly forty blocks above truck");
  h.assertTrue(KatyushaEntity.withinLimits(-10,4)&&KatyushaEntity.withinLimits(10,45)&&!KatyushaEntity.withinLimits(10.1F,20)&&!KatyushaEntity.withinLimits(0,3.9F)&&!KatyushaEntity.withinLimits(0,45.1F)&&!KatyushaEntity.withinLimits(Float.NaN,20),"Historical traverse and elevation limits reject invalid angles");
  driver.stopRiding();truck.tick();h.assertTrue(!truck.firingMode(),"Dismount exits firing mode");truck.discard();h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void importedSeatMarkers(GameTestHelper h){
  var truck=ModEntities.KATYUSHA.get().create(h.getLevel());var seats=truck.seatPositions();
  h.assertTrue(seats.length==2&&Math.abs(seats[0][0]+6.25)<.00001&&Math.abs(seats[1][0]-7.75)<.00001&&Math.abs(seats[0][1]-15.747)<.00001&&Math.abs(seats[0][2]+8.398)<.00001,"New driver and passenger marker origins use existing model offset");truck.discard();h.succeed();
 }
}
