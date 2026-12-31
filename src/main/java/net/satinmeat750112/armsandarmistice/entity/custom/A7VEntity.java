package net.satinmeat750112.armsandarmistice.entity.custom;

import net.satinmeat750112.armsandarmistice.entity.seats.VehicleSeats;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.*;
import net.minecraft.util.Mth;
import net.minecraft.world.item.*;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import net.satinmeat750112.armsandarmistice.projectile.*;

/** A7V's fixed forward cannon and six limited-traverse hull machine guns. */
public class A7VEntity extends TrackedTankEntity {
 private static final TankTrackMotion MOTION=new TankTrackMotion("a7v_motion");
 private static final EntityDataAccessor<Float> MG_YAW=SynchedEntityData.defineId(A7VEntity.class,EntityDataSerializers.FLOAT),MG_PITCH=SynchedEntityData.defineId(A7VEntity.class,EntityDataSerializers.FLOAT);
 private static final Vec3 GUN=new Vec3(-.002279375,1.632421875,3.4361971875);
 private static final Vec3[] MG={new Vec3(-.57421875,1.602890625,-3.10625),new Vec3(.57421875,1.602890625,-3.10625),new Vec3(-.95703125,1.712265625,1.4875),new Vec3(.95703125,1.712265625,1.4875),new Vec3(-.95703125,1.712265625,-1.246875),new Vec3(.95703125,1.712265625,-1.246875)};
 private static final float[] BASE={180,180,90,-90,90,-90};
 private final long[] nextShot=new long[6];
 public A7VEntity(EntityType<? extends Animal> type,Level level){super(type,level);}
 @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(MG_YAW,0F);entityData.define(MG_PITCH,0F);}
 @Override public String getVehicleId(){return "a7v";}
 @Override public String getRootBone(){return "a7v_root";}
 @Override public String getTurretBone(){return "unused_a7v_turret";}
 @Override public String getGunBone(){return "gun";}
 @Override public TankTrackMotion getTrackMotion(){return MOTION;}
 @Override public boolean isEnclosedCrew(Entity rider){return isCrewMember(rider);}
    @Override public boolean isCommanderInside(){return true;}
    @Override public void toggleCommanderHatch(Player player){} // Fixed enclosed station.
    @Override public boolean hasShermanSight(){return true;}
 @Override protected double getMaximumForwardSpeed(){return 12.9/72;}
 @Override protected double getMaximumReverseSpeed(){return 4D/72;}
 @Override protected float getHullTurnRate(double speed){return .45F;}
 @Override protected float getTurretTraverseRate(){return 18;}
 @Override protected float getMaximumGunPitch(){return 20;}
 @Override protected float getSafeGunDepression(){return -10;}
 @Override protected int mainGunCooldownAfterShot(){return 100;}
 @Override public void setTurretYaw(float yaw){super.setTurretYaw(getYRot()+Mth.clamp(Mth.wrapDegrees(yaw-getYRot()),-25,25));}
 @Override public ProjectileDefinition getMainGunProjectile(){return ProjectileLibrary.A7V_57MM;}
 @Override public Item getMainGunAmmunition(){return Moditems.SHELL_6_POUNDER.get();}
 @Override public boolean acceptsMainGunAmmo(ItemStack stack){return super.acceptsMainGunAmmo(stack)||stack.is(Moditems.ROUND_792_MG.get());}
 @Override public EntityDimensions getDimensions(Pose pose){return EntityDimensions.fixed(3.03F,3.24F);}
 @Override protected double getObstacleHalfWidth(){return 1.515;}
 @Override protected double getObstacleHalfLength(){return 3.72;}
 public Vec3 bodyVector(Vec3 p){p=p.xRot((float)-Math.toRadians(getChassisPitch()));double r=Math.toRadians(getChassisRoll());return new Vec3(p.x*Math.cos(r)-p.y*Math.sin(r),p.x*Math.sin(r)+p.y*Math.cos(r),p.z).yRot((float)-Math.toRadians(getYRot()));}
 @Override public Vec3 getGunDirection(float yaw,float pitch){double a=Math.toRadians(pitch);return bodyVector(new Vec3(0,Math.sin(a),Math.cos(a)).yRot((float)-Math.toRadians(Mth.clamp(Mth.wrapDegrees(yaw-getYRot()),-25,25)))).normalize();}
 @Override public Vec3 getGunMuzzlePosition(float yaw,float pitch){return position().add(bodyVector(GUN)).add(getGunDirection(yaw,pitch).scale(.753));}
 @Override public Vec3 getCommanderSeatPosition(float yaw){return position().add(bodyVector(new Vec3(0,2.2,0)));}
 @Override protected void positionRider(Entity rider,Entity.MoveFunction move){if(!hasPassenger(rider))return;Vec3 p=getCommanderSeatPosition(0);VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider,p.x,p.y+rider.getMyRidingOffset(),p.z);}
 @Override public void travel(Vec3 input){double x=getX(),z=getZ();float yaw=getYRot();super.travel(input);if(getFuelPercent()<=0){setPos(x,getY(),z);setYRot(yaw);setDeltaMovement(0,getDeltaMovement().y,0);}}
 public float machineGunYaw(){return entityData.get(MG_YAW);}
 public float machineGunPitch(){return entityData.get(MG_PITCH);}
 public float mountBase(int i){return BASE[i];}
 public float mountYaw(int i){return BASE[i]+Mth.clamp(Mth.wrapDegrees(machineGunYaw()-BASE[i]),-45,45);}
 public boolean canOperateMachineGun(Player player){return player!=null&&!player.isSpectator()&&isCrewMember(player)&&isAlive()&&!isComponentDestroyed(HitboxPart.GUN);}
 @Override public void tick(){super.tick();if(!level().isClientSide&&getFirstPassenger() instanceof Player p){entityData.set(MG_YAW,Mth.wrapDegrees(p.getYRot()-getYRot()));entityData.set(MG_PITCH,Mth.clamp(-p.getXRot(),-15,25));}}
 public Vec3 transformGunLocal(String name,Vec3 point){
  if(name.equals("gun"))return point.subtract(GUN).xRot((float)Math.toRadians(getGunPitch())).yRot((float)-Math.toRadians(getTurretRelativeYaw())).add(GUN);
  if(!name.startsWith("a7v_mg_"))return point;int i=Integer.parseInt(name.substring(7));Vec3 p=point.subtract(MG[i]);double a=Math.toRadians(machineGunPitch());
  if(i<2)p=p.xRot((float)-a);else{if(BASE[i]>0)a=-a;p=new Vec3(p.x*Math.cos(a)-p.y*Math.sin(a),p.x*Math.sin(a)+p.y*Math.cos(a),p.z);}
  return p.yRot((float)-Math.toRadians(Mth.wrapDegrees(mountYaw(i)-BASE[i]))).add(MG[i]);
 }
 public Vec3 machineGunDirection(int i){double a=Math.toRadians(machineGunPitch());return bodyVector(new Vec3(0,Math.sin(a),Math.cos(a)).yRot((float)-Math.toRadians(mountYaw(i)))).normalize();}
 public Vec3 machineGunMuzzle(int i){return position().add(bodyVector(MG[i])).add(machineGunDirection(i).scale(i<2?.613:.475));}
 private boolean consumeRound(Player p){if(p.getAbilities().instabuild)return true;var inv=getTankInventory();for(int slot=1;slot<inv.getContainerSize();slot++)if(inv.getItem(slot).is(Moditems.ROUND_792_MG.get())){inv.getItem(slot).shrink(1);inv.setChanged();return true;}for(int slot=0;slot<p.getInventory().getContainerSize();slot++)if(p.getInventory().getItem(slot).is(Moditems.ROUND_792_MG.get())){p.getInventory().getItem(slot).shrink(1);p.getInventory().setChanged();return true;}return false;}
 public void fireMachineGun(Player p){
  if(level().isClientSide||!canOperateMachineGun(p))return;
  for(int i=0;i<6;i++)if(Math.abs(Mth.wrapDegrees(machineGunYaw()-BASE[i]))<=45&&level().getGameTime()>=nextShot[i]&&consumeRound(p)){
   nextShot[i]=level().getGameTime()+2;Vec3 muzzle=machineGunMuzzle(i);ProjectileLibrary.launch(level(),this,ProjectileLibrary.ROUND_792_MG,muzzle,machineGunDirection(i));
   level().playSound(null,muzzle.x,muzzle.y,muzzle.z,net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,net.minecraft.sounds.SoundSource.NEUTRAL,.3F,1.8F);
  }
 }
}
