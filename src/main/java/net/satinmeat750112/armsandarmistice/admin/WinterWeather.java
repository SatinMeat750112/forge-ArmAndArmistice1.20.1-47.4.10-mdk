package net.satinmeat750112.armsandarmistice.admin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="arms_and_armistice",bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class WinterWeather {
    public static String clientSeason="Summer";
    private static final TagKey<Biome> EXCLUDED=TagKey.create(Registries.BIOME,new ResourceLocation("arms_and_armistice","winter_snow_excluded"));
    public static boolean snowy(LevelReader level,BlockPos pos) {
        boolean winter=level instanceof ServerLevel server ? MobBlacklist.get(server.getServer()).season().equals("Winter") : clientSeason.equals("Winter");
        return winter && level.dimensionType().hasSkyLight() && !level.getBiome(pos).is(EXCLUDED)
            && level.getBiome(pos).value().hasPrecipitation();
    }
    public static Biome.Precipitation precipitation(Level level,Biome biome,BlockPos pos) {
        return snowy(level,pos) ? Biome.Precipitation.SNOW : biome.getPrecipitationAt(pos);
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if(event.getEntity() instanceof ServerPlayer player)UtilitiesNetwork.syncSeason(player);
    }
}
