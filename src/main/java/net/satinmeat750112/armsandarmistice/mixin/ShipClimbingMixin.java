package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.entity.LivingEntity;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;import net.satinmeat750112.armsandarmistice.ship.ShipPassengerBlocks;
@Mixin(LivingEntity.class) public abstract class ShipClimbingMixin {
 @Inject(method="onClimbable",at=@At("HEAD"),cancellable=true) private void shipClimb(CallbackInfoReturnable<Boolean> c){if(ShipPassengerBlocks.climbing((LivingEntity)(Object)this))c.setReturnValue(true);}
}
