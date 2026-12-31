package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.satinmeat750112.armsandarmistice.claims.Territories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin({HangingEntity.class,net.minecraft.world.entity.decoration.ItemFrame.class})
public abstract class ClaimDecorationMixin {
    @Inject(method="hurt",at=@At("HEAD"),cancellable=true)
    private void protect(DamageSource source,float damage,CallbackInfoReturnable<Boolean> cir){var entity=(Entity)(Object)this;if(!Territories.build(entity.level(),entity.blockPosition(),source.getEntity()))cir.setReturnValue(false);}
}
