package net.satinmeat750112.armsandarmistice.particle;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class ImpactParticles {
    @SubscribeEvent public static void explosion(ExplosionEvent.Detonate event) {
        if(!(event.getLevel() instanceof ServerLevel level)) return;
        var p=event.getExplosion().getPosition();
        boolean water=level.getFluidState(BlockPos.containing(p)).is(FluidTags.WATER);
        level.sendParticles(water?ModParticles.STEAM.get():ModParticles.SMOKE.get(),p.x,p.y,p.z,8,.6,.4,.6,.03);
    }
}
