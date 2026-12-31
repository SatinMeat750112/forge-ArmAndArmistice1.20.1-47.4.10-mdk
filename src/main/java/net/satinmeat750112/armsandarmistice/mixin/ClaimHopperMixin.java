package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.Container;
import net.minecraft.core.BlockPos;
import net.satinmeat750112.armsandarmistice.claims.Territories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(HopperBlockEntity.class)
public abstract class ClaimHopperMixin {
    @Inject(method="tryMoveItems",at=@At("HEAD"),cancellable=true)
    private static void insertion(Level level,BlockPos pos,net.minecraft.world.level.block.state.BlockState state,HopperBlockEntity hopper,java.util.function.BooleanSupplier pull,CallbackInfoReturnable<Boolean> cir){if(Territories.protectedAt(level,pos)||Territories.protectedAt(level,pos.relative(state.getValue(net.minecraft.world.level.block.HopperBlock.FACING))))cir.setReturnValue(false);}
    @Inject(method="suckInItems",at=@At("HEAD"),cancellable=true)
    private static void extraction(Level level,net.minecraft.world.level.block.entity.Hopper hopper,CallbackInfoReturnable<Boolean> cir){var pos=BlockPos.containing(hopper.getLevelX(),hopper.getLevelY(),hopper.getLevelZ());if(Territories.protectedAt(level,pos)||Territories.protectedAt(level,pos.above()))cir.setReturnValue(false);}

    @Inject(method="getContainerAt(Lnet/minecraft/world/level/Level;DDD)Lnet/minecraft/world/Container;",at=@At("HEAD"),cancellable=true)
    private static void protect(Level level,double x,double y,double z,CallbackInfoReturnable<Container> cir){if(Territories.protectedAt(level,BlockPos.containing(x,y,z)))cir.setReturnValue(null);}
}
