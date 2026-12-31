package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.client.Minecraft;
import net.satinmeat750112.armsandarmistice.ship.ShipEditingClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(Minecraft.class)
public abstract class ShipBlockInputMixin {
 @Inject(method="startAttack",at=@At("HEAD"),cancellable=true)
 private void shipAttack(CallbackInfoReturnable<Boolean> ci){if(ShipEditingClient.attackTarget())ci.setReturnValue(false);}
 @Inject(method="continueAttack",at=@At("HEAD"),cancellable=true)
 private void shipContinue(boolean held,CallbackInfo ci){if(held&&ShipEditingClient.attackTarget()){Minecraft.getInstance().gameMode.stopDestroyBlock();ci.cancel();}}
}
