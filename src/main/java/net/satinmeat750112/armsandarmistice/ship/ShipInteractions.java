package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.world.level.block.*;import net.minecraft.world.level.block.state.BlockState;
public final class ShipInteractions {
 public static boolean interactive(BlockState s){var b=s.getBlock();return b instanceof SignalLightBlock||s.hasBlockEntity()||b instanceof CraftingTableBlock||b instanceof AnvilBlock||b instanceof CartographyTableBlock||b instanceof SmithingTableBlock||b instanceof StonecutterBlock||b instanceof GrindstoneBlock||b instanceof LoomBlock||b instanceof DoorBlock||b instanceof TrapDoorBlock||b instanceof FenceGateBlock||b instanceof LeverBlock||b instanceof ButtonBlock;}
}
