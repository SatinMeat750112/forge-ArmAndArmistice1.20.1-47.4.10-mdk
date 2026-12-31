package net.satinmeat750112.armsandarmistice.admin;
import java.util.*;
import net.satinmeat750112.armsandarmistice.claims.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.PlayerTeam;
/** Shared faction records; every mutation is validated here on the server. */
public final class PublicFactions {
    static boolean manages(ServerPlayer p,String id){return p.hasPermissions(2)||p.getUUID().equals(PlayerAdminData.get(p.server).leaders.get(id));}
    public static void disbandOwn(ServerPlayer actor,String id){
        var server=actor.server;var team=server.getScoreboard().getPlayerTeam(id);
        if(team==null||actor.getTeam()!=team||!isLeader(actor,id))throw new IllegalArgumentException("Faction leader required.");
        net.satinmeat750112.armsandarmistice.claims.Territories.get(server).deleteFaction(server,id);
        server.getScoreboard().removePlayerTeam(team);
        FactionData.get(server).delete(id);var players=PlayerAdminData.get(server);
        players.leaders.remove(id);players.setDirty();
    }
    public static boolean canManage(ServerPlayer p,String id){return manages(p,id);}
    public static String leaderName(MinecraftServer server,String faction){UUID leader=PlayerAdminData.get(server).leaders.get(faction);return leader==null?"None":person(server,leader);}
    private static boolean outsider(ServerPlayer player,String faction) {
        var team=player.server.getScoreboard().getPlayerTeam(faction);
        return team==null?player.getTeam()==null&&!player.hasPermissions(2):!team.getPlayers().contains(player.getGameProfile().getName());
    }
    private static boolean canKick(ServerPlayer player,String faction) {
        var team=player.server.getScoreboard().getPlayerTeam(faction);
        if(team==null||!team.getPlayers().contains(player.getGameProfile().getName()))return false;
        var metadata=FactionData.get(player.server).metadata(faction);
        return isLeader(player,faction)||metadata.hasUUID("Coleader")&&metadata.getUUID("Coleader").equals(player.getUUID());
    }
    public static boolean isLeader(ServerPlayer p,String id){return p.getUUID().equals(PlayerAdminData.get(p.server).leaders.get(id));}
    private static String name(String text){text=text.strip();if(text.isEmpty()||text.length()>48||text.chars().anyMatch(Character::isISOControl))throw new IllegalArgumentException("Use a name of 1-48 characters.");return text;}
    private static GameProfile profile(ServerPlayer p,String value){
        UUID id=null;try{id=UUID.fromString(value);}catch(IllegalArgumentException ignored){}
        if(id!=null)return FactionPlayerSelection.resolve(p.server,id);
        var online=p.server.getPlayerList().getPlayerByName(value);if(online!=null)return online.getGameProfile();
        return p.server.getProfileCache().get(value).orElseThrow(()->new IllegalArgumentException("Player not found."));
    }
    private static boolean member(MinecraftServer server,PlayerTeam team,UUID id){var profile=server.getProfileCache().get(id);return profile.isPresent()&&team.getPlayers().contains(profile.get().getName());}
    private static String person(MinecraftServer s,UUID id){return s.getProfileCache().get(id).map(GameProfile::getName).orElse(id.toString());}
    private static void notify(MinecraftServer s,UUID id,String text){var player=s.getPlayerList().getPlayer(id);if(player!=null)player.sendSystemMessage(Component.literal(text));}
    private static void pending(ServerPlayer actor,PlayerTeam team,GameProfile target,String type,String role){
        var data=FactionData.get(actor.server);var m=data.metadata(team.getName());var list=m.getCompound("Pending");long now=System.currentTimeMillis();
        for(String key:new ArrayList<>(list.getAllKeys()))if(list.getCompound(key).getLong("Expires")<now)list.remove(key);
        if(list.size()>=128)throw new IllegalArgumentException("Faction request limit reached. Resolve existing requests first.");
        for(String key:list.getAllKeys()){var old=list.getCompound(key);if(old.getUUID("Target").equals(target.getId()))throw new IllegalArgumentException("This player already has a pending request for this faction.");}
        if(actor.server.getScoreboard().getPlayersTeam(target.getName())!=null)throw new IllegalArgumentException("Player already belongs to a faction.");
        UUID leader=PlayerAdminData.get(actor.server).leaders.get(team.getName());if(leader==null)throw new IllegalArgumentException("Faction has no leader to approve requests.");
        String id=UUID.randomUUID().toString();var request=new CompoundTag();request.putString("Type",type);request.putUUID("Target",target.getId());request.putUUID("Sender",actor.getUUID());request.putString("Role",role);request.putLong("Expires",now+86400000L);list.put(id,request);m.put("Pending",list);data.setDirty();
        UUID recipient=type.equals("join")?leader:target.getId();notify(actor.server,recipient,target.getName()+" / "+team.getDisplayName().getString()+": "+(type.equals("join")?"join request":"faction invitation")+". /accept "+id+" or /decline "+id+" (expires in 24 hours).");
    }
    public static void respond(ServerPlayer actor,String requested,boolean accept){
        var server=actor.server;var data=FactionData.get(server);List<String[]> matches=new ArrayList<>();
        for(var team:server.getScoreboard().getPlayerTeams()){var list=data.metadata(team.getName()).getCompound("Pending");for(String key:new ArrayList<>(list.getAllKeys())){
            var r=list.getCompound(key);if(r.getLong("Expires")<System.currentTimeMillis()){list.remove(key);data.setDirty();continue;}
            UUID recipient=r.getString("Type").equals("join")?PlayerAdminData.get(server).leaders.get(team.getName()):r.getUUID("Target");
            if(actor.getUUID().equals(recipient)&&(requested.isEmpty()||requested.equals(key)))matches.add(new String[]{team.getName(),key});
        }}
        if(matches.isEmpty())throw new IllegalArgumentException("No matching pending faction request.");
        if(matches.size()>1){for(var match:matches)actor.sendSystemMessage(Component.literal("Pending: "+server.getScoreboard().getPlayerTeam(match[0]).getDisplayName().getString()+" /accept "+match[1]+" or /decline "+match[1]));throw new IllegalArgumentException("Multiple requests: use the request ID shown in chat.");}
        var match=matches.get(0);var team=server.getScoreboard().getPlayerTeam(match[0]);var list=data.metadata(match[0]).getCompound("Pending");var r=list.getCompound(match[1]);UUID target=r.getUUID("Target");
        if(accept){
            if(r.getString("Type").equals("invite")&&!r.getUUID("Sender").equals(PlayerAdminData.get(server).leaders.get(team.getName()))&&!server.getPlayerList().isOp(server.getProfileCache().get(r.getUUID("Sender")).orElse(new GameProfile(r.getUUID("Sender"),"unknown"))))throw new IllegalArgumentException("Invitation issuer no longer has faction authority.");
            String who=person(server,target);if(server.getScoreboard().getPlayersTeam(who)!=null)throw new IllegalArgumentException("Player already belongs to a faction.");
            server.getScoreboard().addPlayerToTeam(who,team);FactionData.joined(server,team.getName(),target);String role=r.getString("Role");if(role.equals("Coleader")||role.equals("Enforcer"))data.metadata(team.getName()).putUUID(role,target);
        }
        list.remove(match[1]);data.setDirty();String message=(accept?"Accepted":"Declined")+" faction request for "+team.getDisplayName().getString()+".";actor.sendSystemMessage(Component.literal(message));notify(server,r.getUUID("Sender"),message);notify(server,target,message);
    }
    public static void remind(ServerPlayer player){var server=player.server;for(var team:server.getScoreboard().getPlayerTeams()){var requests=FactionData.get(server).metadata(team.getName()).getCompound("Pending");for(String id:requests.getAllKeys()){var r=requests.getCompound(id);UUID recipient=r.getString("Type").equals("join")?PlayerAdminData.get(server).leaders.get(team.getName()):r.getUUID("Target");if(player.getUUID().equals(recipient)&&r.getLong("Expires")>System.currentTimeMillis())player.sendSystemMessage(Component.literal("Pending faction request: "+team.getDisplayName().getString()+". /accept "+id+" or /decline "+id));}}}
    static CompoundTag handle(ServerPlayer actor,String action,String id,String value,String extra,String view,int page){
        if(action.equals("players"))return FactionPlayerSelection.snapshot(actor,id,value,extra,view,page);
        var server=actor.server;var board=server.getScoreboard();var data=FactionData.get(server);String message="";
        boolean adminTerritory=actor.hasPermissions(2)&&view.equals("territories");
        boolean visitor=outsider(actor,id)&&!adminTerritory;
        if(visitor)view="trades";
        try{
            if(visitor&&!action.equals("refresh")&&!action.equals("join"))throw new IllegalArgumentException("Outsiders may only view the shop display and request to join.");
            if(action.equals("create")){
                if(actor.getTeam()!=null)throw new IllegalArgumentException("You already belong to a faction.");String label=name(value);
                if(board.getPlayerTeams().size()>=256)throw new IllegalArgumentException("Faction limit reached.");
                if(board.getPlayerTeams().stream().anyMatch(t->t.getDisplayName().getString().equalsIgnoreCase(label)))throw new IllegalArgumentException("Faction name already exists.");
                String[] roles=extra.split("\\|",-1);GameProfile co=roles.length>0&&!roles[0].isBlank()?profile(actor,roles[0]):null,en=roles.length>1&&!roles[1].isBlank()?profile(actor,roles[1]):null;
                for(var who:Arrays.asList(co,en))if(who!=null&&(who.getId().equals(actor.getUUID())||board.getPlayersTeam(who.getName())!=null))throw new IllegalArgumentException("Assigned players must be factionless and cannot be you.");
                if(co!=null&&en!=null&&co.getId().equals(en.getId()))throw new IllegalArgumentException("Choose different co-leader and enforcer players.");
                id="f_"+UUID.randomUUID().toString().replace("-","").substring(0,12);var team=board.addPlayerTeam(id);team.setDisplayName(Component.literal(label));board.addPlayerToTeam(actor.getGameProfile().getName(),team);PlayerAdminData.get(server).leaders.put(id,actor.getUUID());PlayerAdminData.get(server).setDirty();data.metadata(id);data.setDirty();
                if(co!=null)pending(actor,team,co,"invite","Coleader");if(en!=null)pending(actor,team,en,"invite","Enforcer");
                message="Faction created. Optional role invitations require acceptance.";
            }else if(!action.equals("refresh")){
                var team=board.getPlayerTeam(id);if(team==null)throw new IllegalArgumentException("Faction no longer exists.");var m=data.metadata(id);
                if(action.equals("join")){pending(actor,team,actor.getGameProfile(),"join","");message="Join request sent to the leader.";}
                else if(action.equals("leave")){
                    if(!team.getPlayers().contains(actor.getGameProfile().getName()))throw new IllegalArgumentException("You are not a member of this faction.");
                    if(isLeader(actor,id))throw new IllegalArgumentException("Transfer leadership before leaving your faction.");
                    FactionData.whitelist(server,id);
                    board.removePlayerFromTeam(actor.getGameProfile().getName(),team);
                    for(String role:List.of("Coleader","Enforcer"))if(m.hasUUID(role)&&m.getUUID(role).equals(actor.getUUID()))m.remove(role);
                    data.setDirty();message="You left "+team.getDisplayName().getString()+".";
                }
                else{
                    if(action.equals("kick")?!canKick(actor,id):!manages(actor,id))throw new IllegalArgumentException(action.equals("kick")?"Only the faction leader or co-leader can kick members.":"Only the faction leader or an operator can manage this faction.");
                    switch(action){
                        case "claim_tools"->Territories.giveTools(actor,id);
                        case "claim_toggle","claim_rename","claim_remove","claim_transfer"->{Territories.get(server).manage(actor,value,action.substring(6),extra);ClaimNetwork.sync(actor);}

                        case "rename"->{String label=name(value);if(board.getPlayerTeams().stream().anyMatch(t->t!=team&&t.getDisplayName().getString().equalsIgnoreCase(label)))throw new IllegalArgumentException("Faction name already exists.");team.setDisplayName(Component.literal(label));}
                        case "invite"->pending(actor,team,profile(actor,value),"invite","");
                        case "leader"->{var who=profile(actor,value);if(!team.getPlayers().contains(who.getName()))throw new IllegalArgumentException("The new leader must already be a faction member.");var leaders=PlayerAdminData.get(server);leaders.leaders.put(id,who.getId());leaders.setDirty();for(String role:List.of("Coleader","Enforcer"))if(m.hasUUID(role)&&m.getUUID(role).equals(who.getId()))m.remove(role);}
                        case "coleader","enforcer"->{var who=profile(actor,value);if(!team.getPlayers().contains(who.getName()))throw new IllegalArgumentException("Roles can only be assigned to faction members. Invite them first.");if(who.getId().equals(PlayerAdminData.get(server).leaders.get(id)))throw new IllegalArgumentException("The leader already has the leader role.");m.putUUID(action.equals("coleader")?"Coleader":"Enforcer",who.getId());}
                        case "clear_coleader","clear_enforcer"->m.remove(action.equals("clear_coleader")?"Coleader":"Enforcer");
                        case "kick"->{if(value.equals(actor.getGameProfile().getName()))throw new IllegalArgumentException("Use Leave faction to leave.");if(!team.getPlayers().contains(value))throw new IllegalArgumentException("Not a faction member.");UUID leader=PlayerAdminData.get(server).leaders.get(id);if(leader!=null&&person(server,leader).equals(value))throw new IllegalArgumentException("The leader cannot be kicked here.");FactionData.whitelist(server,id);board.removePlayerFromTeam(value,team);for(String role:List.of("Coleader","Enforcer"))if(m.hasUUID(role)&&person(server,m.getUUID(role)).equals(value))m.remove(role);}
                        case "whitelist_add"->{var who=profile(actor,value);if(team.getPlayers().contains(who.getName()))throw new IllegalArgumentException("Faction members already have access automatically.");var list=FactionData.whitelist(server,id);if(list.size()>=1024)throw new IllegalArgumentException("Whitelist limit reached.");list.putString(who.getId().toString(),who.getName());m.put("Whitelist",list);}
                        case "whitelist_remove"->m.getCompound("Whitelist").remove(value);
                        case "city_rename"->{var cities=m.getCompound("Cities");if(!cities.contains(value))throw new IllegalArgumentException("City no longer exists.");String label=name(extra);for(String key:cities.getAllKeys())if(!key.equals(value)&&cities.getCompound(key).getString("Name").equalsIgnoreCase(label))throw new IllegalArgumentException("City name already exists.");if(!cities.getCompound(value).getString("Claim").isEmpty())Territories.get(server).manage(actor,cities.getCompound(value).getString("Claim"),"rename",label);else cities.getCompound(value).putString("Name",label);}
                        case "trade_add"->{if(value.isBlank()||value.length()>160)throw new IllegalArgumentException("Enter a trade description of 1-160 characters.");var trades=m.getCompound("Trades");if(trades.size()>=64)throw new IllegalArgumentException("Trade display limit reached.");trades.putString(UUID.randomUUID().toString(),value.strip());m.put("Trades",trades);}
                        case "trade_remove"->m.getCompound("Trades").remove(value);
                        default->throw new IllegalArgumentException("Unknown action.");
                    }data.setDirty();message="Updated faction.";
                }
            }
        }catch(Exception e){message=Objects.toString(e.getMessage(),"Unable to update faction.");}
        visitor=outsider(actor,id)&&!adminTerritory;if(visitor)view="trades";
        var out=new CompoundTag();out.putString("Message",message);out.putString("Selected",id);out.putString("View",view);out.putBoolean("Visitor",visitor);out.putBoolean("CanCreate",actor.getTeam()==null&&!visitor);List<CompoundTag> rows=new ArrayList<>();var team=board.getPlayerTeam(id);
        if(team==null){out.putString("Selected","");for(var t:board.getPlayerTeams())rows.add(row(t.getName(),t.getDisplayName().getString()+(visitor?"":" | "+t.getPlayers().size()+" players")));}
        else{var m=data.metadata(id);boolean manage=!visitor&&manages(actor,id);out.putBoolean("Manage",manage);out.putBoolean("CanKick",canKick(actor,id));out.putBoolean("CanLeave",team.getPlayers().contains(actor.getGameProfile().getName()));out.putBoolean("Operator",actor.hasPermissions(2));out.putString("Name",team.getDisplayName().getString());if(!visitor)out.putInt("Count",team.getPlayers().size());UUID leader=PlayerAdminData.get(server).leaders.get(id);if(!visitor)out.putString("Leader",leader==null?"None":person(server,leader));
            if(!visitor)for(String role:List.of("Coleader","Enforcer"))out.putString(role,m.hasUUID(role)&&member(server,team,m.getUUID(role))?person(server,m.getUUID(role)):"None");
            switch(view){
                case "territories"->{for(var c:Territories.get(server).all())if(c.faction.equals(id)){var r=row(c.id,c.kind+" / "+c.name);r.putString("Name",c.name);r.putBoolean("Enabled",c.enabled);r.putBoolean("Inside",c.dimension.equals(actor.level().dimension().location().toString())&&c.contains(actor.blockPosition()));r.putString("Detail",c.dimension+" | "+c.minX()+", "+c.minZ()+" to "+c.maxX()+", "+c.maxZ());rows.add(r);}}

                case "members"->{for(String who:team.getPlayers())rows.add(row(who,who));}
                case "cities"->{var cities=m.getCompound("Cities");for(String key:cities.getAllKeys())rows.add(row(key,cities.getCompound(key).getString("Name")));}
                case "whitelist"->{if(manage){var list=FactionData.whitelist(server,id);for(String key:list.getAllKeys())rows.add(row(key,list.getString(key)));}}
                default->{var trades=m.getCompound("Trades");for(String key:trades.getAllKeys())rows.add(row(key,trades.getString(key)));}
            }
        }
        rows.sort(Comparator.comparing(t->t.getString("Text"),String.CASE_INSENSITIVE_ORDER));int pages=Math.max(1,(rows.size()+2)/3);page=Math.max(0,Math.min(page,pages-1));out.putInt("Page",page);out.putInt("Pages",pages);var list=new ListTag();for(var row:rows.subList(page*3,Math.min(rows.size(),page*3+3)))list.add(row);out.put("Rows",list);return out;
    }
    private static CompoundTag row(String id,String text){var tag=new CompoundTag();tag.putString("Id",id);tag.putString("Text",text);return tag;}
}
