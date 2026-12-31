package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.satinmeat750112.armsandarmistice.admin.WinterWeather;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(LevelRenderer.class)
public abstract class WinterPrecipitationMixin {
    @Redirect(method={"renderSnowAndRain","tickRain"},at=@At(value="INVOKE",target="Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;"))
    private Biome.Precipitation aa$winterSnow(Biome biome,BlockPos pos) {
        var level=Minecraft.getInstance().level;
        return level==null?biome.getPrecipitationAt(pos):WinterWeather.precipitation(level,biome,pos);
    }
}
