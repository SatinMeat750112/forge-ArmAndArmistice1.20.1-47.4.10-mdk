package net.satinmeat750112.armsandarmistice.admin;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="arms_and_armistice",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class UtilitiesNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("arms_and_armistice","utilities"),()->"1","1"::equals,"1"::equals);
    private record Season(String value) {}
    public static void syncSeason(net.minecraft.server.level.ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new Season(MobBlacklist.get(player.server).season()));
    }
    private record Action(String action,String value) {}
    public record State(boolean daylight,boolean weatherCycle,boolean mobSpawning,long time,String weather,int players,float mspt,String season,List<String> mobs) {}
    public static State state;
    public static void send(String action,String value) {CHANNEL.sendToServer(new Action(action,value));}
    @SubscribeEvent public static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(()-> {
            CHANNEL.messageBuilder(Action.class,0,NetworkDirection.PLAY_TO_SERVER)
                .encoder((p,b)->{b.writeUtf(p.action,32);b.writeUtf(p.value,256);})
                .decoder(b->new Action(b.readUtf(32),b.readUtf(256)))
                .consumerMainThread((p,ctx)-> {
                    var player=ctx.get().getSender();
                    if(player!=null && player.hasPermissions(2)) {
                        var server=player.server;var world=server.overworld();var rules=world.getGameRules();
                        switch(p.action) {
                            case "daylight" -> rules.getRule(GameRules.RULE_DAYLIGHT).set(Boolean.parseBoolean(p.value),server);
                            case "weather_cycle" -> rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(Boolean.parseBoolean(p.value),server);
                            case "mob_spawning" -> rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(Boolean.parseBoolean(p.value),server);
                            case "time" -> {
                                long time=switch(p.value) {case "day"->1000L;case "noon"->6000L;case "night"->13000L;case "midnight"->18000L;default->-1L;};
                                if(time>=0)for(var level:server.getAllLevels())level.setDayTime(Math.floorDiv(level.getDayTime(),24000L)*24000L+time);
                            }
                            case "weather" -> {
                                switch(p.value) {
                                    case "clear" -> world.setWeatherParameters(12000,0,false,false);
                                    case "rain" -> world.setWeatherParameters(0,12000,true,false);
                                    case "thunder" -> world.setWeatherParameters(0,12000,true,true);
                                }
                            }
                            case "season" -> {
                                MobBlacklist.get(server).season(p.value);
                                for(var viewer:server.getPlayerList().getPlayers())syncSeason(viewer);
                            }
                            case "mob_add", "mob_remove" -> {
                                var id=ResourceLocation.tryParse(p.value);
                                if(id!=null && ForgeRegistries.ENTITY_TYPES.containsKey(id) && MobBlacklist.selectable(ForgeRegistries.ENTITY_TYPES.getValue(id)))
                                    MobBlacklist.get(server).change(id.toString(),p.action.equals("mob_add"));
                            }
                        }
                        CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new State(
                            rules.getBoolean(GameRules.RULE_DAYLIGHT),rules.getBoolean(GameRules.RULE_WEATHER_CYCLE),rules.getBoolean(GameRules.RULE_DOMOBSPAWNING),
                            world.getDayTime(),world.isThundering()?"Thunder":world.isRaining()?"Rain":"Clear",server.getPlayerCount(),server.getAverageTickTime(),MobBlacklist.get(server).season(),MobBlacklist.get(server).entries()));
                    }
                    ctx.get().setPacketHandled(true);
                }).add();
            CHANNEL.messageBuilder(Season.class,2,NetworkDirection.PLAY_TO_CLIENT)
                .encoder((p,b)->b.writeUtf(p.value,16)).decoder(b->new Season(b.readUtf(16)))
                .consumerMainThread((p,ctx)->{WinterWeather.clientSeason=p.value;ctx.get().setPacketHandled(true);}).add();
            CHANNEL.messageBuilder(State.class,1,NetworkDirection.PLAY_TO_CLIENT)
                .encoder((p,b)->{b.writeBoolean(p.daylight);b.writeBoolean(p.weatherCycle);b.writeBoolean(p.mobSpawning);b.writeLong(p.time);b.writeUtf(p.weather,16);b.writeVarInt(p.players);b.writeFloat(p.mspt);b.writeUtf(p.season,16);b.writeVarInt(p.mobs.size());for(String id:p.mobs)b.writeUtf(id,256);})
                .decoder(b->{boolean d=b.readBoolean(),w=b.readBoolean(),m=b.readBoolean();long t=b.readLong();String weather=b.readUtf(16);int players=b.readVarInt();float mspt=b.readFloat();String season=b.readUtf(16);int count=b.readVarInt();if(count<0||count>65536)throw new IllegalArgumentException("Invalid mob list");List<String> ids=new ArrayList<>();for(int i=0;i<count;i++)ids.add(b.readUtf(256));return new State(d,w,m,t,weather,players,mspt,season,List.copyOf(ids));})
                .consumerMainThread((p,ctx)->{state=p;DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->BasicUtilitiesScreen::refreshOpen);ctx.get().setPacketHandled(true);}).add();
        });
    }
}
