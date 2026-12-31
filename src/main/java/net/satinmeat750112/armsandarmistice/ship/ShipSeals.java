package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.BlockPos;import net.minecraft.world.level.BlockGetter;import net.minecraft.world.level.block.*;import net.minecraft.world.level.block.state.BlockState;import net.minecraft.world.level.block.state.properties.BlockStateProperties;
public final class ShipSeals {
 public static boolean sealed(BlockState s,BlockGetter level,BlockPos pos){
  if(s.getBlock() instanceof DoorBlock||s.getBlock() instanceof TrapDoorBlock)return !s.getValue(BlockStateProperties.OPEN);
  return s.isCollisionShapeFullBlock(level,pos)&&s.getFluidState().isEmpty();
 }
}
