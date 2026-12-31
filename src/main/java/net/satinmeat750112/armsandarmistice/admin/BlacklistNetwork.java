package net.satinmeat750112.armsandarmistice.admin;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="arms_and_armistice",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class BlacklistNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(
        new ResourceLocation("arms_and_armistice","item_blacklist"),()->"1","1"::equals,"1"::equals);
    private record Change(String id,boolean banned) {}
    private record Snapshot(List<String> ids) {}
    public static void request() {CHANNEL.sendToServer(new Change("",false));}
    public static void change(String id,boolean banned) {CHANNEL.sendToServer(new Change(id,banned));}
    public static void sync(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new Snapshot(ItemBlacklist.get(player.server).entries()));
    }
    @SubscribeEvent public static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(()-> {
            CHANNEL.messageBuilder(Change.class,0,NetworkDirection.PLAY_TO_SERVER)
                .encoder((p,b)->{b.writeUtf(p.id,256);b.writeBoolean(p.banned);})
                .decoder(b->new Change(b.readUtf(256),b.readBoolean()))
                .consumerMainThread((p,ctx)-> {
                    ServerPlayer player=ctx.get().getSender();
                    if(player!=null && player.hasPermissions(2)) {
                        ResourceLocation id=ResourceLocation.tryParse(p.id);
                        if(id!=null && !p.id.isEmpty() && ForgeRegistries.ITEMS.containsKey(id)
                            && ForgeRegistries.ITEMS.getValue(id)!=Items.AIR) {
                            ItemBlacklist.get(player.server).change(id.toString(),p.banned);
                            ItemBlacklist.enforceNow(player.server);
                            for(ServerPlayer viewer:player.server.getPlayerList().getPlayers()) sync(viewer);
                        } else sync(player);
                    }
                    ctx.get().setPacketHandled(true);
                }).add();
            CHANNEL.messageBuilder(Snapshot.class,1,NetworkDirection.PLAY_TO_CLIENT)
                .encoder((p,b)->{b.writeVarInt(p.ids.size());for(String id:p.ids)b.writeUtf(id,256);})
                .decoder(b->{int size=b.readVarInt();if(size<0 || size>65536)throw new IllegalArgumentException("Invalid blacklist size");
                    List<String> ids=new ArrayList<>();for(int i=0;i<size;i++)ids.add(b.readUtf(256));return new Snapshot(ids);})
                .consumerMainThread((p,ctx)-> {
                    ItemBlacklist.clientIds=Set.copyOf(p.ids);
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->ItemBlacklistScreen::refreshOpen);
                    ctx.get().setPacketHandled(true);
                }).add();
        });
    }
}
