package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.BlockPos;import net.minecraft.world.level.*;import net.minecraft.world.level.block.*;import net.minecraft.world.level.block.entity.*;import net.minecraft.world.level.block.state.*;import net.minecraft.world.level.block.state.properties.*;import net.minecraft.world.*;import net.minecraft.world.entity.player.Player;import net.minecraft.world.phys.BlockHitResult;
public final class WallHatch extends DoorBlock implements EntityBlock {
 public WallHatch(){super(Properties.copy(Blocks.IRON_BLOCK).strength(4,10).noOcclusion(),BlockSetType.OAK);}
 @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c){var s=super.getStateForPlacement(c);return s==null?null:s.setValue(HINGE,DoorHingeSide.LEFT);}
 public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,net.minecraft.world.phys.shapes.CollisionContext c){return ShipBoneGeometry.shape(s);}
 public RenderShape getRenderShape(BlockState s){return RenderShape.ENTITYBLOCK_ANIMATED;}
 public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new ShipSkinEntity(p,s);}
 public InteractionResult use(BlockState s,Level l,BlockPos p,Player u,InteractionHand h,BlockHitResult hit){var result=ShipSkinEntity.apply(s,l,p,u,h,hit);if(result!=InteractionResult.PASS)return result;result=ShipHatches.toggle(s,l,p);return result==InteractionResult.PASS?super.use(s,l,p,u,h,hit):result;}
}
