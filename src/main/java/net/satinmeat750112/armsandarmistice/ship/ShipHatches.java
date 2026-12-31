package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.*;
import net.minecraft.world.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
public final class ShipHatches {
 public static InteractionResult toggle(BlockState state,Level level,BlockPos pos){
  var access=ShipBlockAccess.current(level);if(access==null)return InteractionResult.PASS;
  if(!level.isClientSide){boolean open=!state.getValue(BlockStateProperties.OPEN);access.set(pos,state.setValue(BlockStateProperties.OPEN,open));
   if(state.getBlock() instanceof WallHatch){var peer=pos.relative(state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.LOWER?Direction.UP:Direction.DOWN);var other=access.state(peer);if(other.getBlock()==state.getBlock())access.set(peer,other.setValue(BlockStateProperties.OPEN,open));}
   var at=access.ship.localToWorld(new net.minecraft.world.phys.Vec3(access.local(pos).getX(),access.local(pos).getY()+.5,access.local(pos).getZ()));
   level.playSound(null,at.x,at.y,at.z,open?net.minecraft.sounds.SoundEvents.IRON_DOOR_OPEN:net.minecraft.sounds.SoundEvents.IRON_DOOR_CLOSE,net.minecraft.sounds.SoundSource.BLOCKS,1,1);
  }return InteractionResult.sidedSuccess(level.isClientSide);
 }
}
