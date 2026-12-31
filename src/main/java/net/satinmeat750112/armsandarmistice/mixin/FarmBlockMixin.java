package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FarmBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FarmBlock.class)
public abstract class FarmBlockMixin {
    /** Retain vanilla hydration and growth, without requiring nearby water. */
    @Inject(method = "isNearWater", at = @At("HEAD"), cancellable = true)
    private static void armsAndArmistice$hydrateWithoutWater(LevelReader level, BlockPos pos,
                                                            CallbackInfoReturnable<Boolean> callback) {
        callback.setReturnValue(true);
    }
}
