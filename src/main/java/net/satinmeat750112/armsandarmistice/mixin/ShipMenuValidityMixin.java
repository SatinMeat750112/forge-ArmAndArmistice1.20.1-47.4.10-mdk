package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.inventory.*;import net.minecraft.world.entity.player.Player;import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.*;import net.satinmeat750112.armsandarmistice.ship.ShipBlockAccess;
@Mixin(AbstractContainerMenu.class) public abstract class ShipMenuValidityMixin {
 @Inject(method="stillValid(Lnet/minecraft/world/inventory/ContainerLevelAccess;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/Block;)Z",at=@At("HEAD"),cancellable=true) private static void shipValid(ContainerLevelAccess access,Player p,Block block,CallbackInfoReturnable<Boolean> c){if(access instanceof ShipBlockAccess.Access a)c.setReturnValue(a.valid(p)&&a.blocks().state(a.blocks().position(a.local())).is(block));}
}
