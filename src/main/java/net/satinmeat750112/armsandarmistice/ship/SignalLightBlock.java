package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.*;import net.minecraft.world.*;import net.minecraft.world.entity.player.Player;import net.minecraft.world.level.*;import net.minecraft.world.level.block.*;import net.minecraft.world.level.block.state.*;import net.minecraft.world.level.block.state.properties.*;import net.minecraft.world.item.context.BlockPlaceContext;import net.minecraft.world.phys.BlockHitResult;
public final class SignalLightBlock extends ShipPartBlock {
 public static final IntegerProperty ROTATION=IntegerProperty.create("rotation",0,15),TILT=IntegerProperty.create("tilt",0,6);
 public SignalLightBlock(){super(-.1,0,-.1,1.1,1.5,1.1,true);registerDefaultState(defaultBlockState().setValue(ROTATION,0).setValue(TILT,3));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(ROTATION,TILT);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return super.getStateForPlacement(c).setValue(ROTATION,0);}
 @Override public InteractionResult use(BlockState s,Level l,BlockPos p,Player player,InteractionHand hand,BlockHitResult hit){if(!player.getAbilities().mayBuild||player.isSpectator())return InteractionResult.PASS;if(!l.isClientSide){if(ShipBlockAccess.current(l)==null&&!net.satinmeat750112.armsandarmistice.claims.Territories.build(l,p,player))return InteractionResult.FAIL;l.setBlock(p,s.cycle(player.isShiftKeyDown()?TILT:ROTATION),3);player.displayClientMessage(net.minecraft.network.chat.Component.literal("Signal light: right-click rotates; sneak-right-click changes elevation."),true);}return InteractionResult.sidedSuccess(l.isClientSide);}
 @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(ROTATION,Math.floorMod(s.getValue(ROTATION)+(switch(r){case CLOCKWISE_90->4;case CLOCKWISE_180->8;case COUNTERCLOCKWISE_90->12;default->0;}),16));}
 @Override public BlockState mirror(BlockState s,Mirror m){int a=s.getValue(ROTATION);return s.setValue(ROTATION,Math.floorMod(m==Mirror.LEFT_RIGHT?8-a:m==Mirror.FRONT_BACK?-a:a,16));}
}
