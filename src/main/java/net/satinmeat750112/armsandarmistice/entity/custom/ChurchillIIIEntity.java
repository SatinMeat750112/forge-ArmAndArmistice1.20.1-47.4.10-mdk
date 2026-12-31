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

/** Churchill III, using shared tank crew, fuel and damage systems. */
public class ChurchillIIIEntity extends TrackedTankEntity {
    private static final TankTrackMotion MOTION=new TankTrackMotion("churchill_iii_motion");
    @Override public TankTrackMotion getTrackMotion(){return MOTION;}
    private static final Vec3 TURRET = new Vec3(0.0066849999999999965,1.3757475000000001,0.27703839531249996);
    private static final Vec3 GUN = new Vec3(0.013369999999999993,1.899896875,1.0635833953125);
    private static final double BARREL = 3.0357327703125 - GUN.z;
    public ChurchillIIIEntity(EntityType<? extends Animal> type, Level level) { super(type, level); }
    @Override public String getVehicleId() { return "churchill_iii"; }
    @Override public String getRootBone() { return "churchill_iii"; }
    @Override public String getTurretBone() { return "turret"; }
    @Override public String getGunBone() { return "gun"; }
    @Override protected float getMaximumGunPitch() { return 20F; }
    @Override protected float getSafeGunDepression() { return -10F; }
    @Override protected float getTurretTraverseRate() { return 15F; }
    @Override protected double getMaximumForwardSpeed() { return 25D/72D; }
    @Override protected double getMaximumReverseSpeed() { return 4D/72D; }
    @Override protected int mainGunCooldownAfterShot() { return 80; }
    @Override public net.minecraft.world.item.Item getMainGunAmmunition() { return net.satinmeat750112.armsandarmistice.item.Moditems.SHELL_6_POUNDER.get(); }
    private static final Vec3 ROOT = new Vec3(0.0,0.018513125,0.6753252703125);
    private Vec3 bodyPoint(Vec3 point) {
        return bodyVector(point.subtract(ROOT)).add(ROOT.yRot((float)-Math.toRadians(getYRot())));
    }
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
        return position().add(bodyPoint(GUN.subtract(TURRET).yRot((float)-Math.toRadians(yaw-getYRot())).add(TURRET))).add(getGunDirection(yaw,pitch).scale(BARREL));
    }
    @Override public Vec3 getCommanderSeatPosition(float yaw) {
        return position().add(bodyPoint(new Vec3(-0.5131228008,1.8904524239999996,-0.4726131059999999).subtract(TURRET).yRot((float)-Math.toRadians(yaw-getYRot())).add(TURRET)));
    }
    @Override protected void positionRider(Entity rider,Entity.MoveFunction move) {
        if(!hasPassenger(rider)||positionCommander(rider,move))return;
        Vec3 seat=position().add(bodyPoint(new Vec3(0.4726131059999999,1.2152908439999999,0.40509694799999996)));
        VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider,seat.x,seat.y+rider.getMyRidingOffset(),seat.z);
    }
    private AABB componentBox(HitboxPart part) {
        return switch (part) {
            case FRONT_ARMOR -> new AABB(-2.2010267507999997,0.32407755839999997,3.8484210059999997,2.2010267507999997,1.8364394976,4.3480405752);
            case ENGINE -> new AABB(-1.822936266,0.32407755839999997,-4.3480405752,1.822936266,1.8364394976,-1.485355476);
            case TURRET -> new AABB(-1.1477746859999998,1.485355476,-1.3638263916,1.1477746859999998,2.5656140039999995,1.485355476);
            case LEFT_TRACK -> new AABB(-1.8904524239999996,0.0,-3.780904847999999,-1.1342714543999999,1.3503231599999999,4.2670211856);
            case RIGHT_TRACK -> new AABB(1.1342714543999999,0.0,-3.780904847999999,1.8904524239999996,1.3503231599999999,4.2670211856);
            case GUN -> new AABB(-0.16203877919999998,-0.16203877919999998,0.0,0.16203877919999998,0.16203877919999998,BARREL);
            default -> new AABB(-2.2010267507999997,0.32407755839999997,-4.3480405752,2.2010267507999997,1.8364394976,4.3480405752);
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
            corners[i]=position().add(bodyPoint(p));
        }
        return corners;
    }
    @Override public boolean isPointInsideComponent(HitboxPart part,Vec3 worldPoint) {
        return PanzerIVHitboxes.contains(this,part,worldPoint);
    }
    @Override public EntityDimensions getDimensions(Pose pose) { return EntityDimensions.fixed(4.38855027F,2.7006463199999997F); }
    @Override protected double getObstacleHalfWidth() { return 2.194275135D; }
    @Override protected double getObstacleHalfLength() { return 4.3480405752D; }
}
