package net.satinmeat750112.armsandarmistice.crate;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
public final class CrateBlock extends BaseEntityBlock {
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;private final boolean burns;
 public CrateBlock(boolean burns){super(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).strength(2.5F).noOcclusion());this.burns=burns;registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
 @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
 @Override public BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FACING)));}
 @Override public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new CrateEntity(p,s);}
 @Override public InteractionResult use(BlockState s,Level l,BlockPos p,Player player,InteractionHand hand,BlockHitResult hit){if(!l.isClientSide&&l.getBlockEntity(p) instanceof CrateEntity crate)player.openMenu(crate);return InteractionResult.sidedSuccess(l.isClientSide);}
 @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,LivingEntity placer,ItemStack stack){if(stack.hasCustomHoverName()&&l.getBlockEntity(p) instanceof CrateEntity c)c.setCustomName(stack.getHoverName());}
 @Override public List<ItemStack> getDrops(BlockState s,LootParams.Builder params){var be=params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);return List.of(be instanceof CrateEntity c?c.packed():new ItemStack(this));}
 @Override public void playerWillDestroy(Level l,BlockPos p,BlockState s,Player player){if(!l.isClientSide&&player.isCreative()&&l.getBlockEntity(p) instanceof CrateEntity c&&!c.isEmpty())popResource(l,p,c.packed());super.playerWillDestroy(l,p,s,player);}
 @Override public int getFlammability(BlockState s,BlockGetter l,BlockPos p,Direction d){return burns?20:0;}
 @Override public int getFireSpreadSpeed(BlockState s,BlockGetter l,BlockPos p,Direction d){return burns?5:0;}
}
