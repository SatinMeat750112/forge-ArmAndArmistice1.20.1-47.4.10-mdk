package net.satinmeat750112.armsandarmistice.entity.custom;

import net.satinmeat750112.armsandarmistice.entity.seats.VehicleSeats;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;

/** Matilda II, using shared tank crew, fuel and damage systems. */
public class MatildaIIEntity extends TemplateTankEntity {
    private static final Vec3 TURRET = new Vec3(-.0893103448,1.5629310345,.4047723275);
    private static final Vec3 GUN = new Vec3(-.00558189655,1.7192241379,1.0969274999);
    private static final double BARREL = 2.7826602585 - GUN.z;
    public MatildaIIEntity(EntityType<? extends Animal> type, Level level) { super(type, level); }
    @Override public String getVehicleId() { return "matilda_ii"; }
    @Override public String getRootBone() { return "matilda_root"; }
    @Override public String getTurretBone() { return "turret"; }
    @Override public String getGunBone() { return "gun"; }
    @Override protected float getMaximumGunPitch() { return 20F; }
    @Override protected float getSafeGunDepression() { return -10F; }
    @Override protected float getTurretTraverseRate() { return 15F; }
    @Override protected double getMaximumForwardSpeed() { return 25.75D/72D; }
    @Override protected double getMaximumReverseSpeed() { return 6D/72D; }
    @Override protected int mainGunCooldownAfterShot() { return 80; }
    @Override public net.minecraft.world.item.Item getMainGunAmmunition() { return net.satinmeat750112.armsandarmistice.item.Moditems.SHELL_2_POUNDER.get(); }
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
    @Override public Vec3 getCommanderSeatPosition(float yaw) {
        return position().add(bodyVector(new Vec3(-.35,2.05,.1).subtract(TURRET).yRot((float)-Math.toRadians(yaw-getYRot())).add(TURRET)));
    }
    @Override protected void positionRider(Entity rider,Entity.MoveFunction move) {
        if(!hasPassenger(rider)||positionCommander(rider,move))return;
        Vec3 seat=position().add(bodyVector(new Vec3(.35,1.3,.4)));
        VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider,seat.x,seat.y+rider.getMyRidingOffset(),seat.z);
    }
    private AABB componentBox(HitboxPart part) {
        return switch (part) {
            case FRONT_ARMOR -> new AABB(-1.25,.4,2.25,1.25,1.4,2.55);
            case ENGINE -> new AABB(-1.15,.4,-2.8,1.15,1.35,-1.2);
            case TURRET -> new AABB(-.8,1.4,-.6,.8,2.15,1.3);
            case LEFT_TRACK -> new AABB(-1.295,0,-2.8,-1.1,.8,2.55);
            case RIGHT_TRACK -> new AABB(1.1,0,-2.8,1.295,.8,2.55);
            case GUN -> new AABB(-.12,-.12,0,.12,.12,BARREL);
            default -> new AABB(-1.25,.3,-2.8,1.25,1.4,2.55);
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
    @Override public EntityDimensions getDimensions(Pose pose) { return EntityDimensions.fixed(2.59F,2.2F); }
    @Override protected double getObstacleHalfWidth() { return 1.295D; }
    @Override protected double getObstacleHalfLength() { return 2.8D; }
}
