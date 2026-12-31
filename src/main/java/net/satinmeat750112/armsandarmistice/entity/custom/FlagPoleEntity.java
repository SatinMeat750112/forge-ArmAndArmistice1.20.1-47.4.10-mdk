package net.satinmeat750112.armsandarmistice.entity.custom;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.satinmeat750112.armsandarmistice.item.FlagItem;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class FlagPoleEntity extends Entity implements GeoEntity {
    private static final EntityDataAccessor<Integer> FLAG = SynchedEntityData.defineId(FlagPoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(FlagPoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START = SynchedEntityData.defineId(FlagPoleEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Float> FROM = SynchedEntityData.defineId(FlagPoleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(FlagPoleEntity.class, EntityDataSerializers.INT);
    private static final int DOWN = 0, RAISING = 1, UP = 2, LOWERING = 3;
    private static final RawAnimation RAISE = RawAnimation.begin().thenPlayAndHold("Flag_Raise");
    private static final RawAnimation LOWER = RawAnimation.begin().thenPlayAndHold("Flag_Lower");
    private static final RawAnimation SWAY = RawAnimation.begin().thenLoop("flag_sway");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public FlagPoleEntity(EntityType<? extends FlagPoleEntity> type, Level level) { super(type, level); setNoGravity(true); }
    @Override protected void defineSynchedData() {
        entityData.define(FLAG, -1); entityData.define(PHASE, DOWN); entityData.define(START, 0L);
        entityData.define(FROM, 0F); entityData.define(DURATION, 140);
    }
    public int flag() { return entityData.get(FLAG); }
    public float flagHeight(float partialTick) {
        int phase = entityData.get(PHASE);
        if (phase == DOWN) return .75F;
        if (phase == UP) return 120F;
        float progress = Mth.clamp((float)(level().getGameTime() - entityData.get(START) + partialTick)
                / entityData.get(DURATION), 0, 1);
        return Mth.lerp(progress, entityData.get(FROM), phase == RAISING ? 120F : .75F);
    }
    private void start(boolean raise, float from) {
        entityData.set(FROM, from);
        entityData.set(START, level().getGameTime());
        entityData.set(DURATION, Math.max(1, Math.round(140F * Math.abs((raise ? 120F : .75F) - from) / 120F)));
        entityData.set(PHASE, raise ? RAISING : LOWERING);
    }
    @Override public void tick() {
        super.tick();
        if (!level().isClientSide && (entityData.get(PHASE) == RAISING || entityData.get(PHASE) == LOWERING)
                && level().getGameTime() - entityData.get(START) >= entityData.get(DURATION))
            entityData.set(PHASE, entityData.get(PHASE) == RAISING ? UP : DOWN);
    }
    @Override public InteractionResult interact(Player player, InteractionHand hand) {
        if (!player.mayBuild() || !level().mayInteract(player, blockPosition())) return InteractionResult.FAIL;
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof FlagItem replacement) {
            if (flag() == replacement.variant()) return InteractionResult.sidedSuccess(level().isClientSide);
            if (!level().isClientSide) {
                giveFlag(player);
                entityData.set(FLAG, replacement.variant());
                if (!player.getAbilities().instabuild) held.shrink(1);
                start(true, 0);
                sound();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!held.isEmpty() || flag() < 0) return InteractionResult.PASS;
        if (!level().isClientSide) {
            if (player.isShiftKeyDown()) {
                giveFlag(player); entityData.set(FLAG, -1); entityData.set(PHASE, DOWN);
            } else {
                int phase = entityData.get(PHASE);
                start(phase == DOWN || phase == LOWERING, flagHeight(0));
            }
            sound();
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
    @Override public InteractionResult interactAt(Player player, Vec3 hit, InteractionHand hand) { return interact(player, hand); }
    private ItemStack flagStack() { return flag() < 0 ? ItemStack.EMPTY : new ItemStack(Moditems.FLAGS.get(flag()).get()); }
    private void giveFlag(Player player) {
        ItemStack previous = flagStack();
        if (!previous.isEmpty() && !player.getAbilities().instabuild && !player.getInventory().add(previous)) player.drop(previous, false);
    }
    private void sound() { level().playSound(null, getX(), getY(), getZ(), SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, .7F, .8F); }
    @Override public boolean hurt(DamageSource source, float amount) {
        if (!net.satinmeat750112.armsandarmistice.claims.Territories.build(level(), blockPosition(), source.getEntity())) return false;
        if (isInvulnerableTo(source) || isRemoved() || amount <= 0) return false;
        if (source.getEntity() instanceof Player player && (!player.mayBuild() || !level().mayInteract(player, blockPosition()))) return false;
        if (level().isClientSide) return true;
        boolean creative = source.getEntity() instanceof Player player && player.getAbilities().instabuild;
        if (!creative && level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            spawnAtLocation(Moditems.FLAG_POLE.get());
            ItemStack flag = flagStack(); if (!flag.isEmpty()) spawnAtLocation(flag);
        }
        discard();
        return true;
    }
    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean canBeCollidedWith() { return !isRemoved(); }
    @Override public boolean isPushable() { return false; }
    @Override public ItemStack getPickResult() { return new ItemStack(Moditems.FLAG_POLE.get()); }
    @Override public AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(4, 1, 4); }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("FlagVariant", flag()); tag.putInt("FlagPhase", entityData.get(PHASE));
        tag.putFloat("FlagHeight", flagHeight(0));
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        int variant = tag.contains("FlagVariant") ? tag.getInt("FlagVariant") : -1;
        entityData.set(FLAG, variant >= 0 && variant < Moditems.FLAGS.size() ? variant : -1);
        int phase = Mth.clamp(tag.getInt("FlagPhase"), DOWN, LOWERING);
        entityData.set(PHASE, phase);
        if (phase == RAISING || phase == LOWERING) start(phase == RAISING, Mth.clamp(tag.getFloat("FlagHeight"), 0, 120));
    }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<FlagPoleEntity>(this, "hoist", 0, state -> {
            if (flag() < 0) return PlayState.STOP;
            return state.setAndContinue(entityData.get(PHASE) == RAISING || entityData.get(PHASE) == UP ? RAISE : LOWER);
        }));
        controllers.add(new AnimationController<FlagPoleEntity>(this, "wind", 0,
                state -> flag() < 0 ? PlayState.STOP : state.setAndContinue(SWAY)));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
