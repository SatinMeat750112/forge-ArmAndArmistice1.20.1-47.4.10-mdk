package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.satinmeat750112.armsandarmistice.admin.WinterWeather;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(Level.class)
public abstract class WinterRainCheckMixin {
    @Redirect(method="isRainingAt",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;"))
    private Biome.Precipitation aa$snowIsNotRain(Biome biome,BlockPos pos) {
        return WinterWeather.precipitation((Level)(Object)this,biome,pos);
    }
}
