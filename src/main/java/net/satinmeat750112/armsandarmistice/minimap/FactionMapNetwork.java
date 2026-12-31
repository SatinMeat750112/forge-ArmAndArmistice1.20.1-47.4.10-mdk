package net.satinmeat750112.armsandarmistice.minimap;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraft.server.level.ServerPlayer;
import net.satinmeat750112.armsandarmistice.admin.FactionData;
/** Public map labels only; never sends faction whitelists or admin controls. */
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class FactionMapNetwork {
    public record City(String faction,String name,int x,int z,String kind){}
    private record Snapshot(ResourceLocation dimension,List<City> cities){}
    private record Page(ResourceLocation dimension,int index,int total,List<City> cities){}
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("arms_and_armistice","faction_map"),()->"3","3"::equals,"3"::equals);
    private record Cached(int tick,Snapshot snapshot){}
    private static final Map<ResourceLocation,Cached> shared=new HashMap<>();
    private static final Map<UUID,Snapshot> sent=new HashMap<>();
    static List<City> cities=List.of();static ResourceLocation dimension;
    private static final List<City> pending=new ArrayList<>();private static int nextPage,expectedPages;private static ResourceLocation pendingDimension;
    static void clearClient(){cities=List.of();dimension=null;pending.clear();nextPage=0;expectedPages=0;}
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||p.tickCount%100!=0)return;sync(p);}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p){sent.remove(p.getUUID());sync(p);}}
    @SubscribeEvent public static void changed(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)sync(p);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){sent.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stopped(net.minecraftforge.event.server.ServerStoppedEvent e){sent.clear();shared.clear();}
    private static void sync(ServerPlayer p){
        var dim=p.level().dimension().location();var cached=shared.get(dim);if(cached!=null&&p.server.getTickCount()-cached.tick<100){deliver(p,cached.snapshot);return;}var data=FactionData.get(p.server);List<City> list=new ArrayList<>();
        for(var team:p.server.getScoreboard().getPlayerTeams()){
            var entries=data.metadata(team.getName()).getCompound("Cities");
            for(String id:entries.getAllKeys()){var c=entries.getCompound(id);if(dim.toString().equals(c.getString("Dimension")))list.add(new City(shorten(team.getDisplayName().getString()),shorten(c.getString("Name")),c.getInt("X"),c.getInt("Z"),c.getString("Kind")));}
        }
        var territories=net.satinmeat750112.armsandarmistice.claims.Territories.get(p.server);
        for(var claim:territories.all())if(claim.dimension.equals(dim.toString())&&(claim.kind==net.satinmeat750112.armsandarmistice.claims.Territories.Kind.COUNTRY||territories.all().stream().noneMatch(parent->!parent.id.equals(claim.id)&&parent.faction.equals(claim.faction)&&parent.kind.ordinal()<claim.kind.ordinal()&&parent.contains(claim)))){var team=p.server.getScoreboard().getPlayerTeam(claim.faction);if(team!=null){var center=claim.mapCenter();list.add(new City(shorten(team.getDisplayName().getString()),shorten(team.getDisplayName().getString()),center.getX(),center.getZ(),"TERRITORY"));}}
        list.sort(Comparator.comparing(City::faction).thenComparing(City::name).thenComparingInt(City::x).thenComparingInt(City::z));
        var snapshot=new Snapshot(dim,List.copyOf(list));shared.put(dim,new Cached(p.server.getTickCount(),snapshot));deliver(p,snapshot);
    }
    private static void deliver(ServerPlayer p,Snapshot snapshot){if(snapshot.equals(sent.get(p.getUUID())))return;sent.put(p.getUUID(),snapshot);var dim=snapshot.dimension;var list=snapshot.cities;
        int total=Math.max(1,(list.size()+127)/128);for(int i=0;i<total;i++)CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Page(dim,i,total,List.copyOf(list.subList(i*128,Math.min(list.size(),(i+1)*128)))));
    }
    private static String shorten(String text){return text.substring(0,Math.min(text.length(),128));}
    public static final class Setup {
        @SubscribeEvent public static void setup(FMLCommonSetupEvent e){e.enqueueWork(()->CHANNEL.messageBuilder(Page.class,0,NetworkDirection.PLAY_TO_CLIENT)
            .encoder((p,b)->{b.writeResourceLocation(p.dimension);b.writeVarInt(p.index);b.writeVarInt(p.total);b.writeVarInt(p.cities.size());for(var c:p.cities){b.writeUtf(c.faction,128);b.writeUtf(c.name,128);b.writeInt(c.x);b.writeInt(c.z);b.writeUtf(c.kind,16);}})
            .decoder(b->{var d=b.readResourceLocation();int i=b.readVarInt(),total=b.readVarInt(),count=b.readVarInt();if(total<1||total>512||i<0||i>=total||count<0||count>128)throw new IllegalArgumentException("Invalid city map page");List<City> rows=new ArrayList<>();for(int n=0;n<count;n++)rows.add(new City(b.readUtf(128),b.readUtf(128),b.readInt(),b.readInt(),b.readUtf(16)));return new Page(d,i,total,List.copyOf(rows));})
            .consumerMainThread((p,c)->{if(p.index==0){pending.clear();nextPage=0;expectedPages=p.total;pendingDimension=p.dimension;}if(p.index==nextPage&&p.total==expectedPages&&p.dimension.equals(pendingDimension)){pending.addAll(p.cities);nextPage++;if(nextPage==expectedPages){cities=List.copyOf(pending);dimension=p.dimension;pending.clear();}}c.get().setPacketHandled(true);}).add());}
    }
}
