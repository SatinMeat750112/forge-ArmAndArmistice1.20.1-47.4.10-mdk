package net.satinmeat750112.armsandarmistice.Blocks.asphalt;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

public final class AsphaltAging {
    public static final int STAGE_TICKS = 48_000; // Two Minecraft days at normal tick speed.
    private AsphaltAging() {}
    public static void schedule(BlockState state, Level level, BlockPos pos, AsphaltBlocks.Variant variant) {
        if (!level.isClientSide && !variant.waxed() && variant.stage() < 3)
            level.scheduleTick(pos, state.getBlock(), STAGE_TICKS);
    }
    public static void advance(BlockState state, ServerLevel level, BlockPos pos, AsphaltBlocks.Variant variant) {
        if (!variant.waxed() && variant.stage() < 3) {
            var next = new AsphaltBlocks.Variant(variant.shape(), variant.marking(), variant.stage() + 1, false);
            level.setBlockAndUpdate(pos, AsphaltBlocks.get(next).withPropertiesOf(state));
        }
    }
    public static InteractionResult wax(BlockState state, Level level, BlockPos pos, Player player,
                                        InteractionHand hand, AsphaltBlocks.Variant variant) {
        if (variant.waxed() || !player.getItemInHand(hand).is(Items.HONEYCOMB)) return InteractionResult.PASS;
        if (!player.mayBuild() || !level.mayInteract(player, pos)) return InteractionResult.FAIL;
        if (!level.isClientSide) {
            var next = new AsphaltBlocks.Variant(variant.shape(), variant.marking(), variant.stage(), true);
            level.setBlockAndUpdate(pos, AsphaltBlocks.get(next).withPropertiesOf(state));
            level.levelEvent(player, 3003, pos, 0);
            if (!player.getAbilities().instabuild) player.getItemInHand(hand).shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Nullable public static BlockState tool(BlockState state, UseOnContext context, ToolAction action, AsphaltBlocks.Variant variant) {
        if (!context.getItemInHand().canPerformAction(action)) return null;
        if (variant.waxed() && action == ToolActions.AXE_WAX_OFF)
            return AsphaltBlocks.get(new AsphaltBlocks.Variant(variant.shape(), variant.marking(), variant.stage(), false)).withPropertiesOf(state);
        if (!variant.waxed() && variant.stage() > 0 && action == ToolActions.AXE_SCRAPE)
            return AsphaltBlocks.get(new AsphaltBlocks.Variant(variant.shape(), variant.marking(), variant.stage() - 1, false)).withPropertiesOf(state);
        return null;
    }
}
