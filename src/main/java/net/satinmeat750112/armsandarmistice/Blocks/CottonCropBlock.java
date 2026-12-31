package net.satinmeat750112.armsandarmistice.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satinmeat750112.armsandarmistice.blockentity.CottonCropBlockEntity;
import net.satinmeat750112.armsandarmistice.item.Moditems;

/** All six authored growth models, using the vanilla eight crop ages. */
public class CottonCropBlock extends CropBlock implements EntityBlock {
    // seed, sprout, crop stage 1, crop stage 2, crop stage 3, mature crop stage 4.
    private static final int[] STAGE_BY_AGE = {0, 1, 2, 3, 3, 4, 4, 5};
    private static final VoxelShape[] SHAPES = {
        box(7, 0, 7, 9, 1, 9), box(4, 0, 4, 12, 6, 12),
        box(4, 0, 4, 12, 6, 12), box(2, 0, 2, 14, 10, 14),
        box(1, 0, 1, 15, 20, 15), box(1, 0, 1, 15, 24, 15)
    };
    public CottonCropBlock(Properties properties) { super(properties); }
    public static int visualStage(BlockState state) {
        return STAGE_BY_AGE[state.getValue(AGE)];
    }
    @Override protected int getBonemealAgeIncrease(Level level) {
        // Show every authored stage instead of jumping ahead by 2-5 ages.
        return 1;
    }
    @Override protected ItemLike getBaseSeedId() { return Moditems.COTTON_SEEDS.get(); }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[visualStage(state)];
    }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CottonCropBlockEntity(pos, state);
    }
}
