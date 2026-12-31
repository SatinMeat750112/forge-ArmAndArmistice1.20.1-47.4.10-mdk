package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.item.client.Kar98kScope;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Camera.class)
public abstract class Kar98kCameraMixin {
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow public abstract Vec3 getPosition();
    @Inject(method="setup",at=@At("TAIL"))
    private void armsAndArmistice$rifleSightCamera(BlockGetter level,Entity entity,boolean detached,
            boolean mirrored,float partialTick,CallbackInfo ci) {
        if(!detached && Kar98kScope.active(partialTick))
            setPosition(Kar98kScope.cameraPosition(getPosition(),partialTick));
    }
}
