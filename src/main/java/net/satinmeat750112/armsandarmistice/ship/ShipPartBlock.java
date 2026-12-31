package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.*;
public class ShipPartBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
 public static final BooleanProperty MOUNTED=BooleanProperty.create("mounted");
 private final VoxelShape[] bladeShapes=new VoxelShape[4];
 public static final BooleanProperty WATERLOGGED=BlockStateProperties.WATERLOGGED;
 private final VoxelShape[] shapes=new VoxelShape[4];
 public ShipPartBlock(double x,double y,double z,double xx,double yy,double zz,boolean light) {
  super(Properties.copy(Blocks.IRON_BLOCK).strength(3.5F).noOcclusion().lightLevel(s->light?12:0));
  registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(WATERLOGGED,false).setValue(MOUNTED,false));
  for(int i=0;i<4;i++) {
   double loX=Double.POSITIVE_INFINITY,loZ=loX,hiX=-loX,hiZ=-loX;
   double angle=Math.toRadians(i*90);
   for(double a:new double[]{x,xx})for(double b:new double[]{z,zz}) {
    double nx=(a-.5)*Math.cos(angle)-(b-.5)*Math.sin(angle)+.5,nz=(a-.5)*Math.sin(angle)+(b-.5)*Math.cos(angle)+.5;
    loX=Math.min(loX,nx);hiX=Math.max(hiX,nx);loZ=Math.min(loZ,nz);hiZ=Math.max(hiZ,nz);
   }
   shapes[i]=Shapes.box(loX,y,loZ,hiX,yy,hiZ);
   double bx0=Double.POSITIVE_INFINITY,bz0=bx0,bx1=-bx0,bz1=-bx0;
   for(double bx:new double[]{.416875,.583125})for(double bz:new double[]{.010625,1.010625}){double nx=(bx-.5)*Math.cos(angle)-(bz-.5)*Math.sin(angle)+.5,nz=(bx-.5)*Math.sin(angle)+(bz-.5)*Math.cos(angle)+.5;bx0=Math.min(bx0,nx);bx1=Math.max(bx1,nx);bz0=Math.min(bz0,nz);bz1=Math.max(bz1,nz);}
   bladeShapes[i]=Shapes.box(bx0,0,bz0,bx1,1,bz1);
  }
 }
 @Override public net.minecraft.world.InteractionResult use(BlockState state,Level level,BlockPos pos,net.minecraft.world.entity.player.Player player,net.minecraft.world.InteractionHand hand,net.minecraft.world.phys.BlockHitResult hit){
  if(this!=net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.HELM.get())return net.minecraft.world.InteractionResult.PASS;
  if(!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer sp && ShipAssembly.atHelm(sp,pos))ShipNetwork.creationView(sp,pos,"", "", "");
  return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
 }
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,WATERLOGGED,MOUNTED);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){
  Direction facing=c.getHorizontalDirection().getOpposite();
  if(this==net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.SHIP_RUDDER.get()) {
   for(Direction d:Direction.values()) {
    var neighbor=c.getLevel().getBlockState(c.getClickedPos().relative(d));
    if(neighbor.is(net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.SHIP_RUDDER_SOURCE.get())||neighbor.is(net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.SHIP_RUDDER.get())){facing=neighbor.getValue(FACING);break;}
   }
  }
  return attachment(defaultBlockState().setValue(FACING,facing).setValue(WATERLOGGED,c.getLevel().getFluidState(c.getClickedPos()).getType()==Fluids.WATER),c.getLevel(),c.getClickedPos());
 }
 @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return (BuiltShipEntity.isRudder(s)&&!s.getValue(MOUNTED)?bladeShapes:shapes)[switch(s.getValue(FACING)){case EAST->1;case SOUTH->2;case WEST->3;default->0;}];}
 @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
 @Override public BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FACING)));}
 @Override public FluidState getFluidState(BlockState s){return s.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(s);}
 private BlockState attachment(BlockState state,BlockGetter level,BlockPos pos){if(!BuiltShipEntity.isRudder(state))return state;BlockPos back=pos.relative(state.getValue(FACING).getOpposite());BlockState neighbor=level.getBlockState(back);return state.setValue(MOUNTED,!BuiltShipEntity.isRudder(neighbor)&&!neighbor.getCollisionShape(level,back).isEmpty());}
 @Override public BlockState updateShape(BlockState s,Direction d,BlockState n,LevelAccessor l,BlockPos p,BlockPos q){if(s.getValue(WATERLOGGED))l.scheduleTick(p,Fluids.WATER,Fluids.WATER.getTickDelay(l));return attachment(super.updateShape(s,d,n,l,p,q),l,p);}
}
