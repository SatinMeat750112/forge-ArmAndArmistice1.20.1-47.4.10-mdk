package net.satinmeat750112.armsandarmistice.naval;
import net.minecraft.core.*;import net.minecraft.world.*;import net.minecraft.world.entity.*;import net.minecraft.world.entity.player.*;import net.minecraft.world.item.*;import net.minecraft.world.item.context.*;import net.minecraft.world.level.*;import net.minecraft.world.level.block.*;import net.minecraft.world.level.block.entity.*;import net.minecraft.world.level.block.state.*;import net.minecraft.world.level.block.state.properties.*;import net.minecraft.world.phys.*;import net.minecraft.world.phys.shapes.*;
public final class NavalBlock extends BaseEntityBlock {
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;public final boolean gun;
 public NavalBlock(boolean gun){super(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(5).noOcclusion());this.gun=gun;registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(FACING);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
 @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
 @Override public BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FACING)));}
 @Override public RenderShape getRenderShape(BlockState s){return RenderShape.ENTITYBLOCK_ANIMATED;}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new NavalNode(p,s);}
 @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return gun?Block.box(-9,0,-9,25,12,25):Shapes.block();}
 @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,LivingEntity e,ItemStack stack){if(l.getBlockEntity(p) instanceof NavalNode n){n.owner=e.getUUID();n.changed();}}
 @Override public InteractionResult use(BlockState s,Level l,BlockPos p,Player user,InteractionHand hand,BlockHitResult hit){if(!l.isClientSide&&user instanceof net.minecraft.server.level.ServerPlayer player&&l.getBlockEntity(p) instanceof NavalNode n){if(player.getItemInHand(hand).is(NavalContent.LINKER.get()))LinkingTool.select(player,n,player.getItemInHand(hand));else if(!gun)NavalControl.open(player,n);else player.displayClientMessage(net.minecraft.network.chat.Component.literal("Use a linked gun control station or ship helm to fire."),true);}return InteractionResult.sidedSuccess(l.isClientSide);}
}
