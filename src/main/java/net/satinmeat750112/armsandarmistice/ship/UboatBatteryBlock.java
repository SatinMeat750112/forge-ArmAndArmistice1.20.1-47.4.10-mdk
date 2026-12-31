package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
public final class UboatBatteryBlock extends ShipPartBlock implements EntityBlock {
 public UboatBatteryBlock(){super(.125,0,.09375,.875,1.234375,.796875,false);}
 public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new UboatBatteryBlockEntity(pos,state);}
 @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
  if(ShipBlockAccess.current(level)==null&&!net.satinmeat750112.armsandarmistice.claims.Territories.build(level,pos,player))return InteractionResult.FAIL;
  if(!level.isClientSide&&level.getBlockEntity(pos) instanceof UboatBatteryBlockEntity battery)player.displayClientMessage(net.minecraft.network.chat.Component.literal("U-boat battery: "+battery.charge()+" / "+UboatBatteryBlockEntity.CAPACITY+". Charges while the surface engine is running."),true);
  return InteractionResult.sidedSuccess(level.isClientSide);
 }
}
