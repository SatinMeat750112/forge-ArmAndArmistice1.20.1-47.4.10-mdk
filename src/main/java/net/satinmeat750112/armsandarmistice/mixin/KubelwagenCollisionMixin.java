package net.satinmeat750112.armsandarmistice.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenCollision;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class KubelwagenCollisionMixin {
    @Inject(method="collide",at=@At("HEAD"),cancellable=true)
    private void armistice$componentCollision(Vec3 motion,CallbackInfoReturnable<Vec3> cir) {
        Entity entity=(Entity)(Object)this;
        if(KubelwagenCollision.applies(entity,motion))cir.setReturnValue(KubelwagenCollision.collide(entity,motion));
    }
}
