package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.level.material.*;
import net.minecraft.world.level.*;
import net.minecraft.core.*;
import net.minecraft.world.level.block.state.BlockState;
import net.satinmeat750112.armsandarmistice.claims.Territories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(FlowingFluid.class)
public abstract class ClaimFluidMixin {
    @Inject(method="canSpreadTo",at=@At("HEAD"),cancellable=true)
    private void protect(BlockGetter getter,BlockPos from,BlockState fromState,Direction direction,BlockPos to,BlockState toState,FluidState fluid,Fluid type,CallbackInfoReturnable<Boolean> cir){if(getter instanceof Level level&&Territories.protectedAt(level,to))cir.setReturnValue(false);}
}
