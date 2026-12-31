package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Item;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import net.satinmeat750112.armsandarmistice.projectile.*;
public final class TigerIIEntity extends TrackedTankEntity {
 private static final TankTrackMotion MOTION=new TankTrackMotion("tiger_ii_motion");
 public TigerIIEntity(EntityType<? extends Animal> type,Level level){super(type,level);}
 @Override public TankTrackMotion getTrackMotion(){return MOTION;}

 @Override public String getVehicleId(){return "tiger_ii";}
 @Override public String getRootBone(){return "tiger_ii_h";}
 @Override public ProjectileDefinition getMainGunProjectile(){return ProjectileLibrary.TIGER_AP;}
 @Override public Item getMainGunAmmunition(){return Moditems.SHELL_88MM.get();}
 @Override protected double getMaximumForwardSpeed(){return .26;}
 @Override protected double getMaximumReverseSpeed(){return .10;}
 @Override public Vec3 getCommanderSeatPosition(float yaw){return traverse(new Vec3(.49,2.75,-.4),yaw);}
 private Vec3 traverse(Vec3 point,float yaw){
    Vec3 pivot=PanzerIVHitboxes.TIGER_II_TURRET;
    return panzerPoint(point.subtract(pivot).yRot((float)-Math.toRadians(yaw-getYRot())).add(pivot));
 }
 @Override public Vec3 getGunMuzzlePosition(float yaw,float pitch){
    double angle=Math.toRadians(pitch);
    return traverse(PanzerIVHitboxes.TIGER_II_GUN.add(0,4.66*Math.sin(angle),4.66*Math.cos(angle)),yaw);
 }

 static final Vec3 ROOF_PIVOT=new Vec3(-.490064,3.1933725,.08555016);
 private static final Vec3 COAX=new Vec3(.30703,2.31402,1.79596);
 private static final Vec3 BOW=new Vec3(.70988,1.43709,3.21944);
 private long nextShot, nextWarning;
 private int cadence;

 @Override public boolean acceptsMainGunAmmo(ItemStack stack){
    return super.acceptsMainGunAmmo(stack)||stack.is(Moditems.ROUND_792_MG.get());
 }

 private boolean takeRound(Player player){
    if(player.getAbilities().instabuild)return true;
    return consume(getTankInventory(),1)||consume(player.getInventory(),0);
 }

 private boolean consume(net.minecraft.world.Container inventory,int first){
    for(int i=first;i<inventory.getContainerSize();i++){
        if(inventory.getItem(i).is(Moditems.ROUND_792_MG.get())){
            inventory.removeItem(i,1);
            inventory.setChanged();
            return true;
        }
    }
    return false;
 }

 public void fireMachineGuns(Player player){
    if(level().isClientSide || !isAlive() || player.isSpectator() || player.getVehicle()!=this
            || !(isCommander(player)||isGunner(player)))return;
    long now=level().getGameTime();
    if(now<nextShot)return;
    nextShot=now+(++cadence%3==0?2:1);
    float yaw=getTurretYaw(), pitch=getGunPitch();
    boolean turret=!isComponentDestroyed(HitboxPart.TURRET);
    if(turret && !isComponentDestroyed(HitboxPart.GUN)){
        Vec3 pivot=PanzerIVHitboxes.TIGER_II_GUN;
        Vec3 coax=COAX.subtract(pivot).xRot((float)Math.toRadians(pitch)).add(pivot);
        shoot(player,traverse(coax,yaw),getGunDirection(yaw,pitch),.16);
    }
    if(turret && isCommander(player) && !isCommanderInside()){
        Vec3 tip=ROOF_PIVOT.add(new Vec3(0,.244,.864).xRot((float)Math.toRadians(pitch)));
        shoot(player,traverse(tip,yaw),getGunDirection(yaw,pitch),.04);
    }
    if(!isComponentDestroyed(HitboxPart.FRONT_ARMOR) && Math.abs(Mth.wrapDegrees(player.getYRot()-getYRot()))<=12F){
        shoot(player,panzerPoint(BOW),getGunDirection(player.getYRot(),Mth.clamp(-player.getXRot(),-10F,15F)),.26);
    }
 }

 private void shoot(Player player,Vec3 origin,Vec3 direction,double length){
    if(!takeRound(player)){
        if(level().getGameTime()>=nextWarning){
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("Out of 7.92 mm MG rounds"),true);
            nextWarning=level().getGameTime()+20;
        }
        return;
    }
    Vec3 muzzle=origin.add(direction.scale(length));
    ProjectileLibrary.launch(level(),this,ProjectileLibrary.ROUND_792_MG,muzzle,direction);
    level().playSound(null,muzzle.x,muzzle.y,muzzle.z,net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,net.minecraft.sounds.SoundSource.NEUTRAL,.35F,1.8F);
    if(level() instanceof net.minecraft.server.level.ServerLevel server)
        server.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,muzzle.x,muzzle.y,muzzle.z,1,0,0,0,0);
 }
}
