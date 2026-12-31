package net.satinmeat750112.armsandarmistice.Blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satinmeat750112.armsandarmistice.item.Moditems;

/** Invisible interaction sections: one root owns growth, rendering, and drops. */
public class CornStalkBlock extends Block implements BonemealableBlock {
    public static final IntegerProperty PART = IntegerProperty.create("part", 1, 2);
    public CornStalkBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PART, 1));
    }
    private static BlockPos rootPos(BlockState state, BlockPos pos) { return pos.below(state.getValue(PART)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART);
    }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        BlockState root = level.getBlockState(rootPos(state, pos));
        return root.is(ModBlocks.CORN_CROP.get()) ? CornCropBlock.shapeForPart(root, state.getValue(PART)) : Shapes.empty();
    }
    @Override public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(rootPos(state, pos)).is(ModBlocks.CORN_CROP.get());
    }
    @Override public BlockState updateShape(BlockState state, Direction side, BlockState neighbor,
                                            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }
    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!newState.is(this) && !level.isClientSide) {
            BlockPos root = rootPos(state, pos);
            if (level.getBlockState(root).is(ModBlocks.CORN_CROP.get())) level.destroyBlock(root, true);
        }
        super.onRemove(state, level, pos, newState, moving);
    }
    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                           InteractionHand hand, BlockHitResult hit) {
        BlockPos root = rootPos(state, pos);
        BlockState rootState = level.getBlockState(root);
        return rootState.is(ModBlocks.CORN_CROP.get())
                ? ModBlocks.CORN_CROP.get().use(rootState, level, root, player, hand, hit) : InteractionResult.PASS;
    }
    @Override public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(Moditems.CORN_SEEDS.get());
    }
    @Override public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean client) {
        BlockPos root = rootPos(state, pos);
        BlockState rootState = level.getBlockState(root);
        return rootState.is(ModBlocks.CORN_CROP.get())
                && ModBlocks.CORN_CROP.get().isValidBonemealTarget(level, root, rootState, client);
    }
    @Override public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return isValidBonemealTarget(level, pos, state, level.isClientSide);
    }
    @Override public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        BlockPos root = rootPos(state, pos);
        BlockState rootState = level.getBlockState(root);
        if (rootState.is(ModBlocks.CORN_CROP.get())) ModBlocks.CORN_CROP.get().performBonemeal(level, random, root, rootState);
    }
}
