package net.satinmeat750112.armsandarmistice.mixin;

import net.minecraft.world.inventory.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.satinmeat750112.armsandarmistice.admin.ItemBlacklist;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class BlacklistResultMixin {
    @Inject(method="clicked",at=@At("HEAD"),cancellable=true)
    private void aa$preventStaleResult(int index,int button,ClickType type,Player player,CallbackInfo ci) {
        AbstractContainerMenu menu=(AbstractContainerMenu)(Object)this;
        if(index<0 || index>=menu.slots.size())return;
        Slot slot=menu.slots.get(index);
        if((slot.container instanceof ResultContainer || slot instanceof FurnaceResultSlot)
                && ItemBlacklist.blocked(player.level(),slot.getItem())) {
            slot.set(ItemStack.EMPTY);menu.broadcastChanges();ci.cancel();
        }
    }
}
