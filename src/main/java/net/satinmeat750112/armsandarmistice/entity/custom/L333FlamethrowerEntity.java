package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
/** Short, server-authoritative flame bursts; solid blocks stop both particles and damage. */
public class L333FlamethrowerEntity extends L335Entity {
 public L333FlamethrowerEntity(EntityType<? extends Animal> type,Level level){super(type,level);}
 @Override public net.minecraft.world.item.Item getMainGunAmmunition(){return net.satinmeat750112.armsandarmistice.item.Moditems.Gas_Jerry_Can.get();}
 @Override public boolean acceptsMainGunAmmo(net.minecraft.world.item.ItemStack stack){return isMainGunAmmo(stack);}
 @Override protected boolean isMainGunAmmo(net.minecraft.world.item.ItemStack stack){return net.satinmeat750112.armsandarmistice.item.FuelCans.gas(stack)&&stack.getDamageValue()<stack.getMaxDamage();}
 @Override protected boolean consumeMainGunAmmunition(net.minecraft.world.entity.player.Player player){
  return consumeGasoline(getTankInventory())||consumeGasoline(player.getInventory());
 }
 boolean consumeGasoline(net.minecraft.world.Container inventory){
  for(int i=0;i<inventory.getContainerSize();i++){
   var stack=inventory.getItem(i);if(!isMainGunAmmo(stack))continue;
   int used=stack.getDamageValue()+1;
   if(used>=stack.getMaxDamage())inventory.setItem(i,net.satinmeat750112.armsandarmistice.item.FuelCans.emptyFor(stack).getDefaultInstance());
   else stack.setDamageValue(used);
   inventory.setChanged();return true;
  }
  return false;
 }
 @Override protected int mainGunCooldownAfterShot(){return 10;}
 @Override protected net.minecraft.sounds.SoundEvent getMainGunFireSound(){return net.minecraft.sounds.SoundEvents.FIRECHARGE_USE;}
 @Override protected void launchMainGunProjectile(Vec3 muzzle,Vec3 direction){
  if(!(level() instanceof ServerLevel server))return;
  Vec3 end=muzzle.add(direction.scale(16));
  var wall=level().clip(new net.minecraft.world.level.ClipContext(muzzle,end,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this));
  if(wall.getType()!=HitResult.Type.MISS)end=wall.getLocation();
  double distance=muzzle.distanceTo(end);
  for(double d=.25;d<distance;d+=.5){Vec3 p=muzzle.add(direction.scale(d));double spread=.04+d*.015;server.sendParticles(ParticleTypes.FLAME,p.x,p.y,p.z,2,spread,spread,spread,.015);}
  for(var target:level().getEntitiesOfClass(LivingEntity.class,new AABB(muzzle,end).inflate(.8),e->e!=this&&!hasPassenger(e)&&!e.isPassengerOfSameVehicle(this))){
   Vec3 p=target.getBoundingBox().getCenter();double along=p.subtract(muzzle).dot(direction);
   if(along<0||along>distance||p.distanceTo(muzzle.add(direction.scale(along)))>.4+along*.025+target.getBbWidth()*.5)continue;
   var obstruction=level().clip(new net.minecraft.world.level.ClipContext(muzzle,p,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this));
   if(obstruction.getType()!=HitResult.Type.MISS)continue;
   target.hurt(damageSources().mobAttack(this),4);target.setSecondsOnFire(5);
  }
 }
}
