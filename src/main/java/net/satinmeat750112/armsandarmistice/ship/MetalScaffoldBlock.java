package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.BlockPos;import net.minecraft.world.level.BlockGetter;import net.minecraft.world.level.block.*;import net.minecraft.world.level.block.state.BlockState;import net.minecraft.world.phys.shapes.*;
/** Rigid metal support; unlike bamboo scaffolding it does not rely on vanilla's hardcoded block identity. */
public final class MetalScaffoldBlock extends Block {
 private static final VoxelShape SHAPE=Shapes.or(box(0,14,0,16,16,16),box(0,0,0,2,16,2),box(14,0,0,16,16,2),box(0,0,14,2,16,16),box(14,0,14,16,16,16));
 public MetalScaffoldBlock(){super(Properties.copy(Blocks.IRON_BLOCK).strength(2).noOcclusion());}
 public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return SHAPE;}
 public VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return SHAPE;}
}
