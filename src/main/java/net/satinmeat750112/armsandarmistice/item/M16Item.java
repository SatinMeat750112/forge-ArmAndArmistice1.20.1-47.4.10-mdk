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
public final class M16Item extends Item implements GeoItem {
    public static final int CAPACITY = 30;
    public static final int IDLE = 0, FIRE = 1, RELOAD_EMPTY = 2, RELOAD_TACTICAL = 3,
            STOW = 4, DRAW = 5, FIRE_LAST = 6;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static final String[] ANIMATIONS = {"holding", "fire", "reload_empty", "reload_tactical", "stow", "draw", "fire_last"};
    private static final RawAnimation HOLD = RawAnimation.begin().thenLoop("animation.m16.holding");
    private static final RawAnimation STOWED = RawAnimation.begin().thenLoop("animation.m16.stowed");
    private static final RawAnimation DISPLAY = RawAnimation.begin().thenLoop("animation.m16.display");
    private static final class Session {
        final ItemStack stack;
        int action;
        int burstRemaining;
        int recoilChain;
        long lastRecoil = Long.MIN_VALUE;
        long end, start, nextShot;
        Session(ItemStack stack) { this.stack = stack; }
    }

    public M16Item(Properties properties) { super(properties); }
    public static int magazine(ItemStack stack) {
        return stack.hasTag() ? Mth.clamp(stack.getTag().getInt("M16Magazine"), 0, CAPACITY) : 0;
    }
    public static boolean chambered(ItemStack stack) { return stack.hasTag() && stack.getTag().getBoolean("M16Chambered"); }
    public static boolean stowed(ItemStack stack) { return stack.hasTag() && stack.getTag().getBoolean("M16Stowed"); }
    public static int action(ItemStack stack) { return stack.hasTag() ? Mth.clamp(stack.getTag().getInt("M16Action"), 0, FIRE_LAST) : IDLE; }
    public static long sequence(ItemStack stack) { return stack.hasTag() ? stack.getTag().getLong("M16Sequence") : 0; }
    public static boolean handView(ItemDisplayContext context) {
        return context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
    }
    public static boolean canOperate(Player player) {
        return player.isAlive() && !player.isSpectator() && SmallArmsAccess.permits(player)
                && player.getMainHandItem().getItem() instanceof M16Item;
    }
    public static int mode(ItemStack stack) { return stack.hasTag() ? Mth.clamp(stack.getTag().getInt("M16Mode"), 0, 2) : 0; }
    public static String modeName(ItemStack stack) { return switch(mode(stack)) { case 1 -> "Burst"; case 2 -> "Automatic"; default -> "Semi-auto"; }; }
    private static void clear(Session session) {
        session.stack.getOrCreateTag().remove("M16Action");
        session.action = IDLE;
    }
    public static void forget(ServerPlayer player) {
        Session previous = SESSIONS.remove(player.getUUID());
        if (previous != null) clear(previous);
    }
    public static void tick(ServerPlayer player) {
        if (!canOperate(player) || player.containerMenu != player.inventoryMenu) { forget(player); return; }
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
        if (session.action == RELOAD_EMPTY || session.action == RELOAD_TACTICAL) {
            if (age == 6 || age == 25) sound(player, SoundEvents.IRON_TRAPDOOR_CLOSE, .45F, 1.6F);
        }
        if (now < session.end) return;
        if (session.action == RELOAD_EMPTY || session.action == RELOAD_TACTICAL) finishReload(player, stack);
        clear(session);
        if (session.burstRemaining > 0) {
            session.burstRemaining--;
            shoot(player, session, player.getYRot(), player.getXRot());
        }
    }
    private static void begin(ServerPlayer player, Session session, int action, int ticks) {
        session.action = action;
        session.start = player.level().getGameTime();
        session.end = session.start + ticks;
        CompoundTag tag = session.stack.getOrCreateTag();
        tag.putInt("M16Action", action);
        tag.putLong("M16ActionStart", session.start);
        tag.putLong("M16Sequence", tag.getLong("M16Sequence") + 1);
        player.getInventory().setChanged();
    }
    /** 0 = fire, 1 = reload, 2 = stow/draw, 3 = cycle fire mode. No ammunition values are accepted from the client. */
    public static void request(ServerPlayer player, int request, float yaw, float pitch) {
        if ((request == 0 || request == 4) && (!Float.isFinite(yaw) || !Float.isFinite(pitch) || pitch < -90 || pitch > 90)) return;
        if (!canOperate(player) || player.containerMenu != player.inventoryMenu) return;
        if (request == 4) {
            if (mode(player.getMainHandItem()) != 2) return;
            request = 0;
        }
        tick(player);
        Session session = SESSIONS.get(player.getUUID());
        if (session == null) return;
        ItemStack stack = session.stack;
        if (request == 3) {
            if (session.action != IDLE) return;
            session.burstRemaining = 0;
            stack.getOrCreateTag().putInt("M16Mode", (mode(stack) + 1) % 3);
            player.getInventory().setChanged();
            sound(player, SoundEvents.LEVER_CLICK, .25F, 1.5F);
            return;
        }
        if (request == 2) {
            session.burstRemaining = 0;
            if (session.action != IDLE && session.action != RELOAD_EMPTY && session.action != RELOAD_TACTICAL) return;
            boolean lower = !stowed(stack);
            stack.getOrCreateTag().putBoolean("M16Stowed", lower);
            begin(player, session, lower ? STOW : DRAW, lower ? 9 : 8);
            sound(player, SoundEvents.ARMOR_EQUIP_LEATHER, .5F, 1.0F);
            return;
        }
        if (session.action != IDLE || stowed(stack)) return;
        if (request == 1) {
            if (magazine(stack) + (chambered(stack) ? 1 : 0) >= CAPACITY || (!player.getAbilities().instabuild && reserve(player) == 0)) return;
            boolean empty = !chambered(stack);
            begin(player, session, empty ? RELOAD_EMPTY : RELOAD_TACTICAL, empty ? 48 : 36);
            sound(player, SoundEvents.IRON_TRAPDOOR_OPEN, .35F, 1.7F);
        } else if (request == 0) {
            if (shoot(player, session, yaw, pitch) && mode(stack) == 1) session.burstRemaining = 2;
        }
    }
    private static boolean shoot(ServerPlayer player, Session session, float yaw, float pitch) {
        ItemStack stack = session.stack;
        if (player.level().getGameTime() < session.nextShot || stowed(stack)) return false;
        session.nextShot = player.level().getGameTime() + 2;
        if (!chambered(stack)) {
            session.burstRemaining = 0;
            sound(player, SoundEvents.LEVER_CLICK, .3F, 1.7F);
            return false;
        }
        Vec3 direction = Vec3.directionFromRotation(pitch, yaw);
        ProjectileLibrary.launch(player.level(), player, ProjectileLibrary.ROUND_556,
                muzzlePosition(player, direction), direction);
        long now = player.level().getGameTime();
        session.recoilChain = session.lastRecoil == Long.MIN_VALUE || now - session.lastRecoil > 6
                ? 0 : Math.min(12, session.recoilChain + 1);
        session.lastRecoil = now;
        float climb = .8F + .09F * session.recoilChain;
        float horizontal = (player.getRandom().nextFloat() * 2F - 1F) * (.20F + .025F * session.recoilChain);
        float stance = player.isCrouching() ? .75F : 1F;
        net.satinmeat750112.armsandarmistice.network.Colt1911Network.recoil(player, climb * stance, horizontal * stance);
        int remaining = magazine(stack);
        stack.getOrCreateTag().putBoolean("M16Chambered", remaining > 0);
        stack.getOrCreateTag().putInt("M16Magazine", Math.max(0, remaining - 1));
        begin(player, session, remaining > 0 ? FIRE : FIRE_LAST, 2);
        sound(player, SoundEvents.GENERIC_EXPLODE, .55F, 1.8F);
        return true;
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
            if (ammo.is(Moditems.ROUND_556.get())) count += ammo.getCount();
        }
        return count;
    }
    private static void finishReload(ServerPlayer player, ItemStack stack) {
        int needed = CAPACITY - magazine(stack) - (chambered(stack) ? 1 : 0), supplied = 0;
        if (player.getAbilities().instabuild) supplied = needed;
        else {
            for (int slot = 0; slot < player.getInventory().getContainerSize() && supplied < needed; slot++) {
                ItemStack ammo = player.getInventory().getItem(slot);
                if (!ammo.is(Moditems.ROUND_556.get())) continue;
                int take = Math.min(needed - supplied, ammo.getCount());
                ammo.shrink(take);
                supplied += take;
            }
        }
        int rounds = magazine(stack) + supplied;
        CompoundTag tag = stack.getOrCreateTag();
        if (!chambered(stack) && rounds > 0) {
            tag.putBoolean("M16Chambered", true);
            rounds--;
        }
        tag.putInt("M16Magazine", rounds);
        player.getInventory().setChanged();
        sound(player, SoundEvents.IRON_TRAPDOOR_CLOSE, .4F, 1.8F);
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
        lines.add(Component.translatable("tooltip.arms_and_armistice.m16_ammo", magazine(stack), chambered(stack) ? 1 : 0).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.arms_and_armistice.m16_controls").withStyle(ChatFormatting.DARK_GRAY));
    }
    @Override public boolean isPerspectiveAware() { return true; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        final long[] previous = {Long.MIN_VALUE};
        controllers.add(new AnimationController<M16Item>(this, "weapon", 0, state -> {
            ItemStack stack = state.getData(DataTickets.ITEMSTACK);
            if (stack == null) return PlayState.STOP;
            if (!handView(state.getData(DataTickets.ITEM_RENDER_PERSPECTIVE))) return state.setAndContinue(DISPLAY);
            long sequence = sequence(stack);
            if (previous[0] != sequence) { state.getController().forceAnimationReset(); previous[0] = sequence; }
            int action = action(stack);
            if (action != IDLE) return state.setAndContinue(RawAnimation.begin().thenPlayAndHold("animation.m16." + ANIMATIONS[action]));
            return state.setAndContinue(stowed(stack) ? STOWED : HOLD);
        }));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        // Extend ArmPose before vanilla initializes its enum switch tables.
        net.satinmeat750112.armsandarmistice.item.client.M16Poses.initialize();
        consumer.accept(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;
            @Override public boolean applyForgeHandTransform(com.mojang.blaze3d.vertex.PoseStack pose,
                    net.minecraft.client.player.LocalPlayer player, net.minecraft.world.entity.HumanoidArm arm,
                    ItemStack stack, float partialTick, float equip, float swing) {
                float aim = net.satinmeat750112.armsandarmistice.item.client.Colt1911ClientEvents.aimProgress(partialTick);
                net.satinmeat750112.armsandarmistice.item.client.M16SightAlignment.apply(pose, aim, equip);
                return true;
            }
            @Override public net.minecraft.client.model.HumanoidModel.ArmPose getArmPose(
                    net.minecraft.world.entity.LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return hand == InteractionHand.MAIN_HAND && SmallArmsAccess.permits(entity)
                        ? net.satinmeat750112.armsandarmistice.item.client.M16Poses.HOLD : null;
            }
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new net.satinmeat750112.armsandarmistice.item.client.M16Renderer();
                return renderer;
            }
        });
    }
}
