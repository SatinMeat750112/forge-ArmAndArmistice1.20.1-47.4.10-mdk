package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.satinmeat750112.armsandarmistice.ship.*;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(KeyboardHandler.class)
public abstract class UboatKeyboardMixin {
 @Inject(method="keyPress",at=@At("HEAD"),cancellable=true)
 private void uboatKeys(long window,int key,int scanCode,int action,int modifiers,CallbackInfo ci){
  var mc=Minecraft.getInstance();
  if(window!=mc.getWindow().getWindow()||mc.screen!=null||mc.player==null||!(mc.player.getVehicle() instanceof BuiltShipEntity ship)||!ship.isUboat()||net.satinmeat750112.armsandarmistice.entity.client.DebugFreecamClient.active())return;
  if(key==GLFW.GLFW_KEY_E||key==GLFW.GLFW_KEY_Q||key==GLFW.GLFW_KEY_R){
   if(key==GLFW.GLFW_KEY_R&&action==GLFW.GLFW_PRESS)ShipNetwork.helm(ship.getId(),false,"","");
   ci.cancel();
  }
 }
}
