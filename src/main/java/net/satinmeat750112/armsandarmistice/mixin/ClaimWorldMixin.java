package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.satinmeat750112.armsandarmistice.claims.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Level.class)
public abstract class ClaimWorldMixin {
    @Inject(method="destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z",at=@At("HEAD"),cancellable=true)
    private void protectDestruction(BlockPos pos,boolean drops,Entity entity,int recursion,CallbackInfoReturnable<Boolean> cir){var level=(Level)(Object)this;if(!Territories.build(level,pos,entity))cir.setReturnValue(false);}
    @Inject(method="setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",at=@At("HEAD"),cancellable=true)
    private void protectIgnition(BlockPos pos,BlockState state,int flags,int recursion,CallbackInfoReturnable<Boolean> cir){var level=(Level)(Object)this;if(state.getBlock() instanceof net.minecraft.world.level.block.BaseFireBlock&&Territories.protectedAt(level,pos))cir.setReturnValue(false);}
}
