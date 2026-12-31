package net.satinmeat750112.armsandarmistice.entity.custom;

import net.satinmeat750112.armsandarmistice.entity.seats.VehicleSeats;

import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;

/** A data-selected tank that reuses the Sherman's proven vehicle systems. */
public class TemplateTankEntity extends M4ShermanEntity {
    private static final EntityDataAccessor<Integer> TIGER_PAINT =
            SynchedEntityData.defineId(TemplateTankEntity.class, EntityDataSerializers.INT);

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TIGER_PAINT, 0);
    }

    public String getTextureName() {
        if (this instanceof MarkVEntity) return switch (entityData.get(TIGER_PAINT)) {
            case 1 -> "mark_v_gray";
            case 2 -> "mark_v_default";
            default -> "mark_v";
        };
        if (getType() == ModEntities.PANZER_IV_F2.get()) return switch (entityData.get(TIGER_PAINT)) {
            case 1 -> "panzer_iv_f2_desert"; case 2 -> "panzer_iv_f2_summer"; default -> "panzer_iv_f2";
        };
        return getVehicleId();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("TigerPaint", entityData.get(TIGER_PAINT));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        int paint = tag.getInt("TigerPaint");
        entityData.set(TIGER_PAINT, paint >= 0 && paint <= 2 ? paint : 0);
    }

    @Override public String[] finishes(){
        if(this instanceof MarkVEntity)return new String[]{"British","Gray","Original"};
        if(getType()==ModEntities.PANZER_IV_F2.get())return new String[]{"Standard","Desert","Summer"};
        return super.finishes();
    }
    @Override public void setFinish(int index){entityData.set(TIGER_PAINT,index);}
    @Override public int finish(){return entityData.get(TIGER_PAINT);}

    public TemplateTankEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    public String getModelName() { return getVehicleId(); }

    public String getVehicleId() {
        if (getType() == ModEntities.PANZER_IV_F2.get()) return "panzer_iv_f2";
        if (getType() == ModEntities.T34_85.get()) return "t34_85";
        if (getType() == ModEntities.T34_57.get()) return "t34_57";
        if (getType() == ModEntities.SDKFZ_234.get()) return "sdkfz_234";
        return "panzer_2c";
    }

    public String getRootBone() {
        return switch (getVehicleId()) {
            case "panzer_iv_f2" -> "panzer_iv";
            case "t34_85", "t34_57" -> "t34";
            case "sdkfz_234" -> "sdkfz251";
            case "panzer_2c" -> "panzer_2c";
            default -> "hull";
        };
    }

    public String getTurretBone() {
        return getVehicleId().equals("panzer_2c") ? "turret_hull" : "turret";
    }

    public String getGunBone() {
        return switch (getVehicleId()) {
            case "panzer_iv_f2" -> "main_gun";
            case "panzer_2c" -> "gun2";
            default -> "gun";
        };
    }

    /** Model coordinates after export centering, mirrored into Minecraft's forward axis. */
    protected net.minecraft.world.phys.Vec3 panzerPoint(net.minecraft.world.phys.Vec3 point) {
        var pivot = this instanceof TigerIIEntity ? PanzerIVHitboxes.TIGER_II_ROOT : new net.minecraft.world.phys.Vec3(0, 2.813438786884 / 16, 4.15 / 16);
        var relative = point.subtract(pivot).xRot((float)-Math.toRadians(getChassisPitch()));
        double roll = Math.toRadians(getChassisRoll());
        relative = new net.minecraft.world.phys.Vec3(relative.x * Math.cos(roll) - relative.y * Math.sin(roll),
                relative.x * Math.sin(roll) + relative.y * Math.cos(roll), relative.z);
        return relative.add(pivot).yRot((float)-Math.toRadians(getYRot())).add(position());
    }

    @Override
    public net.minecraft.world.phys.Vec3 getGunMuzzlePosition(float yaw, float pitch) {
        if (getType() != ModEntities.PANZER_IV_F2.get()) return super.getGunMuzzlePosition(yaw,pitch);
        var turret = new net.minecraft.world.phys.Vec3(0, 28.613438786884 / 16, -1.01 / 16);
        var gun = new net.minecraft.world.phys.Vec3(-.25986 / 16, 33.464938786884 / 16, 16.48646 / 16);
        // Authored muzzle Z=-79.87, elevation pivot Z=-30.28646.
        double elevation = Math.toRadians(pitch);
        var muzzle = gun.add(0,Math.sin(elevation)*49.58354/16,Math.cos(elevation)*49.58354/16);
        return panzerPoint(muzzle.subtract(turret).yRot((float)-Math.toRadians(yaw-getYRot())).add(turret));
    }

    @Override
    public net.minecraft.world.phys.Vec3 getGunDirection(float yaw, float pitch) {
        if (!(this instanceof TigerIIEntity) && getType() != ModEntities.PANZER_IV_F2.get()) return super.getGunDirection(yaw,pitch);
        double elevation=Math.toRadians(pitch);
        var direction=new net.minecraft.world.phys.Vec3(0,Math.sin(elevation),Math.cos(elevation))
                .yRot((float)-Math.toRadians(yaw-getYRot()));
        return panzerPoint(direction).subtract(panzerPoint(net.minecraft.world.phys.Vec3.ZERO)).normalize();
    }

    @Override
    public net.minecraft.world.phys.Vec3 getCommanderSeatPosition(float yaw) {
        var seat = switch (getVehicleId()) {
            case "panzer_iv_f2" -> new net.minecraft.world.phys.Vec3(0, 2.6, -.5);
            case "t34_85" -> new net.minecraft.world.phys.Vec3(-.4, 2.0, .35);
            case "sdkfz_234" -> new net.minecraft.world.phys.Vec3(-.35, 1.95, 0);
            default -> new net.minecraft.world.phys.Vec3(-.35, 1.85, 0);
        };
        var pivot = getVehicleId().equals("panzer_iv_f2")
                ? new net.minecraft.world.phys.Vec3(0, 28.613438786884/16, -1.01/16)
                : new net.minecraft.world.phys.Vec3(0, 1.5, 0);
        seat = seat.subtract(pivot).yRot((float)-Math.toRadians(yaw-getYRot())).add(pivot);
        return panzerPoint(seat);
    }

    @Override
    protected void positionRider(net.minecraft.world.entity.Entity rider, net.minecraft.world.entity.Entity.MoveFunction move) {
        if (getType()!=ModEntities.PANZER_IV_F2.get()) { super.positionRider(rider,move); return; }
        if (!hasPassenger(rider) || positionCommander(rider,move)) return;
        var seat=panzerPoint(isDriver(rider) ? new net.minecraft.world.phys.Vec3(-.55,1.45,1.5)
                : new net.minecraft.world.phys.Vec3(0,1.6,0));
        VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider,seat.x,seat.y+rider.getMyRidingOffset(),seat.z);
    }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        return getType()==ModEntities.PANZER_IV_F2.get()
                ? net.minecraft.world.entity.EntityDimensions.fixed(3.53F,3.1F) : super.getDimensions(pose);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("entity.arms_and_armistice." + getVehicleId());
    }
}
