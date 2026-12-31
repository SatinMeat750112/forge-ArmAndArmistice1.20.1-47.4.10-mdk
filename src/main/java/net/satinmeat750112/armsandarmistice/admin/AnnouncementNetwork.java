package net.satinmeat750112.armsandarmistice.admin;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod.EventBusSubscriber(modid="arms_and_armistice",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class AnnouncementNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("arms_and_armistice","announcements"),()->"1","1"::equals,"1"::equals);
    private record Request(String action,String id,Announcements.Kind kind,Announcements.Trigger trigger,String message,int seconds) {}
    private record Snapshot(List<Announcements.Rule> rules) {}
    public static List<Announcements.Rule> rules=List.of();
    public static void refresh(){send("refresh","",Announcements.Kind.SYSTEM,Announcements.Trigger.ONE_TIME,"",60);}
    public static void send(String action,String id,Announcements.Kind kind,Announcements.Trigger trigger,String message,int seconds){CHANNEL.sendToServer(new Request(action,id,kind,trigger,message,seconds));}
    @SubscribeEvent public static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(()-> {
            CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER)
                .encoder((p,b)->{b.writeUtf(p.action,16);b.writeUtf(p.id,40);b.writeEnum(p.kind);b.writeEnum(p.trigger);b.writeUtf(p.message,1024);b.writeVarInt(p.seconds);})
                .decoder(b->new Request(b.readUtf(16),b.readUtf(40),b.readEnum(Announcements.Kind.class),b.readEnum(Announcements.Trigger.class),b.readUtf(1024),b.readVarInt()))
                .consumerMainThread((p,ctx)-> {
                    var player=ctx.get().getSender();if(player!=null && player.hasPermissions(2)) {
                        var data=Announcements.get(player.server);
                        if(p.action.equals("remove")) {try{data.remove(UUID.fromString(p.id));}catch(IllegalArgumentException ignored){}}
                        if(p.action.equals("save") && !p.message.isBlank() && p.seconds>=5 && p.seconds<=86400) {
                            if(p.trigger==Announcements.Trigger.ONE_TIME)Announcements.deliver(player.server,p.kind,p.message.strip());
                            else if(!data.add(new Announcements.Rule(UUID.randomUUID(),p.kind,p.trigger,p.message.strip(),p.seconds)))
                                player.sendSystemMessage(Component.literal("Announcement limit reached (128). Remove an entry first."));
                        }
                        CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new Snapshot(data.rules()));
                    }ctx.get().setPacketHandled(true);
                }).add();
            CHANNEL.messageBuilder(Snapshot.class,1,NetworkDirection.PLAY_TO_CLIENT)
                .encoder((p,b)->{b.writeVarInt(p.rules.size());for(var r:p.rules){b.writeUUID(r.id());b.writeEnum(r.kind());b.writeEnum(r.trigger());b.writeUtf(r.message(),1024);b.writeVarInt(r.seconds());}})
                .decoder(b->{int n=b.readVarInt();if(n<0||n>128)throw new IllegalArgumentException("Invalid rule count");List<Announcements.Rule> rules=new ArrayList<>();for(int i=0;i<n;i++)rules.add(new Announcements.Rule(b.readUUID(),b.readEnum(Announcements.Kind.class),b.readEnum(Announcements.Trigger.class),b.readUtf(1024),b.readVarInt()));return new Snapshot(rules);})
                .consumerMainThread((p,ctx)->{rules=List.copyOf(p.rules);DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->AnnouncementScreen::refreshOpen);ctx.get().setPacketHandled(true);}).add();
        });
    }
}
