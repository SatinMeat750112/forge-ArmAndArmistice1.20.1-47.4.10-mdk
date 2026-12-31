package net.satinmeat750112.armsandarmistice.entity.custom;

import net.satinmeat750112.armsandarmistice.entity.seats.VehicleSeats;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import net.satinmeat750112.armsandarmistice.projectile.*;

/** VAR2 geometry with the shared tank crew, damage and driving systems. */
public class TigerH1Var2Entity extends TrackedTankEntity {
    private static final EntityDataAccessor<Integer> PAINT =
            SynchedEntityData.defineId(TigerH1Var2Entity.class, EntityDataSerializers.INT);
    @Override public TankTrackMotion getTrackMotion(){return TigerTrackMotion.DATA;}
    // The supplied point marks the cupola, not the rider's feet. Mirror model X/Z
    // into the rendered hull axes and apply the user-tuned rider height relative to the cupola reference.
    private static final Vec3 COMMANDER_CUPOLA = new Vec3(-8.75,49.05,0).scale(1.0/16);
    private static final Vec3 COMMANDER_SEAT = new Vec3(-COMMANDER_CUPOLA.x,
            COMMANDER_CUPOLA.y - .3D, -COMMANDER_CUPOLA.z - .625D);
    private static final Vec3 TURRET = new Vec3(-.2937,28.73192,4.222949991).scale(1.0/16);
    private static final Vec3 GUN = new Vec3(-.0687,34.82951,23.961629991).scale(1.0/16);
    private static final Vec3 MUZZLE = new Vec3(-.85293,38.362965,93.852134991).scale(1.0/16);

    public TigerH1Var2Entity(EntityType<? extends Animal> type, Level level) { super(type,level); }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(PAINT,0); }
    @Override public String getVehicleId() { return "tiger_h1_var2"; }
    @Override public String getRootBone() { return "tiger_var2_root"; }
    @Override public String getTurretBone() { return "turret"; }
    @Override public String getGunBone() { return "mantlet"; }
    @Override public String getModelName() { return entityData.get(PAINT)==0 ? getVehicleId() : "tiger_h1_var2_camo"; }
    @Override public String getTextureName() {
        return switch(entityData.get(PAINT)) {
            case 1 -> "tiger_h1_var2_desert";
            case 2 -> "tiger_h1_var2_forest";
            default -> getVehicleId();
        };
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag); tag.putInt("TigerVar2Paint",entityData.get(PAINT));
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(PAINT,Math.max(0,Math.min(2,tag.getInt(tag.contains("TigerVar2Paint") ? "TigerVar2Paint" : "TigerPaint"))));
    }
    @Override public String[] finishes(){return new String[]{"Standard","Desert","Forest"};}
    @Override public void setFinish(int index){entityData.set(PAINT,index);}
    @Override public int finish(){return entityData.get(PAINT);}
    @Override protected double getObstacleHalfWidth() { return 2.035D; }
    @Override protected double getObstacleHalfLength() { return 3.62D; }
    @Override protected double getSteeringThrottleMultiplier(float steering){return Math.abs(steering)>.01F?.8:1;}
    @Override protected float getHullTurnRate(double speed){
        if(isComponentDestroyed(HitboxPart.ENGINE)||isComponentDestroyed(HitboxPart.LEFT_TRACK)&&isComponentDestroyed(HitboxPart.RIGHT_TRACK))return 0;
        double limit=(speed<0?getMaximumReverseSpeed():getMaximumForwardSpeed())*getVehicleSpeedMultiplier();
        double lever=Math.max(Math.abs(getTrackMotion().sideX(false)),Math.abs(getTrackMotion().sideX(true)));
        float rate=limitedTurnRate(speed,limit,lever);
        return isComponentDestroyed(HitboxPart.LEFT_TRACK)||isComponentDestroyed(HitboxPart.RIGHT_TRACK)?rate*.35F:rate;
    }
    static float limitedTurnRate(double speed,double beltLimit,double halfWidth){
        // Each belt travels v +/- yawRate * distance from the hull center.
        double remaining=Math.max(0,beltLimit-Math.abs(speed));
        return (float)Math.min(.75,Math.toDegrees(remaining/Math.max(.1,halfWidth)));
    }
    @Override protected double getVehicleSpeedMultiplier() { return 0.8D; }
    @Override public boolean hasShermanSight() { return true; }
    @Override public ProjectileDefinition getMainGunProjectile() { return ProjectileLibrary.TIGER_AP; }
    @Override public Item getMainGunAmmunition() { return Moditems.SHELL_88MM.get(); }

    private Vec3 bodyVector(Vec3 point) {
        Vec3 p=point.xRot((float)-Math.toRadians(getChassisPitch()));
        double roll=Math.toRadians(getChassisRoll());
        return new Vec3(p.x*Math.cos(roll)-p.y*Math.sin(roll),p.x*Math.sin(roll)+p.y*Math.cos(roll),p.z)
                .yRot((float)-Math.toRadians(getYRot()));
    }
    @Override public Vec3 getGunMuzzlePosition(float yaw,float pitch) {
        Vec3 muzzle=MUZZLE.subtract(GUN).xRot((float)Math.toRadians(pitch)).add(GUN);
        return bodyVector(muzzle.subtract(TURRET).yRot((float)-Math.toRadians(yaw-getYRot())).add(TURRET)).add(position());
    }
    @Override public Vec3 getGunDirection(float yaw,float pitch) {
        double elevation=Math.toRadians(pitch);
        return bodyVector(new Vec3(0,Math.sin(elevation),Math.cos(elevation))
                .yRot((float)-Math.toRadians(yaw-getYRot()))).normalize();
    }
    @Override public Vec3 getCommanderSeatPosition(float yaw) {
        Vec3 pivot = new Vec3(-TURRET.x, TURRET.y, TURRET.z);
        Vec3 local = COMMANDER_SEAT.subtract(pivot)
                .yRot((float)-Math.toRadians(yaw-getYRot())).add(pivot);
        return bodyVector(local).add(position());
    }
    @Override protected void positionRider(Entity rider, Entity.MoveFunction move) {
        if (!hasPassenger(rider) || positionCommander(rider, move)) return;
        Vec3 seat = bodyVector(new Vec3(-.4,1.8,0)).add(position());
        VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider, seat.x, seat.y+rider.getMyRidingOffset(), seat.z);
    }
    @Override public EntityDimensions getDimensions(Pose pose) { return EntityDimensions.fixed(4.07F,3.3F); }
}
