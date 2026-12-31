package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.entity.client.DebugFreecamClient;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Camera.class)
public abstract class DebugFreecamCameraMixin {
 @Shadow protected abstract void setPosition(Vec3 p);
 @Shadow protected abstract void setRotation(float yaw,float pitch);
 @Shadow private boolean detached;
 @Inject(method="setup",at=@At("TAIL")) private void armistice$freecam(BlockGetter level,Entity e,boolean detached,boolean mirrored,float partial,CallbackInfo ci){
  if(DebugFreecamClient.active()){this.detached=true;setPosition(DebugFreecamClient.position(partial));setRotation(DebugFreecamClient.yaw(),DebugFreecamClient.pitch());}
 }
}
