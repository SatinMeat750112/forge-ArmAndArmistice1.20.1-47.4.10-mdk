package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(Player.class)
public abstract class ResearchPlayerMixin {
 @Inject(method="getXpNeededForNextLevel",at=@At("RETURN"),cancellable=true)
 private void aa$tripleLevels(CallbackInfoReturnable<Integer> ci){ci.setReturnValue((int)Math.min(Integer.MAX_VALUE,3L*ci.getReturnValue()));}
 @Inject(method="giveExperiencePoints",at=@At("HEAD"))
 private void aa$researchExperience(int amount,CallbackInfo ci){net.satinmeat750112.armsandarmistice.economy.EconomyEvents.experience((Player)(Object)this,amount);}
}
