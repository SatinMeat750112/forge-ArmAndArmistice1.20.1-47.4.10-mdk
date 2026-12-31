package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.client.Camera;import net.minecraft.client.Minecraft;import net.minecraft.world.level.material.FogType;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;import net.satinmeat750112.armsandarmistice.ship.ShipDrySpace;
@Mixin(Camera.class) public abstract class ShipDryCameraMixin {
 @Inject(method="getFluidInCamera",at=@At("HEAD"),cancellable=true) private void shipDryView(CallbackInfoReturnable<FogType> c){var level=Minecraft.getInstance().level;if(level!=null&&ShipDrySpace.dry(level,((Camera)(Object)this).getPosition()))c.setReturnValue(FogType.NONE);}
}
