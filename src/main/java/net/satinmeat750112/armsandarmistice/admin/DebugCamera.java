package net.satinmeat750112.armsandarmistice.admin;

import java.util.Set;
import java.util.UUID;
import java.util.HashSet;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.satinmeat750112.armsandarmistice.network.ShermanNetwork;

@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class DebugCamera {
    private static final Set<UUID> ENABLED=new HashSet<>();
    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("debugcamera").requires(s->s.hasPermission(2))
            .executes(c->set(c.getSource().getPlayerOrException(),!ENABLED.contains(c.getSource().getPlayerOrException().getUUID())))
            .then(Commands.literal("on").executes(c->set(c.getSource().getPlayerOrException(),true)))
            .then(Commands.literal("off").executes(c->set(c.getSource().getPlayerOrException(),false))));
    }
    private static int set(ServerPlayer player,boolean enabled) {
        if(enabled)ENABLED.add(player.getUUID());else ENABLED.remove(player.getUUID());
        ShermanNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ShermanNetwork.DebugCameraPacket(enabled));
        player.sendSystemMessage(Component.literal(enabled?"Debug camera ON: third-person unlocked; use your perspective key (default F5).":"Debug camera OFF: normal vehicle camera restrictions restored."));
        return 1;
    }
    @SubscribeEvent public static void revoke(TickEvent.PlayerTickEvent event) {
        if(event.phase==TickEvent.Phase.END && event.player instanceof ServerPlayer player
                && player.tickCount%20==0 && ENABLED.contains(player.getUUID()) && !player.hasPermissions(2))set(player,false);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {ENABLED.remove(event.getEntity().getUUID());}
}
