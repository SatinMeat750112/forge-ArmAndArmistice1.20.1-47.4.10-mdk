package net.satinmeat750112.armsandarmistice.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class CommanderPoseMixin {
    @Shadow public ModelPart leftLeg;
    @Shadow public ModelPart rightLeg;

    @Inject(method="setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",at=@At("TAIL"))
    private void commanderLegs(LivingEntity entity,float limbSwing,float limbAmount,float age,
            float headYaw,float headPitch,CallbackInfo ci) {
        if(!(entity instanceof Player) || !(entity.getVehicle() instanceof M4ShermanEntity tiger)
                || !tiger.isCommander(entity) || tiger.isCommanderInside())return;
        // Keep vanilla riding arms/torso; only replace the seated leg bend and splay.
        // Player trouser layers and copied humanoid armor poses inherit these transforms.
        leftLeg.xRot=leftLeg.yRot=leftLeg.zRot=0;
        rightLeg.xRot=rightLeg.yRot=rightLeg.zRot=0;
    }
}
