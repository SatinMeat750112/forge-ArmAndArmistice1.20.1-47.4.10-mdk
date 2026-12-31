package net.satinmeat750112.armsandarmistice.admin;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class PublicFactionNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("arms_and_armistice","public_factions"),()->"2","2"::equals,"2"::equals);
    private record Request(String action,String id,String value,String extra,String view,int page){}
    private record Reply(CompoundTag data,boolean open){}
    public static CompoundTag state=new CompoundTag();
    public static void send(String action,String id,String value,String extra,String view,int page){CHANNEL.sendToServer(new Request(action,id,value,extra,view,page));}
    public static void setup(FMLCommonSetupEvent e){e.enqueueWork(()->{
        CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER).encoder((p,b)->{b.writeUtf(p.action,24);b.writeUtf(p.id,64);b.writeUtf(p.value,160);b.writeUtf(p.extra,160);b.writeUtf(p.view,16);b.writeVarInt(p.page);}).decoder(b->new Request(b.readUtf(24),b.readUtf(64),b.readUtf(160),b.readUtf(160),b.readUtf(16),b.readVarInt()))
            .consumerMainThread((p,c)->{var player=c.get().getSender();if(player!=null)CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new Reply(PublicFactions.handle(player,p.action,p.id,p.value,p.extra,p.view,p.page),false));c.get().setPacketHandled(true);}).add();
        CHANNEL.messageBuilder(Reply.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder((p,b)->{b.writeNbt(p.data);b.writeBoolean(p.open);}).decoder(b->new Reply(b.readNbt(),b.readBoolean()))
            .consumerMainThread((p,c)->{if(p.data!=null&&p.data.getBoolean("Picker")){DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->FactionPlayerSelectScreen.receive(p.data));}else if(p.data!=null&&p.data.getBoolean("OpenTransfer")){DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->TerritoryScreen.openTransfer(p.data));}else{state=p.data==null?new CompoundTag():p.data;DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->PublicFactionScreen.receive(p.open));}c.get().setPacketHandled(true);}).add();
    });}
    public static void openTransfer(net.minecraft.server.level.ServerPlayer player,String faction,String claim) {
        var tag=new CompoundTag();tag.putBoolean("OpenTransfer",true);tag.putString("Faction",faction);tag.putString("Claim",claim);
        CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new Reply(tag,false));
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){
        for(String command:new String[]{"factionmenu","Factionmenu"})e.getDispatcher().register(Commands.literal(command).executes(c->{var p=c.getSource().getPlayerOrException();CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Reply(PublicFactions.handle(p,"refresh","","","","trades",0),true));return 1;}));
        for(String command:new String[]{"accept","decline"})e.getDispatcher().register(Commands.literal(command).executes(c->respond(c.getSource().getPlayerOrException(),"",command.equals("accept"))).then(Commands.argument("request",StringArgumentType.word()).executes(c->respond(c.getSource().getPlayerOrException(),StringArgumentType.getString(c,"request"),command.equals("accept")))));
    }
    private static int respond(net.minecraft.server.level.ServerPlayer p,String id,boolean accept){if(accept&&id.isEmpty()&&net.satinmeat750112.armsandarmistice.war.WarEvents.recovery(p))return net.satinmeat750112.armsandarmistice.war.WarEvents.run(p,"accept","");try{PublicFactions.respond(p,id,accept);return 1;}catch(Exception e){p.sendSystemMessage(Component.literal(e.getMessage()));return 0;}}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p)PublicFactions.remind(p);}
}
