package net.satinmeat750112.armsandarmistice.minimap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

/** Uses vanilla scale-3 map sampling, exploration colors, and map update packets. */
@Mod.EventBusSubscriber(modid="arms_and_armistice",bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class MiniMapServer {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("arms_and_armistice","minimap"),()->"1","1"::equals,"1"::equals);
    private static final java.util.Set<net.minecraft.server.MinecraftServer> PENDING=java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private static final java.util.Map<net.minecraft.server.MinecraftServer,Long> NEXT_REVEAL=new java.util.WeakHashMap<>();
    private static final java.util.Map<ServerPlayer,net.minecraft.world.phys.Vec3> LAST_POSITION=new java.util.WeakHashMap<>();
    private static final java.util.Map<ServerPlayer,MapId> SENT_MAP=new java.util.WeakHashMap<>();
    private static final java.util.List<Integer> REVEAL_ORDER=java.util.stream.IntStream.range(0,4096).boxed()
        .sorted(java.util.Comparator.comparingDouble(i->Math.hypot(i%64-31.5,i/64-31.5))).toList();
    private static final java.util.Map<net.minecraft.world.level.saveddata.maps.MapItemSavedData,Integer> REVEAL=new java.util.WeakHashMap<>();
    private static void reveal(ServerPlayer player,net.minecraft.world.level.saveddata.maps.MapItemSavedData data,boolean moving){
        var level=player.serverLevel();var server=player.getServer();
        long tick=server.getTickCount();
        if(PENDING.contains(server)||tick<NEXT_REVEAL.getOrDefault(server,0L))return;
        int cursor=REVEAL.getOrDefault(data,0);
        while(cursor<4096){int n=REVEAL_ORDER.get(cursor);
            boolean complete=true;
            for(int dz=0;dz<2;dz++)for(int dx=0;dx<2;dx++)if(data.colors[n%64*2+dx+(n/64*2+dz)*128]==0)complete=false;
            if(!complete)break;cursor++;
        }
        REVEAL.put(data,cursor);if(cursor==4096)return;
        int index=REVEAL_ORDER.get(cursor),next=cursor+1;
        int baseX=data.centerX-512+(index%64)*16,baseZ=data.centerZ-512+(index/64)*16;
        var loaded=level.getChunkSource().getChunkNow(baseX>>4,baseZ>>4);
        // Generating map-only terrain is background work; prioritize active exploration and gameplay.
        if(loaded==null&&(moving||server.getAverageTickTime()>35F))return;
        NEXT_REVEAL.put(server,tick+(loaded==null?20:5));
        PENDING.add(server);
        // Request from the worker so ServerChunkCache does not managed-block the tick thread.
        (loaded!=null?java.util.concurrent.CompletableFuture.completedFuture(com.mojang.datafixers.util.Either.<net.minecraft.world.level.chunk.ChunkAccess,net.minecraft.server.level.ChunkHolder.ChunkLoadingFailure>left(loaded)):
            java.util.concurrent.CompletableFuture.supplyAsync(()->level.getChunkSource().getChunkFuture(baseX>>4,baseZ>>4,net.minecraft.world.level.chunk.ChunkStatus.FULL,true)).thenCompose(future->future))
            .whenCompleteAsync((result,error)->{
                PENDING.remove(server);
                if(error!=null){com.mojang.logging.LogUtils.getLogger().warn("Operator terrain reveal failed",error);return;}
                var chunk=result.left().orElse(null);if(chunk==null || player.isRemoved() || player.serverLevel()!=level || !player.hasPermissions(2))return;
                var pos=new net.minecraft.core.BlockPos.MutableBlockPos();
                for(int dz=0;dz<2;dz++)for(int dx=0;dx<2;dx++){
                    int wx=baseX+dx*8+4,wz=baseZ+dz*8+4;
                    int h=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,wx&15,wz&15);
                    pos.set(wx,h,wz);var state=chunk.getBlockState(pos);
                    while(h>level.getMinBuildHeight() && state.getMapColor(level,pos)==net.minecraft.world.level.material.MapColor.NONE){pos.setY(--h);state=chunk.getBlockState(pos);}
                    data.updateColor((index%64)*2+dx,(index/64)*2+dz,state.getMapColor(level,pos).getPackedId(net.minecraft.world.level.material.MapColor.Brightness.NORMAL));
                }
                REVEAL.put(data,next);
            },server);
    }
    private static final ThreadLocal<Boolean> LOADED_ONLY=ThreadLocal.withInitial(()->false);
    private static final java.util.Map<net.minecraft.world.level.Level,java.lang.ref.WeakReference<net.minecraft.world.level.chunk.LevelChunk>> EMPTY=new java.util.WeakHashMap<>();
    public static net.minecraft.world.level.chunk.LevelChunk samplingChunk(net.minecraft.world.level.Level level,int x,int z){
        if(!LOADED_ONLY.get()||!(level instanceof net.minecraft.server.level.ServerLevel serverLevel))return level.getChunk(x,z);
        var chunk=serverLevel.getChunkSource().getChunkNow(x,z);if(chunk!=null)return chunk;
        var ref=EMPTY.get(level);var empty=ref==null?null:ref.get();
        if(empty==null){empty=new net.minecraft.world.level.chunk.EmptyLevelChunk(level,new net.minecraft.world.level.ChunkPos(0,0),level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME).getHolderOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS));EMPTY.put(level,new java.lang.ref.WeakReference<>(empty));}
        return empty;
    }
    public static void sampleLoaded(Runnable sample){boolean previous=LOADED_ONLY.get();LOADED_ONLY.set(true);try{sample.run();}finally{if(previous)LOADED_ONLY.set(true);else LOADED_ONLY.remove();}}
    private record MapId(int id,ResourceLocation dimension,int centerX,int centerZ) {}
    public static int clientMapId=-1;
    public static int clientCenterX,clientCenterZ;
    public static ResourceLocation clientDimension;
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || Math.floorMod(player.tickCount+player.getId(),10)!=0)return;
        var level=player.serverLevel();
        int tileX=(int)Math.floor((player.getX()+64)/1024),tileZ=(int)Math.floor((player.getZ()+64)/1024);
        String key=level.dimension().location()+"/"+tileX+"/"+tileZ;
        CompoundTag persistent=player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag maps=persistent.getCompound("AA_MiniMaps");
        int id=maps.contains(key)?maps.getInt(key):-1;
        var data=id<0?null:level.getMapData(MapItem.makeKey(id));
        if(data==null || data.scale!=3 || data.dimension!=level.dimension()) {
            ItemStack stack=MapItem.create(level,(int)Math.floor(player.getX()),(int)Math.floor(player.getZ()),(byte)3,false,false);
            id=MapItem.getMapId(stack);data=MapItem.getSavedData(stack,level);
            maps.putInt(key,id);persistent.put("AA_MiniMaps",maps);player.getPersistentData().put(Player.PERSISTED_NBT_TAG,persistent);
        }
        if(data==null)return;
        var sampledData=data;sampleLoaded(()->((MapItem)Items.FILLED_MAP).update(level,player,sampledData));
        var oldPosition=LAST_POSITION.put(player,player.position());boolean moving=oldPosition==null||oldPosition.distanceToSqr(player.position())>.25;
        if(player.hasPermissions(2))reveal(player,data,moving);
        var packet=data.getUpdatePacket(id,player);if(packet!=null)player.connection.send(packet);
        var map=new MapId(id,level.dimension().location(),data.centerX,data.centerZ);
        if(!map.equals(SENT_MAP.get(player))){SENT_MAP.put(player,map);CHANNEL.send(PacketDistributor.PLAYER.with(()->player),map);}
    }
    public static final class Setup {
        @SubscribeEvent public static void setup(FMLCommonSetupEvent event) {
            event.enqueueWork(()->{
                CHANNEL.messageBuilder(MapId.class,0,NetworkDirection.PLAY_TO_CLIENT)
                    .encoder((p,b)->{b.writeVarInt(p.id);b.writeResourceLocation(p.dimension);b.writeInt(p.centerX);b.writeInt(p.centerZ);})
                    .decoder(b->new MapId(b.readVarInt(),b.readResourceLocation(),b.readInt(),b.readInt()))
                    .consumerMainThread((p,ctx)->{clientMapId=p.id;clientDimension=p.dimension;clientCenterX=p.centerX;clientCenterZ=p.centerZ;ctx.get().setPacketHandled(true);}).add();
            });
        }
    }
}
