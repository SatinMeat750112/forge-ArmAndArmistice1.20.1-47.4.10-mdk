package net.satinmeat750112.armsandarmistice.entity.custom;

import net.satinmeat750112.armsandarmistice.entity.seats.VehicleSeats;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Updated T-34 geometry using the common crew, armor, fuel and gun systems. */
public class T34_57Entity extends TemplateTankEntity {
    private static final Vec3 TURRET = new Vec3(0, 2.1309375, 1.119725);
    private static final Vec3 GUN = new Vec3(-.015625, 2.257511875, 2.21418125);
    private static final Vec3 MUZZLE = new Vec3(0, 2.2621875, 5.588475);

    public T34_57Entity(EntityType<? extends Animal> type, Level level) { super(type, level); }
    @Override public String getRootBone() { return "t34_57_root"; }
    @Override public boolean hasShermanSight() { return true; }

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
        Vec3 seat = new Vec3(-.45, 2.35, .85);
        return bodyVector(seat.subtract(TURRET).yRot((float)-Math.toRadians(yaw-getYRot())).add(TURRET)).add(position());
    }
    @Override protected void positionRider(Entity rider,Entity.MoveFunction move) {
        if(!hasPassenger(rider) || positionCommander(rider,move)) return;
        Vec3 seat=bodyVector(isDriver(rider) ? new Vec3(-.55,1.2,2.3) : new Vec3(-.4,1.6,1.12)).add(position());
        VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider,seat.x,seat.y+rider.getMyRidingOffset(),seat.z);
    }
    @Override public EntityDimensions getDimensions(Pose pose) { return EntityDimensions.fixed(3.525F,2.70F); }
}
