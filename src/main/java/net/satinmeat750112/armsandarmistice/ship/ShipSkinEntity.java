package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;import net.minecraft.core.*;import net.minecraft.nbt.*;import net.minecraft.world.*;import net.minecraft.world.level.*;import net.minecraft.world.level.block.*;import net.minecraft.world.level.block.entity.*;import net.minecraft.world.level.block.state.*;import net.minecraft.world.level.block.state.properties.*;import net.minecraft.world.entity.player.Player;import net.minecraft.world.item.*;import net.minecraft.world.phys.*;import net.minecraftforge.client.model.data.*;
public final class ShipSkinEntity extends BlockEntity {
 public static final ModelProperty<Map<String,BlockState>> MATERIALS=new ModelProperty<>();private final Map<String,BlockState> materials=new HashMap<>();
 public ShipSkinEntity(BlockPos p,BlockState s){super(ShipConstruction.SKIN.get(),p,s);}
 public static Map<String,BlockState> read(CompoundTag t){var map=new HashMap<String,BlockState>();if(t!=null){var n=t.getCompound("Materials");for(String k:n.getAllKeys()){var id=net.minecraft.resources.ResourceLocation.tryParse(n.getString(k));var b=id==null?null:net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(id);if(b!=null&&!b.defaultBlockState().isAir())map.put(k,b.defaultBlockState());}}return Map.copyOf(map);}
 @Override public void load(CompoundTag t){super.load(t);materials.clear();materials.putAll(read(t));requestModelDataUpdate();
  // The packet changes model data without changing the block state. Explicitly
  // rebuild the client section after the new material is available.
  if(level!=null&&level.isClientSide){var state=getBlockState();level.sendBlockUpdated(worldPosition,state,state,Block.UPDATE_ALL);}
}
 @Override protected void saveAdditional(CompoundTag t){super.saveAdditional(t);var n=new CompoundTag();materials.forEach((k,s)->n.putString(k,net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(s.getBlock()).toString()));t.put("Materials",n);}
 @Override public CompoundTag getUpdateTag(){return saveWithoutMetadata();}
 @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket(){return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);}
 @Override public AABB getRenderBoundingBox(){return new AABB(worldPosition).inflate(1).expandTowards(0,1,0);}
 @Override public ModelData getModelData(){return ModelData.builder().with(MATERIALS,Map.copyOf(materials)).build();}
 public static InteractionResult apply(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){var held=player.getItemInHand(hand);if(!(held.getItem() instanceof BlockItem item)||(state.getBlock() instanceof ArmorFrameBlock&&item.getBlock() instanceof ArmorFrameBlock))return InteractionResult.PASS;
  var access=ShipBlockAccess.current(level);if(access==null&&!net.satinmeat750112.armsandarmistice.claims.Territories.build(level,pos,player))return InteractionResult.FAIL;
  BlockPos bottom=state.getBlock() instanceof WallHatch&&state.getValue(DoubleBlockHalfProperty())==DoubleBlockHalf.UPPER?pos.below():pos;
  Vec3 local=hit.getLocation().subtract(bottom.getX(),bottom.getY(),bottom.getZ());String bone=state.getBlock() instanceof ArmorFrameBlock?"all":ShipBoneGeometry.pick(level.getBlockState(bottom),local);
  if(!level.isClientSide&&level.getBlockEntity(bottom) instanceof ShipSkinEntity skin){BlockState material=item.getBlock().defaultBlockState();if(skin.materials.get(bone)==material)return InteractionResult.CONSUME;skin.materials.put(bone,material);skin.setChanged();skin.requestModelDataUpdate();var actualState=level.getBlockState(bottom);level.sendBlockUpdated(bottom,actualState,actualState,Block.UPDATE_ALL);if(access!=null)access.set(bottom,level.getBlockState(bottom));if(!player.isCreative())held.shrink(1);player.displayClientMessage(net.minecraft.network.chat.Component.literal("Customized "+bone.replace('_',' ')),true);}
  return InteractionResult.sidedSuccess(level.isClientSide);
 }
 private static EnumProperty<DoubleBlockHalf> DoubleBlockHalfProperty(){return BlockStateProperties.DOUBLE_BLOCK_HALF;}
}
