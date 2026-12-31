package net.satinmeat750112.armsandarmistice.entity.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.CameraType;
import net.satinmeat750112.armsandarmistice.network.ShermanNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = "arms_and_armistice", value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ShermanSightClient {
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            "arms_and_armistice", "textures/gui/sherman_sight.png");
    private static final KeyMapping TOGGLE_COMMANDER_GUN = new KeyMapping(
            "key.arms_and_armistice.toggle_commander_gun", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V, "key.categories.arms_and_armistice");
    private static final KeyMapping SWITCH_POSITION = new KeyMapping(
            "key.arms_and_armistice.switch_sherman_position", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G, "key.categories.arms_and_armistice");
    private static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> WW1_TANKS =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
                    ResourceLocation.fromNamespaceAndPath("arms_and_armistice", "ww1_tanks"));
    private static final ResourceLocation WW_VIEW = ResourceLocation.fromNamespaceAndPath(
            "arms_and_armistice", "textures/gui/ww_commander_viewport.png");
    private static final ResourceLocation WW_SIGHT = ResourceLocation.fromNamespaceAndPath(
            "arms_and_armistice", "textures/gui/ww_main_sight.png");

    private static boolean viewport(M4ShermanEntity tank) {
        var rider = Minecraft.getInstance().player;
        return tank.isCommander(rider) || (tank.getType().is(WW1_TANKS) && !tank.isGunner(rider));
    }

    private static final ResourceLocation COMMANDER_VIEWPORT = new ResourceLocation(
            "arms_and_armistice", "textures/gui/commander_viewport.png");
    private static final ResourceLocation LOOK_INDICATOR = new ResourceLocation(
            "arms_and_armistice", "textures/gui/commander_line_of_sight.png");
    private static final ResourceLocation HULL_ICON = new ResourceLocation(
            "arms_and_armistice", "textures/gui/hull_icon.png");
    private static final ResourceLocation TURRET_ICON = new ResourceLocation(
            "arms_and_armistice", "textures/gui/turret_icon.png");
    private static float commanderViewYaw, commanderViewPitch;
    private static final float SIGHT_LEFT_SHIFT = 5.0F;
    private static M4ShermanEntity activeTank;
    private static CameraType previousCamera;
    private static boolean debugCamera;
    private static CameraType beforeDebug;
    public static boolean isDebugThirdPerson() {
        return DebugFreecamClient.active() || debugCamera && !Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }
    public static void setDebugCamera(boolean enabled) {
        var mc=Minecraft.getInstance();
        if(enabled && !debugCamera)beforeDebug=previousCamera!=null?previousCamera:mc.options.getCameraType();
        previousCamera=null;activeTank=null;debugCamera=enabled;
        if(enabled)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        else {
            mc.options.setCameraType(mc.player!=null && mc.player.getVehicle() instanceof M4ShermanEntity
                    ? CameraType.FIRST_PERSON : beforeDebug!=null?beforeDebug:CameraType.FIRST_PERSON);
            beforeDebug=null;
        }
    }
    @SubscribeEvent public static void logout(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        if(debugCamera)setDebugCamera(false);
        debugCamera=false;beforeDebug=null;previousCamera=null;activeTank=null;
    }
    private static float displayedYaw;
    private static float displayedPitch;
    private static Vec3 displayedOrigin = Vec3.ZERO;

    private ShermanSightClient() {}

    public static M4ShermanEntity getSightTank() {
        Minecraft mc = Minecraft.getInstance();
        if (isDebugThirdPerson() || activeTank == null || mc.player == null || mc.level != activeTank.level()
                || !activeTank.isAlive() || !activeTank.isEnclosedCrew(mc.player) || !activeTank.hasShermanSight()
                || mc.player.isSpectator() || mc.getCameraEntity() != mc.player) return null;
        return activeTank;
    }

    public static boolean isActive() { return getSightTank() != null; }
    public static float getDisplayedYaw() { return displayedYaw; }
    public static float getDisplayedPitch() { return displayedPitch; }
    public static Vec3 getDisplayedOrigin() { return displayedOrigin; }
    // Camera angles use the world barrel direction; packets retain mechanical turret angles.
    public static float getCameraYaw() {
        M4ShermanEntity tank=getSightTank();
        if(tank==null)return displayedYaw;
        if (viewport(tank)) return commanderViewYaw;
        Vec3 direction=tank.getGunDirection(displayedYaw,displayedPitch);
        return (float)Math.toDegrees(Math.atan2(-direction.x,direction.z));
    }
    public static float getCameraPitch() {
        M4ShermanEntity tank=getSightTank();
        if(tank==null)return displayedPitch;
        if (viewport(tank)) return commanderViewPitch;
        Vec3 direction=tank.getGunDirection(displayedYaw,displayedPitch);
        return (float)Math.toDegrees(Math.asin(Math.max(-1,Math.min(1,direction.y))));
    }

    /** The camera and shell share the muzzle origin and barrel direction. */
    public static Vec3 updateCamera(float partialTick) {
        M4ShermanEntity tank = getSightTank();
        if (tank == null) return Vec3.ZERO;
        displayedYaw = tank.getRenderedTurretYaw(partialTick);
        displayedPitch = tank.getRenderedGunPitch(partialTick);
        if (viewport(tank)) {
            // The periscope is attached to the cupola, with independent observation rotation.
            var player = Minecraft.getInstance().player;
            commanderViewYaw = player.getViewYRot(partialTick);
            commanderViewPitch = -net.minecraft.util.Mth.clamp(player.getViewXRot(partialTick), -20.0F, 20.0F);
            displayedOrigin = tank.isCommander(player) ? tank.getRenderedCommanderViewPosition(partialTick)
                    : player.getEyePosition(partialTick);
        } else {
            displayedOrigin = tank.getGunMuzzlePosition(displayedYaw, displayedPitch)
                    .add(tank.getPosition(partialTick).subtract(tank.position()));
        }
        return displayedOrigin;
    }

    private static M4ShermanEntity seatedGunner() {
        Minecraft mc = Minecraft.getInstance();
        return !isDebugThirdPerson() && mc.player != null && !mc.player.isSpectator()
                && mc.player.getVehicle() instanceof M4ShermanEntity tank
                && tank.isAlive() && tank.hasShermanSight() && tank.isEnclosedCrew(mc.player) ? tank : null;
    }

    private static void start(M4ShermanEntity tank) {
        Minecraft mc = Minecraft.getInstance();
        activeTank = tank;
        displayedYaw = tank.getTurretYaw();
        displayedPitch = tank.getGunPitch();
        displayedOrigin = tank.getGunMuzzlePosition(displayedYaw, displayedPitch);

    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        boolean crewCameraLocked = !DebugFreecamClient.active() && !debugCamera && mc.player != null && !mc.player.isSpectator()
                && mc.player.getVehicle() instanceof M4ShermanEntity tank
                && tank.isAlive() && tank.isCrewMember(mc.player);
        if (crewCameraLocked) {
            if (previousCamera == null) previousCamera = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        } else if (previousCamera != null) {
            mc.options.setCameraType(previousCamera);
            previousCamera = null;
        }
        if (event.phase != TickEvent.Phase.END) return;
        M4ShermanEntity gunnerTank = seatedGunner();
        if (activeTank != gunnerTank) {
            if (activeTank != null) stop();
            if (gunnerTank != null) start(gunnerTank);
        }
        // Camera locking covers the exposed commander too; optics only cover enclosed crew.
        while (TOGGLE_COMMANDER_GUN.consumeClick()) {
            if (mc.screen == null && mc.player != null
                    && mc.player.getVehicle() instanceof M4ShermanEntity tank && tank.isCommander(mc.player))
                ShermanNetwork.sendToggleCommanderGun(tank.getId());
        }
        while (SWITCH_POSITION.consumeClick()) {
            if(mc.screen==null && mc.player!=null && mc.player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity car) {
                net.satinmeat750112.armsandarmistice.network.KubelwagenNetwork.action(car.getId(),false);
                continue;
            }
            if (mc.screen == null && mc.player != null
                    && mc.player.getVehicle() instanceof M4ShermanEntity tank
                    && tank.isCrewMember(mc.player) && tank.hasShermanSight()) {
                ShermanNetwork.sendSwitchPosition(tank.getId());
            }
        }
    }

    @SubscribeEvent
    public static void scrollSight(InputEvent.MouseScrollingEvent event) {
        var mc=Minecraft.getInstance();
        if(mc.screen!=null || mc.player==null || event.getScrollDelta()==0
                || !(mc.player.getVehicle() instanceof M4ShermanEntity tank)
                || !tank.isAlive() || !tank.isCrewMember(mc.player) || !tank.hasShermanSight())return;
        event.setCanceled(true); // Do not scroll the hotbar while operating tank optics.
        ShermanNetwork.sendSetGunnerSight(tank.getId(),event.getScrollDelta()>0);
    }

    @SubscribeEvent
    public static void aimClick(InputEvent.MouseButton.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT || event.getAction() != GLFW.GLFW_PRESS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.player == null
                || !(mc.player.getVehicle() instanceof M4ShermanEntity tank)
                || !tank.hasShermanSight() || !tank.isCrewMember(mc.player)) return;
        if (!(tank instanceof net.satinmeat750112.armsandarmistice.entity.custom.PantherGEntity) && tank.isEnclosedCrew(mc.player)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void hatchKey(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getKey() == GLFW.GLFW_KEY_SPACE && event.getAction() == GLFW.GLFW_PRESS
                && mc.screen == null && mc.player != null
                && mc.player.getVehicle() instanceof M4ShermanEntity tank && tank.isCommander(mc.player)) {
            ShermanNetwork.sendToggleHatch(tank.getId());
        }
    }

    @SubscribeEvent
    public static void crewInput(net.minecraftforge.client.event.MovementInputUpdateEvent event) {
        if (event.getEntity().getVehicle() instanceof M4ShermanEntity tank && tank.isCrewMember(event.getEntity()))
            event.getInput().jumping = false;
    }

    public static float getProjectionShift() {
        Minecraft mc = Minecraft.getInstance();
        if (getSightTank() == null || getSightTank().getType().is(WW1_TANKS) || !getSightTank().isGunner(mc.player)) return 0.0F;
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        return 2.0F * SIGHT_LEFT_SHIFT * Math.min(width, height) / (128.0F * Math.max(1, width));
    }

    private static void stop() {
        activeTank = null;
    }

    @SubscribeEvent
    public static void zoom(ViewportEvent.ComputeFov event) {
        if (isActive() && getSightTank().isGunner(Minecraft.getInstance().player)) event.setFOV(25.0D);
    }

    @SubscribeEvent
    public static void hideHands(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getVehicle() instanceof M4ShermanEntity tank
                && tank.isEnclosedCrew(mc.player)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void hideCrosshair(RenderGuiOverlayEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getVehicle() instanceof M4ShermanEntity tank
                && tank.isCrewMember(mc.player) && event.getOverlay().id().equals(VanillaGuiOverlay.CROSSHAIR.id()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void hideBlockOutline(RenderHighlightEvent.Block event) {
        if (isActive()) event.setCanceled(true);
    }

    private static void drawSight(GuiGraphics graphics, int width, int height) {
        if (!isActive()) return;
        var tank = getSightTank();
        if (tank.getType().is(WW1_TANKS)) {
            boolean commander = viewport(tank);
            int size = Math.min(width, height);
            int left = (width-size)/2, top = (height-size)/2;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            if (commander) {
                graphics.blit(WW_VIEW, 0, 0, width, height, 0, 0, 64, 64, 64, 64);
            } else {
                graphics.fill(0, 0, left, height, 0xFF000000);
                graphics.fill(left+size, 0, width, height, 0xFF000000);
                graphics.fill(left, 0, left+size, top, 0xFF000000);
                graphics.fill(left, top+size, left+size, height, 0xFF000000);
                graphics.blit(WW_SIGHT, left, top, size, size, 0, 0, 64, 64, 64, 64);
            }
            RenderSystem.disableBlend();
            return;
        }
        if (tank.isCommander(Minecraft.getInstance().player)) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            graphics.blit(COMMANDER_VIEWPORT, 0, 0, width, height, 0, 0, 64, 64, 64, 64);
            RenderSystem.disableBlend();
            return;
        }
        float scale = Math.min(width, height) / 128.0F;
        // Pixel center of the upper aiming cross in the original Blockbench artwork.
        // Align this zero mark, rather than the image center, with the barrel ray.
        float left = width * 0.5F - (63.5F + SIGHT_LEFT_SHIFT) * scale;
        float top = height * 0.5F - 51.5F * scale;
        // Overlap the texture's opaque outer border by one GUI pixel.
        // Fractional scaling can otherwise leave a visible seam at the mask edge.
        int maskLeft = Math.max(0, Math.min(width, (int) Math.ceil(left) + 1));
        int maskTop = Math.max(0, Math.min(height, (int) Math.ceil(top) + 1));
        int maskRight = Math.max(0, Math.min(width, (int) Math.floor(left + 128.0F * scale) - 1));
        int maskBottom = Math.max(0, Math.min(height, (int) Math.floor(top + 128.0F * scale) - 1));
        graphics.fill(0, 0, width, maskTop, 0xFF000000);
        graphics.fill(0, 0, maskLeft, height, 0xFF000000);
        graphics.fill(maskRight, 0, width, height, 0xFF000000);
        graphics.fill(0, maskBottom, width, height, 0xFF000000);
        graphics.pose().pushPose();
        graphics.pose().translate(left, top, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(TEXTURE, 0, 0, 0.0F, 0.0F, 128, 128, 128, 128);
        graphics.pose().popPose();
        RenderSystem.disableBlend();
    }

    /** Player-requested view direction, separate from the barrel/scope's zero mark. */
    private static void drawLookIndicator(GuiGraphics graphics, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen != null
                || !(mc.player.getVehicle() instanceof M4ShermanEntity tank) || !tank.isCrewMember(mc.player)
                || (!mc.options.getCameraType().isFirstPerson() && !tank.isCommander(mc.player))) return;
        if (tank.getType().is(WW1_TANKS)) return;
        double x = width * .5, y = height * .5;
        if (isActive() && tank.isGunner(mc.player)) {
            Vec3 requested = mc.player.getViewVector(mc.getFrameTime());
            double yaw = Math.toRadians(getCameraYaw()), pitch = Math.toRadians(getCameraPitch());
            Vec3 forward = new Vec3(-Math.sin(yaw)*Math.cos(pitch), Math.sin(pitch), Math.cos(yaw)*Math.cos(pitch));
            Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
            Vec3 up = right.cross(forward);
            double depth = requested.dot(forward);
            double focal = height / (2.0 * Math.tan(Math.toRadians(25.0 / 2.0)));
            x -= getProjectionShift() * width * .5;
            x += requested.dot(right) * focal / Math.max(.05, depth);
            y -= requested.dot(up) * focal / Math.max(.05, depth);
            x = net.minecraft.util.Mth.clamp(x, 12, width-12);
            y = net.minecraft.util.Mth.clamp(y, 12, height-12);
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // The source uses very low alpha; layer the original artwork for HUD readability.
        for (int pass = 0; pass < 4; pass++)
            graphics.blit(LOOK_INDICATOR, (int)x-32, (int)y-32, 0, 0, 64, 64, 64, 64);
        RenderSystem.disableBlend();
    }

    private static void drawTurretAngle(GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || mc.options.hideGui
                || !(mc.player.getVehicle() instanceof M4ShermanEntity tank)
                || !tank.isEnclosedCrew(mc.player)) return;
        // Bottom-left anchor, clear of the centered hotbar. Hull-forward remains at twelve o'clock.
        int size = Math.min(96, Math.min(width / 4, height / 3));
        int left = 8, top = height - size - 22;
        float relative = tank.getRenderedTurretRelativeYaw(partialTick);
        graphics.fill(left, top, left + size, height - 6, 0x88000000);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(HULL_ICON, left, top, size, size, 0, 0, 64, 64, 64, 64);
        graphics.pose().pushPose();
        graphics.pose().translate(left + size * .5F, top + size * .5F, 0);
        // Match the rendered turret direction in the hull-forward HUD.
        graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(relative));
        for (int pass = 0; pass < 4; pass++)
            graphics.blit(TURRET_ICON, -size/2, -size/2, size, size, 0, 0, 64, 64, 64, 64);
        graphics.pose().popPose();
        RenderSystem.disableBlend();
        int degrees = Math.round(Math.abs(relative));
        String label = degrees == 0 ? "0Â°" : degrees + "Â° " + (relative > 0 ? "R" : "L");
        graphics.drawCenteredString(mc.font, label, left + size/2, height - 18, 0xFFFFFF);
    }

    @Mod.EventBusSubscriber(modid = "arms_and_armistice", value = Dist.CLIENT,
            bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) { event.register(SWITCH_POSITION); event.register(TOGGLE_COMMANDER_GUN); }

        @SubscribeEvent
        public static void overlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("sherman_sight", (gui, graphics, partialTick, width, height) ->
                    {
                        if (Minecraft.getInstance().options.hideGui) return;
                        drawSight(graphics, width, height);
                        drawLookIndicator(graphics, width, height);
                        drawTurretAngle(graphics, partialTick, width, height);
                    });
        }
    }
}
