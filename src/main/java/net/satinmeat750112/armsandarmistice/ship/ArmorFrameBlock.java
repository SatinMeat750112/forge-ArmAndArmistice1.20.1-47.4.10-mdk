package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.core.BlockPos;import net.minecraft.world.level.*;import net.minecraft.world.level.block.*;import net.minecraft.world.level.block.entity.*;import net.minecraft.world.level.block.state.*;import net.minecraft.world.*;import net.minecraft.world.entity.player.Player;import net.minecraft.world.phys.BlockHitResult;
public final class ArmorFrameBlock extends BaseEntityBlock {
 public final double armor,weight;public ArmorFrameBlock(double armor,double weight){super(Properties.copy(Blocks.IRON_BLOCK).noOcclusion().strength(3.5F,(float)(armor*.25)));this.armor=armor;this.weight=weight;}
 public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new ShipSkinEntity(p,s);}public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 public InteractionResult use(BlockState s,Level l,BlockPos p,Player u,InteractionHand h,BlockHitResult hit){return ShipSkinEntity.apply(s,l,p,u,h,hit);}
}
