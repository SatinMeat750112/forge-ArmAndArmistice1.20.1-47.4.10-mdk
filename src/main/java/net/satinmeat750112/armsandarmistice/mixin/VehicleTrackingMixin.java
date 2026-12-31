package net.satinmeat750112.armsandarmistice.mixin;

import net.minecraft.world.entity.EntityType;
import net.satinmeat750112.armsandarmistice.entity.VehicleVisibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityType.class)
public abstract class VehicleTrackingMixin {
    @Inject(method="clientTrackingRange",at=@At("RETURN"),cancellable=true)
    private void vehicleTracking(CallbackInfoReturnable<Integer> cir) {
        if(VehicleVisibility.extended((EntityType<?>)(Object)this))
            cir.setReturnValue(Math.max(cir.getReturnValue(),VehicleVisibility.TRACKING_CHUNKS));
    }
}
