package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.Minecraft;
import net.satinmeat750112.armsandarmistice.entity.client.DebugFreecamClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Entity.class)
public abstract class DebugFreecamLookMixin {
 @Inject(method="turn",at=@At("HEAD"),cancellable=true) private void armistice$freeLook(double yaw,double pitch,CallbackInfo ci){
  if((Object)this==Minecraft.getInstance().player && DebugFreecamClient.active()){DebugFreecamClient.turn(yaw,pitch);ci.cancel();}
 }
}
