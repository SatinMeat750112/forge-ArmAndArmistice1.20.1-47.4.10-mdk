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

/** Panther G with separately controlled roof and bow machine guns. */
public class PantherGEntity extends TemplateTankEntity {
    private static final Vec3 TURRET = new Vec3(-0.022988877971942937,1.7615561881976696,-0.07190838966386165);
    private static final Vec3 GUN = new Vec3(-0.0,2.1432775207286396,0.9389647863567876);
    private static final double BARREL = 4.576770311251445 - GUN.z;
    public PantherGEntity(EntityType<? extends Animal> type, Level level) { super(type, level); }
    @Override public String getVehicleId() { return "panther_g"; }
    @Override public String getRootBone() { return "panther_g"; }
    @Override public String getTurretBone() { return "turret"; }
    @Override public String getGunBone() { return "gun"; }
    @Override protected float getMaximumGunPitch() { return 20F; }
    @Override protected float getSafeGunDepression() { return -8F; }
    @Override protected float getTurretTraverseRate() { return 24F; }
    @Override protected double getMaximumForwardSpeed() { return 55D/72D; }
    @Override protected double getMaximumReverseSpeed() { return 4D/72D; }
    @Override protected int mainGunCooldownAfterShot() { return 120; }
    @Override public net.minecraft.world.item.Item getMainGunAmmunition() { return net.satinmeat750112.armsandarmistice.item.Moditems.SHELL_75MM.get(); }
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
        Vec3 muzzle=new Vec3(-0.004325471556647098,2.151907410779709,4.576770311251445).subtract(GUN).xRot((float)Math.toRadians(pitch)).add(GUN);
        return position().add(bodyVector(muzzle.subtract(TURRET).yRot((float)-Math.toRadians(yaw-getYRot())).add(TURRET)));
    }
    @Override public Vec3 getCommanderSeatPosition(float yaw) {
        return position().add(bodyVector(new Vec3(0.3165479807380739,2.160797190790571,-0.67954187160385).subtract(TURRET).yRot((float)-Math.toRadians(yaw-getYRot())).add(TURRET)));
    }
    @Override protected void positionRider(Entity rider,Entity.MoveFunction move) {
        if(!hasPassenger(rider)||positionCommander(rider,move))return;
        Vec3 seat=position().add(bodyVector(new Vec3(-.4,1.8,.1)));
        VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider,seat.x,seat.y+rider.getMyRidingOffset(),seat.z);
    }
    private AABB componentBox(HitboxPart part) {
        return switch (part) {
            case FRONT_ARMOR -> new AABB(-1.45,.4,2.7,1.45,1.9,3.3);
            case ENGINE -> new AABB(-1.45,.4,-3.4,1.45,1.7,-1.3);
            case TURRET -> new AABB(-1.05,1.45,-1.34,1.1,2.85,.95);
            case LEFT_TRACK -> new AABB(-1.635,0,-3.3,-1.1,1,3.3);
            case RIGHT_TRACK -> new AABB(1.1,0,-3.3,1.635,1,3.3);
            case GUN -> new AABB(-.12,-.12,0,.12,.12,BARREL);
            default -> new AABB(-1.45,.3,-3.4,1.45,1.9,3.3);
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
    @Override public EntityDimensions getDimensions(Pose pose) { return EntityDimensions.fixed(3.27F,3.05F); }
    @Override protected double getObstacleHalfWidth() { return 1.635D; }
    @Override protected double getObstacleHalfLength() { return 3.4D; }

    private static final EntityDataAccessor<Float> ROOF_YAW = SynchedEntityData.defineId(PantherGEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ROOF_PITCH = SynchedEntityData.defineId(PantherGEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BOW_YAW = SynchedEntityData.defineId(PantherGEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BOW_PITCH = SynchedEntityData.defineId(PantherGEntity.class,EntityDataSerializers.FLOAT);
    private static final Vec3 ROOF_PIVOT = new Vec3(0.31655144516603506,2.935868550182879,-0.27295447413494434);
    private static final Vec3 BOW_PIVOT = new Vec3(-0.5644643110947103,1.388907393013412,2.283012532384146);
    private static final double ROOF_LENGTH = 0.7957172759474327;
    private static final double BOW_LENGTH = 0.3763093630668344;
    private final long[] nextMgShot = new long[2];
    private final int[] mgCadence = new int[2];
    private long nextEmptyMessage;
    private long nextFacingMessage;
    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ROOF_YAW,0F); entityData.define(ROOF_PITCH,0F);
        entityData.define(BOW_YAW,0F); entityData.define(BOW_PITCH,0F);
    }
    public float getMachineGunYaw(boolean roof) { return entityData.get(roof?ROOF_YAW:BOW_YAW); }
    public float getMachineGunPitch(boolean roof) { return entityData.get(roof?ROOF_PITCH:BOW_PITCH); }
    public boolean canOperateMachineGun(Player player,boolean roof) {
        return player!=null && !player.isSpectator() && isAlive() && isCrewMember(player)
                && (roof ? isCommander(player) && !isCommanderInside() : isCommander(player) || isGunner(player))
                && !isComponentDestroyed(roof?HitboxPart.TURRET:HitboxPart.FRONT_ARMOR);
    }
    @Override public void tick() {
        super.tick();
        if(!level().isClientSide && getFirstPassenger() instanceof Player player) {
            float yaw=Mth.wrapDegrees(player.getYRot()-getYRot());
            for(boolean roof:new boolean[]{true,false}) if(canOperateMachineGun(player,roof)) {
                float targetYaw=roof?yaw:Mth.clamp(yaw,-12F,12F);
                float targetPitch=Mth.clamp(-player.getXRot(),roof?-10F:-10F,roof?80F:15F);
                var yawKey=roof?ROOF_YAW:BOW_YAW;var pitchKey=roof?ROOF_PITCH:BOW_PITCH;
                entityData.set(yawKey,Mth.wrapDegrees(Mth.rotLerp(.35F,entityData.get(yawKey),targetYaw)));
                entityData.set(pitchKey,Mth.lerp(.35F,entityData.get(pitchKey),targetPitch));
            }
        }
    }
    public Vec3 getMachineGunDirection(boolean roof) {
        double pitch=Math.toRadians(getMachineGunPitch(roof));
        return bodyVector(new Vec3(0,Math.sin(pitch),Math.cos(pitch))
                .yRot((float)-Math.toRadians(getMachineGunYaw(roof)))).normalize();
    }
    public Vec3 getMachineGunMuzzle(boolean roof) {
        Vec3 pivot=roof?ROOF_PIVOT.subtract(TURRET).yRot((float)-Math.toRadians(getTurretYaw()-getYRot())).add(TURRET):BOW_PIVOT;
        return position().add(bodyVector(pivot)).add(getMachineGunDirection(roof).scale(roof?ROOF_LENGTH:BOW_LENGTH));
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
    public boolean isFacingHullMachineGunArc(Player player) {
        return player != null && Math.abs(Mth.wrapDegrees(player.getYRot()-getYRot())) <= 12F;
    }
    public void fireMachineGun(Player player,boolean roof) {
        if(level().isClientSide || !canOperateMachineGun(player,roof))return;
        long now=level().getGameTime();
        if(!roof && !isFacingHullMachineGunArc(player)) {
            if(now>=nextFacingMessage) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("Hull MG: face forward (within 12 degrees of the hull)."),true);
                nextFacingMessage=now+20;
            }
            return;
        }
        int index=roof?0:1;
        if(now<nextMgShot[index])return;
        if(!consumeMachineGunRound(player)) {
            if(now>=nextEmptyMessage) {player.displayClientMessage(net.minecraft.network.chat.Component.literal("Machine guns: Empty (7.92 mm MG ammunition required)"),true);nextEmptyMessage=now+20;}
            return;
        }
        // Three shots per four ticks averages 900 rpm, independently limited per weapon.
        nextMgShot[index]=now+(++mgCadence[index]%3==0?2:1);
        Vec3 muzzle=getMachineGunMuzzle(roof);
        net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary.launch(level(),this,
                net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary.ROUND_792_MG,muzzle,getMachineGunDirection(roof));
        level().playSound(null,muzzle.x,muzzle.y,muzzle.z,net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,net.minecraft.sounds.SoundSource.NEUTRAL,.4F,1.8F);
        if(level() instanceof net.minecraft.server.level.ServerLevel server)
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,muzzle.x,muzzle.y,muzzle.z,1,0,0,0,0);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("RoofMgYaw",getMachineGunYaw(true));tag.putFloat("RoofMgPitch",getMachineGunPitch(true));
        tag.putFloat("BowMgYaw",getMachineGunYaw(false));tag.putFloat("BowMgPitch",getMachineGunPitch(false));
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ROOF_YAW,Mth.wrapDegrees(tag.getFloat("RoofMgYaw")));entityData.set(ROOF_PITCH,Mth.clamp(tag.getFloat("RoofMgPitch"),-10,80));
        entityData.set(BOW_YAW,Mth.clamp(tag.getFloat("BowMgYaw"),-12,12));entityData.set(BOW_PITCH,Mth.clamp(tag.getFloat("BowMgPitch"),-10,15));
    }
}
