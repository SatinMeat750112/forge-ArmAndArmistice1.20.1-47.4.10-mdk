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
public final class Colt1911Item extends Item implements GeoItem {
    public static final int CAPACITY = 7;
    public static final float SIGHT_YAW_DEGREES = 3.25F;
    public static final int IDLE = 0, FIRE = 1, RELOAD_EMPTY = 2, RELOAD_TACTICAL = 3,
            STOW = 4, DRAW = 5, FIRE_LAST = 6;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static final String[] ANIMATIONS = {"holding", "fire", "reload_empty", "reload_tactical", "stow", "draw", "fire_last"};
    private static final RawAnimation HOLD = RawAnimation.begin().thenLoop("animation.colt_1911.holding");
    private static final RawAnimation STOWED = RawAnimation.begin().thenLoop("animation.colt_1911.stowed");
    private static final RawAnimation DISPLAY = RawAnimation.begin().thenLoop("animation.colt_1911.display");
    private static final class Session {
        final ItemStack stack;
        int action;
        long end, start;
        Session(ItemStack stack) { this.stack = stack; }
    }

    public Colt1911Item(Properties properties) { super(properties); }
    public static int magazine(ItemStack stack) {
        return stack.hasTag() ? Mth.clamp(stack.getTag().getInt("ColtMagazine"), 0, CAPACITY) : 0;
    }
    public static boolean chambered(ItemStack stack) { return stack.hasTag() && stack.getTag().getBoolean("ColtChambered"); }
    public static boolean stowed(ItemStack stack) { return stack.hasTag() && stack.getTag().getBoolean("ColtStowed"); }
    public static int action(ItemStack stack) { return stack.hasTag() ? Mth.clamp(stack.getTag().getInt("ColtAction"), 0, FIRE_LAST) : IDLE; }
    public static long sequence(ItemStack stack) { return stack.hasTag() ? stack.getTag().getLong("ColtSequence") : 0; }
    public static boolean handView(ItemDisplayContext context) {
        return context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
    }
    public static boolean canOperate(Player player) {
        return player.isAlive() && !player.isSpectator() && SmallArmsAccess.permits(player)
                && player.getMainHandItem().getItem() instanceof Colt1911Item;
    }
    private static void clear(Session session) {
        session.stack.getOrCreateTag().remove("ColtAction");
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
        if (session.action == RELOAD_EMPTY || session.action == RELOAD_TACTICAL) {
            if (age == 6 || age == 25) sound(player, SoundEvents.IRON_TRAPDOOR_CLOSE, .45F, 1.6F);
        }
        if (now < session.end) return;
        if (session.action == RELOAD_EMPTY || session.action == RELOAD_TACTICAL) finishReload(player, stack);
        clear(session);
    }
    private static void begin(ServerPlayer player, Session session, int action, int ticks) {
        session.action = action;
        session.start = player.level().getGameTime();
        session.end = session.start + ticks;
        CompoundTag tag = session.stack.getOrCreateTag();
        tag.putInt("ColtAction", action);
        tag.putLong("ColtActionStart", session.start);
        tag.putLong("ColtSequence", tag.getLong("ColtSequence") + 1);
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
            stack.getOrCreateTag().putBoolean("ColtStowed", lower);
            begin(player, session, lower ? STOW : DRAW, lower ? 9 : 8);
            sound(player, SoundEvents.ARMOR_EQUIP_LEATHER, .5F, 1.0F);
            return;
        }
        if (session.action != IDLE || stowed(stack)) return;
        if (request == 1) {
            if (magazine(stack) >= CAPACITY || (!player.getAbilities().instabuild && reserve(player) == 0)) return;
            boolean empty = !chambered(stack);
            begin(player, session, empty ? RELOAD_EMPTY : RELOAD_TACTICAL, empty ? 42 : 32);
            sound(player, SoundEvents.IRON_TRAPDOOR_OPEN, .35F, 1.7F);
        } else if (request == 0) {
            if (player.getCooldowns().isOnCooldown(stack.getItem())) return;
            player.getCooldowns().addCooldown(stack.getItem(), 5);
            if (!chambered(stack)) {
                sound(player, SoundEvents.LEVER_CLICK, .3F, 1.7F);
                return;
            }
            // Start at the eye ray so close walls cannot be skipped by a muzzle offset.
            // Use the view angles captured at the click, not the previous movement packet.
            // The server still owns the origin, collisions, cooldown and ammunition.
            // Apply the same camera-local left turn as the rendered sights.
            // A local rotation preserves alignment when the player looks up/down.
            double sightAngle = Math.toRadians(SIGHT_YAW_DEGREES);
            Vec3 forward = Vec3.directionFromRotation(pitch, yaw);
            Vec3 left = Vec3.directionFromRotation(0, yaw - 90);
            Vec3 direction = forward.scale(Math.cos(sightAngle))
                    .add(left.scale(Math.sin(sightAngle))).normalize();
            if (!Double.isFinite(direction.x) || !Double.isFinite(direction.y) || !Double.isFinite(direction.z)) return;
            ProjectileLibrary.launch(player.level(), player, ProjectileLibrary.ROUND_45_ACP,
                    player.getEyePosition(), direction);
            int remaining = magazine(stack);
            CompoundTag tag = stack.getOrCreateTag();
            tag.putBoolean("ColtChambered", remaining > 0);
            tag.putInt("ColtMagazine", Math.max(0, remaining - 1));
            begin(player, session, remaining > 0 ? FIRE : FIRE_LAST, 5);
            sound(player, SoundEvents.GENERIC_EXPLODE, .55F, 1.9F);
        }
    }
    public static int reserve(Player player) {
        int count = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack ammo = player.getInventory().getItem(slot);
            if (ammo.is(Moditems.ROUND_45_ACP.get())) count += ammo.getCount();
        }
        return count;
    }
    private static void finishReload(ServerPlayer player, ItemStack stack) {
        int needed = CAPACITY - magazine(stack), supplied = 0;
        if (player.getAbilities().instabuild) supplied = needed;
        else {
            for (int slot = 0; slot < player.getInventory().getContainerSize() && supplied < needed; slot++) {
                ItemStack ammo = player.getInventory().getItem(slot);
                if (!ammo.is(Moditems.ROUND_45_ACP.get())) continue;
                int take = Math.min(needed - supplied, ammo.getCount());
                ammo.shrink(take);
                supplied += take;
            }
        }
        int rounds = magazine(stack) + supplied;
        CompoundTag tag = stack.getOrCreateTag();
        if (!chambered(stack) && rounds > 0) {
            tag.putBoolean("ColtChambered", true);
            rounds--;
        }
        tag.putInt("ColtMagazine", rounds);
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
        lines.add(Component.translatable("tooltip.arms_and_armistice.colt_ammo", magazine(stack), chambered(stack) ? 1 : 0).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.arms_and_armistice.colt_controls").withStyle(ChatFormatting.DARK_GRAY));
    }
    @Override public boolean isPerspectiveAware() { return true; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        final long[] previous = {Long.MIN_VALUE};
        controllers.add(new AnimationController<Colt1911Item>(this, "weapon", 0, state -> {
            ItemStack stack = state.getData(DataTickets.ITEMSTACK);
            if (stack == null) return PlayState.STOP;
            if (!handView(state.getData(DataTickets.ITEM_RENDER_PERSPECTIVE))) return state.setAndContinue(DISPLAY);
            long sequence = sequence(stack);
            if (previous[0] != sequence) { state.getController().forceAnimationReset(); previous[0] = sequence; }
            int action = action(stack);
            if (action != IDLE) return state.setAndContinue(RawAnimation.begin().thenPlayAndHold("animation.colt_1911." + ANIMATIONS[action]));
            return state.setAndContinue(stowed(stack) ? STOWED : HOLD);
        }));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        // Extend ArmPose before vanilla initializes its enum switch tables.
        net.satinmeat750112.armsandarmistice.item.client.Colt1911Poses.initialize();
        consumer.accept(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;
            @Override public boolean applyForgeHandTransform(com.mojang.blaze3d.vertex.PoseStack pose,
                    net.minecraft.client.player.LocalPlayer player, net.minecraft.world.entity.HumanoidArm arm,
                    ItemStack stack, float partialTick, float equip, float swing) {
                float aim = net.satinmeat750112.armsandarmistice.item.client.Colt1911ClientEvents.aimProgress(partialTick);
                // Override vanilla's lateral hand offset: bore stays on the screen centerline.
                // At full aim the authored iron sights sit at eye height.
                pose.translate(-.018F, Mth.lerp(aim, -.46F, -.225F) - equip * .6F,
                        Mth.lerp(aim, -.72F, -.44F));
                // Turn the first-person weapon slightly left to reveal the front sight.
                pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(SIGHT_YAW_DEGREES));
                return true;
            }
            @Override public net.minecraft.client.model.HumanoidModel.ArmPose getArmPose(
                    net.minecraft.world.entity.LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return hand == InteractionHand.MAIN_HAND && SmallArmsAccess.permits(entity)
                        ? net.satinmeat750112.armsandarmistice.item.client.Colt1911Poses.HOLD : null;
            }
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new net.satinmeat750112.armsandarmistice.item.client.Colt1911Renderer();
                return renderer;
            }
        });
    }
}
