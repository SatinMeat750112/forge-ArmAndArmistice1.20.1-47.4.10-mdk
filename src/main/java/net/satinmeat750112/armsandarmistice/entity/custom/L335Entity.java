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

/** L3/35 tankette, using shared tank crew, fuel and damage systems. */
public class L335Entity extends TrackedTankEntity {
    private static final java.util.Map<String,TankTrackMotion> MOTIONS = java.util.Map.of("l3_35",new TankTrackMotion("l3_35_motion"),"l3_33",new TankTrackMotion("l3_33_motion"),"l3_33_flamethrower",new TankTrackMotion("l3_33_flamethrower_motion"));
    @Override public TankTrackMotion getTrackMotion() { return MOTIONS.get(getVehicleId()); }
    public Vec3 gunPivot() { return switch(getVehicleId()) { case "l3_35" -> new Vec3(-0.27735849056603773,0.8915094339622643,0.234352354009834);case "l3_33" -> new Vec3(-0.27735849056603773,0.885377959124836,0.339463351222891);case "l3_33_flamethrower" -> new Vec3(-0.27735849056603773,0.885377959124836,0.339463351222891);default -> throw new IllegalStateException(); }; }
    protected double barrelLength() { return switch(getVehicleId()) { case "l3_33" -> 1.163; case "l3_33_flamethrower" -> 1.081; default -> .3002; }; }
    private boolean rightBarrel;
    public L335Entity(EntityType<? extends Animal> type, Level level) { super(type,level); }
    @Override public String getVehicleId() { return getType()==net.satinmeat750112.armsandarmistice.entity.ModEntities.L3_33.get()?"l3_33":getType()==net.satinmeat750112.armsandarmistice.entity.ModEntities.L3_33_FLAMETHROWER.get()?"l3_33_flamethrower":"l3_35"; }
    @Override public String getRootBone() { return "l3_root"; }
    @Override public String getTurretBone() { return "l3_mount"; }
    @Override public String getGunBone() { return "gun"; }
    @Override public void setTurretYaw(float yaw) { super.setTurretYaw(getYRot()+Mth.clamp(Mth.wrapDegrees(yaw-getYRot()),-12F,12F)); }
    @Override protected net.minecraft.sounds.SoundEvent getMainGunFireSound() { return net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_BLAST; }
    @Override public boolean hasAutomaticMainGun() { return true; }
    @Override protected float getMaximumGunPitch() { return 15F; }
    @Override protected float getSafeGunDepression() { return -10F; }
    @Override protected float getTurretTraverseRate() { return 30F; }
    @Override protected double getMaximumForwardSpeed() { return super.getMaximumForwardSpeed()*3D; }
    @Override protected double getMaximumReverseSpeed() { return .16D; }
    @Override protected int mainGunCooldownAfterShot() { rightBarrel=!rightBarrel; return 2; }
    @Override public net.minecraft.world.item.Item getMainGunAmmunition() { return net.satinmeat750112.armsandarmistice.item.Moditems.ROUND_8MM_L3.get(); }
    protected Vec3 bodyVector(Vec3 point) {
        Vec3 p=point.xRot((float)-Math.toRadians(getChassisPitch()));
        double roll=Math.toRadians(getChassisRoll());
        return new Vec3(p.x*Math.cos(roll)-p.y*Math.sin(roll),p.x*Math.sin(roll)+p.y*Math.cos(roll),p.z).yRot((float)-Math.toRadians(getYRot()));
    }
    @Override public Vec3 getGunDirection(float yaw,float pitch) {
        double elevation=Math.toRadians(pitch);
        return bodyVector(new Vec3(0,Math.sin(elevation),Math.cos(elevation)).yRot((float)-Math.toRadians(Mth.clamp(Mth.wrapDegrees(yaw-getYRot()),-12F,12F)))).normalize();
    }
    @Override public Vec3 getGunMuzzlePosition(float yaw,float pitch) {
        return position().add(bodyVector(gunPivot().add(getVehicleId().equals("l3_35")?(rightBarrel?.08:-.08):0,0,0))).add(getGunDirection(yaw,pitch).scale(barrelLength()));
    }
    @Override public Vec3 getCommanderSeatPosition(float yaw) {
        return position().add(bodyVector(new Vec3(-.28,1.05,.1)));
    }
    @Override protected void positionRider(Entity rider,Entity.MoveFunction move) {
        if(!hasPassenger(rider)||positionCommander(rider,move))return;
        Vec3 seat=position().add(bodyVector(new Vec3(.28,.55,.1)));
        VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider,seat.x,seat.y+rider.getMyRidingOffset(),seat.z);
    }
    private AABB componentBox(HitboxPart part) {
        return switch(part) {
            case FRONT_ARMOR -> new AABB(-.56,.2,.8,.56,.95,1.25);
            case ENGINE -> new AABB(-.55,.2,-1.3,.55,.85,-.4);
            case TURRET -> new AABB(-.55,.6,-.3,.55,1.1,.7);
            case LEFT_TRACK -> new AABB(-.7,0,-1.52,-.52,.5,1.52);
            case RIGHT_TRACK -> new AABB(.52,0,-1.52,.7,.5,1.52);
            case GUN -> new AABB(-.15,-.05,0,.15,.05,barrelLength());
            default -> new AABB(-.56,.15,-1.3,.56,.9,1.25);
        };
    }
    private float relativeGunYawRadians() {
        return (float)Math.toRadians(Mth.clamp(Mth.wrapDegrees(getTurretYaw()-getYRot()),-12F,12F));
    }
    @Override public Vec3[] getComponentCorners(HitboxPart part) {
        AABB box=componentBox(part);
        Vec3[] corners=new Vec3[8];
        for(int i=0;i<8;i++) {
            Vec3 p=new Vec3((i&1)==0?box.minX:box.maxX,(i&2)==0?box.minY:box.maxY,(i&4)==0?box.minZ:box.maxZ);
            if(part==HitboxPart.GUN) p=p.xRot((float)Math.toRadians(getGunPitch())).yRot(-relativeGunYawRadians()).add(gunPivot());
            corners[i]=position().add(bodyVector(p));
        }
        return corners;
    }
    @Override public boolean isPointInsideComponent(HitboxPart part,Vec3 worldPoint) {
        Vec3 p=worldPoint.subtract(position()).yRot((float)Math.toRadians(getYRot()));
        double roll=-Math.toRadians(getChassisRoll());
        p=new Vec3(p.x*Math.cos(roll)-p.y*Math.sin(roll),p.x*Math.sin(roll)+p.y*Math.cos(roll),p.z).xRot((float)Math.toRadians(getChassisPitch()));
        if(part==HitboxPart.GUN) p=p.subtract(gunPivot()).yRot(relativeGunYawRadians()).xRot((float)-Math.toRadians(getGunPitch()));
        return componentBox(part).contains(p);
    }
    @Override public EntityDimensions getDimensions(Pose pose) { return EntityDimensions.fixed(1.4F,1.1F); }
    @Override protected double getObstacleHalfWidth() { return .7D; }
    @Override protected double getObstacleHalfLength() { return 1.52D; }
}
