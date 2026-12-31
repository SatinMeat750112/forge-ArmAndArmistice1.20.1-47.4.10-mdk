package net.satinmeat750112.armsandarmistice.port;

import java.util.*;
import net.minecraft.world.item.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.satinmeat750112.armsandarmistice.ship.*;
import net.satinmeat750112.armsandarmistice.claims.Territories;

public final class PortMaterials {
    private PortMaterials() {}
    public static Map<Item,Integer> required(List<BuiltShipEntity.Part> parts) {
        Map<Item,Integer> need=new LinkedHashMap<>();
        for(var part:parts) {
            var state=part.state();
            if(state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)&&state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.UPPER)continue;
            if(state.hasProperty(BlockStateProperties.BED_PART)&&state.getValue(BlockStateProperties.BED_PART)==BedPart.HEAD)continue;
            Item item=state.getBlock().asItem();if(item==Items.AIR)throw new IllegalArgumentException("No obtainable item for "+state.getBlock().getName().getString());
            need.merge(item,1,Integer::sum);
            for(var material:ShipSkinEntity.read(part.data()).values())need.merge(material.getBlock().asItem(),1,Integer::sum);
        }
        return need;
    }
    private record Take(IItemHandler inventory,int slot,ItemStack stack) {}
    public static final class Reservation implements AutoCloseable {
        private final List<Take> taken=new ArrayList<>();private final ServerPlayer player;private boolean committed;
        private Reservation(ServerPlayer player){this.player=player;}
        public void commit(){committed=true;}
        @Override public void close(){if(committed)return;for(int i=taken.size()-1;i>=0;i--){var t=taken.get(i);ItemStack rest=t.inventory.insertItem(t.slot,t.stack.copy(),false);for(int slot=0;slot<t.inventory.getSlots()&&!rest.isEmpty();slot++)rest=t.inventory.insertItem(slot,rest,false);if(!rest.isEmpty())player.drop(rest,false);}committed=true;}
    }
    public static Reservation reserve(ServerPlayer player,PortBlockEntity port,List<BuiltShipEntity.Part> parts) {
        if(player.isCreative())return new Reservation(player);
        Map<Item,Integer> need=new LinkedHashMap<>(required(parts));List<Take> plan=new ArrayList<>();
        var level=player.serverLevel();BlockPos origin=port.getBlockPos();int radius=PortBlockEntity.RESOURCE_RADIUS;
        Set<IItemHandler> seen=Collections.newSetFromMap(new IdentityHashMap<>());
        // Inspect only existing block entities in loaded chunks, never the 65^3 block volume.
        for(int x=(origin.getX()-radius)>>4;x<=(origin.getX()+radius)>>4;x++)for(int z=(origin.getZ()-radius)>>4;z<=(origin.getZ()+radius)>>4;z++) {
            var chunk=level.getChunkSource().getChunkNow(x,z);if(chunk==null)continue;
            for(var be:chunk.getBlockEntities().values()) {
                var pos=be.getBlockPos();if(pos.distSqr(origin)>radius*radius||!Territories.storage(level,pos,player))continue;
                var inventory=be.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);if(inventory==null||!seen.add(inventory))continue;
                for(int slot=0;slot<Math.min(4096,inventory.getSlots());slot++) {
                    ItemStack stack=inventory.getStackInSlot(slot);int count=need.getOrDefault(stack.getItem(),0);
                    // Never consume filled crates/shulkers or customized items as raw building material.
                    if(count<=0||stack.hasTag())continue;
                    ItemStack available=inventory.extractItem(slot,Math.min(count,stack.getCount()),true);
                    if(available.isEmpty()||available.hasTag()||available.getItem()!=stack.getItem())continue;
                    plan.add(new Take(inventory,slot,available.copy()));need.put(stack.getItem(),count-available.getCount());
                }
            }
        }
        String missing=need.entrySet().stream().filter(e->e.getValue()>0).limit(6).map(e->e.getKey().getDescription().getString()+" ×"+e.getValue()).collect(java.util.stream.Collectors.joining(", "));
        if(!missing.isEmpty())throw new IllegalArgumentException("Missing materials in accessible containers within 32 blocks: "+missing);
        Reservation reservation=new Reservation(player);
        try {for(var t:plan){var actual=t.inventory.extractItem(t.slot,t.stack.getCount(),false);if(!actual.isEmpty())reservation.taken.add(new Take(t.inventory,t.slot,actual.copy()));if(actual.getCount()!=t.stack.getCount()||!ItemStack.isSameItemSameTags(actual,t.stack))throw new IllegalArgumentException("A resource container changed. Nothing was built; try again.");}return reservation;}
        catch(RuntimeException e){reservation.close();throw e;}
    }
}

