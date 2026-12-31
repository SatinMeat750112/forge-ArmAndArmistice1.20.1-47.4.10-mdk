package net.satinmeat750112.armsandarmistice.Blocks.asphalt;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.ToolAction;

public final class AsphaltStairBlock extends StairBlock {
    private final AsphaltBlocks.Variant variant;
    public AsphaltStairBlock(AsphaltBlocks.Variant variant, java.util.function.Supplier<BlockState> base, Properties properties) {
        super(base, properties); this.variant = variant;
    }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (state.getBlock() != old.getBlock()) AsphaltAging.schedule(state, level, pos, variant);
    }
    @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        AsphaltAging.advance(state, level, pos, variant);
    }
    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return AsphaltAging.wax(state, level, pos, player, hand, variant);
    }
    @Override public BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction action, boolean simulate) {
        return AsphaltAging.tool(state, context, action, variant);
    }
}
