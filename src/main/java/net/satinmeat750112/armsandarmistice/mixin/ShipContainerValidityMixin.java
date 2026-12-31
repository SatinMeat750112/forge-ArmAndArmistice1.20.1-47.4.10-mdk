package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.entity.player.Player;import net.minecraft.world.level.block.entity.*;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;import net.satinmeat750112.armsandarmistice.ship.ShipBlockAccess;
@Mixin({RandomizableContainerBlockEntity.class,AbstractFurnaceBlockEntity.class,BrewingStandBlockEntity.class}) public abstract class ShipContainerValidityMixin {
 @Inject(method="stillValid",at=@At("HEAD"),cancellable=true) private void shipValid(Player p,CallbackInfoReturnable<Boolean> c){var be=(BlockEntity)(Object)this;var a=ShipBlockAccess.owner(be);if(a!=null)c.setReturnValue(!be.isRemoved()&&a.valid(p,a.local(be.getBlockPos()),8));}
}
