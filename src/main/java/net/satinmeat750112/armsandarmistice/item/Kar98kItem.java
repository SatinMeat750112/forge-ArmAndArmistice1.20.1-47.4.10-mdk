package net.satinmeat750112.armsandarmistice.item;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.HashMap;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Server-owned ammunition/action state; client input only requests an action. */
public final class Kar98kItem extends Item implements GeoItem {
    public static final int CAPACITY = 5;
    public static final float SIGHT_YAW_DEGREES = 0F;
    public static final int IDLE = 0, FIRE = 1, RELOAD_EMPTY = 2, RELOAD_TACTICAL = 3,
            STOW = 4, DRAW = 5, CYCLE = 6;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static final String[] ANIMATIONS = {"holding", "fire", "reload_empty", "reload_tactical", "stow", "draw", "cycle"};
    private static final RawAnimation HOLD = RawAnimation.begin().thenLoop("animation.kar98k.holding");
    private static final RawAnimation STOWED = RawAnimation.begin().thenLoop("animation.kar98k.stowed");
    private static final RawAnimation DISPLAY = RawAnimation.begin().thenLoop("animation.kar98k.display");
    private static final class Session {
        final ItemStack stack;
        int action;
        long end, start;
        Session(ItemStack stack) { this.stack = stack; }
    }

