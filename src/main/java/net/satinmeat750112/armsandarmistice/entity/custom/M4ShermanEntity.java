package net.satinmeat750112.armsandarmistice.entity.custom;

import net.satinmeat750112.armsandarmistice.entity.seats.VehicleSeats;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkHooks;
import net.satinmeat750112.armsandarmistice.menu.M4ShermanMenu;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import net.satinmeat750112.armsandarmistice.item.FuelCans;
import net.minecraft.sounds.SoundSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.AbstractGlassBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.entity.constants.TankConstants;
import net.satinmeat750112.armsandarmistice.sound.ModSounds;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public class M4ShermanEntity extends Animal implements GeoEntity, MenuProvider {

    private final AnimatableInstanceCache cache =
            GeckoLibUtil.createInstanceCache(this);

    private static final EntityDataAccessor<Integer> BROKEN_PARTS =
            SynchedEntityData.defineId(M4ShermanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> CLIENT_STEER =
            SynchedEntityData.defineId(
                    M4ShermanEntity.class,
                    EntityDataSerializers.FLOAT
            );
    private static final EntityDataAccessor<Float> DRIVE_SPEED =
            SynchedEntityData.defineId(M4ShermanEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> FUEL_LEVEL =
            SynchedEntityData.defineId(M4ShermanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ENGINE_RUNNING =
            SynchedEntityData.defineId(M4ShermanEntity.class, EntityDataSerializers.BOOLEAN);

    // World-space yaw of the turret.
    private static final EntityDataAccessor<Float> TURRET_YAW =
            SynchedEntityData.defineId(
                    M4ShermanEntity.class,
                    EntityDataSerializers.FLOAT
            );

    private static final EntityDataAccessor<Float> GUN_PITCH =
            SynchedEntityData.defineId(
                    M4ShermanEntity.class,
                    EntityDataSerializers.FLOAT
            );

    // Visual hull pitch used by the GeckoLib model while climbing/descending.
    private static final EntityDataAccessor<Float> CHASSIS_PITCH =
            SynchedEntityData.defineId(
                    M4ShermanEntity.class,
                    EntityDataSerializers.FLOAT
            );
    private static final EntityDataAccessor<Float> CHASSIS_ROLL =
            SynchedEntityData.defineId(
                    M4ShermanEntity.class,
                    EntityDataSerializers.FLOAT
            );

    private static final EntityDataAccessor<Boolean> COMMANDER_GUN_ENABLED =
            SynchedEntityData.defineId(M4ShermanEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> COMMANDER_INSIDE =
            SynchedEntityData.defineId(M4ShermanEntity.class, EntityDataSerializers.BOOLEAN);
    private java.util.UUID commanderRider;
    private float previousCommanderYaw;
    private int lastHatchToggle = -10;
    private static final EntityDataAccessor<Boolean> GUNNER_POSITION =
            SynchedEntityData.defineId(M4ShermanEntity.class, EntityDataSerializers.BOOLEAN);

    private static final int MAX_PASSENGERS = 1;

    private static final double MAX_HEALTH = 150.0D;
    private static final float TOTAL_COMPONENT_HEALTH = 440.0F;
    private static final double MOVEMENT_SPEED = 0.35D;
    private static final double KNOCKBACK_RESISTANCE = 1.0D;
        private static final int MAIN_GUN_COOLDOWN_TICKS = 200;


    // Gun bone pivot measured from the supplied Blockbench model.
    private static final double GUN_PIVOT_X = (0.55D - 0.1046D) / 16.0D;
    private static final double GUN_PIVOT_Y = (37.66D - 5.14974D) / 16.0D;
    private static final double GUN_PIVOT_Z = (-14.78D + 26.14896D) / 16.0D;

    // Calibrated to the actual turret pivot in the supplied geo model.
    // Model coordinates are pixels and GeckoLib renders them at 1/16 block scale.
    private static final double TURRET_PIVOT_X = -0.39225D / 16.0D;
    private static final double TURRET_PIVOT_Y = (29.55229D - 5.14974D) / 16.0D;
    private static final double TURRET_PIVOT_Z = (0.27743D + 26.14896D) / 16.0D;
    // The damage box uses the turret bone's actual model-space pivot.
    private static final double TURRET_HITBOX_PIVOT_Z = 0.27743D / 16.0D;
    private static final double GUN_MUZZLE_LENGTH = 1.55D;

    // Degrees per tick. Increase for a faster turret.
    private float previousTurretHullYaw;
    private boolean turretHullYawInitialized;
    private float turretVelocity;
    private float elevationVelocity;
    private float visualYaw, previousVisualYaw, visualPitch, previousVisualPitch;
    private boolean visualTurretInitialized;
    private Vec3 previousCommanderView, currentCommanderView;

    /** Gameplay profiles in degrees per second; these are not historical specifications. */
    protected float getTurretTraverseRate() {
        if (this instanceof TemplateTankEntity tank) {
            return switch (tank.getVehicleId()) {
                case "tiger_ii", "tiger_h1_var2" -> 14.0F;
                case "panzer_iv_f2" -> 18.0F;
                case "t34_57", "t34_85" -> 24.0F;
                case "sdkfz_234" -> 22.0F;
                default -> 20.0F;
            };
        }
        return 25.0F;
    }

    public float getRenderedTurretYaw(float partialTick) {
        return visualTurretInitialized ? Mth.rotLerp(partialTick, previousVisualYaw, visualYaw) : getTurretYaw();
    }

    public float getRenderedGunPitch(float partialTick) {
        return visualTurretInitialized ? Mth.lerp(partialTick, previousVisualPitch, visualPitch) : getGunPitch();
    }

    public float getRenderedTurretRelativeYaw(float partialTick) {
        return Mth.wrapDegrees(getRenderedTurretYaw(partialTick)
                - Mth.rotLerp(partialTick, this.yRotO, getYRot()));
    }

    private void updateVisualTurret() {
        if (!visualTurretInitialized) {
            visualYaw = getTurretYaw(); visualPitch = getGunPitch();
            visualTurretInitialized = true;
        }
        previousVisualYaw = visualYaw; previousVisualPitch = visualPitch;
        // Interpolate authoritative updates; never write predicted angles into synced data.
        visualYaw = getTurretYaw(); visualPitch = getGunPitch();
        Vec3 view = getCommanderViewPosition(visualYaw);
        previousCommanderView = currentCommanderView == null ? view : currentCommanderView;
        currentCommanderView = view;
        if (previousCommanderView.distanceToSqr(view) > 64.0D) previousCommanderView = view;
    }

    public Vec3 getRenderedCommanderViewPosition(float partialTick) {
        return currentCommanderView == null ? getCommanderViewPosition(getTurretYaw())
                : previousCommanderView.lerp(currentCommanderView, partialTick);
    }

    private static float traverseVelocity(float error, float velocity, float speed, float acceleration) {
        float brakingSpeed = (float) Math.sqrt(2.0F * acceleration * Math.abs(error));
        float requested = Math.copySign(Math.min(speed, brakingSpeed), error);
        float result = Mth.approach(velocity, requested, acceleration);
        // Clamp the last step at the target, without crossing it or wrapping the long way.
        if (Math.signum(result) == Math.signum(error) && Math.abs(result) >= Math.abs(error)) return error;
        return result;
    }


    // Mechanical gun limits. Positive = elevation, negative = depression.
    private static final float MIN_GUN_PITCH = -8.0F;
    private static final float MAX_GUN_PITCH = 20.0F;

    // Hill-climbing / terrain-following settings.
    private static final double MAX_CLIMB_HEIGHT = 1.25D;
    // The wartime M4 specification lists a 60% grade (about 31 degrees).
    private static final double MAX_CLIMB_ANGLE = 31.0D;
    private static final double MAX_VERTICAL_STEP_PER_TICK = 0.18D;
    // Place the entity origin directly on the sampled terrain surface.
    private static final double GROUND_CLEARANCE = 0.00D;
    private static final double TERRAIN_SAMPLE_FRONT = 2.35D;
    private static final double TERRAIN_SAMPLE_REAR = -2.05D;
    private static final float CHASSIS_PITCH_SMOOTHING = 2.5F;
    private static final float CHASSIS_ROLL_SMOOTHING = 2.5F;

    // Tight vehicle-local hitboxes.
    public static final double HULL_HALF_WIDTH = 1.30D;
    public static final double HULL_MIN_Z = -2.50D;
    public static final double HULL_MAX_Z = 3.20D;
    public static final double HULL_MIN_Y = 0.43D;
    public static final double HULL_MAX_Y = 2.62D;

    // Track boxes sit outside the hull and follow the visible track runs.
    public static final double TRACK_HALF_WIDTH = 0.17D;
    public static final double TRACK_CENTER_X = 1.22D;
    public static final double TRACK_MIN_Z = -2.50D;
    public static final double TRACK_MAX_Z = 3.20D;
    public static final double TRACK_MIN_Y = 0.18D;
    public static final double TRACK_MAX_Y = 0.95D;

    // Rear engine deck.
    public static final double ENGINE_HALF_WIDTH = 1.05D;
    public static final double ENGINE_MIN_Z = 2.30D;
    public static final double ENGINE_MAX_Z = 3.20D;
    public static final double ENGINE_MIN_Y = 1.48D;
    public static final double ENGINE_MAX_Y = 2.52D;

    // Turret OBB rotates with the turret, not the hull.
    public static final double TURRET_HALF_WIDTH = 1.16D;
    public static final double TURRET_HALF_LENGTH = 1.03D;
    public static final double TURRET_CENTER_Z = -0.45D;
    public static final double TURRET_MIN_Y = 1.67D;
    public static final double TURRET_MAX_Y = 3.70D;

    // Gun/mantlet hitbox is aligned to the actual gun pitch instead of being
    // a fixed horizontal box. The breech is included slightly behind the pivot.
    public static final double GUN_HALF_WIDTH = 0.12D;
    public static final double GUN_HALF_HEIGHT = 0.12D;
    public static final double GUN_REAR_LENGTH = 0.30D;
    public static final double GUN_BARREL_LENGTH = 1.55D;

    // Sloped front armor region.
    public static final double FRONT_ARMOR_HALF_WIDTH = 1.38D;
    public static final double FRONT_ARMOR_MIN_Z = -2.30D;
    public static final double FRONT_ARMOR_MAX_Z = -1.00D;
    public static final double FRONT_ARMOR_MIN_Y = 0.28D;
    public static final double FRONT_ARMOR_MAX_Y = 2.32D;
    public static final double FRONT_ARMOR_SLOPE_DEGREES = -22.5D;

    // Model-space hull dimensions used by getDimensions().
    public static final double VEHICLE_HALF_WIDTH = HULL_HALF_WIDTH;
    public static final double VEHICLE_MIN_Z = HULL_MIN_Z;
    public static final double VEHICLE_MAX_Z = HULL_MAX_Z;
    public static final double VEHICLE_HEIGHT = HULL_MAX_Y;
    public static final double VEHICLE_LENGTH = VEHICLE_MAX_Z - VEHICLE_MIN_Z;

    /*
     * These names match the animation keys supplied by you.
     */
    protected static final RawAnimation FORWARD_ANIM =
            RawAnimation.begin().thenLoop("forward_animation");

    protected static final RawAnimation BACKWARD_ANIM =
            RawAnimation.begin().thenLoop("reverse_animation");

    protected static final RawAnimation IDLE_ANIM =
            RawAnimation.begin().thenLoop("idle_animation");

    private Player controllingPassenger;
    private float serverSteeringInput;
    private float serverForwardInput;
    private int lastDriveInputTick = Integer.MIN_VALUE;
    private static final int FUEL_TRANSFER_INTERVAL_TICKS = 4;
    private static final int IDLE_FUEL_INTERVAL_TICKS = 30 * 20;
    private static final double TRAVEL_BLOCKS_PER_FUEL = 10.0D;
    private int fuelTransferCooldown;
    private int idleFuelTicks;
    private double fuelTravelDistance;
    private double lastFuelX;
    private double lastFuelZ;
    private boolean fuelPositionInitialized;

    private int lastObstacleClearTick = Integer.MIN_VALUE;

    public void receiveDriveInput(float steering, float forward) {
        if (!Float.isFinite(steering) || !Float.isFinite(forward)) return;
        this.serverSteeringInput = Mth.clamp(steering, -1.0F, 1.0F);
        this.serverForwardInput = Mth.clamp(forward, -1.0F, 1.0F);
        this.lastDriveInputTick = this.tickCount;
        tryClearObstacles();
    }
    private static final EntityDataAccessor<Integer> GUN_RELOAD_REMAINING =
            SynchedEntityData.defineId(M4ShermanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GUN_RELOAD_TOTAL =
            SynchedEntityData.defineId(M4ShermanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> GUN_HAS_AMMO =
            SynchedEntityData.defineId(M4ShermanEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HE_SELECTED = SynchedEntityData.defineId(M4ShermanEntity.class, EntityDataSerializers.BOOLEAN);
    public boolean isHESelected() { return entityData.get(HE_SELECTED) && ProjectileLibrary.highExplosiveFor(getMainGunProjectile())!=null; }
    public net.satinmeat750112.armsandarmistice.projectile.ProjectileDefinition getSelectedMainGunProjectile() {
        var standard=getMainGunProjectile();return isHESelected()?ProjectileLibrary.highExplosiveFor(standard):standard;
    }
    public net.minecraft.world.item.Item getSelectedMainGunAmmunition() {
        return isHESelected()?getSelectedMainGunProjectile().ammunition().get():getMainGunAmmunition();
    }
    public boolean acceptsMainGunAmmo(ItemStack stack) {
        var he=ProjectileLibrary.highExplosiveFor(getMainGunProjectile());
        return stack.is(getMainGunAmmunition()) || (he!=null && stack.is(he.ammunition().get()));
    }
    public void toggleHE(Player player) {
        if(level().isClientSide || !isAlive() || player.getVehicle()!=this || !canOperateMainGun(player))return;
        if(ProjectileLibrary.highExplosiveFor(getMainGunProjectile())==null) {player.displayClientMessage(Component.literal("This weapon does not support HE ammunition."),true);return;}
        if(fireCooldownTicks>0) {player.displayClientMessage(Component.literal("Finish reloading before changing ammunition."),true);return;}
        entityData.set(HE_SELECTED,!isHESelected());syncMainGunStatus();
        player.displayClientMessage(Component.literal(isHESelected()?"HE ammunition selected":"Standard ammunition selected"),true);
    }
    protected int fireCooldownTicks = 0;
    private int mainGunReloadTotal;
    public int getMainGunReloadRemaining() { return entityData.get(GUN_RELOAD_REMAINING); }
    public int getMainGunReloadPercent() {
        int total = Math.max(1, entityData.get(GUN_RELOAD_TOTAL));
        return Mth.clamp((total - getMainGunReloadRemaining()) * 100 / total, 0, 100);
    }
    public boolean hasMainGunAmmo(Player player) {
        return entityData.get(GUN_HAS_AMMO)
                || playerHasMainGunAmmo(player);
    }
    private boolean ammunitionDirty=true,cachedHasAmmunition;
    private net.minecraft.world.item.Item cachedAmmunitionType;
    private void syncMainGunStatus() {
        var selected=getSelectedMainGunAmmunition();
        if(ammunitionDirty||cachedAmmunitionType!=selected){
            cachedAmmunitionType=selected;cachedHasAmmunition=false;
            for(int i=0;i<tankInventory.getContainerSize();i++)if(isMainGunAmmo(tankInventory.getItem(i))){cachedHasAmmunition=true;break;}
            ammunitionDirty=false;
        }
        entityData.set(GUN_HAS_AMMO,cachedHasAmmunition);
        entityData.set(GUN_RELOAD_REMAINING, fireCooldownTicks);
        entityData.set(GUN_RELOAD_TOTAL, Math.max(mainGunReloadTotal, fireCooldownTicks));
    }

    private static final int TANK_INVENTORY_SIZE = M4ShermanMenu.VEHICLE_SLOT_COUNT;
    private static final int MENU_DATA_COUNT = 7;
    private final SimpleContainer tankInventory = new SimpleContainer(TANK_INVENTORY_SIZE);
    private final ContainerData menuData = new ContainerData() {
        @Override
        public int get(int index) {
            if (index < 0 || index >= MENU_DATA_COUNT) return 0;
            return index == 6 ? getFuelPercent() : getMenuComponentPercent(index);
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return MENU_DATA_COUNT;
        }
    };

    private final Map<HitboxPart, Float> componentHealth =
            new EnumMap<>(HitboxPart.class);

    public M4ShermanEntity(
            net.minecraft.world.entity.EntityType<? extends Animal> entityType,
            Level level
    ) {
        super(entityType, level);
        tankInventory.addListener(container->ammunitionDirty=true);
        // Let Minecraft's collision solver carry the hull over a full block.
        // Terrain following below handles the gradual visual rise and descent.
        this.setMaxUpStep((float) MAX_CLIMB_HEIGHT);
        resetComponentHealth();
    }

    public static AttributeSupplier setAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED)
                .add(Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, ProjectileLibrary.SHELL_75MM.damage())
                .build();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HE_SELECTED,false);
        this.entityData.define(GUN_RELOAD_REMAINING, 0);
        this.entityData.define(GUN_RELOAD_TOTAL, 0);
        this.entityData.define(GUN_HAS_AMMO, false);
        entityData.define(BROKEN_PARTS,0);
        this.entityData.define(CLIENT_STEER, 0.0F);
        this.entityData.define(GUNNER_POSITION, false);
        this.entityData.define(COMMANDER_INSIDE, false);
        this.entityData.define(COMMANDER_GUN_ENABLED, true);
        this.entityData.define(DRIVE_SPEED, 0.0F);
        this.entityData.define(FUEL_LEVEL, 0);
        this.entityData.define(ENGINE_RUNNING, false);
        this.entityData.define(TURRET_YAW, this.getYRot());
        this.entityData.define(GUN_PITCH, 0.0F);
        this.entityData.define(CHASSIS_PITCH, 0.0F);
        this.entityData.define(CHASSIS_ROLL, 0.0F);
    }

    public float getClientSteer() {
        return this.entityData.get(CLIENT_STEER);
    }

    public float getDriveSpeed() {
        return this.entityData.get(DRIVE_SPEED);
    }

    public boolean isEngineRunning() {
        return this.entityData.get(ENGINE_RUNNING);
    }

    public void toggleEngine() {
        if (isEngineRunning()) {
            stopEngine(true);
            return;
        }
        if (getFuelPercent() > 0
                && !isComponentDestroyed(HitboxPart.ENGINE)
                && !isDeeplySubmerged()) {
            this.entityData.set(ENGINE_RUNNING, true);
        }
    }

    private void stopEngine(boolean playShutdownSound) {
        if (!isEngineRunning()) return;
        this.entityData.set(ENGINE_RUNNING, false);
        this.serverForwardInput = 0.0F;
        this.serverSteeringInput = 0.0F;
        this.entityData.set(DRIVE_SPEED, 0.0F);
        if (playShutdownSound && !this.level().isClientSide) {
            this.level().playSound(null, this.blockPosition(),
                    ModSounds.M4_SHERMAN_ENGINE_OFF.get(), SoundSource.NEUTRAL,
                    1.15F, 1.0F);
        }
    }

    public float getTurretYaw() {
        return this.entityData.get(TURRET_YAW);
    }

    public void setTurretYaw(float yaw) {
        this.entityData.set(TURRET_YAW, Mth.wrapDegrees(yaw));
    }

    /**
     * Turret rotation relative to the hull.
     * Use this value for the GeckoLib turret bone.
     */
    public float getTurretRelativeYaw() {
        return Mth.wrapDegrees(this.getTurretYaw() - this.getYRot());
    }

    public float getGunPitch() {
        return this.entityData.get(GUN_PITCH);
    }

    protected float getMaximumGunPitch() { return MAX_GUN_PITCH; }

    private void setGunPitch(float pitch) {
        float safeMinimum = getSafeGunDepression();
        this.entityData.set(
                GUN_PITCH,
                Mth.clamp(pitch, safeMinimum, getMaximumGunPitch())
        );
    }

    public float getChassisPitch() {
        return this.entityData.get(CHASSIS_PITCH);
    }
    public float getChassisRoll() {
        return this.entityData.get(CHASSIS_ROLL);
    }

    /** Sets chassis roll without applying an artificial roll limit. */
    public void setChassisRoll(float roll) {
        this.entityData.set(CHASSIS_ROLL, roll);
    }

    private void setChassisPitch(float pitch) {
        this.entityData.set(CHASSIS_PITCH, Mth.clamp(pitch, (float) -MAX_CLIMB_ANGLE, (float) MAX_CLIMB_ANGLE));
    }

    /**
     * Reduces depression when the turret is pointing over the rear deck.
     * This prevents the gun from passing down through the turret/hull.
     */
    protected float getSafeGunDepression() {
        float relativeYaw = Math.abs(getTurretRelativeYaw());
        float rearFactor = (1.0F - Mth.cos(relativeYaw * Mth.DEG_TO_RAD)) * 0.5F;

        // Full depression at the front; progressively less depression toward the rear.
        return Mth.lerp(rearFactor, MIN_GUN_PITCH, -2.0F);
    }

    @Override
    public @NotNull InteractionResult mobInteract(
            @NotNull Player player,
            @NotNull InteractionHand hand
    ) {
        if (this.level().isClientSide) {
            return InteractionResult.sidedSuccess(true);
        }

        // Shift-right-click opens the tank inventory. This is checked before
        // mounting/firing so the inventory is always accessible.
        if (player.isShiftKeyDown()) {
            if (isVehicle()) {
                player.displayClientMessage(Component.literal("Vehicle inventory is locked while occupied."), true);
                return InteractionResult.FAIL;
            }
            if (player instanceof ServerPlayer serverPlayer) {
                NetworkHooks.openScreen(serverPlayer, this, buffer -> buffer.writeInt(this.getId()));
            }
            return InteractionResult.SUCCESS;
        }

        // The first normal interaction mounts the single gunner.
        if (this.getFirstPassenger() != player) {
            if (!this.getPassengers().isEmpty()) {
                return InteractionResult.PASS;
            }
            player.startRiding(this);
            return InteractionResult.SUCCESS;
        }

        // While seated, a normal right-click fires the main gun.
        // The player does not need to hold Flint and Steel anymore.
        // Ammunition is still checked/consumed by fireMainGun().
        if (hand == InteractionHand.MAIN_HAND) {
            fireMainGun(player);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public void tick() {
        if (!level().isClientSide && !turretHullYawInitialized) {
            previousTurretHullYaw = getYRot();
            turretHullYawInitialized = true;
        }
        super.tick();
        VehicleGroundWear.tick(this);
        updateAnimationMovement();

        // Also handle existing saved tanks whose critical armor is already depleted.
        if (!isAlive()) return;

        if (!this.level().isClientSide) {
            processFueling();
            processFuelConsumption();
            if (isEngineRunning() && (getFuelPercent() <= 0
                    || isComponentDestroyed(HitboxPart.ENGINE)
                    || isDeeplySubmerged())) {
                stopEngine(true);
            }
        }

        if (this.fireCooldownTicks > 0) {
            this.fireCooldownTicks--;
        }

        if (!level().isClientSide) syncMainGunStatus();
        LivingEntity passenger = this.getControllingPassenger();

        if (passenger instanceof Player player) {
            this.controllingPassenger = player;
        } else {
            this.controllingPassenger = null;
        }

        if (!level().isClientSide) {
            if (getFirstPassenger() instanceof Player gunner && canOperateMainGun(gunner)
                    && !isComponentDestroyed(HitboxPart.TURRET)) {
                updateTurretFromCursor(gunner);
            } else {
                // No operator (including commander gun OFF): carry the locked turret
                // with the hull instead of maintaining its last world-space bearing.
                setTurretYaw(getTurretYaw() + Mth.wrapDegrees(getYRot() - previousTurretHullYaw));
                turretVelocity = elevationVelocity = 0.0F;
            }
            previousTurretHullYaw = getYRot();
        } else {
            updateVisualTurret();
        }
        updateVehicleBoundingBox();

        // Run on the logical server even when vanilla collision has already
        // stopped travel() at a wall. The rider packet supplies current input.
        tryClearObstacles();
    }

    /**
     * Uses the player's actual view/cursor direction rather than the player's
     * body rotation. This lets the player look left/right without turning
     * the Sherman hull.
     */
    private void updateTurretFromCursor(Player player) {
        if (level().isClientSide || !canOperateMainGun(player)) {
            turretVelocity = elevationVelocity = 0.0F;
            return;
        }
        Vec3 look = player.getViewVector(1.0F);

        if (look.lengthSqr() < 1.0E-8D) {
            return;
        }

        // Match the turret's yaw convention to the player's view direction.
        // The +180 offset made mouse/cursor movement appear reversed.
        float targetYaw =
                Mth.wrapDegrees(
                        (float) (Mth.atan2(-look.x, look.z) * Mth.RAD_TO_DEG)
                );

        float yawError = Mth.wrapDegrees(targetYaw - getTurretYaw());
        float yawSpeed = getTurretTraverseRate() / 20.0F;
        turretVelocity = traverseVelocity(yawError, turretVelocity, yawSpeed, yawSpeed / 8.0F);
        setTurretYaw(getTurretYaw() + turretVelocity);

        if(isComponentDestroyed(HitboxPart.GUN)){elevationVelocity=0;return;}
        float targetPitch = Mth.clamp(-player.getXRot(), getSafeGunDepression(), getMaximumGunPitch());
        float pitchError = targetPitch - getGunPitch();
        elevationVelocity = traverseVelocity(pitchError, elevationVelocity, 0.5F, 0.075F);
        float oldPitch = getGunPitch();
        setGunPitch(oldPitch + elevationVelocity);
        if (Math.abs(getGunPitch() - oldPitch - elevationVelocity) > 0.001F) elevationVelocity = 0.0F;
    }

    /** The current occupant may switch between driver and gunner positions. */
    public boolean isCrewMember(Entity entity) {
        return entity instanceof Player && entity.isAlive()
                && entity.getVehicle() == this && this.getFirstPassenger() == entity;
    }

    public boolean isGunner(Entity entity) {
        return isCrewMember(entity) && entityData.get(GUNNER_POSITION);
    }

    public boolean isDriver(Entity entity) {
        return isCommander(entity);
    }

    public boolean isCommander(Entity entity) {
        return isCrewMember(entity) && !entityData.get(GUNNER_POSITION);
    }

    /** Shared client/server control permission; vacant tanks never receive aim or fire input. */
    public boolean canOperateMainGun(Player player) {
        if (player == null || player.isSpectator() || !isCrewMember(player)) return false;
        if (isGunner(player)) return true;
        if (!isCommander(player) || !entityData.get(COMMANDER_GUN_ENABLED)) return false;
        // Keep the exposed commander's handheld weapon controls independent.
        var held = player.getMainHandItem().getItem();
        return isCommanderInside() || !(held instanceof net.satinmeat750112.armsandarmistice.item.Colt1911Item
                || held instanceof net.satinmeat750112.armsandarmistice.item.Model10Item
                || held instanceof net.satinmeat750112.armsandarmistice.item.M16Item
                || held instanceof net.satinmeat750112.armsandarmistice.item.Kar98kItem);
    }

    public void toggleCommanderGun(Player player) {
        if (level().isClientSide || !isCommander(player)) return;
        boolean enabled = !entityData.get(COMMANDER_GUN_ENABLED);
        entityData.set(COMMANDER_GUN_ENABLED, enabled);
        turretVelocity = elevationVelocity = 0.0F;
        player.displayClientMessage(Component.literal("Commander tank gun: " + (enabled ? "ON" : "OFF")), true);
    }

    public boolean isCommanderInside() { return entityData.get(COMMANDER_INSIDE); }

    public boolean isEnclosedCrew(Entity entity) {
        return isGunner(entity) || (isCommander(entity) && isCommanderInside());
    }

    public void toggleCommanderHatch(Player player) {
        if (level().isClientSide || !isCommander(player) || tickCount - lastHatchToggle < 4) return;
        lastHatchToggle = tickCount;
        entityData.set(COMMANDER_INSIDE, !isCommanderInside());
        player.displayClientMessage(Component.literal(isCommanderInside()
                ? "Commander inside â€” Space to open hatch" : "Commander outside â€” Space to close hatch"), true);
    }

    /** Turret-mounted cupola point; models override this to retain their authored placement. */
    public Vec3 getCommanderSeatPosition(float turretYaw) {
        Vec3 point = new Vec3(-8.925D / 16.0D, 41.575D / 16.0D, -2.575D / 16.0D);
        Vec3 pivot = new Vec3(TURRET_PIVOT_X, TURRET_PIVOT_Y, TURRET_HITBOX_PIVOT_Z);
        point = point.subtract(pivot).yRot((float)-Math.toRadians(turretYaw-getYRot())).add(pivot);
        return localToWorld(point.x, point.y, point.z, getYRot());
    }

    public Vec3 getCommanderViewPosition(float turretYaw) {
        return getCommanderSeatPosition(turretYaw).add(0, 0.45D, 0);
    }

    protected boolean positionCommander(Entity rider, Entity.MoveFunction move) {
        if (!isCommander(rider)) { commanderRider = null; return false; }
        Vec3 seat = getCommanderSeatPosition(getTurretYaw());
        VehicleSeats.place(this, getPassengers().indexOf(rider), move, rider, seat.x, seat.y + rider.getMyRidingOffset() - (isCommanderInside() ? 1.35D : 0), seat.z);
        Vec3 facing = getGunDirection(getTurretYaw(), 0);
        float yaw = (float)Math.toDegrees(Math.atan2(-facing.x, facing.z));
        // Do not rotate the aim input with the turret it is commanding: that creates
        // a feedback loop where the turret chases a target that keeps moving.
        if (rider.getUUID().equals(commanderRider)
                && (!(rider instanceof Player player) || !canOperateMainGun(player))) {
            float delta = Mth.wrapDegrees(yaw - previousCommanderYaw);
            rider.setYRot(rider.getYRot() + delta);
            if (rider instanceof LivingEntity living) {
                living.setYHeadRot(living.getYHeadRot() + delta);
            }
        }
        if (rider instanceof LivingEntity living) {
            living.setYBodyRot(yaw);
        }
        commanderRider = rider.getUUID(); previousCommanderYaw = yaw;
        return true;
    }

    /** Directional sight requests are idempotent, including repeated scroll events before synchronization. */
    public void setGunnerSight(Player player, boolean enabled) {
        if(level().isClientSide || !isAlive() || !hasShermanSight() || !isCrewMember(player)) return;
        if(isGunner(player)!=enabled) switchCrewPosition(player);
        if(!enabled) entityData.set(COMMANDER_INSIDE,false);
    }

    public void switchCrewPosition(Player player) {
        if (level().isClientSide || !isAlive() || !hasShermanSight() || !isCrewMember(player)) return;
        entityData.set(GUNNER_POSITION, !entityData.get(GUNNER_POSITION));
        commanderRider = null;
        serverSteeringInput = 0.0F;
        serverForwardInput = 0.0F;
        lastDriveInputTick = -1;
        entityData.set(CLIENT_STEER, 0.0F);
        entityData.set(DRIVE_SPEED, 0.0F);
        setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
        controllingPassenger = isDriver(player) ? player : null;
        player.displayClientMessage(Component.literal(isGunner(player) ? "Gunner position" : "Commander position â€” driving controls active"), true);
    }

    public boolean hasShermanSight() { return true; }

    /**
     * Fires the Sherman main gun while the player is seated in the tank.
     *
     * Right-click fires the main gun using the tank's configured ammunition.
     * The reusable non-incendiary shell follows the actual gun's
     * turret yaw and elevation, not the player's body direction.
     */
    public void fireMainGun(Player player) {
        fireMainGun(player, getTurretYaw(), getGunPitch(), null);
    }

    /** A fire request never steers the barrel or bypasses mechanical traverse. */
    public void fireSightedMainGun(Player player, float yaw, float pitch, Vec3 sightOrigin) {
        if (!hasShermanSight()) return;
        fireMainGun(player);
    }

    private boolean canFireMainGun(Player player) {
        return !this.level().isClientSide && this.isAlive() && canOperateMainGun(player)
                && this.fireCooldownTicks <= 0
                && !isComponentDestroyed(HitboxPart.GUN)
                && !isComponentDestroyed(HitboxPart.TURRET);
    }

    private void fireMainGun(Player player, float yaw, float pitch, @Nullable Vec3 sightTarget) {
        if (!canFireMainGun(player)) return;

        Vec3 direction = getGunDirection(yaw, pitch);
        Vec3 muzzle = getGunMuzzlePosition(yaw, pitch);
        if (sightTarget != null) {
            Vec3 toTarget = sightTarget.subtract(muzzle);
            // Do not consume ammunition if the moving tank has passed the target.
            if (toTarget.lengthSqr() < 1.0E-6D || toTarget.dot(direction) <= 0.0D) return;
            direction = toTarget.normalize();
        }

        // Ammunition is consumed from the
        // tank inventory first, then from the gunner's inventory.
        if (!consumeMainGunAmmunition(player)) return;

        launchMainGunProjectile(muzzle, direction);

        // Custom Sherman cannon recording, broadcast to nearby players.
        this.level().playSound(
                null,
                muzzle.x,
                muzzle.y,
                muzzle.z,
                getMainGunFireSound(),
                SoundSource.HOSTILE,
                4.0F,
                1.0F
        );

        // 200 ticks = 10 seconds.
        this.fireCooldownTicks = mainGunCooldownAfterShot();
        this.mainGunReloadTotal = this.fireCooldownTicks;
        syncMainGunStatus();
    }

    /** Called only after a round was consumed and launched successfully. */
    protected boolean consumeMainGunAmmunition(Player player) {
        if (!removeMainGunRoundFromTank()) {
            if (!playerHasMainGunAmmo(player)) {
                return false;
            }
            player.getInventory().clearOrCountMatchingItems(
                    stack -> stack.is(getSelectedMainGunAmmunition()),
                    1,
                    player.inventoryMenu.getCraftSlots()
            );
        }
        return true;
    }
    protected boolean isMainGunAmmo(ItemStack stack) { return stack.is(getSelectedMainGunAmmunition()); }
    protected boolean playerHasMainGunAmmo(Player player) {
        for(int i=0;i<player.getInventory().getContainerSize();i++) if(isMainGunAmmo(player.getInventory().getItem(i)))return true;
        return false;
    }
    protected void launchMainGunProjectile(Vec3 muzzle, Vec3 direction) { ProjectileLibrary.launch(level(), this, getSelectedMainGunProjectile(), muzzle, direction); }
    protected net.minecraft.sounds.SoundEvent getMainGunFireSound() { return ModSounds.M4_SHERMAN_FIRE.get(); }
    public boolean hasAutomaticMainGun() { return false; }
    protected int mainGunCooldownAfterShot() { return MAIN_GUN_COOLDOWN_TICKS; }

    public net.satinmeat750112.armsandarmistice.projectile.ProjectileDefinition getMainGunProjectile() {
        return ProjectileLibrary.mainGun(this);
    }

    public net.minecraft.world.item.Item getMainGunAmmunition() {
        return getType() == net.satinmeat750112.armsandarmistice.entity.ModEntities.M4_SHERMAN.get()
                || getType() == net.satinmeat750112.armsandarmistice.entity.ModEntities.PANZER_IV_F2.get()
                ? ProjectileLibrary.SHELL_75MM.ammunition().get() : Items.FIRE_CHARGE;
    }

    private boolean removeMainGunRoundFromTank() {
        for (int i = 0; i < this.tankInventory.getContainerSize(); i++) {
            ItemStack stack = this.tankInventory.getItem(i);
            if (stack.is(getSelectedMainGunAmmunition())) {
                stack.shrink(1);
                if (stack.isEmpty()) {
                    this.tankInventory.setItem(i, ItemStack.EMPTY);
                }
                this.tankInventory.setChanged();
                return true;
            }
        }
        return false;
    }

    /** Shared by the sight camera, gun hitbox, and server projectile. */
    public Vec3 getGunDirection() {
        return getGunDirection(getTurretYaw(), getGunPitch());
    }

    public Vec3 getGunDirection(float yawDegrees, float pitchDegrees) {
        double yaw = Math.toRadians(yawDegrees);
        double pitch = Math.toRadians(pitchDegrees);
        double horizontal = Math.cos(pitch);
        return new Vec3(-Math.sin(yaw) * horizontal, Math.sin(pitch),
                Math.cos(yaw) * horizontal).normalize();
    }

    public Vec3 getGunMuzzlePosition(float yaw, float pitch) {
        // Use the same pivot as the barrel hitbox, rather than the turret center.
        return localToWorld(GUN_PIVOT_X, GUN_PIVOT_Y, GUN_PIVOT_Z, yaw)
                .add(getGunDirection(yaw, pitch).scale(GUN_MUZZLE_LENGTH));
    }

    /** Hulls retain driven momentum but cannot be shoved by nearby entities. */
    @Override
    public boolean isPushable() { return false; }

    @Override
    public void travel(@NotNull Vec3 travelVector) {
        if (!level().isClientSide) syncMainGunStatus();
        LivingEntity passenger = this.getControllingPassenger();

        if (passenger instanceof Player player) {
            this.controllingPassenger = player;
        } else {
            this.controllingPassenger = null;
        }

        if (this.isAlive() && this.controllingPassenger != null) {
            // Vanilla does not reliably forward mounted player input to a
            // custom LivingEntity on the logical server. Use the rider's
            // explicit drive packet there so movement and smashing agree.
            boolean recentInput = this.lastDriveInputTick >= 0
                    && this.tickCount - this.lastDriveInputTick <= 3;
            float steeringInput = this.level().isClientSide
                    ? this.controllingPassenger.xxa
                    : recentInput ? this.serverSteeringInput : 0.0F;
            float forwardInput = this.level().isClientSide
                    ? this.controllingPassenger.zza
                    : recentInput ? this.serverForwardInput : 0.0F;

            boolean canDrive = isEngineRunning() && getFuelPercent() > 0 && drivetrainOperational();
            if (!canDrive) {
                steeringInput = 0.0F;
                forwardInput = 0.0F;
            }

            if (!this.level().isClientSide) {
                this.entityData.set(CLIENT_STEER, steeringInput);
            }

            double targetSpeed = 0.0D;

            if (!canDrive || isComponentDestroyed(HitboxPart.ENGINE) || isDeeplySubmerged()) {
                targetSpeed = 0.0D;
            } else if (forwardInput > TankConstants.INPUT_MINIMUM) {
                targetSpeed = getMaximumForwardSpeed();
            } else if (forwardInput < -TankConstants.INPUT_MINIMUM) {
                targetSpeed = -getMaximumReverseSpeed();
            }

            targetSpeed *= getVehicleSpeedMultiplier() * getTerrainSpeedMultiplier(targetSpeed) * getSurfaceSpeedMultiplier();
            if (isShallowWaterAt(0.0D, 0.0D)) targetSpeed *= 0.35D;

            targetSpeed *= getSteeringThrottleMultiplier(steeringInput);
            double speed = isDeeplySubmerged() ? 0.0D : getSmoothSpeed(targetSpeed);
            if (!this.level().isClientSide) {
                this.entityData.set(DRIVE_SPEED, (float) speed);
            }

            // The Sherman model's rendered forward axis is reversed from
            // Minecraft's yaw convention, so A decreases vehicle yaw.
            if (canDrive && !isDeeplySubmerged()) this.setYRot(
                    this.getYRot()
                            - steeringInput
                            * getHullTurnRate(speed)
            );

            // Preserve the previous tick yaw so rendering interpolates steering.
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.yBodyRot;
            this.setXRot(0.0F);
            this.setRot(this.getYRot(), 0.0F);


            float yaw = (float) Math.toRadians(this.getYRot());

            // Match the visible Sherman hull to the player's WASD input.
            // W/positive speed must move the hull in its rendered forward direction.
            double motionX = -Math.sin(yaw) * speed;
            double motionZ = Math.cos(yaw) * speed;

            // Follow the terrain before moving. This provides smooth step-up
            // behavior while refusing slopes that are too steep.
            double verticalMotion = calculateHillClimbMotion(speed);

            this.setDeltaMovement(
                    motionX,
                    verticalMotion,
                    motionZ
            );

            this.move(MoverType.SELF, this.getDeltaMovement());

            // Recalculate the visual hull angle after the movement so the
            // chassis follows the actual terrain under the tank.
            updateChassisPitch();
            crushEntitiesUnderTracks();
            return;
        }

        if (!this.level().isClientSide) {
            this.entityData.set(CLIENT_STEER, 0.0F);
            double speed=isDeeplySubmerged()?0:getSmoothSpeed(0);
            this.entityData.set(DRIVE_SPEED,(float)speed);
            double yaw=Math.toRadians(getYRot());
            setDeltaMovement(-Math.sin(yaw)*speed,getDeltaMovement().y,Math.cos(yaw)*speed);
            if(Math.abs(speed)>1e-8)move(MoverType.SELF,new Vec3(getDeltaMovement().x,calculateHillClimbMotion(speed),getDeltaMovement().z));
        }

        // Keep the visual hull aligned with the terrain even while stopped.
        // This restores both longitudinal elevation (pitch) and side-to-side
        // tank body roll when the tank is sitting on an uneven slope.
        updateChassisPitch();
    }

    /**
     * Calculates vertical motion needed to climb/descend terrain.
     * The tank's current movement convention is local +Z forward.
     */
    private double calculateHillClimbMotion(double speed) {
        double centerGround = getTerrainHeight(0.0D);
        double frontGround = getTerrainHeight(TERRAIN_SAMPLE_FRONT);
        double rearGround = getTerrainHeight(TERRAIN_SAMPLE_REAR);
        double currentGround = getTerrainCollisionBox().minY;
        double targetGround = Double.NEGATIVE_INFINITY;
        boolean descendingForward = speed > 0.0D && Double.isFinite(frontGround)
                && Double.isFinite(rearGround) && frontGround < rearGround;
        boolean descendingBackward = speed < 0.0D && Double.isFinite(frontGround)
                && Double.isFinite(rearGround) && rearGround < frontGround;
        if (descendingForward || descendingBackward) {
            // Begin settling as the leading track reaches lower terrain. Keeping
            // the highest (rear) sample here suspends the tank over the descent.
            targetGround = Double.isFinite(centerGround) ? centerGround
                    : (frontGround + rearGround) * 0.5D;
        } else {
            for (double support : new double[]{centerGround, frontGround, rearGround}) {
                if (Double.isFinite(support)
                        && support - currentGround <= MAX_CLIMB_HEIGHT + 0.10D) {
                    targetGround = Math.max(targetGround, support);
                }
            }
        }
        // Both ends of the long tracks can support the vehicle over a two-block gap.
        if (!Double.isFinite(targetGround))
            return Math.max(-0.30D, this.getDeltaMovement().y - 0.08D);
        // Entity.move expects the collision box bottom at the entity origin.
        double boxBottomOffset = getTerrainCollisionBox().minY - this.getY();
        double targetY = targetGround - boxBottomOffset + GROUND_CLEARANCE;
        double delta = targetY - this.getY();

        // If the target is above us, climb smoothly rather than teleporting.
        if (delta > 0.0D) {
            return Math.min(delta, MAX_VERTICAL_STEP_PER_TICK);
        }

        // Let the tank settle onto lower ground, but never drop a full block
        // in one tick.
        return Math.max(delta, -MAX_VERTICAL_STEP_PER_TICK);
    }

    /**
     * Gets the top surface of the terrain at a local tank Z position.
     */
    private double getTerrainHeight(double localZ) {
        return getTerrainHeightAtLocal(0.0D, localZ);
    }

    /**
     * Updates the synced hull pitch from the height difference beneath the
     * front and rear of the tank. The GeckoLib model can read getChassisPitch().
     */
    private void updateChassisPitch() {
        double front = getTerrainHeight(TERRAIN_SAMPLE_FRONT);
        double rear = getTerrainHeight(TERRAIN_SAMPLE_REAR);
        double run = Math.abs(TERRAIN_SAMPLE_FRONT - TERRAIN_SAMPLE_REAR);

        float targetPitch = Double.isFinite(front) && Double.isFinite(rear)
                ? (float) Math.toDegrees(Math.atan2(front - rear, run)) : 0.0F;
        targetPitch = Mth.clamp(targetPitch, (float) -MAX_CLIMB_ANGLE, (float) MAX_CLIMB_ANGLE);

        // Roll is calculated from several contact points along each track.
        // This is intentionally weighted toward the middle of the track so
        // a single block edge does not instantly tilt the whole hull, while
        // slabs and one-block steps still produce a visible transition.
        double[] sampleZ = {
                TERRAIN_SAMPLE_REAR,
                -1.20D,
                0.0D,
                1.20D,
                TERRAIN_SAMPLE_FRONT
        };

        double[] weights = { 1.0D, 2.0D, 3.0D, 2.0D, 1.0D };
        double leftSum = 0.0D;
        double rightSum = 0.0D;
        double weightSum = 0.0D;

        for (int i = 0; i < sampleZ.length; i++) {
            double weight = weights[i];
            double leftHeight = getTerrainHeightAtLocal(0.95D, sampleZ[i]);
            double rightHeight = getTerrainHeightAtLocal(-0.95D, sampleZ[i]);
            if (Double.isFinite(leftHeight) && Double.isFinite(rightHeight)) {
                leftSum += leftHeight * weight;
                rightSum += rightHeight * weight;
                weightSum += weight;
            }
        }
        double left = weightSum > 0.0D ? leftSum / weightSum : 0.0D;
        double right = weightSum > 0.0D ? rightSum / weightSum : 0.0D;
        // The sign is based on the tank's actual left/right contact points.
        // Keep the roll direction consistent with the model rather than
        // letting a reversed sample orientation tilt the hull the wrong way.
        double rollDifference = right - left;

        // Ignore tiny surface variations that would otherwise cause visual
        // jitter while the tank is sitting still.
        if (Math.abs(rollDifference) < 0.035D) {
            rollDifference = 0.0D;
        }

        // Use the actual distance between the track contact points.
        // A one-block height difference therefore produces a strong but
        // controlled roll instead of an exaggerated instant rotation.
        float targetRoll = (float) Math.toDegrees(
                Math.atan2(rollDifference, 1.90D)
        );

        // Keep extreme terrain from visually tipping the Sherman too far.
        targetRoll = Mth.clamp(targetRoll, -24.0F, 24.0F);

        setChassisPitch(
                Mth.approachDegrees(
                        getChassisPitch(),
                        targetPitch,
                        CHASSIS_PITCH_SMOOTHING
                )
        );
        setChassisRoll(
                Mth.approachDegrees(
                        getChassisRoll(),
                        targetRoll,
                        CHASSIS_ROLL_SMOOTHING
                )
        );
    }

    protected float getHullTurnRate(double speed) { return TankConstants.STEERING_SENSITIVE; }
    protected double getSteeringThrottleMultiplier(float steering) { return 1.0; }

    protected double getMaximumForwardSpeed() { return 0.32D; }
    protected double getMaximumReverseSpeed() { return 0.16D; }

    protected double getVehicleSpeedMultiplier() { return 1.0D; }

    private double getTerrainSpeedMultiplier(double targetSpeed) {
        if (Math.abs(targetSpeed) < 0.001D) return 1.0D;

        double center = getTerrainHeight(0.0D);
        double ahead = targetSpeed > 0.0D
                ? getTerrainHeight(TERRAIN_SAMPLE_FRONT)
                : getTerrainHeight(TERRAIN_SAMPLE_REAR);
        double run = targetSpeed > 0.0D
                ? Math.abs(TERRAIN_SAMPLE_FRONT)
                : Math.abs(TERRAIN_SAMPLE_REAR);
        double rise = ahead - center;

        if (!Double.isFinite(rise)) return 1.0D;

        if (Math.abs(rise) <= 0.10D) return 1.0D;

        double angle = Math.toDegrees(Math.atan2(Math.abs(rise), run));
        if (angle <= 7.0D) return 1.0D;

        double t = Mth.clamp((angle - 7.0D) / (MAX_CLIMB_ANGLE - 7.0D), 0.0D, 1.0D);
        // Descending a grade needs deliberate control too; avoid rushing off
        // the upper edge while the rear track is still supported.
        return 1.0D - (rise > 0.0D ? 0.50D : 0.45D) * t;
    }

    private boolean isShallowWaterAt(double localX, double localZ) {
        double yaw = Math.toRadians(this.getYRot());
        double x = this.getX() + localX * Math.cos(yaw) - localZ * Math.sin(yaw);
        double z = this.getZ() + localX * Math.sin(yaw) + localZ * Math.cos(yaw);
        return this.level().getFluidState(BlockPos.containing(x, this.getY() + 0.15D, z))
                .is(FluidTags.WATER);
    }

    private boolean isDeeplySubmerged() {
        // Two full water blocks at the engine deck disable the unmodified Sherman.
        double yaw = Math.toRadians(this.getYRot());
        double x = this.getX() - 4.8D * Math.sin(yaw);
        double z = this.getZ() + 4.8D * Math.cos(yaw);
        BlockPos lower = BlockPos.containing(x, this.getY() + 0.15D, z);
        return this.level().getFluidState(lower).is(FluidTags.WATER)
                && this.level().getFluidState(lower.above()).is(FluidTags.WATER);
    }

    private double getSurfaceSpeedMultiplier() {
        double yaw = Math.toRadians(this.getYRot());
        double total = 0.0D;
        for (double side : new double[]{-1.1D, 1.1D}) {
            double x = this.getX() + side * Math.cos(yaw);
            double z = this.getZ() + side * Math.sin(yaw);
            BlockState state = this.level().getBlockState(BlockPos.containing(x, this.getY() - 0.65D, z));
            String path = state.getBlock().builtInRegistryHolder().key().location().getPath();
            boolean paved = state.is(BlockTags.BASE_STONE_OVERWORLD)
                    || state.is(Blocks.STONE_BRICKS) || state.is(Blocks.BRICKS)
                    || path.endsWith("_concrete");
            total += paved ? 1.35D : 1.0D;
        }
        return total * 0.5D;
    }

    private boolean isSmashable(BlockState state) {
        boolean tiger = getType() == net.satinmeat750112.armsandarmistice.entity.ModEntities.TIGER_H1_VAR2.get();
        if (tiger && (state.is(BlockTags.TERRACOTTA) || state.is(Blocks.COBBLESTONE))) return true;
        Block block = state.getBlock();
        return state.is(BlockTags.PLANKS) || state.is(BlockTags.LOGS)
                || state.is(BlockTags.LEAVES) || state.is(BlockTags.WOOL)
                || state.is(BlockTags.FENCES)
                || state.is(BlockTags.WOODEN_DOORS)
                || state.is(BlockTags.WOODEN_TRAPDOORS)
                || state.is(BlockTags.WOODEN_STAIRS)
                || state.is(BlockTags.WOODEN_SLABS)
                || block instanceof AbstractGlassBlock || block instanceof IronBarsBlock
                || state.is(Blocks.BRICKS) || state.is(Blocks.BRICK_SLAB)
                || state.is(Blocks.BRICK_STAIRS) || state.is(Blocks.BRICK_WALL)
                || state.is(Blocks.IRON_BARS);
    }

    private void tryClearObstacles() {
        if (level().isClientSide || !isAlive() || getControllingPassenger() == null
                || lastObstacleClearTick == tickCount || lastDriveInputTick < 0
                || tickCount - lastDriveInputTick > 3
                || Math.abs(serverForwardInput) <= TankConstants.INPUT_MINIMUM
                || !isEngineRunning() || getFuelPercent() <= 0
                || !drivetrainOperational() || isDeeplySubmerged()) return;
        lastObstacleClearTick = tickCount;
        smashFragileObstacles(serverForwardInput);
    }

    protected double getObstacleHalfWidth() { return TRACK_CENTER_X + TRACK_HALF_WIDTH; }
    protected double getObstacleHalfLength() { return Math.max(Math.abs(HULL_MIN_Z), Math.abs(HULL_MAX_Z)); }

    private void smashFragileObstacles(float forwardInput) {
        // Scan one block ahead of the physical hull. Waiting for overlap fails
        // because Minecraft's block collision stops the entity first.
        double yaw = Math.toRadians(this.getYRot());
        double direction = Math.signum(forwardInput);
        double lead = 1.25D;
        double halfWidth = getObstacleHalfWidth() + .20D;
        double halfLength = getObstacleHalfLength() + .20D;
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        double minLocalZ = -halfLength - (direction < 0 ? lead : 0);
        double maxLocalZ = halfLength + (direction > 0 ? lead : 0);
        double extentX = Math.abs(cos) * halfWidth + Math.abs(sin) * (halfLength + lead);
        double extentZ = Math.abs(sin) * halfWidth + Math.abs(cos) * (halfLength + lead);
        AABB footprint = new AABB(getX()-extentX,getY(),getZ()-extentZ,
                getX()+extentX,getY()+4,getZ()+extentZ);
        // Project the entire unit block onto the hull axes, not just its center.
        double blockRadius = .5D * (Math.abs(sin) + Math.abs(cos));
        int baseY = Mth.floor(this.getY() + 0.20D);
        int clearingHeight = (getType() == net.satinmeat750112.armsandarmistice.entity.ModEntities.TIGER_H1_VAR2.get()) ? 4 : 3;
        for (int x = Mth.floor(footprint.minX); x <= Mth.floor(footprint.maxX); x++) {
            for (int z = Mth.floor(footprint.minZ); z <= Mth.floor(footprint.maxZ); z++) {
                double dx = x + 0.5D - this.getX();
                double dz = z + 0.5D - this.getZ();
                double localX = dx * Math.cos(yaw) + dz * Math.sin(yaw);
                double localZ = -dx * Math.sin(yaw) + dz * Math.cos(yaw);
                if (Math.abs(localX) > halfWidth + blockRadius
                        || localZ + blockRadius < minLocalZ || localZ - blockRadius > maxLocalZ) {
                    continue;
                }
                for (int height = 0; height < clearingHeight; height++) {
                    BlockPos pos = new BlockPos(x, baseY + height, z);
                    if (!this.level().hasChunkAt(pos)) continue;
                    BlockState state = this.level().getBlockState(pos);
                    if (isSmashable(state)) {
                        this.level().destroyBlock(pos, true, this);
                    }
                }
            }
        }
    }

    private double getTerrainHeightAtLocal(double localX, double localZ) {
        double yaw = Math.toRadians(this.getYRot());
        double worldX = this.getX() + localX * Math.cos(yaw) - localZ * Math.sin(yaw);
        double worldZ = this.getZ() + localX * Math.sin(yaw) + localZ * Math.cos(yaw);

        BlockPos sample = BlockPos.containing(worldX, this.getY() + 1.5D, worldZ);
        double highestSurface = Double.NEGATIVE_INFINITY;

        // Use the real collision shapes instead of only the heightmap.
        // This makes half-slabs, stairs and other partial-height blocks
        // contribute their actual contact height to the roll calculation.
        for (int dy = 0; dy <= 7; dy++) {
            BlockPos pos = sample.below(dy);
            VoxelShape shape = this.level().getBlockState(pos)
                    .getCollisionShape(this.level(), pos);

            if (shape.isEmpty()) {
                continue;
            }

            double localBlockX = worldX - pos.getX();
            double localBlockZ = worldZ - pos.getZ();

            for (AABB box : shape.toAabbs()) {
                if (localBlockX >= box.minX - 1.0E-6D
                        && localBlockX <= box.maxX + 1.0E-6D
                        && localBlockZ >= box.minZ - 1.0E-6D
                        && localBlockZ <= box.maxZ + 1.0E-6D) {
                    highestSurface = Math.max(
                            highestSurface,
                            pos.getY() + box.maxY
                    );
                }
            }
        }

        if (highestSurface != Double.NEGATIVE_INFINITY) {
            return highestSurface;
        }

        return Double.NaN;
    }

    private double getSmoothSpeed(double targetSpeed) {
        double yaw=Math.toRadians(getYRot());
        double current=getDeltaMovement().x*-Math.sin(yaw)+getDeltaMovement().z*Math.cos(yaw);
        return TankDrivePhysics.nextSpeed(current,targetSpeed);
    }

    /** Kills living entities caught beneath the occupied tank's hull/tracks. */
    private void crushEntitiesUnderTracks() {
        if (this.level().isClientSide || this.getPassengers().isEmpty()) {
            return;
        }

        if (this.getDeltaMovement().horizontalDistanceSqr() < 0.0004D) {
            return;
        }

        AABB leftTrack = this.getComponentHitbox(HitboxPart.LEFT_TRACK)
                .inflate(0.08D, 0.10D, 0.08D);
        AABB rightTrack = this.getComponentHitbox(HitboxPart.RIGHT_TRACK)
                .inflate(0.08D, 0.10D, 0.08D);

        for (LivingEntity entity : this.level().getEntitiesOfClass(
                LivingEntity.class,
                leftTrack.minmax(rightTrack),
                target -> target.isAlive()
                        && !this.hasPassenger(target)
                        && target != this.getControllingPassenger()
                        && !(target instanceof M4ShermanEntity)
        )) {
            if (leftTrack.intersects(entity.getBoundingBox())
                    || rightTrack.intersects(entity.getBoundingBox())) {
                entity.kill();
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("M4 Sherman");
    }

    @Override
    public AbstractContainerMenu createMenu(
            int containerId,
            net.minecraft.world.entity.player.Inventory playerInventory,
            Player player
    ) {
        if (isVehicle()) return null;
        return new M4ShermanMenu(containerId, playerInventory, this);
    }

    public SimpleContainer getTankInventory() {
        return this.tankInventory;
    }

    public ContainerData getMenuData() {
        return menuData;
    }

    public int getFuelPercent() {
        return Mth.clamp(this.entityData.get(FUEL_LEVEL), 0, 100);
    }

    protected void setFuelPercent(int fuel) {
        this.entityData.set(FUEL_LEVEL, Mth.clamp(fuel, 0, 100));
    }

    private void processFueling() {
        if (getFuelPercent() >= 100) {
            fuelTransferCooldown = 0;
            return;
        }

        ItemStack fuelStack = this.tankInventory.getItem(M4ShermanMenu.FUEL_SLOT);
        boolean gasoline = FuelCans.gas(fuelStack);
        boolean diesel = FuelCans.diesel(fuelStack);
        if (!gasoline && !diesel) {
            fuelTransferCooldown = 0;
            return;
        }

        if (fuelTransferCooldown > 0) {
            fuelTransferCooldown--;
            return;
        }

        setFuelPercent(getFuelPercent() + 1);
        int newDamage = fuelStack.getDamageValue() + 1;
        if (newDamage >= fuelStack.getMaxDamage()) {
            ItemStack emptyCan = new ItemStack(FuelCans.emptyFor(fuelStack));
            this.tankInventory.setItem(M4ShermanMenu.FUEL_SLOT, emptyCan);
        } else {
            fuelStack.setDamageValue(newDamage);
        }
        this.tankInventory.setChanged();
        fuelTransferCooldown = FUEL_TRANSFER_INTERVAL_TICKS - 1;
    }

    private void processFuelConsumption() {
        if (!fuelPositionInitialized) {
            lastFuelX = getX();
            lastFuelZ = getZ();
            fuelPositionInitialized = true;
            return;
        }

        double deltaX = getX() - lastFuelX;
        double deltaZ = getZ() - lastFuelZ;
        lastFuelX = getX();
        lastFuelZ = getZ();
        double distance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);

        if (!isEngineRunning() || getFuelPercent() <= 0) {
            idleFuelTicks = 0;
            return;
        }

        // Ignore teleports and chunk correction jumps when measuring mileage.
        if (distance <= 2.0D) {
            fuelTravelDistance += distance;
        }

        while (fuelTravelDistance >= TRAVEL_BLOCKS_PER_FUEL && getFuelPercent() > 0) {
            fuelTravelDistance -= TRAVEL_BLOCKS_PER_FUEL;
            setFuelPercent(getFuelPercent() - 1);
        }

        if (distance <= 0.01D && Math.abs(getDriveSpeed()) <= TankConstants.INPUT_MINIMUM) {
            idleFuelTicks++;
            if (idleFuelTicks >= IDLE_FUEL_INTERVAL_TICKS) {
                idleFuelTicks -= IDLE_FUEL_INTERVAL_TICKS;
                setFuelPercent(getFuelPercent() - 1);
            }
        } else {
            idleFuelTicks = 0;
        }
    }


    public String[] finishes(){return new String[]{"Standard"};}
    public void setFinish(int index){}
    public int finish(){return 0;}
    @Override protected void dropEquipment(){
        super.dropEquipment();
        if(!level().isClientSide){
            net.minecraft.world.Containers.dropContents(level(),this,cargo);
            cargo.clearContent();
        }
    }
    public final SimpleContainer cargo=new SimpleContainer(18);
    public static final java.util.List<HitboxPart> SERVICE_PARTS=java.util.List.of(
        HitboxPart.ENGINE,HitboxPart.RIGHT_TRACK,HitboxPart.LEFT_TRACK,HitboxPart.HULL,HitboxPart.GUN,HitboxPart.TURRET);
    private static final float[] SERVICE_MAX={70,45,45,100,40,80};
    private int getMenuComponentPercent(int index){
        float fraction=getComponentHealth(SERVICE_PARTS.get(index))/SERVICE_MAX[index];
        if(index==3)fraction=Math.min(fraction,getComponentHealth(HitboxPart.FRONT_ARMOR)/60f);
        return fraction<=0?0:Mth.clamp((int)Math.floor(fraction*100),1,100);
    }
    public boolean repairSegment(int i){
        if(level().isClientSide || i<0 || i>=6 || getMenuComponentPercent(i)>=100)return false;
        float restored=SERVICE_MAX[i]-getComponentHealth(SERVICE_PARTS.get(i));
        if(i==3)restored+=60-getComponentHealth(HitboxPart.FRONT_ARMOR);
        setHealth(Math.min(getMaxHealth(),getHealth()+restored*(float)(MAX_HEALTH/TOTAL_COMPONENT_HEALTH)));
        componentHealth.put(SERVICE_PARTS.get(i),SERVICE_MAX[i]);
        if(i==3)componentHealth.put(HitboxPart.FRONT_ARMOR,60f);
        syncBrokenParts();
        return true;
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("HESelected",entityData.get(HE_SELECTED));
        tag.putInt("MainGunReloadRemaining", fireCooldownTicks);
        tag.putInt("MainGunReloadTotal", mainGunReloadTotal);
        CompoundTag health = new CompoundTag();
        for (HitboxPart part : HitboxPart.values()) {
            health.putFloat(part.name(), getComponentHealth(part));
        }
        tag.put("ComponentHealth", health);

        CompoundTag inventory = new CompoundTag();
        for (int i = 0; i < this.tankInventory.getContainerSize(); i++) {
            ItemStack stack = this.tankInventory.getItem(i);
            if (!stack.isEmpty()) {
                inventory.put("Slot" + i, stack.save(new CompoundTag()));
            }
        }
        tag.put("TankInventory", inventory);
        for(int i=0;i<18;i++)if(!cargo.getItem(i).isEmpty())tag.put("VehicleCargo"+i,cargo.getItem(i).save(new CompoundTag()));
        tag.putInt("FuelLevel", getFuelPercent());
        tag.putBoolean("EngineRunning", isEngineRunning());
        tag.putInt("FuelTransferCooldown", fuelTransferCooldown);
        tag.putInt("IdleFuelTicks", idleFuelTicks);
        tag.putDouble("FuelTravelDistance", fuelTravelDistance);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(HE_SELECTED,tag.getBoolean("HESelected"));
        fireCooldownTicks = Math.max(0, Math.min(12000, tag.getInt("MainGunReloadRemaining")));
        mainGunReloadTotal = Math.max(fireCooldownTicks, Math.min(12000, tag.getInt("MainGunReloadTotal")));
        turretHullYawInitialized = false;
        for(int i=0;i<18;i++)cargo.setItem(i,ItemStack.of(tag.getCompound("VehicleCargo"+i)));
        resetComponentHealth();
        if (tag.contains("ComponentHealth")) {
            CompoundTag health = tag.getCompound("ComponentHealth");
            for (HitboxPart part : HitboxPart.values()) {
                if (health.contains(part.name())) {
                    componentHealth.put(part, health.getFloat(part.name()));
                }
            }
        }

        syncBrokenParts();
        this.tankInventory.clearContent();
        if (tag.contains("TankInventory")) {
            CompoundTag inventory = tag.getCompound("TankInventory");
            for (int i = 0; i < this.tankInventory.getContainerSize(); i++) {
                String key = "Slot" + i;
                if (inventory.contains(key)) {
                    this.tankInventory.setItem(i, ItemStack.of(inventory.getCompound(key)));
                }
            }
        }
        setFuelPercent(tag.getInt("FuelLevel"));
        this.entityData.set(ENGINE_RUNNING, tag.getBoolean("EngineRunning"));
        fuelTransferCooldown = Mth.clamp(tag.getInt("FuelTransferCooldown"),
                0, FUEL_TRANSFER_INTERVAL_TICKS - 1);
        idleFuelTicks = Mth.clamp(tag.getInt("IdleFuelTicks"),
                0, IDLE_FUEL_INTERVAL_TICKS - 1);
        fuelTravelDistance = Mth.clamp(tag.getDouble("FuelTravelDistance"),
                0.0D, TRAVEL_BLOCKS_PER_FUEL);
        fuelPositionInitialized = false;
    }

    @Override
    protected void addPassenger(@NotNull Entity passenger) {
        super.addPassenger(passenger);
        if (!level().isClientSide) {
            entityData.set(GUNNER_POSITION, false);
            entityData.set(COMMANDER_INSIDE, false);
            entityData.set(COMMANDER_GUN_ENABLED, true);
            commanderRider = null;
            for (var viewer : level().getServer().getPlayerList().getPlayers())
                if (viewer.containerMenu instanceof M4ShermanMenu menu && menu.getVehicle() == this)
                    viewer.closeContainer();
        }

        if (passenger instanceof Player player
                && this.getFirstPassenger() == passenger) {
            this.controllingPassenger = player;
        }
    }

    @Override
    protected boolean canAddPassenger(@NotNull Entity passenger) {
        return this.getPassengers().size() < MAX_PASSENGERS;
    }

    @Override
    protected void positionRider(
            @NotNull Entity rider,
            @NotNull MoveFunction moveFunction
    ) {
        if (!this.hasPassenger(rider)) {
            return;
        }

        if (positionCommander(rider, moveFunction)) return;

        double offsetX = 0.0D;
        double offsetZ = -0.05D;
        double offsetY = 0.65D;

        double yaw = Math.toRadians(this.getYRot());

        double x = this.getX()
                + offsetX * Math.cos(yaw)
                - offsetZ * Math.sin(yaw);

        double z = this.getZ()
                + offsetX * Math.sin(yaw)
                + offsetZ * Math.cos(yaw);

        double y =
                this.getY()
                        + offsetY
                        + rider.getMyRidingOffset();

        VehicleSeats.place(this, getPassengers().indexOf(rider), moveFunction, rider, x, y, z);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Player player && isDriver(player)
                ? player
                : null;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(
            @NotNull ServerLevel level,
            @NotNull AgeableMob ageableMob
    ) {
        return null;
    }

    // Riding movement is client-authoritative: the server may never call travel().
    // Sample position across ticks so both the local driver and remote viewers animate.
    private Vec3 previousAnimationPosition;
    private float animationDriveSpeed;

    private void updateAnimationMovement() {
        Vec3 current = position();
        if (previousAnimationPosition == null) {
            previousAnimationPosition = current;
            return;
        }
        Vec3 movement = current.subtract(previousAnimationPosition);
        previousAnimationPosition = current;
        if (!isAlive() || movement.horizontalDistanceSqr() > 4.0D) {
            animationDriveSpeed = 0.0F; // Ignore spawn/teleport corrections.
            return;
        }
        double yaw = Math.toRadians(getYRot());
        float signedSpeed = (float)(movement.x * -Math.sin(yaw) + movement.z * Math.cos(yaw));
        animationDriveSpeed = Math.abs(signedSpeed) > .002F ? signedSpeed : 0.0F;
    }

    protected RawAnimation driveAnimation(int direction) {
        // Authored wheel rotations run opposite to the signed hull movement axis.
        return direction > 0 ? BACKWARD_ANIM : direction < 0 ? FORWARD_ANIM : IDLE_ANIM;
    }

    @Override
    public void registerControllers(
            AnimatableManager.ControllerRegistrar controllers
    ) {
        controllers.add(
                new AnimationController<>(
                        this,
                        "drive_controller",
                        5,
                        event -> {
                            if (this.animationDriveSpeed > .002F) {
                                    return event.setAndContinue(
                                            driveAnimation(1)
                                    );
                            }
                            if (this.animationDriveSpeed < -.002F) {
                                    return event.setAndContinue(
                                            driveAnimation(-1)
                                    );
                            }

                            return event.setAndContinue(driveAnimation(0));
                        }
                )
        );
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        // Vanilla requires a single axis-aligned broad-phase AABB.
        // Exact tank damage/collision uses the component OBBs below.
        return EntityDimensions.fixed(
                (float) ((HULL_HALF_WIDTH + 0.12D) * 2.0D),
                (float) HULL_MAX_Y
        );
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(@NotNull DamageSource source) {
        return source.is(DamageTypes.IN_WALL)
                || source.is(DamageTypeTags.IS_FIRE)
                || source.getDirectEntity() instanceof Player
                || super.isInvulnerableTo(source);
    }

    /**
     * Converts model-local coordinates into world coordinates using the same
     * chassis pitch/roll as the GeckoLib root bone, then hull yaw.
     */
    private Vec3 localToWorld(double localX, double localY, double localZ, float yawDegrees) {
        final double pivotX = 0.1046D / 16.0D;
        final double pivotY = 5.14974D / 16.0D;
        final double pivotZ = -26.14896D / 16.0D;

        double x = localX - pivotX, y = localY - pivotY, z = localZ - pivotZ;
        double pitch = Math.toRadians(getChassisPitch());
        double roll = Math.toRadians(getChassisRoll());

        double py = y * Math.cos(pitch) - z * Math.sin(pitch);
        double pz = y * Math.sin(pitch) + z * Math.cos(pitch);
        double rx = x * Math.cos(roll) - py * Math.sin(roll);
        double ry = x * Math.sin(roll) + py * Math.cos(roll);

        rx += pivotX; ry += pivotY; pz += pivotZ;

        double yaw = Math.toRadians(yawDegrees);
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        return new Vec3(
                this.getX() + rx * cos - pz * sin,
                this.getY() + ry,
                this.getZ() + rx * sin + pz * cos
        );
    }

    /** Match the GeckoLib turret bone's rotation about its own pivot. */
    private Vec3 turretHitboxLocalToWorld(double localX, double localY, double localZ) {
        double angle = Math.toRadians(getTurretRelativeYaw());
        double x = localX - TURRET_PIVOT_X;
        double z = localZ - TURRET_HITBOX_PIVOT_Z;
        return localToWorld(
                TURRET_PIVOT_X + x * Math.cos(angle) + z * Math.sin(angle),
                localY,
                TURRET_HITBOX_PIVOT_Z - x * Math.sin(angle) + z * Math.cos(angle),
                this.getYRot()
        );
    }

    private Vec3 worldToTurretHitboxLocal(Vec3 worldPoint) {
        Vec3 p = worldToLocal(worldPoint, this.getYRot());
        double angle = Math.toRadians(getTurretRelativeYaw());
        double x = p.x - TURRET_PIVOT_X;
        double z = p.z - TURRET_HITBOX_PIVOT_Z;
        return new Vec3(
                TURRET_PIVOT_X + x * Math.cos(angle) - z * Math.sin(angle),
                p.y,
                TURRET_HITBOX_PIVOT_Z + x * Math.sin(angle) + z * Math.cos(angle)
        );
    }

    /**
     * Exact component hitbox definitions. Each box is an oriented box in
     * local tank coordinates. These are intentionally tight to the model.
     */
    public enum HitboxPart {
        FRONT_ARMOR,
        HULL,
        ENGINE,
        TURRET,
        GUN,
        LEFT_TRACK,
        RIGHT_TRACK
    }

    public AABB getComponentHitbox(HitboxPart part) {
        Vec3[] corners = getComponentCorners(part);
        double minX = corners[0].x, minY = corners[0].y, minZ = corners[0].z;
        double maxX = minX, maxY = minY, maxZ = minZ;
        for (int i = 1; i < corners.length; i++) {
            Vec3 c = corners[i];
            minX = Math.min(minX, c.x); minY = Math.min(minY, c.y); minZ = Math.min(minZ, c.z);
            maxX = Math.max(maxX, c.x); maxY = Math.max(maxY, c.y); maxZ = Math.max(maxZ, c.z);
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public Vec3[] getComponentCorners(HitboxPart part) {
        float yaw = this.getYRot();

        if (part == HitboxPart.GUN) {
            return getGunHitboxCorners();
        }

        double hx, minY, maxY, minZ, maxZ, centerX = 0.0D;

        switch (part) {
            case FRONT_ARMOR -> {
                hx = FRONT_ARMOR_HALF_WIDTH;
                minY = FRONT_ARMOR_MIN_Y;
                maxY = FRONT_ARMOR_MAX_Y;
                minZ = FRONT_ARMOR_MIN_Z;
                maxZ = FRONT_ARMOR_MAX_Z;
            }
            case HULL -> {
                hx = HULL_HALF_WIDTH;
                minY = HULL_MIN_Y;
                maxY = HULL_MAX_Y;
                minZ = HULL_MIN_Z;
                maxZ = HULL_MAX_Z;
            }
            case ENGINE -> {
                hx = ENGINE_HALF_WIDTH;
                minY = ENGINE_MIN_Y;
                maxY = ENGINE_MAX_Y;
                minZ = ENGINE_MIN_Z;
                maxZ = ENGINE_MAX_Z;
            }
            case LEFT_TRACK -> {
                hx = TRACK_HALF_WIDTH;
                centerX = -TRACK_CENTER_X;
                minY = TRACK_MIN_Y;
                maxY = TRACK_MAX_Y;
                minZ = TRACK_MIN_Z;
                maxZ = TRACK_MAX_Z;
            }
            case RIGHT_TRACK -> {
                hx = TRACK_HALF_WIDTH;
                centerX = TRACK_CENTER_X;
                minY = TRACK_MIN_Y;
                maxY = TRACK_MAX_Y;
                minZ = TRACK_MIN_Z;
                maxZ = TRACK_MAX_Z;
            }
            case TURRET -> {
                hx = TURRET_HALF_WIDTH;
                minY = TURRET_MIN_Y;
                maxY = TURRET_MAX_Y;
                minZ = TURRET_CENTER_Z - TURRET_HALF_LENGTH;
                maxZ = TURRET_CENTER_Z + TURRET_HALF_LENGTH;
            }
            default -> throw new IllegalStateException("Unknown hitbox part: " + part);
        }

        Vec3[] corners = new Vec3[8];
        int i = 0;
        double slopeRadians = Math.toRadians(
                part == HitboxPart.FRONT_ARMOR ? FRONT_ARMOR_SLOPE_DEGREES : 0.0D
        );
        double centerY = (minY + maxY) * 0.5D;
        double centerLocalZ = (minZ + maxZ) * 0.5D;

        for (double y : new double[]{minY, maxY}) {
            for (double z : new double[]{minZ, maxZ}) {
                for (double x : new double[]{-hx, hx}) {
                    double localY = y;
                    double localZ = z;

                    if (part == HitboxPart.FRONT_ARMOR) {
                        double dy = y - centerY;
                        double dz = z - centerLocalZ;
                        localY = centerY + dy * Math.cos(slopeRadians)
                                - dz * Math.sin(slopeRadians);
                        localZ = centerLocalZ + dy * Math.sin(slopeRadians)
                                + dz * Math.cos(slopeRadians);
                    }

                    corners[i++] = part == HitboxPart.TURRET
                            ? turretHitboxLocalToWorld(centerX + x, localY, localZ)
                            : localToWorld(-(centerX + x), localY, -localZ, yaw);
                }
            }
        }
        return corners;
    }

    /**
     * Builds a box around the gun axis using the current turret yaw and gun pitch.
     * This keeps the damage hitbox attached to the visible barrel instead of
     * leaving a large horizontal rectangle behind when the gun elevates.
     */
    private Vec3[] getGunHitboxCorners() {
        Vec3 pivot = localToWorld(
                GUN_PIVOT_X,
                GUN_PIVOT_Y,
                GUN_PIVOT_Z,
                this.getTurretYaw()
        );

        Vec3 axis = getGunDirection();
        Vec3 side = rotateTurretLocalOffsetToWorld(
                new Vec3(1.0D, 0.0D, 0.0D),
                this.getTurretYaw()
        ).normalize();

        // A true perpendicular vertical vector that follows turret yaw and gun pitch.
        Vec3 vertical = side.cross(axis).normalize();

        Vec3 rear = pivot.subtract(axis.scale(GUN_REAR_LENGTH));
        Vec3 front = pivot.add(axis.scale(GUN_BARREL_LENGTH));

        Vec3[] result = new Vec3[8];
        int i = 0;

        for (Vec3 end : new Vec3[]{rear, front}) {
            for (double x : new double[]{-GUN_HALF_WIDTH, GUN_HALF_WIDTH}) {
                for (double h : new double[]{-GUN_HALF_HEIGHT, GUN_HALF_HEIGHT}) {
                    Vec3 offset = side.scale(x).add(vertical.scale(h));
                    result[i++] = offset.add(end);
                }
            }
        }

        return result;
    }

    /**
     * Converts a world-space point back into model-local tank coordinates.
     * This is the exact inverse of localToWorld(), including chassis pitch,
     * chassis roll, the supplied yaw, and the model root pivot.
     */
    private Vec3 worldToLocal(Vec3 worldPoint, float yawDegrees) {
        final double pivotX = 0.1046D / 16.0D;
        final double pivotY = 5.14974D / 16.0D;
        final double pivotZ = -26.14896D / 16.0D;

        // Remove entity world position.
        double wx = worldPoint.x - this.getX();
        double wy = worldPoint.y - this.getY();
        double wz = worldPoint.z - this.getZ();

        // Undo the yaw applied by localToWorld().
        double yaw = Math.toRadians(yawDegrees);
        double sinYaw = Math.sin(yaw);
        double cosYaw = Math.cos(yaw);

        double rx = wx * cosYaw + wz * sinYaw;
        double pz = -wx * sinYaw + wz * cosYaw;
        double ry = wy;

        // localToWorld() adds the model pivot after pitch/roll, so remove it.
        rx -= pivotX;
        ry -= pivotY;
        pz -= pivotZ;

        // Undo chassis roll.
        double roll = Math.toRadians(getChassisRoll());
        double sinRoll = Math.sin(roll);
        double cosRoll = Math.cos(roll);

        double x = rx * cosRoll + ry * sinRoll;
        double py = -rx * sinRoll + ry * cosRoll;

        // Undo chassis pitch.
        double pitch = Math.toRadians(getChassisPitch());
        double sinPitch = Math.sin(pitch);
        double cosPitch = Math.cos(pitch);

        double y = py * cosPitch + pz * sinPitch;
        double z = -py * sinPitch + pz * cosPitch;

        return new Vec3(
                x + pivotX,
                y + pivotY,
                z + pivotZ
        );
    }

    private Vec3 rotateTurretLocalOffsetToWorld(Vec3 local, float yawDegrees) {
        double yaw = Math.toRadians(yawDegrees);
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        return new Vec3(
                local.x * cos - local.z * sin,
                local.y,
                local.x * sin + local.z * cos
        );
    }

    public boolean isPointInsideComponent(HitboxPart part, Vec3 worldPoint) {
        if(PanzerIVHitboxes.applies(this))return PanzerIVHitboxes.contains(this,part,worldPoint);
        if (part == HitboxPart.GUN) {
            return isPointInsideGunHitbox(worldPoint);
        }

        Vec3 p = part == HitboxPart.TURRET
                ? worldToTurretHitboxLocal(worldPoint)
                : worldToLocal(worldPoint, this.getYRot());
        if (part != HitboxPart.TURRET) {
            p = new Vec3(-p.x, p.y, -p.z);
        }

        double hx, minY, maxY, minZ, maxZ, centerX = 0.0D;

        if (part == HitboxPart.FRONT_ARMOR) {
            double slopeRadians = Math.toRadians(FRONT_ARMOR_SLOPE_DEGREES);
            double centerY =
                    (FRONT_ARMOR_MIN_Y + FRONT_ARMOR_MAX_Y) * 0.5D;
            double frontArmorCenterZ =
                    (FRONT_ARMOR_MIN_Z + FRONT_ARMOR_MAX_Z) * 0.5D;
            double dy = p.y - centerY;
            double dz = p.z - frontArmorCenterZ;

            p = new Vec3(
                    p.x,
                    centerY + dy * Math.cos(slopeRadians)
                            + dz * Math.sin(slopeRadians),
                    frontArmorCenterZ - dy * Math.sin(slopeRadians)
                            + dz * Math.cos(slopeRadians)
            );
        }

        switch (part) {
            case FRONT_ARMOR -> {
                hx = FRONT_ARMOR_HALF_WIDTH;
                minY = FRONT_ARMOR_MIN_Y;
                maxY = FRONT_ARMOR_MAX_Y;
                minZ = FRONT_ARMOR_MIN_Z;
                maxZ = FRONT_ARMOR_MAX_Z;
            }
            case HULL -> {
                hx = HULL_HALF_WIDTH;
                minY = HULL_MIN_Y;
                maxY = HULL_MAX_Y;
                minZ = HULL_MIN_Z;
                maxZ = HULL_MAX_Z;
            }
            case ENGINE -> {
                hx = ENGINE_HALF_WIDTH;
                minY = ENGINE_MIN_Y;
                maxY = ENGINE_MAX_Y;
                minZ = ENGINE_MIN_Z;
                maxZ = ENGINE_MAX_Z;
            }
            case LEFT_TRACK -> {
                hx = TRACK_HALF_WIDTH;
                centerX = -TRACK_CENTER_X;
                minY = TRACK_MIN_Y;
                maxY = TRACK_MAX_Y;
                minZ = TRACK_MIN_Z;
                maxZ = TRACK_MAX_Z;
            }
            case RIGHT_TRACK -> {
                hx = TRACK_HALF_WIDTH;
                centerX = TRACK_CENTER_X;
                minY = TRACK_MIN_Y;
                maxY = TRACK_MAX_Y;
                minZ = TRACK_MIN_Z;
                maxZ = TRACK_MAX_Z;
            }
            case TURRET -> {
                hx = TURRET_HALF_WIDTH;
                minY = TURRET_MIN_Y;
                maxY = TURRET_MAX_Y;
                minZ = TURRET_CENTER_Z - TURRET_HALF_LENGTH;
                maxZ = TURRET_CENTER_Z + TURRET_HALF_LENGTH;
            }
            default -> throw new IllegalStateException();
        }

        return p.x >= centerX - hx && p.x <= centerX + hx
                && p.y >= minY && p.y <= maxY
                && p.z >= minZ && p.z <= maxZ;
    }

    private boolean isPointInsideGunHitbox(Vec3 worldPoint) {
        Vec3 pivot = localToWorld(
                GUN_PIVOT_X,
                GUN_PIVOT_Y,
                GUN_PIVOT_Z,
                this.getTurretYaw()
        );

        Vec3 relativeWorld = worldPoint.subtract(pivot);

        // Undo turret yaw.
        double yaw = Math.toRadians(this.getTurretYaw());
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        Vec3 p = new Vec3(
                relativeWorld.x * cos + relativeWorld.z * sin,
                relativeWorld.y,
                -relativeWorld.x * sin + relativeWorld.z * cos
        );

        // Undo gun pitch.
        double pitch = Math.toRadians(getGunPitch());
        double cp = Math.cos(pitch);
        double sp = Math.sin(pitch);
        double localY = p.y * cp + p.z * sp;
        double localZ = -p.y * sp + p.z * cp;

        return Math.abs(p.x) <= GUN_HALF_WIDTH
                && Math.abs(localY) <= GUN_HALF_HEIGHT
                && localZ >= -GUN_REAR_LENGTH
                && localZ <= GUN_BARREL_LENGTH;
    }

    /** Returns the first tank component struck by a point. */
    public Optional<HitboxPart> getHitboxPart(Vec3 point) {
        // Tracks first, then turret, then engine, then armor/hull.
        for (HitboxPart part : new HitboxPart[]{
                HitboxPart.LEFT_TRACK, HitboxPart.RIGHT_TRACK, HitboxPart.GUN, HitboxPart.TURRET,
                HitboxPart.ENGINE, HitboxPart.FRONT_ARMOR, HitboxPart.HULL}) {
            if (isPointInsideComponent(part, point)) {
                return Optional.of(part);
            }
        }
        return Optional.empty();
    }

    /** Returns the nearest component when a projectile hits the broad entity box just outside an exact OBB. */
    public HitboxPart getClosestHitboxPart(Vec3 point) {
        HitboxPart closest = HitboxPart.HULL;
        double closestDistance = Double.MAX_VALUE;
        for (HitboxPart part : HitboxPart.values()) {
            AABB box = getComponentHitbox(part);
            double dx = Math.max(Math.max(box.minX - point.x, 0.0D), point.x - box.maxX);
            double dy = Math.max(Math.max(box.minY - point.y, 0.0D), point.y - box.maxY);
            double dz = Math.max(Math.max(box.minZ - point.z, 0.0D), point.z - box.maxZ);
            double distance = dx * dx + dy * dy + dz * dz;
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = part;
            }
        }
        return closest;
    }

    private void resetComponentHealth() {
        componentHealth.clear();
        componentHealth.put(HitboxPart.FRONT_ARMOR, 60.0F);
        componentHealth.put(HitboxPart.HULL, 100.0F);
        componentHealth.put(HitboxPart.ENGINE, 70.0F);
        componentHealth.put(HitboxPart.TURRET, 80.0F);
        componentHealth.put(HitboxPart.GUN, 40.0F);
        componentHealth.put(HitboxPart.LEFT_TRACK, 45.0F);
        componentHealth.put(HitboxPart.RIGHT_TRACK, 45.0F);
    }

    public float getComponentHealth(HitboxPart part) {
        return componentHealth.getOrDefault(part, 0.0F);
    }

    // Only called after armor penetration. Missing internal references never imply a rack.
    public final void damageInternals(Vec3 point, Vec3 direction, float damage) {
        if(level().isClientSide || !isAlive() || damage<=0 || direction.lengthSqr()<1e-10)return;
        var refs=PanzerIVHitboxes.internalBoxes(this);
        if(refs.isEmpty())return;
        PanzerIVHitboxes.traceBoxes(refs,point,point.add(direction.normalize().scale(14))).ifPresent(hit->{
            String name=hit.element().name();
            if(name.equals("ammo_storage") || name.equals("ammo_rack")){
                // Destroy through normal tank death handling before applying blast damage.
                destroyFromRack();
                Vec3 at=hit.point();
                level().explode(this,at.x,at.y,at.z,4.0F,net.minecraft.world.level.Level.ExplosionInteraction.NONE);
            }else damageInternalPart(name,damage);
        });
    }

    protected void damageInternalPart(String name,float damage){}

    public boolean damageComponent(HitboxPart part, float damage) {
        if(damage>0 && isAlive() && hullBreached() && (part==HitboxPart.HULL || part==HitboxPart.FRONT_ARMOR)){
            // A breached plate cannot absorb subsequent hits or be farmed for repairs.
            setHealth(Math.max(0,getHealth()-damage));
            if(!isAlive()&&!dead)die(damageSources().genericKill());
            return true;
        }
        if (damage <= 0.0F || getComponentHealth(part) <= 0.0F) {
            return false;
        }

        float previous = getComponentHealth(part);
        float remaining = Math.max(0.0F, previous - damage);
        componentHealth.put(part, remaining);
        if(remaining==0)syncBrokenParts();

        // Component hitboxes make up the complete vehicle health pool. Scale
        // their combined 440 points to the entity's 150 health points.
        float appliedComponentDamage = previous - remaining;
        float entityDamage = appliedComponentDamage * (float) (MAX_HEALTH / TOTAL_COMPONENT_HEALTH);
        this.setHealth(Math.max(0.0F, this.getHealth() - entityDamage));
        if(part==HitboxPart.ENGINE && remaining<=0 && !level().isClientSide)stopEngine(true);

        return remaining <= 0.0F;
    }

    public boolean hullBreached(){
        return isComponentDestroyed(HitboxPart.HULL)||isComponentDestroyed(HitboxPart.FRONT_ARMOR);
    }

    public boolean drivetrainOperational(){
        return !isComponentDestroyed(HitboxPart.ENGINE) && !isComponentDestroyed(HitboxPart.LEFT_TRACK)
            && !isComponentDestroyed(HitboxPart.RIGHT_TRACK);
    }

    private void destroyFromRack() {
        if (!isRemoved() && !this.dead) {
            stopEngine(true);
            serverForwardInput = 0.0F;
            serverSteeringInput = 0.0F;
            lastDriveInputTick = -1;
            entityData.set(CLIENT_STEER, 0.0F);
            entityData.set(DRIVE_SPEED, 0.0F);
            setDeltaMovement(Vec3.ZERO);
            ejectPassengers();
            setHealth(0.0F);
            // Run normal death handling once, including removal and death events.
            die(damageSources().genericKill());
        }
    }

    private void syncBrokenParts(){
        if(level().isClientSide)return;
        int mask=0;
        for(HitboxPart part:HitboxPart.values())if(getComponentHealth(part)<=0)mask|=1<<part.ordinal();
        entityData.set(BROKEN_PARTS,mask);
    }

    public boolean isComponentDestroyed(HitboxPart part) {
        if(level().isClientSide)return (entityData.get(BROKEN_PARTS)&(1<<part.ordinal()))!=0;
        return getComponentHealth(part) <= 0.0F;
    }

    /** Broad-phase box used by entity queries and projectile targeting. */
    public AABB getVehicleHitbox() {
        AABB result = getComponentHitbox(HitboxPart.HULL);
        for (HitboxPart part : new HitboxPart[]{
                HitboxPart.FRONT_ARMOR, HitboxPart.LEFT_TRACK, HitboxPart.RIGHT_TRACK}) {
            result = result.minmax(getComponentHitbox(part));
        }
        return result;
    }

    private AABB getTerrainCollisionBox() {
        // A full-length AABB touches several one-block stair risers at once.
        // Its collision solver then sees a multi-block wall instead of steps.
        double yaw = Math.toRadians(this.getYRot());
        double halfWidth = getType() == net.satinmeat750112.armsandarmistice.entity.ModEntities.PANZER_IV_F2.get()
                ? 1.765D : getType() == net.satinmeat750112.armsandarmistice.entity.ModEntities.TIGER_H1_VAR2.get()
                ? 2.035D : TRACK_CENTER_X + TRACK_HALF_WIDTH;
        double halfLength = 0.44D;
        double xExtent = Math.abs(halfWidth * Math.cos(yaw))
                + Math.abs(halfLength * Math.sin(yaw));
        double zExtent = Math.abs(halfWidth * Math.sin(yaw))
                + Math.abs(halfLength * Math.cos(yaw));
        return new AABB(
                this.getX() - xExtent, this.getY(),
                this.getZ() - zExtent, this.getX() + xExtent,
                this.getY() + HULL_MAX_Y, this.getZ() + zExtent
        );
    }

    @Override
    public void move(@NotNull MoverType moverType, @NotNull Vec3 movement) {
        // The physical box must remain centered on the track contact area.
        // Restoring the long, pitched damage bounds here embeds the entity in
        // stair risers and corrupts the next tick's ground contact.
        this.setBoundingBox(getTerrainCollisionBox());
        super.move(moverType, movement);
        updateVehicleBoundingBox();
    }

    private void updateVehicleBoundingBox() {
        this.setBoundingBox(this.getTerrainCollisionBox());
    }

    @Override
    public void setPos(double x, double y, double z) {
        super.setPos(x, y, z);
        updateVehicleBoundingBox();
    }

    @Override
    public void refreshDimensions() {
        super.refreshDimensions();
        updateVehicleBoundingBox();
    }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        return super.doHurtTarget(target);
    }

}
