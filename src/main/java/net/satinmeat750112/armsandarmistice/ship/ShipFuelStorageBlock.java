package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.network.chat.Component;
import net.satinmeat750112.armsandarmistice.item.FuelCans;
public final class ShipFuelStorageBlock extends BaseEntityBlock {
 public ShipFuelStorageBlock(){super(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(4,10));}
 public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new ShipFuelStorageBlockEntity(p,s);}
 @Override public InteractionResult use(BlockState s,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
  var access=ShipBlockAccess.current(level);
  if(access==null&&!net.satinmeat750112.armsandarmistice.claims.Territories.build(level,pos,player))return InteractionResult.FAIL;
  if(!level.isClientSide&&level.getBlockEntity(pos) instanceof ShipFuelStorageBlockEntity tank){
   ItemStack held=player.getItemInHand(hand);
   if(FuelCans.diesel(held)){
    int units=Math.min(Math.max(0,held.getMaxDamage()-held.getDamageValue()),tank.space()/200);
    if(units>0){tank.addFuel(units*200);if(!player.isCreative()){
     if(held.getDamageValue()+units>=held.getMaxDamage())player.setItemInHand(hand,new ItemStack(FuelCans.emptyFor(held)));
     else held.setDamageValue(held.getDamageValue()+units);
    }}
   }
   player.displayClientMessage(Component.literal("Ship diesel: "+Math.round(tank.remainingTicks()/200.0)+" / "+ShipFuelStorageBlockEntity.CAPACITY+" units"),true);
   if(access!=null)access.flush();
  }
  return InteractionResult.sidedSuccess(level.isClientSide);
 }
}
