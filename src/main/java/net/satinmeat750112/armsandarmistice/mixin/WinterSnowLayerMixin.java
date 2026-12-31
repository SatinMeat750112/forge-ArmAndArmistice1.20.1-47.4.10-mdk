package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.satinmeat750112.armsandarmistice.admin.WinterWeather;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public abstract class WinterSnowLayerMixin {
    @Inject(method="shouldSnow",at=@At("HEAD"),cancellable=true)
    private void aa$winterLayers(LevelReader level,BlockPos pos,CallbackInfoReturnable<Boolean> cir) {
        if(!WinterWeather.snowy(level,pos))return;
        var state=level.getBlockState(pos);
        cir.setReturnValue(pos.getY()>=level.getMinBuildHeight() && pos.getY()<level.getMaxBuildHeight()
            && level.getBrightness(LightLayer.BLOCK,pos)<10 && (state.isAir() || state.is(Blocks.SNOW))
            && Blocks.SNOW.defaultBlockState().canSurvive(level,pos));
    }
}
