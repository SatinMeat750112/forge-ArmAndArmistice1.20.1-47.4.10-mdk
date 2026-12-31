package net.satinmeat750112.armsandarmistice.admin;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraft.server.level.ServerPlayer;
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class PlayerAdminData extends SavedData {
    final Set<UUID> frozen=new HashSet<>();final Set<UUID> bannedEntities=new HashSet<>();final Map<String,UUID> leaders=new HashMap<>();
    private static final Map<UUID,Anchor> anchors=new HashMap<>();
    private record Anchor(net.minecraft.server.level.ServerLevel level,double x,double y,double z){}
    static PlayerAdminData get(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(PlayerAdminData::load,PlayerAdminData::new,"aa_player_admin");}
    static PlayerAdminData load(CompoundTag tag){var d=new PlayerAdminData();for(var t:tag.getList("Frozen",8))try{d.frozen.add(UUID.fromString(t.getAsString()));}catch(IllegalArgumentException ignored){}for(var t:tag.getList("BannedEntities",8))try{d.bannedEntities.add(UUID.fromString(t.getAsString()));}catch(IllegalArgumentException ignored){}var l=tag.getCompound("Leaders");for(String key:l.getAllKeys())if(l.hasUUID(key))d.leaders.put(key,l.getUUID(key));return d;}
    @Override public CompoundTag save(CompoundTag tag){var f=new ListTag();for(var id:frozen)f.add(StringTag.valueOf(id.toString()));tag.put("Frozen",f);var banned=new ListTag();for(var id:bannedEntities)banned.add(StringTag.valueOf(id.toString()));tag.put("BannedEntities",banned);var l=new CompoundTag();leaders.forEach(l::putUUID);tag.put("Leaders",l);return tag;}
    static boolean frozen(net.minecraft.world.entity.player.Player p){return p instanceof ServerPlayer s && get(s.server).frozen.contains(s.getUUID());}
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;
        if(!frozen(p)){anchors.remove(p.getUUID());return;}p.stopRiding();var a=anchors.get(p.getUUID());
        if(a==null){a=new Anchor(p.serverLevel(),p.getX(),p.getY(),p.getZ());anchors.put(p.getUUID(),a);}
        p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.fallDistance=0;
        if(p.serverLevel()!=a.level || p.distanceToSqr(a.x,a.y,a.z)>.0001)p.teleportTo(a.level,a.x,a.y,a.z,p.getYRot(),p.getXRot());
    }
    @SubscribeEvent public static void entityJoin(net.minecraftforge.event.entity.EntityJoinLevelEvent e){if(!e.getLevel().isClientSide && !(e.getEntity() instanceof net.minecraft.world.entity.player.Player) && get(e.getLevel().getServer()).bannedEntities.contains(e.getEntity().getUUID()))e.setCanceled(true);}
    @SubscribeEvent public static void entities(TickEvent.ServerTickEvent e){if(e.phase!=TickEvent.Phase.END)return;var server=net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();if(server==null)return;
        var data=get(server);for(var level:server.getAllLevels())for(var entity:level.getAllEntities()){
            if(entity instanceof net.minecraft.world.entity.player.Player)continue;
            if(!data.frozen.contains(entity.getUUID())){anchors.remove(entity.getUUID());continue;}
            var a=anchors.computeIfAbsent(entity.getUUID(),id->new Anchor(level,entity.getX(),entity.getY(),entity.getZ()));
            entity.stopRiding();entity.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);entity.fallDistance=0;entity.teleportTo(a.x,a.y,a.z);
        }
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){anchors.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){anchors.remove(e.getEntity().getUUID());} 
    @SubscribeEvent public static void interact(PlayerInteractEvent e){if(frozen(e.getEntity())&&e.isCancelable())e.setCanceled(true);}
    @SubscribeEvent public static void breaking(BlockEvent.BreakEvent e){if(frozen(e.getPlayer()))e.setCanceled(true);}
    @SubscribeEvent public static void attack(LivingAttackEvent e){var source=e.getSource().getEntity();if(source!=null && !source.level().isClientSide && get(source.getServer()).frozen.contains(source.getUUID()))e.setCanceled(true);}
    @SubscribeEvent public static void toss(ItemTossEvent e){if(frozen(e.getPlayer())){e.setCanceled(true);e.getPlayer().getInventory().placeItemBackInInventory(e.getEntity().getItem());}}
}
