package net.satinmeat750112.armsandarmistice.mixin;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.satinmeat750112.armsandarmistice.effect.ModEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectInstance.class)
public abstract class StatusEffectParticlesMixin {
    @Shadow public abstract MobEffect getEffect();

    // Enforce particles off even for commands or future triggers using default constructors.
    // showIcon remains independent, preserving inventory and HUD effect icons.
    @Inject(method = "isVisible", at = @At("HEAD"), cancellable = true)
    private void armistice$hideStatusParticles(CallbackInfoReturnable<Boolean> cir) {
        MobEffect effect = getEffect();
        if (effect == ModEffects.BLINDNESS.get() || effect == ModEffects.BLURRY_VISION.get()
                || effect == ModEffects.BLEEDING.get() || effect == ModEffects.BLEEDING_2.get()) {
            cir.setReturnValue(false);
        }
    }
}
