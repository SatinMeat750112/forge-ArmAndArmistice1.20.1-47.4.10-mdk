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

/** Fixed-casemate StuG III G, using shared tank crew, fuel and damage systems. */
public class StugIIIGEntity extends TemplateTankEntity {
    private static final EntityDataAccessor<Boolean> WINTER = SynchedEntityData.defineId(StugIIIGEntity.class, EntityDataSerializers.BOOLEAN);
    private static final Vec3 GUN = new Vec3(-.0965908533,1.3668966596,.6540710495);
    private static final double BARREL = 4.0027964384 - GUN.z;
    public StugIIIGEntity(EntityType<? extends Animal> type, Level level) { super(type, level); }
    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(WINTER,false); entityData.define(MG_YAW,0F); entityData.define(MG_PITCH,0F); }
    @Override public String getVehicleId() { return "stug_iii_g"; }
    @Override public String getRootBone() { return "stug_root"; }
    @Override public String getTurretBone() { return "stug_mount"; }
    @Override public String getGunBone() { return "gun"; }
    @Override public String getTextureName() { return entityData.get(WINTER) ? "stug_iii_g_winter" : "stug_iii_g"; }
    @Override public String[] finishes(){return new String[]{"Standard","Winter"};}
    @Override public void setFinish(int index){entityData.set(WINTER,index==1);}
    @Override public int finish(){return entityData.get(WINTER)?1:0;}
    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag);tag.putBoolean("StugWinter",entityData.get(WINTER)); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag);entityData.set(WINTER,tag.getBoolean("StugWinter")); }
    @Override public void setTurretYaw(float yaw) {
        super.setTurretYaw(getYRot()+Mth.clamp(Mth.wrapDegrees(yaw-getYRot()),-10F,10F));
    }
    @Override protected float getMaximumGunPitch() { return 17F; }
    @Override protected float getSafeGunDepression() { return -6F; }
    @Override protected float getTurretTraverseRate() { return 12.8F; }
    @Override protected double getMaximumForwardSpeed() { return 40D/72D; }
    @Override protected double getMaximumReverseSpeed() { return 8D/72D; }
    @Override protected int mainGunCooldownAfterShot() { return 130; }
    @Override public net.minecraft.world.item.Item getMainGunAmmunition() { return net.satinmeat750112.armsandarmistice.item.Moditems.SHELL_75MM.get(); }
    private Vec3 bodyVector(Vec3 point) {
        Vec3 p=point.xRot((float)-Math.toRadians(getChassisPitch()));
        double roll=Math.toRadians(getChassisRoll());
        return new Vec3(p.x*Math.cos(roll)-p.y*Math.sin(roll),p.x*Math.sin(roll)+p.y*Math.cos(roll),p.z).yRot((float)-Math.toRadians(getYRot()));
    }
    @Override public Vec3 getGunDirection(float yaw,float pitch) {
        double elevation=Math.toRadians(pitch);
        return bodyVector(new Vec3(0,Math.sin(elevation),Math.cos(elevation)).yRot((float)-Math.toRadians(Mth.clamp(Mth.wrapDegrees(yaw-getYRot()),-10F,10F)))).normalize();
    }
    @Override public Vec3 getGunMuzzlePosition(float yaw,float pitch) {
        return position().add(bodyVector(GUN)).add(getGunDirection(yaw,pitch).scale(BARREL));
    }
    @Override public Vec3 getCommanderSeatPosition(float yaw) {
        return position().add(bodyVector(new Vec3(-.65,1.4,-.6)));
    }
    @Override protected void positionRider(Entity rider,Entity.MoveFunction move) {
        if(!hasPassenger(rider)||positionCommander(rider,move))return;
        Vec3 seat=position().add(bodyVector(new Vec3(.45,1.05,.5)));
        VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider,seat.x,seat.y+rider.getMyRidingOffset(),seat.z);
    }

    private static final EntityDataAccessor<Float> MG_YAW=SynchedEntityData.defineId(StugIIIGEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> MG_PITCH=SynchedEntityData.defineId(StugIIIGEntity.class,EntityDataSerializers.FLOAT);
    private static final Vec3 MG_PIVOT=new Vec3(0.6962047205,1.8952665127,-0.0932823891);
    private long nextMgShot, nextEmptyMessage;
    public float getMachineGunYaw() { return entityData.get(MG_YAW); }
    public float getMachineGunPitch() { return entityData.get(MG_PITCH); }
    public boolean canOperateMachineGun(Player player) {
        return player!=null && !player.isSpectator() && isAlive() && isCommander(player)
                && !isCommanderInside() && !isComponentDestroyed(HitboxPart.TURRET);
    }
    @Override public void tick() {
        super.tick();
        if(!level().isClientSide && getFirstPassenger() instanceof Player player && canOperateMachineGun(player)) {
            entityData.set(MG_YAW,Mth.clamp(Mth.wrapDegrees(player.getYRot()-getYRot()),-45F,45F));
            entityData.set(MG_PITCH,Mth.clamp(-player.getXRot(),-10F,45F));
        }
    }
    @Override public boolean acceptsMainGunAmmo(net.minecraft.world.item.ItemStack stack) {
        return super.acceptsMainGunAmmo(stack)||stack.is(net.satinmeat750112.armsandarmistice.item.Moditems.ROUND_792_MG.get());
    }
    private boolean consumeMachineGunRound(Player player) {
        if(player.getAbilities().instabuild)return true;
        var ammo=net.satinmeat750112.armsandarmistice.item.Moditems.ROUND_792_MG.get();
        var inventory=getTankInventory();
        for(int slot=1;slot<inventory.getContainerSize();slot++)if(inventory.getItem(slot).is(ammo)) {
            inventory.getItem(slot).shrink(1); inventory.setChanged();return true;
        }
        var carried=player.getInventory();
        for(int slot=0;slot<carried.getContainerSize();slot++)if(carried.getItem(slot).is(ammo)) {
            carried.getItem(slot).shrink(1);carried.setChanged();return true;
        }
        return false;
    }

    public void fireMachineGun(Player player) {
        if(level().isClientSide || !canOperateMachineGun(player))return;
        long now=level().getGameTime();
        if(now<nextMgShot)return;
        if(!consumeMachineGunRound(player)) {
            if(now>=nextEmptyMessage) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("Roof MG: Empty (7.92 mm MG rounds required)"),true);
                nextEmptyMessage=now+20;
            }
            return;
        }
        nextMgShot=now+2;
        double pitch=Math.toRadians(getMachineGunPitch());
        Vec3 direction=bodyVector(new Vec3(0,Math.sin(pitch),Math.cos(pitch)).yRot((float)-Math.toRadians(getMachineGunYaw()))).normalize();
        Vec3 muzzle=position().add(bodyVector(MG_PIVOT)).add(direction.scale(.779));
        net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary.launch(level(),this,
                net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary.ROUND_792_MG,muzzle,direction);
        level().playSound(null,muzzle.x,muzzle.y,muzzle.z,net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,net.minecraft.sounds.SoundSource.NEUTRAL,.4F,1.8F);
        if(level() instanceof net.minecraft.server.level.ServerLevel server)
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,muzzle.x,muzzle.y,muzzle.z,1,0,0,0,0);
    }

    private AABB componentBox(HitboxPart part) {
        return switch (part) {
            case FRONT_ARMOR -> new AABB(-1.25,.4,2.25,1.25,1.4,2.55);
            case ENGINE -> new AABB(-1.15,.4,-2.8,1.15,1.35,-1.2);
            case TURRET -> new AABB(-1.15,1.0,-.8,1.15,1.95,1.2);
            case LEFT_TRACK -> new AABB(-1.475,0,-2.8,-1.1,.8,2.55);
            case RIGHT_TRACK -> new AABB(1.1,0,-2.8,1.475,.8,2.55);
            case GUN -> new AABB(-.12,-.12,0,.12,.12,BARREL);
            default -> new AABB(-1.25,.3,-2.8,1.25,1.4,2.55);
        };
    }
    private float relativeGunYawRadians() {
        return (float)Math.toRadians(Mth.clamp(Mth.wrapDegrees(getTurretYaw()-getYRot()),-10F,10F));
    }
    @Override public Vec3[] getComponentCorners(HitboxPart part) {
        AABB box=componentBox(part);
        Vec3[] corners=new Vec3[8];
        for(int i=0;i<8;i++) {
            Vec3 p=new Vec3((i&1)==0?box.minX:box.maxX,(i&2)==0?box.minY:box.maxY,(i&4)==0?box.minZ:box.maxZ);
            if(part==HitboxPart.GUN) p=p.xRot((float)Math.toRadians(getGunPitch())).yRot(-relativeGunYawRadians()).add(GUN);
            corners[i]=position().add(bodyVector(p));
        }
        return corners;
    }
    @Override public boolean isPointInsideComponent(HitboxPart part,Vec3 worldPoint) {
        Vec3 p=worldPoint.subtract(position()).yRot((float)Math.toRadians(getYRot()));
        double roll=-Math.toRadians(getChassisRoll());
        p=new Vec3(p.x*Math.cos(roll)-p.y*Math.sin(roll),p.x*Math.sin(roll)+p.y*Math.cos(roll),p.z).xRot((float)Math.toRadians(getChassisPitch()));
        if(part==HitboxPart.GUN) p=p.subtract(GUN).yRot(relativeGunYawRadians()).xRot((float)-Math.toRadians(getGunPitch()));
        return componentBox(part).contains(p);
    }
    @Override public EntityDimensions getDimensions(Pose pose) { return EntityDimensions.fixed(2.95F,2.3F); }
    @Override protected double getObstacleHalfWidth() { return 1.475D; }
    @Override protected double getObstacleHalfLength() { return 2.8D; }
}
