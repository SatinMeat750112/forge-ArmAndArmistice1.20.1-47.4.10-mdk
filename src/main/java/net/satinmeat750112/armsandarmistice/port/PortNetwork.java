package net.satinmeat750112.armsandarmistice.port;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.satinmeat750112.armsandarmistice.claims.Territories;

@Mod.EventBusSubscriber(modid="arms_and_armistice",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class PortNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("arms_and_armistice","ship_ports"),()->"1","1"::equals,"1"::equals);
    private static final Map<UUID,Long> REQUESTS=new HashMap<>();
    private record Request(String action,BlockPos pos,String id,boolean stored,int page,CompoundTag settings) {}
    public record View(boolean admin,BlockPos pos,boolean stored,int page,CompoundTag data) {}
    public static void send(String action,BlockPos pos,String id,boolean stored,int page,CompoundTag settings){CHANNEL.sendToServer(new Request(action,pos,id,stored,page,settings));}
    public static void open(ServerPlayer player,PortBlockEntity port){respond(player,port,false,false,0,"");}
    private static void respond(ServerPlayer player,PortBlockEntity port,boolean admin,boolean stored,int page,String message) {
        CompoundTag data;try{data=ShipSaves.catalogue(player,stored,page);}catch(Exception e){data=new CompoundTag();message="Cannot read ship-save folder: "+e.getMessage();}
        if(port!=null){data.put("Settings",port.saveWithoutMetadata());data.putLong("Cooldown",port.remaining());}
        data.putString("Message",message.length()>512?message.substring(0,512):message);
        CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new View(admin,port==null?BlockPos.ZERO:port.getBlockPos(),stored,page,data));
    }
    private static void handle(Request request,ServerPlayer player) {
        long now=player.server.overworld().getGameTime();Long previous=REQUESTS.put(player.getUUID(),now);if(!request.action.equals("autosave")&&previous!=null&&now-previous<5)return;
        if(REQUESTS.size()>1024)REQUESTS.clear();
        boolean admin=request.action.startsWith("admin");PortBlockEntity port=null;
        if(admin){if(!player.hasPermissions(2))return;}
        else {
            if(player.distanceToSqr(request.pos.getX()+.5,request.pos.getY()+.5,request.pos.getZ()+.5)>64||!player.serverLevel().hasChunkAt(request.pos))return;
            if(!(player.level().getBlockEntity(request.pos) instanceof PortBlockEntity found)||!found.permitted(player)||!Territories.storage(player.level(),request.pos,player))return;port=found;
        }
        String message="";int page=Math.max(0,Math.min(100000,request.page));
        try {
            switch(request.action) {
                case "admin_delete" -> {UUID id=UUID.fromString(request.id);java.nio.file.Files.deleteIfExists(ShipSaves.file(player.server,false,id));message="Saved design removed.";}
                case "autosave" -> {port.configure(request.settings);return;}
                case "configure" -> {port.configure(request.settings);message="Berth bounds saved.";}
                case "build" -> {PortOperations.launch(player,port,UUID.fromString(request.id),false);message="Ship constructed from nearby materials.";}
                case "launch" -> {PortOperations.launch(player,port,UUID.fromString(request.id),true);message="Stored ship launched.";}
                case "store" -> {PortOperations.store(player,port);message="Ship and cargo stored.";}
                case "refresh","admin_refresh" -> {}
                default -> throw new IllegalArgumentException("Unknown port action.");
            }
        } catch(Exception e){message=e.getMessage()==null?"Port operation failed.":e.getMessage();}
        if(request.action.equals("autosave")){player.sendSystemMessage(Component.literal("Port bounds not saved: "+message));return;}
        respond(player,port,admin,admin?false:request.stored,page,message);
    }
    @SubscribeEvent public static void setup(FMLCommonSetupEvent event) {event.enqueueWork(()->{
        CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER)
            .encoder((p,b)->{b.writeUtf(p.action,16);b.writeBlockPos(p.pos);b.writeUtf(p.id,40);b.writeBoolean(p.stored);b.writeVarInt(p.page);b.writeNbt(p.settings);})
            .decoder(b->new Request(b.readUtf(16),b.readBlockPos(),b.readUtf(40),b.readBoolean(),b.readVarInt(),Objects.requireNonNullElseGet(b.readNbt(),CompoundTag::new)))
            .consumerMainThread((p,c)->{var player=c.get().getSender();if(player!=null)handle(p,player);c.get().setPacketHandled(true);}).add();
        CHANNEL.messageBuilder(View.class,1,NetworkDirection.PLAY_TO_CLIENT)
            .encoder((p,b)->{b.writeBoolean(p.admin);b.writeBlockPos(p.pos);b.writeBoolean(p.stored);b.writeVarInt(p.page);b.writeNbt(p.data);})
            .decoder(b->new View(b.readBoolean(),b.readBlockPos(),b.readBoolean(),b.readVarInt(),Objects.requireNonNullElseGet(b.readNbt(),CompoundTag::new)))
            .consumerMainThread((p,c)->{DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->PortScreen.receive(p));c.get().setPacketHandled(true);}).add();
    });}
}
