package net.satinmeat750112.armsandarmistice.war;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.satinmeat750112.armsandarmistice.admin.*;
import net.satinmeat750112.armsandarmistice.claims.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.entity.custom.*;
import java.util.function.Supplier;
import static net.satinmeat750112.armsandarmistice.war.WarData.*;

@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class Deployments {
    private static final ThreadLocal<ServerPlayer> PLACING=new ThreadLocal<>();
    public static <T> T placing(Player player,Supplier<T> operation){
        if(!(player instanceof ServerPlayer p))return operation.get();
        ServerPlayer old=PLACING.get();
        PLACING.set(p);
        try{return operation.get();}
        finally{if(old==null)PLACING.remove();else PLACING.set(old);}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void spawned(EntityJoinLevelEvent event){
        if(event.loadedFromDisk()||event.getLevel().isClientSide)return;
        Entity entity=event.getEntity();
        ServerPlayer player=PLACING.get();
        if(player==null||entity instanceof Player)return;
        Cost cost=entity instanceof Flak88Entity?Cost.ARTILLERY:
            entity instanceof M4ShermanEntity?Cost.TANK:
            entity instanceof PolishWz37Entity?Cost.FIELD_GUN:
            entity instanceof KatyushaEntity||entity instanceof Sdkfz751Entity?Cost.ARMED_TRUCK:null;
        if(cost==null)return;
        if(!WarEvents.allowed(player,cost,entity.blockPosition())){event.setCanceled(true);return;}
        WarEvents.charge(player,cost);
    }
}
