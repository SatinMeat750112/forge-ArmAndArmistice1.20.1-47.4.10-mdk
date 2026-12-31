package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.inventory.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(AbstractContainerMenu.class)
public abstract class ResearchResultMixin {
 @Inject(method="clicked",at=@At("HEAD"),cancellable=true)
 private void aa$researchResult(int index,int button,ClickType type,Player player,CallbackInfo ci){
  var menu=(AbstractContainerMenu)(Object)this;if(index<0||index>=menu.slots.size())return;var slot=menu.slots.get(index);
  if((slot.container instanceof ResultContainer||slot instanceof FurnaceResultSlot||slot instanceof ResultSlot||slot instanceof MerchantResultSlot)
    &&net.satinmeat750112.armsandarmistice.economy.EconomyService.locked(player,slot.getItem())){
   player.displayClientMessage(net.minecraft.network.chat.Component.literal("Research this item before crafting or collecting it."),true);menu.broadcastFullState();ci.cancel();
  }
 }
}
