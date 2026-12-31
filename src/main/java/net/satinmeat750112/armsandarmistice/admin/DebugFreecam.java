package net.satinmeat750112.armsandarmistice.admin;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.satinmeat750112.armsandarmistice.network.ShermanNetwork;
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class DebugFreecam {
 private static final Set<UUID> ACTIVE=new HashSet<>();
 @SubscribeEvent public static void commands(RegisterCommandsEvent e){e.getDispatcher().register(Commands.literal("freecam").requires(s->s.hasPermission(2))
  .executes(c->set(c.getSource().getPlayerOrException(),!ACTIVE.contains(c.getSource().getPlayerOrException().getUUID())))
  .then(Commands.literal("on").executes(c->set(c.getSource().getPlayerOrException(),true)))
  .then(Commands.literal("off").executes(c->set(c.getSource().getPlayerOrException(),false))));}
 private static int set(ServerPlayer p,boolean enabled){if(enabled)ACTIVE.add(p.getUUID());else ACTIVE.remove(p.getUUID());
  ShermanNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new ShermanNetwork.FreecamPacket(enabled));
  p.sendSystemMessage(Component.literal(enabled?"Freecam ON: WASD move, mouse look, Space up, Shift down, Ctrl faster. /freecam off returns to your player. Loaded terrain only; 128-block radius.":"Freecam OFF: player camera restored."));return 1;}
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase==TickEvent.Phase.END && e.player instanceof ServerPlayer p && ACTIVE.contains(p.getUUID()) && (!p.hasPermissions(2)||!p.isAlive()))set(p,false);}
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p && ACTIVE.contains(p.getUUID()))set(p,false);}
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){ACTIVE.remove(e.getEntity().getUUID());}
}
