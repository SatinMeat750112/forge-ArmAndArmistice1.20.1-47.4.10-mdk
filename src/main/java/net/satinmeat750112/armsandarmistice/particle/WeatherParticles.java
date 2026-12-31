package net.satinmeat750112.armsandarmistice.particle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satinmeat750112.armsandarmistice.admin.WinterWeather;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="arms_and_armistice", value=Dist.CLIENT)
public final class WeatherParticles {
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END) return;
        var mc=Minecraft.getInstance(); var level=mc.level; var camera=mc.getCameraEntity();
        if(level==null || camera==null || mc.isPaused() || !level.isRaining() || mc.options.particles().get()==ParticleStatus.MINIMAL) return;
        int count=mc.options.particles().get()==ParticleStatus.DECREASED?1:2;
        for(int i=0;i<count;i++) {
            double x=camera.getX()+(level.random.nextDouble()-.5)*16, y=camera.getEyeY()+2+level.random.nextDouble()*5, z=camera.getZ()+(level.random.nextDouble()-.5)*16;
            BlockPos pos=BlockPos.containing(x,y,z);
            if(!level.hasChunkAt(pos) || level.getHeight(Heightmap.Types.MOTION_BLOCKING,pos.getX(),pos.getZ())>y) continue;
            if(WinterWeather.precipitation(level,level.getBiome(pos).value(),pos)!=Biome.Precipitation.SNOW) continue;
            level.addParticle(level.random.nextBoolean()?ModParticles.SNOWFLAKE_1.get():ModParticles.SNOWFLAKE_2.get(),x,y,z,.008,-.04,0);
        }
    }
}