    public final boolean scoped;
    public Kar98kItem(Properties properties, boolean scoped) { super(properties); this.scoped = scoped; }
    public static boolean scoped(ItemStack stack) { return stack.getItem() instanceof Kar98kItem rifle && rifle.scoped; }
    public static int reloadTicks(ItemStack stack, int action) { return action == RELOAD_EMPTY && !scoped(stack) ? 48 : 30; }
    public static int magazine(ItemStack stack) {
        return stack.hasTag() ? Mth.clamp(stack.getTag().getInt("Kar98kMagazine"), 0, CAPACITY) : 0;
    }
    public static boolean chambered(ItemStack stack) { return stack.hasTag() && stack.getTag().getBoolean("Kar98kChambered"); }
    public static boolean stowed(ItemStack stack) { return stack.hasTag() && stack.getTag().getBoolean("Kar98kStowed"); }
    public static int action(ItemStack stack) { return stack.hasTag() ? Mth.clamp(stack.getTag().getInt("Kar98kAction"), 0, CYCLE) : IDLE; }
    public static long sequence(ItemStack stack) { return stack.hasTag() ? stack.getTag().getLong("Kar98kSequence") : 0; }
    public static boolean handView(ItemDisplayContext context) {
        return context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
    }
    public static boolean canOperate(Player player) {
        return player.isAlive() && !player.isSpectator() && SmallArmsAccess.permits(player)
                && player.getMainHandItem().getItem() instanceof Kar98kItem;
    }
    public static boolean needsCycle(ItemStack stack) { return stack.hasTag() && stack.getTag().getBoolean("Kar98kNeedsCycle"); }
    private static void clear(Session session) {
        session.stack.getOrCreateTag().remove("Kar98kAction");
        session.action = IDLE;
    }
    public static void forget(ServerPlayer player) {
        Session previous = SESSIONS.remove(player.getUUID());
        if (previous != null) clear(previous);
    }
    public static void tick(ServerPlayer player) {
        if (!canOperate(player)) { forget(player); return; }
        ItemStack stack = player.getMainHandItem();
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || session.stack != stack) {
            forget(player);
            session = new Session(stack);
            SESSIONS.put(player.getUUID(), session);
            GeoItem.getOrAssignId(stack, player.serverLevel());
            clear(session);
            if (!stowed(stack)) begin(player, session, DRAW, 8);
        }
        if (session.action == IDLE) return;
        long now = player.level().getGameTime();
        long age = now - session.start;
        if ((session.action == FIRE || session.action == CYCLE) && (age == 6 || age == 15))
            sound(player, SoundEvents.IRON_TRAPDOOR_CLOSE, .45F, age == 6 ? .9F : 1.2F);
        if (now < session.end) return;
        int finished = session.action;
        clear(session);
        if (finished == FIRE || finished == CYCLE) {
            finishCycle(player, stack);
        } else if (finished == RELOAD_EMPTY || finished == RELOAD_TACTICAL) {
            int total = magazine(stack) + (chambered(stack) ? 1 : 0);
            int wanted = finished == RELOAD_EMPTY && !scoped(stack) ? CAPACITY - total : 1;
            int added = 0;
            while (added < wanted && total + added < CAPACITY && takeShell(player)) added++;
            total += added;
            stack.getOrCreateTag().putBoolean("Kar98kChambered", total > 0);
            stack.getOrCreateTag().putInt("Kar98kMagazine", Math.max(0, total - 1));
            stack.getOrCreateTag().putBoolean("Kar98kNeedsCycle", false);
            player.getInventory().setChanged();
            if (added > 0) sound(player, SoundEvents.IRON_TRAPDOOR_CLOSE, .3F, 1.6F);
            if (added > 0 && total < CAPACITY && (player.getAbilities().instabuild || reserve(player) > 0))
                begin(player, session, RELOAD_TACTICAL, reloadTicks(stack, RELOAD_TACTICAL));
        } else if (finished == DRAW && needsCycle(stack)) {
            begin(player, session, CYCLE, 16);
        }
    }
    private static void finishCycle(ServerPlayer player, ItemStack stack) {
        int rounds = magazine(stack);
        stack.getOrCreateTag().putBoolean("Kar98kChambered", rounds > 0);
        stack.getOrCreateTag().putInt("Kar98kMagazine", Math.max(0, rounds - 1));
        stack.getOrCreateTag().putBoolean("Kar98kNeedsCycle", false);
        player.getInventory().setChanged();
    }

    private static void begin(ServerPlayer player, Session session, int action, int ticks) {
        session.action = action;
        session.start = player.level().getGameTime();
        session.end = session.start + ticks;
        CompoundTag tag = session.stack.getOrCreateTag();
        tag.putInt("Kar98kAction", action);
        tag.putLong("Kar98kActionStart", session.start);
        tag.putLong("Kar98kSequence", tag.getLong("Kar98kSequence") + 1);
        player.getInventory().setChanged();
    }
    /** 0 = fire, 1 = reload, 2 = stow/draw. No ammunition values are accepted from the client. */
    public static void request(ServerPlayer player, int request, float yaw, float pitch) {
        if (request == 0 && (!Float.isFinite(yaw) || !Float.isFinite(pitch) || pitch < -90 || pitch > 90)) return;
        if (!canOperate(player) || player.containerMenu != player.inventoryMenu) return;
        tick(player);
        Session session = SESSIONS.get(player.getUUID());
        if (session == null) return;
        ItemStack stack = session.stack;
        if (request == 2) {
            if (session.action != IDLE && session.action != RELOAD_EMPTY && session.action != RELOAD_TACTICAL) return;
            boolean lower = !stowed(stack);
            stack.getOrCreateTag().putBoolean("Kar98kStowed", lower);
            begin(player, session, lower ? STOW : DRAW, lower ? 9 : 8);
            sound(player, SoundEvents.ARMOR_EQUIP_LEATHER, .5F, 1.0F);
            return;
        }
        // Stop a shell insertion before consuming its ammunition when the player fires.
        if (request == 0 && chambered(stack) && session.action == RELOAD_TACTICAL) clear(session);
        if (session.action != IDLE || stowed(stack)) return;
        if (needsCycle(stack)) { begin(player, session, CYCLE, 16); return; }
        if (request == 1) {
            if ((magazine(stack) + (chambered(stack) ? 1 : 0) >= CAPACITY) || (!player.getAbilities().instabuild && reserve(player) == 0)) return;
            boolean empty = !chambered(stack);
            begin(player, session, empty ? RELOAD_EMPTY : RELOAD_TACTICAL, reloadTicks(stack, empty ? RELOAD_EMPTY : RELOAD_TACTICAL));
            sound(player, SoundEvents.IRON_TRAPDOOR_OPEN, .35F, 1.7F);
        } else if (request == 0) {
            if (player.getCooldowns().isOnCooldown(stack.getItem())) return;
            player.getCooldowns().addCooldown(stack.getItem(), 20);
            if (!chambered(stack)) {
                if (magazine(stack) > 0) begin(player, session, CYCLE, 16);
                else sound(player, SoundEvents.LEVER_CLICK, .3F, 1.7F);
                return;
            }
            Vec3 direction = Vec3.directionFromRotation(pitch, yaw).normalize();
            ProjectileLibrary.launch(player.level(), player, ProjectileLibrary.ROUND_792_MAUSER, muzzlePosition(player, direction), direction);
            CompoundTag tag = stack.getOrCreateTag();
            tag.putBoolean("Kar98kChambered", false);
            tag.putBoolean("Kar98kNeedsCycle", true);
            begin(player, session, FIRE, 20);
            sound(player, SoundEvents.GENERIC_EXPLODE, .85F, 1.35F);
        }
    }
    private static Vec3 muzzlePosition(ServerPlayer player, Vec3 direction) {
        Vec3 eye = player.getEyePosition();
        double distance = 1.25D;
        Vec3 end = eye.add(direction.scale(distance));
        var blockHit = player.level().clip(new net.minecraft.world.level.ClipContext(eye, end,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        if (blockHit.getType() != net.minecraft.world.phys.HitResult.Type.MISS)
            distance = Math.max(0D, eye.distanceTo(blockHit.getLocation()) - .05D);
        // Do not skip a target standing between the eye and the normal muzzle point.
        var search = new net.minecraft.world.phys.AABB(eye, end).inflate(.3D);
        for (var target : player.level().getEntities(player, search,
                e -> e.isAlive() && e.isPickable() && !e.isSpectator() && !e.isPassengerOfSameVehicle(player))) {
            var bounds = target.getBoundingBox().inflate(.1D);
            if (bounds.contains(eye)) { distance = 0D; break; }
            var intercept = bounds.clip(eye, end);
            if (intercept.isPresent()) distance = Math.min(distance,
                    Math.max(0D, eye.distanceTo(intercept.get()) - .05D));
        }
        return eye.add(direction.scale(distance));
    }
    public static int reserve(Player player) {
        int count = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack ammo = player.getInventory().getItem(slot);
            if (ammo.is(Moditems.ROUND_792_MAUSER.get())) count += ammo.getCount();
        }
        return count;
    }
    private static boolean takeShell(ServerPlayer player) {
        if (player.getAbilities().instabuild) return true;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack ammo = player.getInventory().getItem(slot);
            if (ammo.is(Moditems.ROUND_792_MAUSER.get())) { ammo.shrink(1); return true; }
        }
        return false;
    }
    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // Actual shots use the edge-triggered input packet, never vanilla held-use repeats.
        return InteractionResultHolder.fail(player.getItemInHand(hand));
    }
    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }
    @Override public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.arms_and_armistice.kar98k_ammo", magazine(stack), chambered(stack) ? 1 : 0).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.arms_and_armistice.colt_controls").withStyle(ChatFormatting.DARK_GRAY));
    }
    @Override public boolean isPerspectiveAware() { return true; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        final long[] previous = {Long.MIN_VALUE};
        controllers.add(new AnimationController<Kar98kItem>(this, "weapon", 0, state -> {
            ItemStack stack = state.getData(DataTickets.ITEMSTACK);
            if (stack == null) return PlayState.STOP;
            if (!handView(state.getData(DataTickets.ITEM_RENDER_PERSPECTIVE))) return state.setAndContinue(DISPLAY);
            long sequence = sequence(stack);
            if (previous[0] != sequence) { state.getController().forceAnimationReset(); previous[0] = sequence; }
            int action = action(stack);
            if (action != IDLE) return state.setAndContinue(RawAnimation.begin().thenPlayAndHold("animation.kar98k." + ANIMATIONS[action]));
            return state.setAndContinue(stowed(stack) ? STOWED : HOLD);
        }));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        // Extend ArmPose before vanilla initializes its enum switch tables.
        net.satinmeat750112.armsandarmistice.item.client.Kar98kPoses.initialize();
        consumer.accept(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;
            @Override public boolean applyForgeHandTransform(com.mojang.blaze3d.vertex.PoseStack pose,
                    net.minecraft.client.player.LocalPlayer player, net.minecraft.world.entity.HumanoidArm arm,
                    ItemStack stack, float partialTick, float equip, float swing) {
                float aim = net.satinmeat750112.armsandarmistice.item.client.Colt1911ClientEvents.aimProgress(partialTick);
                if (!scoped(stack)) {
                    net.satinmeat750112.armsandarmistice.item.client.Kar98kSightAlignment.apply(pose, aim, equip);
                } else {
                    net.satinmeat750112.armsandarmistice.item.client.Kar98kSightAlignment.applyScope(pose, aim, equip);
                }
                return true;
            }
            @Override public net.minecraft.client.model.HumanoidModel.ArmPose getArmPose(
                    net.minecraft.world.entity.LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return hand == InteractionHand.MAIN_HAND && SmallArmsAccess.permits(entity)
                        ? net.satinmeat750112.armsandarmistice.item.client.Kar98kPoses.HOLD : null;
            }
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new net.satinmeat750112.armsandarmistice.item.client.Kar98kRenderer();
                return renderer;
            }
        });
    }
}
