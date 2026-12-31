package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public final class ShipEngineBlock extends ShipPartBlock implements EntityBlock {
 public ShipEngineBlock(){super(-.39506679003487766,0,-.984375,1.3950667900348777,2.2106844607336122,2.015625,false);}
 public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new ShipEngineBlockEntity(p,s);}
 @Override public net.minecraft.world.InteractionResult use(BlockState s,Level l,BlockPos p,net.minecraft.world.entity.player.Player player,net.minecraft.world.InteractionHand h,net.minecraft.world.phys.BlockHitResult hit){if(!net.satinmeat750112.armsandarmistice.claims.Territories.build(l,p,player))return net.minecraft.world.InteractionResult.FAIL;if(!l.isClientSide)player.displayClientMessage(net.minecraft.network.chat.Component.literal("Ship engines draw diesel from Ship Fuel Storage blocks. Right-click storage with a diesel can."),true);return net.minecraft.world.InteractionResult.sidedSuccess(l.isClientSide);}
 @Override public void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){if(!s.is(next.getBlock())&&l.getBlockEntity(p) instanceof ShipEngineBlockEntity be)net.minecraft.world.Containers.dropContents(l,p,be);super.onRemove(s,l,p,next,moving);}
}
