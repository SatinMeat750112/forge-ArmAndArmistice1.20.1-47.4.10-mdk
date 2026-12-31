package net.satinmeat750112.armsandarmistice.entity.custom;

import net.satinmeat750112.armsandarmistice.entity.seats.VehicleSeats;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Updated Blockbench geometry; inherits the shared crew, controls, armor and fuel systems. */
public class Panzer2cEntity extends TemplateTankEntity {
    @Override public boolean hasAutomaticMainGun() { return true; }
    // Museum road speed: 40 km/h, at one block per metre and 20 ticks/sec.
    @Override protected double getMaximumForwardSpeed() { return 40.0D / 72.0D; }
    @Override protected double getMaximumReverseSpeed() { return 0.16D; }

    @Override public net.minecraft.world.item.Item getMainGunAmmunition() {
        return net.satinmeat750112.armsandarmistice.item.Moditems.ROUND_20X138MMB.get();
    }

    private int magazineShots;
    private int cadenceRemainder;

    // War Thunder KwK 30 reference: 10 rounds, 280 RPM, 7.8 s stock reload.
    // Alternate 4/5-tick intervals to average 1200/280 ticks without catch-up bursts.
    @Override protected int mainGunCooldownAfterShot() {
        if (++magazineShots >= 10) {
            magazineShots = 0;
            cadenceRemainder = 0;
            return 156;
        }
        cadenceRemainder += 2;
        int ticks = 4;
        if (cadenceRemainder >= 7) { cadenceRemainder -= 7; ticks++; }
        return ticks;
    }

    @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("KwK30MagazineShots", magazineShots);
        tag.putInt("KwK30Cadence", cadenceRemainder);
        tag.putInt("KwK30Cooldown", fireCooldownTicks);
    }
    @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        magazineShots = Math.max(0, Math.min(9, tag.getInt("KwK30MagazineShots")));
        cadenceRemainder = Math.max(0, Math.min(6, tag.getInt("KwK30Cadence")));
        fireCooldownTicks = Math.max(0, Math.min(156, tag.getInt("KwK30Cooldown")));
    }

    private static final Vec3 TURRET = new Vec3(1.36524, 18.07982, 9.33875).scale(1.0/16);
    private static final Vec3 GUN = new Vec3(1.00274, 26.14476, 17.90126).scale(1.0/16);
    private static final Vec3 MUZZLE = new Vec3(1.00274, 26.14476, 31.22256).scale(1.0/16);
    public Panzer2cEntity(EntityType<? extends Animal> type, Level level) { super(type, level); }
    @Override public String getRootBone() { return "panzer_2c_root"; }
    @Override public String getTurretBone() { return "turret"; }
    @Override public String getGunBone() { return "gun"; }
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
        Vec3 seat = new Vec3(-.35,1.95,.45);
        return bodyVector(seat.subtract(TURRET).yRot((float)-Math.toRadians(yaw-getYRot())).add(TURRET)).add(position());
    }
    @Override protected void positionRider(Entity rider, Entity.MoveFunction move) {
        if (!hasPassenger(rider) || positionCommander(rider,move)) return;
        Vec3 seat=bodyVector(new Vec3(0,1.1,.5)).add(position());
        VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider,seat.x,seat.y+rider.getMyRidingOffset(),seat.z);
    }
    @Override public EntityDimensions getDimensions(Pose pose) { return EntityDimensions.fixed(2.58F,2.97F); }
    @Override protected double getObstacleHalfWidth() { return 1.29D; }
    @Override protected double getObstacleHalfLength() { return 2.31D; }
}
