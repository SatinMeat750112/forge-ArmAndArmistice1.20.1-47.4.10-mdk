package net.satinmeat750112.armsandarmistice.admin;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
/** Persistent metadata keyed by stable scoreboard team IDs; display names can change safely. */
public final class FactionData extends SavedData {
    private final Map<String,CompoundTag> factions=new TreeMap<>();
    public static FactionData get(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(FactionData::load,FactionData::new,"aa_factions");}
    private static FactionData load(CompoundTag tag){var data=new FactionData();var entries=tag.getCompound("Factions");for(String id:entries.getAllKeys())data.factions.put(id,entries.getCompound(id));return data;}
    @Override public CompoundTag save(CompoundTag tag){var entries=new CompoundTag();factions.forEach(entries::put);tag.put("Factions",entries);return tag;}
    public CompoundTag metadata(String id){return factions.computeIfAbsent(id,key->{setDirty();return new CompoundTag();});}
    /** Members always have access; the persisted list is only for outsiders. */
    public static boolean hasAccess(net.minecraft.server.level.ServerPlayer player,String faction) {
        var team=player.server.getScoreboard().getPlayerTeam(faction);
        return team!=null&&(team.getPlayers().contains(player.getGameProfile().getName())
                ||PublicFactions.isLeader(player,faction)
                ||get(player.server).metadata(faction).getCompound("Whitelist").contains(player.getUUID().toString()));
    }
    public static CompoundTag whitelist(MinecraftServer server,String faction) {
        var data=get(server);var list=data.metadata(faction).getCompound("Whitelist");
        var team=server.getScoreboard().getPlayerTeam(faction);
        if(team!=null)for(String key:new ArrayList<>(list.getAllKeys())) {
            String name=list.getString(key);
            try{name=server.getProfileCache().get(UUID.fromString(key)).map(com.mojang.authlib.GameProfile::getName).orElse(name);}catch(IllegalArgumentException ignored){}
            if(team.getPlayers().contains(name)){list.remove(key);data.setDirty();}
        }
        return list;
    }
    public static void joined(MinecraftServer server,String faction,UUID player) {
        var data=get(server);data.metadata(faction).getCompound("Whitelist").remove(player.toString());data.setDirty();
    }
    public void delete(String id){factions.remove(id);for(var entry:factions.values())entry.getCompound("Allies").remove(id);setDirty();}
    public void alliance(String a,String b,boolean add){for(String id:List.of(a,b)){var entry=metadata(id);var allies=entry.getCompound("Allies");if(add)allies.putBoolean(id.equals(a)?b:a,true);else allies.remove(id.equals(a)?b:a);entry.put("Allies",allies);}setDirty();}
    public static void assignLeader(net.minecraft.server.level.ServerPlayer admin,String factionId,UUID target,String scoreboardName){
        if(!admin.hasPermissions(2))throw new IllegalArgumentException("Operator permission required.");
        var server=admin.server;var team=server.getScoreboard().getPlayerTeam(factionId);
        if(team==null)throw new IllegalArgumentException("Faction no longer exists. Create or select one in Faction Management.");
        var factions=get(server);factions.metadata(factionId);
        var leaders=PlayerAdminData.get(server);
        server.getScoreboard().addPlayerToTeam(scoreboardName,team);joined(server,factionId,target);
        leaders.leaders.entrySet().removeIf(entry->entry.getValue().equals(target));
        leaders.leaders.put(factionId,target);leaders.setDirty();factions.setDirty();
    }
}
