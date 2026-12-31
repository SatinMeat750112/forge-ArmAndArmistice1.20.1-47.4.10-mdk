package net.satinmeat750112.armsandarmistice.Blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satinmeat750112.armsandarmistice.blockentity.CornCropBlockEntity;
import net.satinmeat750112.armsandarmistice.item.Moditems;

/** Five growth models; ripe ears can be picked while the same stalk regrows. */
public class CornCropBlock extends CropBlock implements EntityBlock {
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 4);
    public static final int MATURE_AGE = 4;
    public static final int REGROW_AGE = 3;
    private static final double[] HEIGHTS = {1, 12, 19, 36, 36};

    public CornCropBlock(Properties properties) { super(properties); }
    @Override protected IntegerProperty getAgeProperty() { return AGE; }
    @Override public int getMaxAge() { return MATURE_AGE; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }
    @Override protected ItemLike getBaseSeedId() { return Moditems.CORN_SEEDS.get(); }
    @Override protected int getBonemealAgeIncrease(Level level) { return 1; }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        // Reserve the mature stalk's space so growth cannot clip through a ceiling.
        if (pos.getY() + 2 >= context.getLevel().getMaxBuildHeight()
                || !context.getLevel().isEmptyBlock(pos.above())
                || !context.getLevel().isEmptyBlock(pos.above(2))) return null;
        return super.getStateForPlacement(context);
    }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!level.isClientSide && !oldState.is(this)) {
            for (int part = 1; part <= 2; part++) {
                if (level.isEmptyBlock(pos.above(part))) {
                    level.setBlock(pos.above(part), ModBlocks.CORN_STALK.get().defaultBlockState()
                            .setValue(CornStalkBlock.PART, part), 3);
                }
            }
        }
    }
    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!newState.is(this) && !level.isClientSide) {
            for (int part = 1; part <= 2; part++) {
                BlockPos upper = pos.above(part);
                BlockState upperState = level.getBlockState(upper);
                if (upperState.is(ModBlocks.CORN_STALK.get()) && upperState.getValue(CornStalkBlock.PART) == part) {
                    level.setBlock(upper, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
        super.onRemove(state, level, pos, newState, moving);
    }
    public static VoxelShape shapeForPart(BlockState root, int part) {
        double height = Math.min(16, HEIGHTS[root.getValue(AGE)] - 16 * part);
        if (height <= 0) return Shapes.empty();
        return root.getValue(AGE) == 0 ? box(6, 0, 6, 10, height, 10) : box(2, 0, 2, 14, height, 14);
    }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeForPart(state, 0);
    }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CornCropBlockEntity(pos, state);
    }
    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                           InteractionHand hand, BlockHitResult hit) {
        if (!isMaxAge(state)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            // Change state before spawning drops; a second interaction cannot harvest twice.
            level.setBlock(pos, getStateForAge(REGROW_AGE), 3);
            popResource(level, pos, new ItemStack(Moditems.CORN.get(), 1 + level.random.nextInt(3)));
            level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
