package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.entity.Entity;import net.minecraft.world.level.Level;import net.minecraft.core.BlockPos;import net.minecraft.world.level.material.*;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import net.satinmeat750112.armsandarmistice.ship.ShipDrySpace;
@Mixin(Entity.class) public abstract class ShipDryEntityMixin {
 @Redirect(method="updateFluidHeightAndDoFluidPushing(Ljava/util/function/Predicate;)V",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;",remap=true),remap=false)
 private FluidState shipDryBody(Level level,BlockPos pos){return ShipDrySpace.dry(level,net.minecraft.world.phys.Vec3.atCenterOf(pos))?Fluids.EMPTY.defaultFluidState():level.getFluidState(pos);}
 @Redirect(method="updateFluidOnEyes",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"))
 private FluidState shipDryEyes(Level level,BlockPos pos){return ShipDrySpace.dry(level,((Entity)(Object)this).getEyePosition())?Fluids.EMPTY.defaultFluidState():level.getFluidState(pos);}
}
