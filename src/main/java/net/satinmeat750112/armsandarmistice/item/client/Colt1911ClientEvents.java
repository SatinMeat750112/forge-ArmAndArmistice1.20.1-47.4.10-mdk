package net.satinmeat750112.armsandarmistice.item.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.item.Colt1911Item;
import net.satinmeat750112.armsandarmistice.item.Model10Item;
import net.satinmeat750112.armsandarmistice.item.Kar98kItem;
import net.satinmeat750112.armsandarmistice.item.M16Item;
import net.satinmeat750112.armsandarmistice.network.Colt1911Network;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ArmsAndArmistice.MODID, value = Dist.CLIENT)
public final class Colt1911ClientEvents {
    private static final KeyMapping FIRE = new KeyMapping("key.arms_and_armistice.colt_fire", InputConstants.Type.MOUSE,
            GLFW.GLFW_MOUSE_BUTTON_RIGHT, "key.categories.arms_and_armistice");
    private static final KeyMapping AIM = new KeyMapping("key.arms_and_armistice.colt_aim", InputConstants.Type.MOUSE,
            GLFW.GLFW_MOUSE_BUTTON_LEFT, "key.categories.arms_and_armistice");
    private static float aimPrevious, aimCurrent;
    public static float aimProgress(float partialTick) {
        if (!active() || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) return 0;
        return net.minecraft.util.Mth.lerp(partialTick, aimPrevious, aimCurrent);
    }
    private static final KeyMapping RELOAD = new KeyMapping("key.arms_and_armistice.colt_reload", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R, "key.categories.arms_and_armistice");
    private static final KeyMapping STOW = new KeyMapping("key.arms_and_armistice.colt_stow", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H, "key.categories.arms_and_armistice");
    private static final KeyMapping MODE = new KeyMapping("key.arms_and_armistice.m16_mode", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.categories.arms_and_armistice");
    private Colt1911ClientEvents() {}
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void beginShotgunPlayer(net.minecraftforge.client.event.RenderPlayerEvent.Pre event) {
        Model10Renderer.beginPlayer(event.getEntity(), event.getRenderer().getModel());
        Kar98kRenderer.beginPlayer(event.getEntity(), event.getRenderer().getModel());
        M16Renderer.beginPlayer(event.getEntity(), event.getRenderer().getModel());
    }
    @SubscribeEvent public static void restoreShotgunArms(net.minecraftforge.client.event.RenderPlayerEvent.Post event) {
        Model10Poses.restoreScales();
        Model10Renderer.endPlayer();
        Kar98kPoses.restoreScales(); Kar98kRenderer.endPlayer();
        M16Poses.restoreScales(); M16Renderer.endPlayer();
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        boolean active = active();
        aimPrevious = aimCurrent;
        if (!active || !mc.options.getCameraType().isFirstPerson()) {
            aimPrevious = aimCurrent = 0;
        } else {
            ItemStack held = mc.player.getMainHandItem();
            int action = action(held);
            boolean aim = AIM.isDown() && !stowed(held)
                    && (!(held.getItem() instanceof Kar98kItem) || action == Kar98kItem.IDLE)
                    && (action == Colt1911Item.IDLE || action == Colt1911Item.FIRE || action == Colt1911Item.FIRE_LAST);
            aimCurrent = net.minecraft.util.Mth.clamp(aimCurrent + (aim ? .25F : -.25F), 0, 1);
        }
        while (MODE.consumeClick()) if (active && mc.player.getMainHandItem().getItem() instanceof M16Item) Colt1911Network.send(3);
        if (active && mc.player.getMainHandItem().getItem() instanceof M16Item && M16Item.mode(mc.player.getMainHandItem()) == 2 && FIRE.isDown())
            Colt1911Network.send(4, mc.player.getViewYRot(mc.getFrameTime()), mc.player.getViewXRot(mc.getFrameTime()));
        while (AIM.consumeClick()) { }
        while (FIRE.consumeClick()) { /* Raw press events fire once; drain vanilla repeats. */ }
        while (RELOAD.consumeClick()) if (active) Colt1911Network.send(1);
        while (STOW.consumeClick()) if (active) Colt1911Network.send(2);
    }
    private static boolean gun(ItemStack stack) {
        return stack.getItem() instanceof M16Item || stack.getItem() instanceof Kar98kItem || stack.getItem() instanceof Colt1911Item || stack.getItem() instanceof Model10Item;
    }
    private static boolean canOperate(net.minecraft.world.entity.player.Player player) {
        return M16Item.canOperate(player) || Kar98kItem.canOperate(player) || Colt1911Item.canOperate(player) || Model10Item.canOperate(player);
    }
    private static boolean isModel10(ItemStack stack) { return stack.getItem() instanceof Model10Item; }
    private static int action(ItemStack stack) { return stack.getItem() instanceof M16Item ? M16Item.action(stack) : stack.getItem() instanceof Kar98kItem ? Kar98kItem.action(stack) : isModel10(stack) ? Model10Item.action(stack) : Colt1911Item.action(stack); }
    private static boolean stowed(ItemStack stack) { return stack.getItem() instanceof M16Item ? M16Item.stowed(stack) : stack.getItem() instanceof Kar98kItem ? Kar98kItem.stowed(stack) : isModel10(stack) ? Model10Item.stowed(stack) : Colt1911Item.stowed(stack); }
    private static boolean active() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.screen == null && !mc.isPaused() && canOperate(mc.player);
    }
    private static void fire() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) Colt1911Network.send(0,
                mc.player.getViewYRot(mc.getFrameTime()), mc.player.getViewXRot(mc.getFrameTime()));
    }
    @SubscribeEvent public static void hideCrosshair(net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre event) {
        var player = Minecraft.getInstance().player;
        if (player != null && (gun(player.getMainHandItem()) || gun(player.getOffhandItem()))
                && event.getOverlay().id().equals(net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.CROSSHAIR.id()))
            event.setCanceled(true);
    }
    @SubscribeEvent public static void mouse(InputEvent.MouseButton.Post event) {
        if (event.getAction() == GLFW.GLFW_PRESS && active() && FIRE.matchesMouse(event.getButton()))
            fire();
    }
    @SubscribeEvent public static void keyboard(InputEvent.Key event) {
        if (event.getAction() == GLFW.GLFW_PRESS && active() && FIRE.matches(event.getKey(), event.getScanCode()))
            fire();
    }
    @SubscribeEvent public static void preventUseRepeat(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && canOperate(mc.player) && (event.isUseItem() || event.isAttack())) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }
    @SubscribeEvent public static void hud(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !canOperate(mc.player)) return;
        ItemStack stack = mc.player.getMainHandItem();
        String state = switch (action(stack)) {
            case Colt1911Item.RELOAD_EMPTY, Colt1911Item.RELOAD_TACTICAL -> "reloading";
            case Colt1911Item.STOW -> "stowing";
            case Colt1911Item.DRAW -> "drawing";
            default -> stowed(stack) ? "stowed" : "ready";
        };
        if (isModel10(stack) && (action(stack) == Model10Item.FIRE || action(stack) == Model10Item.PUMP)) state = "pumping";
        if (stack.getItem() instanceof Kar98kItem && (action(stack) == Kar98kItem.FIRE || action(stack) == Kar98kItem.CYCLE)) state = "cycling";
        Component label = Component.translatable(stack.getItem() instanceof Kar98kItem ? "hud.arms_and_armistice.kar98k" : isModel10(stack) ? "hud.arms_and_armistice.model10" : "hud.arms_and_armistice.colt",
                stack.getItem() instanceof Kar98kItem ? Kar98kItem.magazine(stack) : isModel10(stack) ? Model10Item.magazine(stack) : Colt1911Item.magazine(stack),
                (stack.getItem() instanceof Kar98kItem ? Kar98kItem.chambered(stack) : isModel10(stack) ? Model10Item.chambered(stack) : Colt1911Item.chambered(stack)) ? 1 : 0,
                stack.getItem() instanceof Kar98kItem ? Kar98kItem.reserve(mc.player) : isModel10(stack) ? Model10Item.reserve(mc.player) : Colt1911Item.reserve(mc.player),
                Component.translatable("hud.arms_and_armistice.colt." + state));
        if (stack.getItem() instanceof M16Item) label = Component.literal("M16 " + M16Item.magazine(stack) + " + " + (M16Item.chambered(stack) ? 1 : 0) + " | Reserve " + M16Item.reserve(mc.player) + " | " + M16Item.modeName(stack) + " | " + state);
        // Keep the readout compact and away from the first-person weapon.
        float scale = Math.min(.7F, (mc.getWindow().getGuiScaledWidth() - 16F) / Math.max(1, mc.font.width(label)));
        var graphics = event.getGuiGraphics();
        graphics.pose().pushPose();
        graphics.pose().scale(scale, scale, 1);
        graphics.drawString(mc.font, label, (int)(8 / scale),
                (int)((mc.getWindow().getGuiScaledHeight() - 49) / scale), 0xD8D8D8, true);
        graphics.pose().popPose();
    }
    @Mod.EventBusSubscriber(modid = ArmsAndArmistice.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void register(RegisterKeyMappingsEvent event) {
            event.register(FIRE); event.register(AIM); event.register(RELOAD); event.register(STOW); event.register(MODE);
        }
    }
}
