package net.satinmeat750112.armsandarmistice.effect;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;

@Mod.EventBusSubscriber(modid = ArmsAndArmistice.MODID, value = Dist.CLIENT)
public final class StatusEffectClient {
    private static PostChain blur;
    private static int width, height;
    private static boolean failed;

    @Mod.EventBusSubscriber(modid = ArmsAndArmistice.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Reload {
        @SubscribeEvent public static void register(net.minecraftforge.client.event.RegisterClientReloadListenersEvent event) {
            event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)
                    manager -> closeBlur());
        }
    }
    @SubscribeEvent public static void logout(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        closeBlur();
    }

    private static boolean blind(net.minecraft.client.Camera camera) {
        return camera.getEntity() instanceof LivingEntity living && living.hasEffect(ModEffects.BLINDNESS.get());
    }
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void fog(ViewportEvent.RenderFog event) {
        if (!blind(event.getCamera())) return;
        event.setNearPlaneDistance(0.25F);
        event.setFarPlaneDistance(3.0F);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void color(ViewportEvent.ComputeFogColor event) {
        if (!blind(event.getCamera())) return;
        event.setRed(0); event.setGreen(0); event.setBlue(0);
    }
    public static void closeBlur() {
        if (blur != null) { blur.close(); blur = null; }
        failed = false;
    }
    // Own post chain: never replaces spectator or other mods' GameRenderer effects.
    public static void renderBlur(float partialTick) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.getCameraEntity() instanceof LivingEntity living)
                || !living.hasEffect(ModEffects.BLURRY_VISION.get())) {
            closeBlur(); return;
        }
        if (failed) return;
        try {
            int w = mc.getWindow().getWidth(), h = mc.getWindow().getHeight();
            if (blur == null) {
                blur = new PostChain(mc.getTextureManager(), mc.getResourceManager(), mc.getMainRenderTarget(),
                        new ResourceLocation(ArmsAndArmistice.MODID, "shaders/post/blurry_vision.json"));
                width = -1;
            }
            if (width != w || height != h) { blur.resize(w, h); width = w; height = h; }
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            blur.process(partialTick);
        } catch (Exception exception) {
            closeBlur(); failed = true;
            ArmsAndArmistice.LOGGER.error("Unable to render blurry vision", exception);
        } finally {
            mc.getMainRenderTarget().bindWrite(true);
        }
    }
}
