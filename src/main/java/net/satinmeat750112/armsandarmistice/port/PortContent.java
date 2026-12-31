package net.satinmeat750112.armsandarmistice.port;

import net.minecraft.core.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.registries.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.level.BlockEvent;
import net.satinmeat750112.armsandarmistice.claims.Territories;

@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class PortContent {
    public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,"arms_and_armistice");
    public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,"arms_and_armistice");
    public static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES,"arms_and_armistice");
    public static final RegistryObject<Block> PORT=BLOCKS.register("ship_port",PortBlock::new);
    public static final RegistryObject<Item> ITEM=ITEMS.register("ship_port",()->new BlockItem(PORT.get(),new Item.Properties()));
    public static final RegistryObject<BlockEntityType<PortBlockEntity>> ENTITY=ENTITIES.register("ship_port",()->BlockEntityType.Builder.of(PortBlockEntity::new,PORT.get()).build(null));
    public static void register(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);}
    @SubscribeEvent public static void breaking(BlockEvent.BreakEvent event) {
        if(event.getLevel().getBlockEntity(event.getPos()) instanceof PortBlockEntity port&&!port.permitted(event.getPlayer()))event.setCanceled(true);
    }
    public static final class PortBlock extends BaseEntityBlock {
        public PortBlock(){super(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(5,1200));}
        @Override public RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
        @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new PortBlockEntity(pos,state);}
        @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack) {
            if(!level.isClientSide&&placer instanceof Player player&&level.getBlockEntity(pos) instanceof PortBlockEntity port&&port.owner==null){port.owner=player.getUUID();port.faction=ShipOwnership.faction(player);port.setChanged();}
        }
        @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit) {
            if(player instanceof ServerPlayer server&&level.getBlockEntity(pos) instanceof PortBlockEntity port) {
                if(port.permitted(server)&&Territories.storage(level,pos,server))PortNetwork.open(server,port);
                else server.sendSystemMessage(net.minecraft.network.chat.Component.literal("This port belongs to another player or faction."));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        @Override public java.util.List<ItemStack> getDrops(BlockState state,net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
            ItemStack stack=new ItemStack(ITEM.get());
            if(builder.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY) instanceof PortBlockEntity port)
                BlockItem.setBlockEntityData(stack,ENTITY.get(),port.saveWithoutMetadata());
            return java.util.List.of(stack);
        }
    }
}
