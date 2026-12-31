package net.satinmeat750112.armsandarmistice.claims;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Retire old physical blocks when their chunk loads. Saved rings remain authoritative. */
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class LegacyBorderCleanup {
    private record Pending(ServerLevel level,net.minecraft.world.level.ChunkPos location){}
    private static final java.util.Queue<Pending> pending=new java.util.concurrent.ConcurrentLinkedQueue<>();
    @SubscribeEvent public static void load(ChunkEvent.Load event) {
        if(!(event.getLevel() instanceof ServerLevel level))return;
        pending.add(new Pending(level,event.getChunk().getPos()));
    }
    @SubscribeEvent public static void tick(net.minecraftforge.event.TickEvent.ServerTickEvent event){
        if(event.phase!=net.minecraftforge.event.TickEvent.Phase.END)return;
        for(int budget=0;budget<4;budget++){var next=pending.poll();if(next==null)break;clean(next.level,next.location);}
    }
    @SubscribeEvent public static void stop(net.minecraftforge.event.server.ServerStoppedEvent event){pending.clear();}
    private static void clean(ServerLevel level,net.minecraft.world.level.ChunkPos location){
            var chunk=level.getChunkSource().getChunkNow(location.x,location.z);
            if(chunk==null)return;
            var positions=new java.util.ArrayList<BlockPos>();
            var sections=chunk.getSections();
            for(int index=0;index<sections.length;index++){
                var section=sections[index];
                if(!section.maybeHas(state->state.getBlock() instanceof BorderBlock))continue;
                int baseY=level.getMinBuildHeight()+index*16;
                for(int y=0;y<16;y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++)
                    if(section.getBlockState(x,y,z).getBlock() instanceof BorderBlock)
                        positions.add(new BlockPos(location.getMinBlockX()+x,baseY+y,location.getMinBlockZ()+z));
            }
            Territories.INTERNAL.set(true);
            try{for(var pos:positions)if(level.getBlockState(pos).getBlock() instanceof BorderBlock)level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);}
            finally{Territories.INTERNAL.remove();}
    }
}
