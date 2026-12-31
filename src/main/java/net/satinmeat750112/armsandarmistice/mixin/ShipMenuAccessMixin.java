package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.core.BlockPos;import net.minecraft.world.level.Level;import net.minecraft.world.inventory.ContainerLevelAccess;import net.minecraft.world.level.block.*;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import net.satinmeat750112.armsandarmistice.ship.ShipBlockAccess;
@Mixin({CraftingTableBlock.class,AnvilBlock.class,CartographyTableBlock.class,SmithingTableBlock.class,StonecutterBlock.class,GrindstoneBlock.class,LoomBlock.class,EnchantmentTableBlock.class}) public abstract class ShipMenuAccessMixin {
 @Redirect(method="*",at=@At(value="INVOKE",target="Lnet/minecraft/world/inventory/ContainerLevelAccess;create(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/inventory/ContainerLevelAccess;"))
 private static ContainerLevelAccess shipAccess(Level level,BlockPos pos){var a=ShipBlockAccess.current(level);return a==null?ContainerLevelAccess.create(level,pos):a.access(pos);}
}
