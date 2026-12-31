package net.satinmeat750112.armsandarmistice.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import net.satinmeat750112.armsandarmistice.admin.ItemBlacklist;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class BlacklistGroundItemMixin {
    @Inject(method="tick",at=@At("HEAD"),cancellable=true)
    private void aa$removeBlacklisted(CallbackInfo ci) {
        ItemEntity item=(ItemEntity)(Object)this;
        if(!item.level().isClientSide && ItemBlacklist.blocked(item.level(),item.getItem())) {item.discard();ci.cancel();}
    }
}
