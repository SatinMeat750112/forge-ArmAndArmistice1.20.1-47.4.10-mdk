package net.satinmeat750112.armsandarmistice.entity.custom;

import net.satinmeat750112.armsandarmistice.entity.seats.VehicleSeats;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import net.satinmeat750112.armsandarmistice.entity.constants.TankConstants;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class PolishWz37Entity extends Entity implements GeoEntity {
    private static final EntityDataAccessor<Boolean> DEPLOYED =
            SynchedEntityData.defineId(PolishWz37Entity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> GUN_YAW =
            SynchedEntityData.defineId(PolishWz37Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> GUN_PITCH =
            SynchedEntityData.defineId(PolishWz37Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> CARRIAGE_YAW =
            SynchedEntityData.defineId(PolishWz37Entity.class, EntityDataSerializers.FLOAT);
    private static final RawAnimation DEPLOY_ANIMATION =
            RawAnimation.begin().then("deploy", Animation.LoopType.HOLD_ON_LAST_FRAME);
    private static final RawAnimation FORWARD_ANIMATION = RawAnimation.begin().thenLoop("forward");
    private static final RawAnimation REVERSE_ANIMATION =
            RawAnimation.begin().thenLoop("reverse");
    // Sherman drive model scaled to a crew moving a roughly 370 kg field gun.
    private static final double FORWARD_SPEED = 0.055D;
    private static final double REVERSE_SPEED = -0.040D;
    private static final float STEERING_RATE = 0.80F;
    private static final double ACCELERATION = 0.004D;
    private static final double DECELERATION = 0.008D;
    // The model wheel axle is 4.11863 pixels forward of the root pivot.
    private static final double AXLE_FORWARD_OFFSET = 4.11863D / 16.0D;
    // Blockbench `player seat` coordinates supplied from the locator's
    // displayed Parent-space transform: [-4.688, 11.866, 6.421] pixels.
    private static final double GUNNER_MODEL_X = -4.688D / 16.0D;
    private static final double GUNNER_MODEL_Y = 11.866D / 16.0D;
    private static final double GUNNER_MODEL_Z = 6.421D / 16.0D;

    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
    private float driveSteeringInput;
    private float driveForwardInput;
    private int lastDriveInputTick = Integer.MIN_VALUE;
    private int fireCooldown;
    private float health = 45.0F;

    public PolishWz37Entity(EntityType<? extends PolishWz37Entity> type, Level level) {
        super(type, level);
        this.setMaxUpStep(0.6F);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DEPLOYED, false);
        this.entityData.define(GUN_YAW, 0.0F);
        this.entityData.define(GUN_PITCH, 0.0F);
        this.entityData.define(CARRIAGE_YAW, 0.0F);
    }

    public float getGunYaw() {
        return this.entityData.get(GUN_YAW);
    }

    public float getGunPitch() {
        return this.entityData.get(GUN_PITCH);
    }

    public boolean isDeployed() {
        return this.entityData.get(DEPLOYED);
    }

    public float getCarriageYaw() {
        return this.entityData.get(CARRIAGE_YAW);
    }

    public void setCarriageYaw(float yaw) {
        this.entityData.set(CARRIAGE_YAW, Mth.wrapDegrees(yaw));
    }

    public void receiveDriveInput(float steering, float forward) {
        this.driveSteeringInput = Mth.clamp(steering, -1.0F, 1.0F);
        this.driveForwardInput = Mth.clamp(forward, -1.0F, 1.0F);
        this.lastDriveInputTick = this.tickCount;
    }

    public void toggleDeployment(ServerPlayer player) {
        if (getFirstPassenger() != player) return;
        boolean deployed = !isDeployed();
        this.entityData.set(DEPLOYED, deployed);
        this.setDeltaMovement(Vec3.ZERO);
        this.level().playSound(null, blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE,
                SoundSource.BLOCKS, 1.0F, deployed ? 0.8F : 1.2F);
    }

    private float getBarrelHeading() {
        // The Blockbench barrel points north (local -Z). GeckoLib's entity
        // render transform already aligns that axis with Minecraft yaw.
        return getCarriageYaw();
    }

    @Override
    public void tick() {
        super.tick();
        VehicleGroundWear.tick(this);
        if (!this.level().isClientSide && fireCooldown > 0) fireCooldown--;

        Entity rider = getFirstPassenger();
        if (!this.level().isClientSide && rider instanceof Player player && isDeployed()) {
            this.entityData.set(GUN_YAW, Mth.clamp(
                    Mth.wrapDegrees(player.getYRot() - getBarrelHeading()), -10.0F, 10.0F));
            this.entityData.set(GUN_PITCH, Mth.clamp(-player.getXRot(), -8.0F, 15.0F));
        } else if (!this.level().isClientSide) {
            this.entityData.set(GUN_YAW, 0.0F);
            this.entityData.set(GUN_PITCH, 0.0F);
        }

        boolean recentInput = lastDriveInputTick >= 0 && tickCount - lastDriveInputTick <= 3;
        float steering = recentInput ? driveSteeringInput : 0.0F;
        float forward = recentInput ? driveForwardInput : 0.0F;

        if (rider instanceof Player && !isDeployed()) {
            rotateAroundAxle(-steering * STEERING_RATE);
        }

        double targetSpeed = 0.0D;
        if (rider instanceof Player && !isDeployed()) {
            if (forward > TankConstants.INPUT_MINIMUM) {
                targetSpeed = FORWARD_SPEED;
            } else if (forward < -TankConstants.INPUT_MINIMUM) {
                targetSpeed = REVERSE_SPEED;
            }
        }

        double speed = getSmoothSpeed(targetSpeed);
        double yaw = Math.toRadians(getCarriageYaw());
        double motionX = -Math.sin(yaw) * speed;
        double motionZ = Math.cos(yaw) * speed;
        double verticalMotion = onGround()
                ? 0.0D
                : Math.max(-0.5D, getDeltaMovement().y - 0.08D);

        setDeltaMovement(motionX, verticalMotion, motionZ);
        move(MoverType.SELF, getDeltaMovement());
    }

    /** Rotates the carriage about the wheel axle instead of orbiting its model origin. */
    private void rotateAroundAxle(float yawChange) {
        if (Math.abs(yawChange) <= TankConstants.INPUT_MINIMUM) return;

        double oldYaw = Math.toRadians(getCarriageYaw());
        double axleX = getX() - Math.sin(oldYaw) * AXLE_FORWARD_OFFSET;
        double axleZ = getZ() + Math.cos(oldYaw) * AXLE_FORWARD_OFFSET;

        setCarriageYaw(getCarriageYaw() + yawChange);

        double newYaw = Math.toRadians(getCarriageYaw());
        setPos(
                axleX + Math.sin(newYaw) * AXLE_FORWARD_OFFSET,
                getY(),
                axleZ - Math.cos(newYaw) * AXLE_FORWARD_OFFSET);
    }

    private double getSmoothSpeed(double targetSpeed) {
        double currentSpeed = Math.sqrt(
                getDeltaMovement().x * getDeltaMovement().x
                        + getDeltaMovement().z * getDeltaMovement().z);
        // Steering is stored on the rotating Blockbench carriage, so signed
        // speed must be measured against that heading as well. Using the
        // entity's fixed placement yaw makes forward motion appear reversed
        // after the carriage turns beyond 90 degrees and stalls acceleration.
        double yaw = Math.toRadians(getCarriageYaw());

        if (getDeltaMovement().x * -Math.sin(yaw)
                + getDeltaMovement().z * Math.cos(yaw) < 0.0D) {
            currentSpeed = -currentSpeed;
        }

        if (currentSpeed < targetSpeed) {
            return Math.min(targetSpeed, currentSpeed + ACCELERATION);
        }
        if (currentSpeed > targetSpeed) {
            return Math.max(targetSpeed, currentSpeed - DECELERATION);
        }
        return currentSpeed;
    }

    @Override
    public @NotNull InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (this.level().isClientSide) return InteractionResult.SUCCESS;
        if (player.isShiftKeyDown() && !isDeployed() && getPassengers().isEmpty()) {
            player.addItem(new ItemStack(Moditems.POLISH_WZ_37.get()));
            discard();
            return InteractionResult.CONSUME;
        }
        if (getPassengers().isEmpty()) {
            player.startRiding(this);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected boolean canAddPassenger(@NotNull Entity passenger) {
        return passenger instanceof Player && getPassengers().isEmpty();
    }

    @Override
    protected void positionRider(@NotNull Entity rider, @NotNull MoveFunction moveFunction) {
        if (!hasPassenger(rider)) return;
        double yaw = getBarrelHeading() * Mth.DEG_TO_RAD;
        // Match GeckoLib's model-to-world handedness: model -Z is forward
        // and model X is mirrored by the entity renderer.
        double xOffset = -Math.cos(yaw) * GUNNER_MODEL_X
                + Math.sin(yaw) * GUNNER_MODEL_Z;
        double zOffset = -Math.sin(yaw) * GUNNER_MODEL_X
                - Math.cos(yaw) * GUNNER_MODEL_Z;
        VehicleSeats.place(this, getPassengers().indexOf(rider), moveFunction, rider,
                getX() + xOffset,
                getY() + GUNNER_MODEL_Y,
                getZ() + zOffset);
    }

    public void fire(ServerPlayer player) {
        if (getFirstPassenger() != player || !isDeployed() || fireCooldown > 0) return;
        if (!player.getAbilities().instabuild) {
            boolean loaded = false;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (stack.is(Moditems.WZ37_AP_ROUND.get())) {
                    stack.shrink(1);
                    loaded = true;
                    break;
                }
            }
            if (!loaded) return;
        }

        double yaw = (getBarrelHeading() + getGunYaw()) * Mth.DEG_TO_RAD;
        double pitch = getGunPitch() * Mth.DEG_TO_RAD;
        Vec3 direction = new Vec3(-Math.sin(yaw) * Math.cos(pitch),
                Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        // Blockbench gun_tip locator relative to the model root pivot:
        // 33.829 pixels forward and 14.541 pixels above the entity origin.
        Vec3 muzzle = position().add(direction.scale(33.829D / 16.0D))
                .add(0.0D, 14.541D / 16.0D, 0.0D);
        net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary.launch(level(), player,
                net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary.WZ37_AP, muzzle, direction);
        level().playSound(null, muzzle.x, muzzle.y, muzzle.z, SoundEvents.GENERIC_EXPLODE,
                SoundSource.PLAYERS, 2.0F, 1.35F);
        fireCooldown = 40;
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (!net.satinmeat750112.armsandarmistice.claims.Territories.build(level(), blockPosition(), source.getEntity())) return false;
        if (this.level().isClientSide || isRemoved()) return false;
        health -= amount;
        if (health <= 0.0F) {
            discard();
            level().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level(), getX(), getY(), getZ(),
                    new ItemStack(Moditems.POLISH_WZ_37.get())));
        }
        return true;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        this.entityData.set(DEPLOYED, tag.getBoolean("Deployed"));
        setCarriageYaw(tag.contains("CarriageYaw") ? tag.getFloat("CarriageYaw") : getYRot());
        this.health = tag.contains("Health") ? tag.getFloat("Health") : 45.0F;
        this.fireCooldown = tag.getInt("FireCooldown");
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        tag.putBoolean("Deployed", isDeployed());
        tag.putFloat("CarriageYaw", getCarriageYaw());
        tag.putFloat("Health", health);
        tag.putInt("FireCooldown", fireCooldown);
    }

    @Override
    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "deploy_controller", 0,
                event -> isDeployed()
                        ? event.setAndContinue(DEPLOY_ANIMATION)
                        : PlayState.STOP));
        controllers.add(new AnimationController<>(this, "wheel_controller", 2, event -> {
            double horizontalSpeed = getDeltaMovement().horizontalDistance();
            if (isDeployed() || horizontalSpeed < 0.002D) return PlayState.STOP;
            double yaw = Math.toRadians(getCarriageYaw());
            double signedSpeed = getDeltaMovement().x * -Math.sin(yaw)
                    + getDeltaMovement().z * Math.cos(yaw);
            double animationSpeed = Mth.clamp(horizontalSpeed / FORWARD_SPEED, 0.25D, 1.25D);
            event.getController().setAnimationSpeed(animationSpeed);
            return event.setAndContinue(signedSpeed >= 0.0D ? FORWARD_ANIMATION : REVERSE_ANIMATION);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animationCache;
    }

}
