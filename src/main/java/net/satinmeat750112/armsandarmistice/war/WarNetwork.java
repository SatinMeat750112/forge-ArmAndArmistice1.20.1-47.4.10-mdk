package net.satinmeat750112.armsandarmistice.war;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.satinmeat750112.armsandarmistice.admin.*;
import net.satinmeat750112.armsandarmistice.claims.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

public final class WarNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(
        ResourceLocation.fromNamespaceAndPath("arms_and_armistice","war_menu"),()->"1","1"::equals,"1"::equals);
    record Click(String action,String value,int serial){}
    record Reply(CompoundTag view){}
    private static final Map<ServerPlayer,WarMenu.Session> sessions=new WeakHashMap<>();
    static void click(String action,String value,int serial){CHANNEL.sendToServer(new Click(action,value,serial));}
    public static void setup(FMLCommonSetupEvent e){e.enqueueWork(()->{
        CHANNEL.messageBuilder(Click.class,0,NetworkDirection.PLAY_TO_SERVER)
            .encoder((p,b)->{b.writeUtf(p.action,64);b.writeUtf(p.value,128);b.writeInt(p.serial);})
            .decoder(b->new Click(b.readUtf(64),b.readUtf(128),b.readInt()))
            .consumerMainThread((msg,ctx)->{
                var p=ctx.get().getSender();ctx.get().setPacketHandled(true);
                if(p==null)return;
                if(msg.action.equals("ships")&&p.hasPermissions(2)){
                    var menu=new WarMenu.Session(true);menu.root(4);sessions.put(p,menu);
                }else if(msg.action.equals("admin")||msg.action.equals("public"))
                    sessions.put(p,new WarMenu.Session(msg.action.equals("admin")));
                var session=sessions.get(p);
                if(session==null||session.admin&&!p.hasPermissions(2))return;
                var view=new WarMenu(p,session).handle(msg);
                CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Reply(view));
            }).add();
        CHANNEL.messageBuilder(Reply.class,1,NetworkDirection.PLAY_TO_CLIENT)
            .encoder((p,b)->b.writeNbt(p.view)).decoder(b->new Reply(b.readNbt()))
            .consumerMainThread((msg,ctx)->{
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->WarScreen.receive(msg.view));
                ctx.get().setPacketHandled(true);
            }).add();
    });}
}
