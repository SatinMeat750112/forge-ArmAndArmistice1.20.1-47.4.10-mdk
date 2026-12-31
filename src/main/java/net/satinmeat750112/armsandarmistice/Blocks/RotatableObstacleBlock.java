package net.satinmeat750112.armsandarmistice.Blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.util.Mth;
import net.satinmeat750112.armsandarmistice.effect.ModEffects;

public class RotatableObstacleBlock extends Block {
    public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
    public static final BooleanProperty HALF_STEP = BooleanProperty.create("half_step");
    public static final BooleanProperty CROSS = BooleanProperty.create("cross");
    private static final String NEXT_HIDDEN = "ArmisticeNextWireCrossHidden";
    private static final VoxelShape SUPPORTED_COLLISION = Block.box(1, 0, 1, 15, 24, 15);
    private static final VoxelShape WIRE_SHAPE = Block.box(0, 0, 0, 16, 24, 16);
    private static final VoxelShape HEDGEHOG_SHAPE = Shapes.or(
            Block.box(1, 0, 5, 15, 24, 11), Block.box(5, 0, 1, 11, 24, 15));
    private final boolean wire;
    public RotatableObstacleBlock(Properties properties, boolean wire) {
        super(properties);
        this.wire = wire;
        registerDefaultState(stateDefinition.any().setValue(ROTATION, 0).setValue(HALF_STEP, false));
    }
    protected boolean alternatingCross() { return false; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ROTATION, HALF_STEP);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        // Keep the original rotation property so existing placements retain their direction.
        int step = Mth.floor((180.0F + context.getRotation()) * 32.0F / 360.0F + 0.5F) & 31;
        BlockState state = withStep(defaultBlockState(), step);
        if (alternatingCross()) {
            Player player = context.getPlayer();
            state = state.setValue(CROSS, player == null || !player.getPersistentData().getBoolean(NEXT_HIDDEN));
        }
        return state;
    }
    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        // Only successful placements advance the sequence; the saved block state retains the choice.
        if (!level.isClientSide && alternatingCross() && placer instanceof Player player)
            player.getPersistentData().putBoolean(NEXT_HIDDEN, state.getValue(CROSS));
    }
    private static int step(BlockState state) {
        return state.getValue(ROTATION) * 2 + (state.getValue(HALF_STEP) ? 1 : 0);
    }
    private static BlockState withStep(BlockState state, int step) {
        return state.setValue(ROTATION, (step & 31) / 2).setValue(HALF_STEP, (step & 1) != 0);
    }
    @Override public BlockState rotate(BlockState state, Rotation rotation) {
        return withStep(state, rotation.rotate(step(state), 32));
    }
    @Override public BlockState mirror(BlockState state, Mirror mirror) {
        return withStep(state, mirror.mirror(step(state), 32));
    }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return wire ? WIRE_SHAPE : HEDGEHOG_SHAPE;
    }
    @Override public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return wire ? (alternatingCross() ? SUPPORTED_COLLISION : Shapes.empty()) : HEDGEHOG_SHAPE;
    }
    @Override public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }
    @Override public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        entityInside(state, level, pos, entity);
        super.stepOn(level, pos, state, entity);
    }
    @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!wire || !(entity instanceof Player player) || player.isCreative() || player.isSpectator()) return;
        player.makeStuckInBlock(state, new Vec3(0.35D, 0.8D, 0.35D));
        if (!level.isClientSide) {
            // Vanilla hurt cooldown prevents overlapping wire blocks multiplying contact damage.
            player.hurt(level.damageSources().cactus(), 1.0F);
            var bleeding = player.getEffect(ModEffects.BLEEDING.get());
            if (bleeding == null || !bleeding.isInfiniteDuration())
                player.addEffect(new MobEffectInstance(ModEffects.BLEEDING.get(), -1, 0, false, false, true));
        }
    }
    public static final class SupportedWire extends RotatableObstacleBlock {
        public SupportedWire(Properties properties) {
            super(properties, true);
            registerDefaultState(defaultBlockState().setValue(CROSS, true));
        }
        @Override protected boolean alternatingCross() { return true; }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder); builder.add(CROSS);
        }
    }
}
