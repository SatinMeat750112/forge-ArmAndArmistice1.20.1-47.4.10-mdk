package net.satinmeat750112.armsandarmistice.admin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class WinterFog {
    private static boolean applies(Camera camera) {
        var level=Minecraft.getInstance().level;
        if(level==null || camera.getFluidInCamera()!=FogType.NONE)return false;
        if(camera.getEntity() instanceof LivingEntity living && (living.hasEffect(MobEffects.BLINDNESS)||living.hasEffect(MobEffects.DARKNESS)))return false;
        return WinterWeather.snowy(level,camera.getBlockPosition()) && level.canSeeSky(camera.getBlockPosition());
    }
    @SubscribeEvent public static void fog(ViewportEvent.RenderFog event) {
        if(event.getMode()!=FogRenderer.FogMode.FOG_TERRAIN || !applies(event.getCamera()))return;
        float rain=Minecraft.getInstance().level.getRainLevel((float)event.getPartialTick());
        float far=Math.min(event.getFarPlaneDistance(),112F-48F*rain);
        event.setFarPlaneDistance(far);
        event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(),far*.25F));
        event.setCanceled(true);
    }
    @SubscribeEvent public static void color(ViewportEvent.ComputeFogColor event) {
        if(!applies(event.getCamera()))return;
        // Subtle cool tint preserves darkness at night instead of introducing bright white fog.
        float brightness=(event.getRed()+event.getGreen()+event.getBlue())/3F;
        event.setRed(event.getRed()*.8F+brightness*.18F);
        event.setGreen(event.getGreen()*.8F+brightness*.20F);
        event.setBlue(event.getBlue()*.8F+brightness*.22F);
    }
}
