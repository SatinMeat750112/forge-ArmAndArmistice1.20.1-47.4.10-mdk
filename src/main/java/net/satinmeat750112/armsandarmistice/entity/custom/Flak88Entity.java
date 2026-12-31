package net.satinmeat750112.armsandarmistice.entity.custom;

import net.satinmeat750112.armsandarmistice.entity.seats.VehicleSeats;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;

/** Stationary Flak 88 using shared ammunition, aiming and component damage systems. */
public class Flak88Entity extends TemplateTankEntity {
    private static final Vec3 TURRET = new Vec3(0,.0109375,0);
    private static final Vec3 GUN = new Vec3(-.0053134375,1.4892215625,-.2435890625);
    private static final double BARREL = 4.3866703125 - GUN.z;
    public Flak88Entity(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);
        setHealth(100);
    }
    @Override public String getVehicleId() { return "flak_88"; }
    @Override public String getRootBone() { return "flak_88"; }
    @Override public String getTurretBone() { return "gun_hull"; }
    @Override public String getGunBone() { return "gun"; }
    @Override protected float getMaximumGunPitch() { return 85F; }
    @Override protected float getSafeGunDepression() { return -3F; }
    @Override protected float getTurretTraverseRate() { return 16F; }
    @Override protected double getMaximumForwardSpeed() { return 0; }
    @Override protected double getMaximumReverseSpeed() { return 0; }
    @Override protected int mainGunCooldownAfterShot() { return 80; }
    @Override public net.minecraft.world.item.Item getMainGunAmmunition() { return net.satinmeat750112.armsandarmistice.item.Moditems.SHELL_88MM.get(); }
    private Vec3 bodyVector(Vec3 point) {
        Vec3 p=point.xRot((float)-Math.toRadians(getChassisPitch()));
        double roll=Math.toRadians(getChassisRoll());
        return new Vec3(p.x*Math.cos(roll)-p.y*Math.sin(roll),p.x*Math.sin(roll)+p.y*Math.cos(roll),p.z).yRot((float)-Math.toRadians(getYRot()));
    }
    @Override public Vec3 getGunDirection(float yaw,float pitch) {
        double elevation=Math.toRadians(pitch);
        return bodyVector(new Vec3(0,Math.sin(elevation),Math.cos(elevation)).yRot((float)-Math.toRadians(Mth.wrapDegrees(yaw-getYRot())))).normalize();
    }
    @Override public Vec3 getGunMuzzlePosition(float yaw,float pitch) {
        return position().add(bodyVector(GUN.subtract(TURRET).yRot((float)-Math.toRadians(yaw-getYRot())).add(TURRET))).add(getGunDirection(yaw,pitch).scale(BARREL));
    }
    @Override public boolean isDriver(Entity rider) { return false; }
    @Override public boolean isCommander(Entity rider) { return false; }
    @Override public boolean isGunner(Entity rider) { return isCrewMember(rider); }
    @Override public boolean isEnclosedCrew(Entity rider) { return false; }
    @Override public boolean hasShermanSight() { return false; }
    @Override public void toggleEngine() { }
    @Override public boolean isEngineRunning() { return false; }
    @Override public void receiveDriveInput(float steering, float forward) { }
    @Override public boolean isPushable() { return false; }
    @Override public void push(double x,double y,double z) { }
    @Override public void travel(Vec3 input) {
        // Grounded emplacement: gravity may settle it, but crew input cannot drive or turn its base.
        double fall = Math.max(-.5, getDeltaMovement().y-.08);
        setDeltaMovement(0,fall,0);
        move(MoverType.SELF,getDeltaMovement());
    }
    @Override protected boolean canAddPassenger(Entity passenger) { return getPassengers().isEmpty(); }
    @Override protected void positionRider(Entity rider,Entity.MoveFunction move) {
        if (!hasPassenger(rider)) return;
        Vec3 local=new Vec3(-.65,.65,-.65).subtract(TURRET)
                .yRot((float)-Math.toRadians(getTurretYaw()-getYRot())).add(TURRET);
        Vec3 seat=position().add(bodyVector(local));
        VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider,seat.x,seat.y+rider.getMyRidingOffset(),seat.z);
        if (rider instanceof LivingEntity living) living.setYBodyRot(getTurretYaw());
    }
    private AABB componentBox(HitboxPart part) {
        return switch (part) {
            case FRONT_ARMOR -> new AABB(-.2,0,.4,.2,.36,2.95);
            case ENGINE -> new AABB(-.2,0,-2.95,.2,.36,-.4);
            case LEFT_TRACK -> new AABB(-2.95,0,-.2,-.4,.36,.2);
            case RIGHT_TRACK -> new AABB(.4,0,-.2,2.95,.36,.2);
            case TURRET -> new AABB(-.9,.73,-.36,.32,1.88,1.22);
            case GUN -> new AABB(-.14,-.14,-1.12,.14,.14,BARREL);
            case HULL -> new AABB(-.4,0,-.4,.4,1.05,.4);
        };
    }
    private float relativeGunYawRadians() {
        return (float)Math.toRadians(Mth.wrapDegrees(getTurretYaw()-getYRot()));
    }
    @Override public Vec3[] getComponentCorners(HitboxPart part) {
        AABB box=componentBox(part);
        Vec3[] corners=new Vec3[8];
        for(int i=0;i<8;i++) {
            Vec3 p=new Vec3((i&1)==0?box.minX:box.maxX,(i&2)==0?box.minY:box.maxY,(i&4)==0?box.minZ:box.maxZ);
            if(part==HitboxPart.GUN) p=p.xRot((float)Math.toRadians(getGunPitch())).add(GUN);
            if(part==HitboxPart.GUN || part==HitboxPart.TURRET) p=p.subtract(TURRET).yRot(-relativeGunYawRadians()).add(TURRET);
            corners[i]=position().add(bodyVector(p));
        }
        return corners;
    }
    @Override public boolean isPointInsideComponent(HitboxPart part,Vec3 worldPoint) {
        Vec3 p=worldPoint.subtract(position()).yRot((float)Math.toRadians(getYRot()));
        double roll=-Math.toRadians(getChassisRoll());
        p=new Vec3(p.x*Math.cos(roll)-p.y*Math.sin(roll),p.x*Math.sin(roll)+p.y*Math.cos(roll),p.z).xRot((float)Math.toRadians(getChassisPitch()));
        if(part==HitboxPart.GUN || part==HitboxPart.TURRET) p=p.subtract(TURRET).yRot(relativeGunYawRadians()).add(TURRET);
        if(part==HitboxPart.GUN) p=p.subtract(GUN).xRot((float)-Math.toRadians(getGunPitch()));
        return componentBox(part).contains(p);
    }
    @Override public EntityDimensions getDimensions(Pose pose) { return EntityDimensions.fixed(5.9F,1.9F); }
    @Override protected double getObstacleHalfWidth() { return 2.95D; }
    @Override protected double getObstacleHalfLength() { return 2.95D; }
}
