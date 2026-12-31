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

/** Char B1, using shared tank crew, fuel and damage systems. */
public class CharB1Entity extends TemplateTankEntity {
    private static final EntityDataAccessor<Boolean> HULL_GUN = SynchedEntityData.defineId(CharB1Entity.class, EntityDataSerializers.BOOLEAN);
    private static final Vec3 HULL_PIVOT = new Vec3(-.3093723015,.9290651747,2.5163096044);
    @Override protected void defineSynchedData() { super.defineSynchedData();entityData.define(HULL_GUN,false); }
    public boolean isHullGunSelected() { return entityData.get(HULL_GUN); }
    public void toggleSelectedGun(Player player) {
        if(level().isClientSide || !isAlive() || player.getVehicle()!=this || !canOperateMainGun(player))return;
        if(fireCooldownTicks>0) {player.displayClientMessage(net.minecraft.network.chat.Component.literal("Finish reloading before switching guns."),true);return;}
        entityData.set(HULL_GUN,!isHullGunSelected());
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(isHullGunSelected()?"75 mm hull gun selected — aim horizontally with the hull":"47 mm turret gun selected"),true);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {super.addAdditionalSaveData(tag);tag.putBoolean("B1HullGun",isHullGunSelected());}
    @Override public void readAdditionalSaveData(CompoundTag tag) {super.readAdditionalSaveData(tag);entityData.set(HULL_GUN,tag.getBoolean("B1HullGun"));}
    @Override public net.satinmeat750112.armsandarmistice.projectile.ProjectileDefinition getMainGunProjectile() {
        return isHullGunSelected()?net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary.CHAR_B1_75MM:net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary.CHAR_B1_47MM;
    }
    @Override public boolean acceptsMainGunAmmo(net.minecraft.world.item.ItemStack stack) {
        return stack.is(net.satinmeat750112.armsandarmistice.item.Moditems.SHELL_47MM.get()) || stack.is(net.satinmeat750112.armsandarmistice.item.Moditems.SHELL_75MM.get())
            || stack.is(net.satinmeat750112.armsandarmistice.item.Moditems.HE_47MM.get()) || stack.is(net.satinmeat750112.armsandarmistice.item.Moditems.HE_75MM.get());
    }
    private static final Vec3 TURRET = new Vec3(.1546863969,1.5735910079,.9178861286);
    private static final Vec3 GUN = new Vec3(.042968553,1.8162488865,1.5382840311);
    private static final double BARREL = 2.423432875 - GUN.z;
    public CharB1Entity(EntityType<? extends Animal> type, Level level) { super(type, level); }
    @Override public String getVehicleId() { return "char_b1"; }
    @Override public String getRootBone() { return "char_b1_root"; }
    @Override public String getTurretBone() { return "turret"; }
    @Override public String getGunBone() { return isHullGunSelected()?"gun_two":"main gun"; }
    @Override protected float getMaximumGunPitch() { return 20F; }
    @Override protected float getSafeGunDepression() { return -10F; }
    @Override protected float getTurretTraverseRate() { return 15F; }
    @Override protected double getMaximumForwardSpeed() { return 28D/72D; }
    @Override protected double getMaximumReverseSpeed() { return 6D/72D; }
    @Override protected int mainGunCooldownAfterShot() { return isHullGunSelected()?160:100; }
    @Override public net.minecraft.world.item.Item getMainGunAmmunition() { return isHullGunSelected()?net.satinmeat750112.armsandarmistice.item.Moditems.SHELL_75MM.get():net.satinmeat750112.armsandarmistice.item.Moditems.SHELL_47MM.get(); }
    private Vec3 bodyVector(Vec3 point) {
        Vec3 p=point.xRot((float)-Math.toRadians(getChassisPitch()));
        double roll=Math.toRadians(getChassisRoll());
        return new Vec3(p.x*Math.cos(roll)-p.y*Math.sin(roll),p.x*Math.sin(roll)+p.y*Math.cos(roll),p.z).yRot((float)-Math.toRadians(getYRot()));
    }
    @Override public Vec3 getGunDirection(float yaw,float pitch) {
        double elevation=Math.toRadians(pitch);
        if(isHullGunSelected())return bodyVector(new Vec3(0,Math.sin(elevation),Math.cos(elevation))).normalize();
        return bodyVector(new Vec3(0,Math.sin(elevation),Math.cos(elevation)).yRot((float)-Math.toRadians(Mth.wrapDegrees(yaw-getYRot())))).normalize();
    }
    @Override public Vec3 getGunMuzzlePosition(float yaw,float pitch) {
        if(isHullGunSelected())return position().add(bodyVector(HULL_PIVOT)).add(getGunDirection(getYRot(),pitch).scale(2.9631809801-HULL_PIVOT.z));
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
            case FRONT_ARMOR -> new AABB(-1.25,.4,2.1,1.25,1.4,3.1);
            case ENGINE -> new AABB(-1.15,.4,-3.1,1.15,1.35,-1.2);
            case TURRET -> new AABB(-.8,1.4,-.6,.8,2.15,1.3);
            case LEFT_TRACK -> new AABB(-1.25,0,-3.1,-1.1,.8,3.1);
            case RIGHT_TRACK -> new AABB(1.1,0,-3.1,1.25,.8,3.1);
            case GUN -> new AABB(-.12,-.12,0,.12,.12,isHullGunSelected()?2.9631809801-HULL_PIVOT.z:BARREL);
            default -> new AABB(-1.25,.3,-3.1,1.25,1.4,3.1);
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
            if(part==HitboxPart.GUN) p=p.xRot((float)Math.toRadians(getGunPitch())).add(isHullGunSelected()?HULL_PIVOT:GUN);
            if((part==HitboxPart.GUN && !isHullGunSelected()) || part==HitboxPart.TURRET) p=p.subtract(TURRET).yRot(-relativeGunYawRadians()).add(TURRET);
            corners[i]=position().add(bodyVector(p));
        }
        return corners;
    }
    @Override public boolean isPointInsideComponent(HitboxPart part,Vec3 worldPoint) {
        Vec3 p=worldPoint.subtract(position()).yRot((float)Math.toRadians(getYRot()));
        double roll=-Math.toRadians(getChassisRoll());
        p=new Vec3(p.x*Math.cos(roll)-p.y*Math.sin(roll),p.x*Math.sin(roll)+p.y*Math.cos(roll),p.z).xRot((float)Math.toRadians(getChassisPitch()));
        if((part==HitboxPart.GUN && !isHullGunSelected()) || part==HitboxPart.TURRET) p=p.subtract(TURRET).yRot(relativeGunYawRadians()).add(TURRET);
        if(part==HitboxPart.GUN) p=p.subtract(isHullGunSelected()?HULL_PIVOT:GUN).xRot((float)-Math.toRadians(getGunPitch()));
        return componentBox(part).contains(p);
    }
    @Override public EntityDimensions getDimensions(Pose pose) { return EntityDimensions.fixed(2.5F,3.7F); }
    @Override protected double getObstacleHalfWidth() { return 1.25D; }
    @Override protected double getObstacleHalfLength() { return 3.1D; }
}
