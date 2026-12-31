package net.satinmeat750112.armsandarmistice.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.satinmeat750112.armsandarmistice.effect.StatusEffectClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class StatusEffectRendererMixin {
    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void armistice$blur(float partialTick, long finishTime, PoseStack pose, CallbackInfo ci) {
        StatusEffectClient.renderBlur(partialTick);
    }
    @Inject(method = "close", at = @At("HEAD"))
    private void armistice$close(CallbackInfo ci) { StatusEffectClient.closeBlur(); }
    @Inject(method = "resize", at = @At("HEAD"))
    private void armistice$resize(int width, int height, CallbackInfo ci) { StatusEffectClient.closeBlur(); }
}
