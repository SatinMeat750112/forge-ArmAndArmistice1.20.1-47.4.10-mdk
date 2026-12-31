package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.core.BlockPos;import net.minecraft.world.level.Level;import net.minecraft.world.level.block.entity.BlockEntity;import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;import net.satinmeat750112.armsandarmistice.ship.ShipBlockAccess;
@Mixin(Level.class) public abstract class ShipBlockLevelMixin {
 @Inject(method="getBlockState",at=@At("HEAD"),cancellable=true) private void shipState(BlockPos p,CallbackInfoReturnable<BlockState> c){var a=ShipBlockAccess.current((Level)(Object)this);if(a!=null)c.setReturnValue(a.state(p));}
 @Inject(method="getBlockEntity",at=@At("HEAD"),cancellable=true) private void shipEntity(BlockPos p,CallbackInfoReturnable<BlockEntity> c){var a=ShipBlockAccess.current((Level)(Object)this);if(a!=null)c.setReturnValue(a.entity(p));}
 @Inject(method="setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",at=@At("HEAD"),cancellable=true) private void shipSet(BlockPos p,BlockState s,int flags,int recursion,CallbackInfoReturnable<Boolean> c){var a=ShipBlockAccess.current((Level)(Object)this);if(a!=null)c.setReturnValue(a.set(p,s));}
}
