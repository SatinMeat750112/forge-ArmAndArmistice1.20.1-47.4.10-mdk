package net.satinmeat750112.armsandarmistice.claims;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
public final class BorderBlock extends Block {
    public BorderBlock(){super(BlockBehaviour.Properties.of().strength(0.3F,3600000).noCollission().noOcclusion().noLootTable().replaceable().air().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY));}
    @Override public RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
    @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return Shapes.empty();}
}
