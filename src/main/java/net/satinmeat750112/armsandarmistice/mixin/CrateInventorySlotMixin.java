package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.satinmeat750112.armsandarmistice.crate.CrateCarryLimit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Slot.class)
public abstract class CrateInventorySlotMixin {
 @Inject(method="mayPlace",at=@At("HEAD"),cancellable=true)
 private void crateLimit(ItemStack stack,CallbackInfoReturnable<Boolean> cir){Slot slot=(Slot)(Object)this;if(CrateCarryLimit.isCrate(stack)&&slot.container instanceof Inventory inv&&CrateCarryLimit.hasCrate(inv,slot.getContainerSlot()))cir.setReturnValue(false);}
}
