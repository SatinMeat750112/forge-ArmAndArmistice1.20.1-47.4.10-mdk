package net.satinmeat750112.armsandarmistice.admin;

import com.mojang.authlib.GameProfile;
import java.nio.file.Files;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

/** Server-owned, paged player choices; clients submit UUIDs, never faction names. */
public final class FactionPlayerSelection {
    private record Cached(long time,Map<UUID,GameProfile> players){}
    private static final Map<MinecraftServer,Cached> CACHE=new WeakHashMap<>();
    public static GameProfile resolve(MinecraftServer server,UUID id) {
        var online=server.getPlayerList().getPlayer(id);
        if(online!=null)return online.getGameProfile();
        return server.getProfileCache().get(id).orElseThrow(()->new IllegalArgumentException("Player is no longer known to this server."));
    }
    private static Collection<GameProfile> roster(MinecraftServer server)throws java.io.IOException {
        long now=System.currentTimeMillis();var cached=CACHE.get(server);
        if(cached==null||now-cached.time>10000){
            Map<UUID,GameProfile> profiles=new HashMap<>();var dir=server.getWorldPath(LevelResource.PLAYER_DATA_DIR);
            if(Files.isDirectory(dir))try(var files=Files.list(dir)){
                files.filter(p->p.getFileName().toString().endsWith(".dat")).forEach(p->{
                    try{UUID id=UUID.fromString(p.getFileName().toString().replace(".dat",""));server.getProfileCache().get(id).ifPresent(profile->profiles.put(id,profile));}catch(IllegalArgumentException ignored){}
                });
            }
            cached=new Cached(now,profiles);CACHE.put(server,cached);
        }
        Map<UUID,GameProfile> result=new HashMap<>(cached.players);
        for(var player:server.getPlayerList().getPlayers())result.put(player.getUUID(),player.getGameProfile());
        return result.values();
    }
    public static CompoundTag snapshot(ServerPlayer actor,String faction,String operation,String query,String token,int requestedPage) {
        var out=new CompoundTag();out.putBoolean("Picker",true);out.putString("Token",token);var rows=new ArrayList<CompoundTag>();
        try{
            if(actor.getTeam()==null&&!actor.hasPermissions(2))throw new IllegalArgumentException("Join a faction to access player management.");
            var server=actor.server;var board=server.getScoreboard();var team=board.getPlayerTeam(faction);
            boolean creating=operation.equals("create_role");
            if(creating){if(actor.getTeam()!=null)throw new IllegalArgumentException("You already belong to a faction.");}
            else if(team==null||!PublicFactions.canManage(actor,faction))throw new IllegalArgumentException("Faction leader or operator required.");
            if(operation.equals("member_add")&&!actor.hasPermissions(2))throw new IllegalArgumentException("Operator permission required.");
            if(!Set.of("create_role","invite","leader","coleader","enforcer","whitelist_add","transfer","member_add").contains(operation))throw new IllegalArgumentException("Unknown player selection.");
            var whitelist=creating?new CompoundTag():FactionData.whitelist(server,faction);
            for(var profile:roster(server)){
                if(profile.getName()==null||server.getPlayerList().getBans().isBanned(profile))continue;
                var memberTeam=board.getPlayersTeam(profile.getName());boolean own=team!=null&&team==memberTeam;
                boolean eligible=switch(operation){
                    case "create_role","invite" -> memberTeam==null&&!profile.getId().equals(actor.getUUID());
                    case "leader","coleader","enforcer" -> own&&!profile.getId().equals(PlayerAdminData.get(server).leaders.get(faction));
                    case "whitelist_add" -> !own&&!whitelist.contains(profile.getId().toString());
                    case "transfer" -> memberTeam!=null&&!own;
                    case "member_add" -> !own;
                    default -> false;
                };
                if(!eligible||!profile.getName().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))continue;
                var row=new CompoundTag();row.putString("Id",profile.getId().toString());row.putString("Name",profile.getName());
                row.putString("Faction",memberTeam==null?"":memberTeam.getName());row.putString("FactionName",memberTeam==null?"No faction":memberTeam.getDisplayName().getString());
                row.putBoolean("Online",server.getPlayerList().getPlayer(profile.getId())!=null);rows.add(row);
            }
        }catch(Exception e){out.putString("Message",Objects.toString(e.getMessage(),"Unable to load players."));}
        rows.sort(Comparator.comparing(r->r.getString("Name"),String.CASE_INSENSITIVE_ORDER));
        int pages=Math.max(1,(rows.size()+4)/5),page=Math.max(0,Math.min(requestedPage,pages-1));out.putInt("Page",page);out.putInt("Pages",pages);
        var list=new ListTag();for(var row:rows.subList(page*5,Math.min(rows.size(),page*5+5)))list.add(row);out.put("Rows",list);
        return out;
    }
}
