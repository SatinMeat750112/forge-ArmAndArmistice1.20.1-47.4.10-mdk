package net.satinmeat750112.armsandarmistice.projectile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.NetworkHooks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Swept collision with per-ammunition gravity, no fire and no explosive block damage. */
public class LibraryProjectileEntity extends Projectile implements GeoEntity, net.minecraftforge.entity.IEntityAdditionalSpawnData {
    private static final EntityDataAccessor<String> DEFINITION =
            SynchedEntityData.defineId(LibraryProjectileEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<org.joml.Vector3f> PRECISE_MOTION =
            SynchedEntityData.defineId(LibraryProjectileEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Boolean> DEBUG_FROZEN =
            SynchedEntityData.defineId(LibraryProjectileEntity.class, EntityDataSerializers.BOOLEAN);
    public boolean isDebugFrozen() { return entityData.get(DEBUG_FROZEN); }
    public void freezeForDebug(Vec3 muzzle, Vec3 direction) {
        Vec3 held = muzzle.add(direction.normalize().scale(5.0D));
        setPos(held.x, held.y, held.z);
        entityData.set(DEBUG_FROZEN, true);
        setGlowingTag(true);
        // Retain velocity and orientation for inspection and eventual resumption.
    }
    @Override public boolean shouldRenderAtSqrDistance(double distance) {
        return isDebugFrozen() ? distance < 256.0D * 256.0D : super.shouldRenderAtSqrDistance(distance);
    }
    private boolean preciseMotionReceived;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int age;
    private double travelDistance;
    public double getTravelDistance() { return travelDistance; }

    public LibraryProjectileEntity(EntityType<? extends LibraryProjectileEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override protected void defineSynchedData() {
        entityData.define(DEBUG_FROZEN, false);
        entityData.define(DEFINITION, "arms_and_armistice:shell_75mm");
        entityData.define(PRECISE_MOTION, new org.joml.Vector3f());
    }
    public void setDefinition(ProjectileDefinition definition) { entityData.set(DEFINITION, definition.id().toString()); }
    public ProjectileDefinition getDefinition() {
        return ProjectileLibrary.get(ResourceLocation.tryParse(entityData.get(DEFINITION)));
    }

    /** Projectile.shoot uses arrow angles; our renderer uses rotateTowardsMovement angles. */
    @Override public void shoot(double x, double y, double z, float speed, float spread) {
        super.shoot(x, y, z, speed, spread);
        alignWithVelocity(true);
    }

    private void alignWithVelocity(boolean snap) {
        ProjectileUtil.rotateTowardsMovement(this, 1.0F);
        if (snap) {
            yRotO = getYRot();
            xRotO = getXRot();
        }
    }

    /** Vanilla motion packets clamp each axis to +/-3.9, changing fast diagonal flight. */
    public void synchronizeMotion() {
        if (!level().isClientSide) {
            Vec3 motion = getDeltaMovement();
            entityData.set(PRECISE_MOTION, new org.joml.Vector3f((float)motion.x, (float)motion.y, (float)motion.z));
        }
    }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (PRECISE_MOTION.equals(key) && level().isClientSide) {
            var motion = entityData.get(PRECISE_MOTION);
            setDeltaMovement(motion.x, motion.y, motion.z);
            preciseMotionReceived = true;
        }
    }
    @Override public void lerpMotion(double x, double y, double z) {
        // Spawn data and our atomic vector update are authoritative; ignore lossy vanilla updates.
        if (!level().isClientSide || !preciseMotionReceived) super.lerpMotion(x, y, z);
    }
    @Override public void writeSpawnData(net.minecraft.network.FriendlyByteBuf buffer) {
        buffer.writeBoolean(isDebugFrozen());
        buffer.writeUtf(entityData.get(DEFINITION));
        Vec3 motion = getDeltaMovement();
        buffer.writeDouble(motion.x); buffer.writeDouble(motion.y); buffer.writeDouble(motion.z);
    }
    @Override public void readSpawnData(net.minecraft.network.FriendlyByteBuf buffer) {
        entityData.set(DEBUG_FROZEN, buffer.readBoolean());
        entityData.set(DEFINITION, buffer.readUtf());
        setDeltaMovement(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        preciseMotionReceived = true;
        alignWithVelocity(true);
    }

    private boolean waterEntryEffect;

    @Override public void tick() {
        super.tick();
        if (isDebugFrozen()) {
            if (level().isClientSide || ProjectileDebug.enabled(level())) return;
            entityData.set(DEBUG_FROZEN, false);
            setGlowingTag(false);
        }
        if(level().isClientSide&&getDefinition()==ProjectileLibrary.M13_ROCKET)level().addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,getX(),getY(),getZ(),0,.01,0);
        Vec3 velocity = getDeltaMovement();
        Vec3 start = position();
        double gravity = getDefinition().gravity();
        // Midpoint integration gives a smooth ballistic arc independent of launch speed.
        Vec3 step = velocity.add(0, -gravity * .5D, 0);
        Vec3 end = start.add(step);
        if (!level().isClientSide) {
            if (++age >= getDefinition().lifetimeTicks() || !level().hasChunkAt(blockPosition())) {
                discard();
                return;
            }
            if((getDefinition()==ProjectileLibrary.M13_ROCKET||net.satinmeat750112.armsandarmistice.naval.NavalBlast.naval(this))&&!net.satinmeat750112.armsandarmistice.naval.NavalBallistics.loadedSegment(level(),start,end)){discard();return;}
            boolean checkWater=!waterEntryEffect && !level().getFluidState(net.minecraft.core.BlockPos.containing(start)).is(net.minecraft.tags.FluidTags.WATER);
            var firstBlock=level().clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,checkWater?ClipContext.Fluid.ANY:ClipContext.Fluid.NONE,this));
            boolean enteredWater=checkWater && firstBlock.getType()!=HitResult.Type.MISS && level().getFluidState(firstBlock.getBlockPos()).is(net.minecraft.tags.FluidTags.WATER);
            // Dry trajectories keep a single block ray cast. Only water entries need
            // a second solid-only cast so their existing ballistics remain unchanged.
            HitResult hit=enteredWater?level().clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)):firstBlock;
            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(this, start, hit.getLocation(),
                    getBoundingBox().expandTowards(step).inflate(1.0D), entity -> canHitEntity(entity) && !(entity instanceof net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity) && !net.satinmeat750112.armsandarmistice.armor.ArmorSystem.hasArmor(entity),
                    start.distanceToSqr(hit.getLocation()));
            if (entityHit != null) hit = entityHit;
            EntityHitResult armorHit = net.satinmeat750112.armsandarmistice.armor.ArmorSystem.trace(
                    level(), getOwner(), start, hit.getLocation());
            if (armorHit != null) hit = armorHit;
            var shipHit=net.satinmeat750112.armsandarmistice.ship.ShipExplosionDamage.trace(level(),getOwner(),start,hit.getLocation());
            if(shipHit!=null)hit=shipHit;
            if(enteredWater && start.distanceToSqr(firstBlock.getLocation())<=start.distanceToSqr(hit.getLocation())+1e-8) {
                waterEntryEffect=true;
                var p=firstBlock.getLocation();
                ((net.minecraft.server.level.ServerLevel)level()).sendParticles(net.satinmeat750112.armsandarmistice.particle.ModParticles.SMALL_BULLET_SPLASH.get(),p.x,p.y+.03,p.z,1,0,0,0,0);
            }
            travelDistance += start.distanceTo(hit.getLocation());
            if (hit.getType() != HitResult.Type.MISS && !ForgeEventFactory.onProjectileImpact(this, hit)) {
                onHit(hit);
                if (isRemoved()) return;
            }
        }
        setPos(end.x, end.y, end.z);
        if (gravity > 0) {
            setDeltaMovement(velocity.add(0, -gravity, 0));
        }
        alignWithVelocity(false);
        synchronizeMotion();
    }

    @Override protected boolean canHitEntity(Entity entity) {
        if (net.satinmeat750112.armsandarmistice.event.TankGunnerEvents.protectedRider(entity)) return false;
        Entity owner = getOwner();
        if (owner != null && (entity == owner || entity.getRootVehicle() == owner.getRootVehicle())) return false;
        return super.canHitEntity(entity);
    }

    @Override protected void onHitEntity(EntityHitResult hit) {
        if (level().isClientSide) return;
        if(getDefinition()==ProjectileLibrary.M13_ROCKET){KatyushaBlast.explode(level(),this,hit.getLocation());discard();return;}
        if (ProjectileLibrary.isHighExplosive(getDefinition())) {
            if(hit.getEntity() instanceof net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity ship)
                getPersistentData().putUUID("NavalDirectShip",ship.getUUID());
            if(hit.getEntity() instanceof net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity tank
                    && net.satinmeat750112.armsandarmistice.claims.Territories.build(level(),tank.blockPosition(),getOwner()))
                net.satinmeat750112.armsandarmistice.armor.ArmorSystem.impact(this,hit);
            detonateHE(hit.getLocation());
            return;
        }
        Entity target = hit.getEntity();
        if(target instanceof net.satinmeat750112.armsandarmistice.ship.BuiltShipEntity){net.satinmeat750112.armsandarmistice.ship.ShipExplosionDamage.armorImpact(this,hit);discard();return;}
        if (!net.satinmeat750112.armsandarmistice.claims.Territories.build(level(), target.blockPosition(), getOwner())) { discard(); return; }
        if (!ProjectileLibrary.handleImpact(this, hit)) {
            var source = damageSources().thrown(this, getOwner());
            float damage = getDefinition().damageAt(getTravelDistance());
            if (ProjectileLibrary.isPellet(getDefinition())) {
                net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                        ResourceLocation.fromNamespaceAndPath("arms_and_armistice", "buckshot"));
                source = new net.minecraft.world.damagesource.DamageSource(
                        level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                                .getHolderOrThrow(key), this, getOwner());
                // Game balance falloff after ~15 blocks; each pellet still collides independently.
                damage *= Math.max(.25F, 1F - Math.max(0, age - 3) * .075F);
            }
            if (ProjectileLibrary.isSmallArms(getDefinition())
                    && target instanceof net.minecraft.world.entity.LivingEntity living
                    && isHeadshot(living)) {
                var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                        ResourceLocation.fromNamespaceAndPath("arms_and_armistice", "small_arms_headshot"));
                source = new net.minecraft.world.damagesource.DamageSource(
                        level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                                .getHolderOrThrow(key), this, getOwner());
                damage = Math.max(20F, living.getHealth() + living.getAbsorptionAmount() + 1F);
            }
            // Use normal damage/death events: PvP rules, protected crew, creative mode and totems still apply.
            target.hurt(source, damage);
        }
        discard();
    }

    private boolean isHeadshot(net.minecraft.world.entity.LivingEntity target) {
        // Use entry into the actual body, not ProjectileUtil's expanded collision box.
        // Eye height follows crouching, swimming, babies and differently sized mobs.
        Vec3 start = position();
        var entry = target.getBoundingBox().clip(start, start.add(getDeltaMovement()));
        if (entry.isEmpty()) return false;
        double radius = Math.min(.30D, target.getBbHeight() * .18D);
        return Math.abs(entry.get().y - target.getEyeY()) <= radius;
    }

    @Override protected void onHitBlock(BlockHitResult hit) {
        if(!level().isClientSide && getDefinition()==ProjectileLibrary.M13_ROCKET){KatyushaBlast.explode(level(),this,hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(.05)));discard();return;}
        if (!level().isClientSide && ProjectileLibrary.isHighExplosive(getDefinition())) { detonateHE(hit.getLocation()); return; }
        super.onHitBlock(hit);
        if (!level().isClientSide) discard();
    }

    private void detonateHE(Vec3 impact) {
        if(level().isClientSide || isRemoved())return;
        // Standard Forge explosion hooks preserve claim protection, exposure and mobGriefing behavior.
        setPos(impact.x,impact.y,impact.z);
        level().explode(this,impact.x,impact.y,impact.z,net.satinmeat750112.armsandarmistice.naval.NavalBlast.naval(this)?net.satinmeat750112.armsandarmistice.naval.NavalBlast.power(this):ProjectileLibrary.blastPower(getDefinition()),false,Level.ExplosionInteraction.MOB);
        discard();
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("DebugFrozen", isDebugFrozen());
        tag.putString("ProjectileDefinition", entityData.get(DEFINITION));
        tag.putInt("ProjectileAge", age);
        tag.putDouble("TravelDistance", travelDistance);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setDefinition(ProjectileLibrary.get(ResourceLocation.tryParse(tag.getString("ProjectileDefinition"))));
        entityData.set(DEBUG_FROZEN, tag.getBoolean("DebugFrozen"));
        setGlowingTag(isDebugFrozen());
        age = Math.max(0, tag.getInt("ProjectileAge"));
        travelDistance = Math.max(0, tag.getDouble("TravelDistance"));
        setNoGravity(true);
    }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
