package net.satinmeat750112.armsandarmistice.admin;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
@Mod.EventBusSubscriber(modid="arms_and_armistice",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class FactionNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("arms_and_armistice","factions_admin"),()->"1","1"::equals,"1"::equals);
    private record Request(String action,String id,String value,String section,int page){}
    private record Reply(CompoundTag data){}
    public static CompoundTag state=new CompoundTag();
    public static void send(String action,String id,String value,String section,int page){CHANNEL.sendToServer(new Request(action,id,value,section,page));}
    @SubscribeEvent public static void setup(FMLCommonSetupEvent event){event.enqueueWork(()->{
        CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER).encoder((p,b)->{b.writeUtf(p.action,24);b.writeUtf(p.id,64);b.writeUtf(p.value,128);b.writeUtf(p.section,16);b.writeVarInt(p.page);})
        .decoder(b->new Request(b.readUtf(24),b.readUtf(64),b.readUtf(128),b.readUtf(16),b.readVarInt()))
        .consumerMainThread((p,c)->{var admin=c.get().getSender();if(admin!=null&&admin.hasPermissions(2))handle(admin,p);c.get().setPacketHandled(true);}).add();
        CHANNEL.messageBuilder(Reply.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder((p,b)->b.writeNbt(p.data)).decoder(b->new Reply(b.readNbt()))
        .consumerMainThread((p,c)->{state=p.data==null?new CompoundTag():p.data;DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->FactionManagementScreen::refreshOpen);c.get().setPacketHandled(true);}).add();
    });}
    private static GameProfile profile(ServerPlayer admin,String value){
        var online=admin.server.getPlayerList().getPlayerByName(value);if(online!=null)return online.getGameProfile();
        try{UUID id=UUID.fromString(value);return admin.server.getProfileCache().get(id).orElseThrow(()->new IllegalArgumentException("Player UUID is not known to this server."));}
        catch(IllegalArgumentException e){return admin.server.getProfileCache().get(value).orElseThrow(()->new IllegalArgumentException("Player not found. Enter a known name or UUID."));}
    }
    private static String name(String value){String n=value.strip();if(n.isEmpty()||n.length()>48||n.chars().anyMatch(Character::isISOControl))throw new IllegalArgumentException("Name must contain 1-48 visible characters.");return n;}
    private static void handle(ServerPlayer admin,Request p){
        var server=admin.server;var board=server.getScoreboard();var data=FactionData.get(server);var reply=new CompoundTag();String selected=p.id;
        try{
            if(p.action.equals("border_tools")){net.satinmeat750112.armsandarmistice.claims.BorderToolNetwork.giveAdminTools(admin);}
            else if(p.action.equals("create")){
                String label=name(p.value);if(board.getPlayerTeams().stream().anyMatch(t->t.getDisplayName().getString().equalsIgnoreCase(label)))throw new IllegalArgumentException("That faction name already exists.");
                if(board.getPlayerTeams().size()>=256)throw new IllegalArgumentException("Faction limit reached (256).");
                selected="f_"+UUID.randomUUID().toString().replace("-","").substring(0,12);var team=board.addPlayerTeam(selected);team.setDisplayName(Component.literal(label));data.metadata(selected);data.setDirty();
            }else if(!p.action.equals("refresh")){
                var team=board.getPlayerTeam(selected);if(team==null)throw new IllegalArgumentException("Faction no longer exists.");var metadata=data.metadata(selected);
                switch(p.action){
                    case "delete"->{net.satinmeat750112.armsandarmistice.claims.Territories.get(server).deleteFaction(server,selected);board.removePlayerTeam(team);data.delete(selected);PlayerAdminData.get(server).leaders.remove(selected);PlayerAdminData.get(server).setDirty();selected="";}
                    case "rename"->{String label=name(p.value);if(board.getPlayerTeams().stream().anyMatch(t->t!=team&&t.getDisplayName().getString().equalsIgnoreCase(label)))throw new IllegalArgumentException("That faction name already exists.");team.setDisplayName(Component.literal(label));}
                    case "alliance_add","alliance_remove"->{var other=board.getPlayerTeam(p.value);if(other==null)other=board.getPlayerTeams().stream().filter(t->t.getDisplayName().getString().equalsIgnoreCase(p.value)).findFirst().orElse(null);if(other==null||other==team)throw new IllegalArgumentException("Choose a different existing faction by name or ID.");data.alliance(selected,other.getName(),p.action.endsWith("add"));}
                    case "whitelist_add"->{var who=profile(admin,p.value);if(team.getPlayers().contains(who.getName()))throw new IllegalArgumentException("Faction members already have access automatically.");var list=FactionData.whitelist(server,selected);if(list.size()>=1024&&!list.contains(who.getId().toString()))throw new IllegalArgumentException("Whitelist limit reached.");list.putString(who.getId().toString(),who.getName());metadata.put("Whitelist",list);}
                    case "whitelist_remove"->metadata.getCompound("Whitelist").remove(p.value);
                    case "member_add"->{var who=profile(admin,p.value);board.addPlayerToTeam(who.getName(),team);FactionData.joined(server,team.getName(),who.getId());var leaders=PlayerAdminData.get(server);leaders.leaders.entrySet().removeIf(e->!e.getKey().equals(team.getName())&&e.getValue().equals(who.getId()));leaders.setDirty();}
                    case "member_remove"->{if(!team.getPlayers().contains(p.value))throw new IllegalArgumentException("Player is no longer a faction member.");FactionData.whitelist(server,selected);board.removePlayerFromTeam(p.value,team);var leaders=PlayerAdminData.get(server);UUID leader=leaders.leaders.get(selected);if(leader!=null){String leaderName=server.getProfileCache().get(leader).map(GameProfile::getName).orElse(leader.toString());if(p.value.equals(leaderName)||p.value.equals(leader.toString())){leaders.leaders.remove(selected);leaders.setDirty();}}}
                    case "city_add"->{String label=name(p.value);var cities=metadata.getCompound("Cities");if(cities.size()>=256)throw new IllegalArgumentException("City limit reached.");for(String key:cities.getAllKeys())if(cities.getCompound(key).getString("Name").equalsIgnoreCase(label))throw new IllegalArgumentException("City name already exists in this faction.");var city=new CompoundTag();city.putString("Name",label);city.putString("Dimension",admin.level().dimension().location().toString());city.putInt("X",admin.getBlockX());city.putInt("Y",admin.getBlockY());city.putInt("Z",admin.getBlockZ());cities.put(UUID.randomUUID().toString(),city);metadata.put("Cities",cities);}
                    case "city_remove"->{var city=metadata.getCompound("Cities").getCompound(p.value);if(!city.getString("Claim").isEmpty())throw new IllegalArgumentException("Remove the linked territory in Territory first.");metadata.getCompound("Cities").remove(p.value);}
                    default->throw new IllegalArgumentException("Unknown faction action.");
                }data.setDirty();
            }
            if(!p.action.equals("refresh")){reply.putString("Message","Completed: "+p.action);com.mojang.logging.LogUtils.getLogger().info("Admin {} performed faction action {} on {}",admin.getGameProfile().getName(),p.action,selected);}
        }catch(Exception e){reply.putString("Message",Objects.toString(e.getMessage(),"Faction action failed."));}
        reply.putString("Selected",selected);reply.putString("Section",p.section);
        List<CompoundTag> rows=new ArrayList<>();var team=board.getPlayerTeam(selected);
        if(team==null){selected="";reply.putString("Selected","");for(var t:board.getPlayerTeams()){var row=new CompoundTag();row.putString("Id",t.getName());row.putString("Text",t.getDisplayName().getString()+" ("+t.getPlayers().size()+" members)");rows.add(row);}}
        else{
            reply.putString("Name",team.getDisplayName().getString());reply.putInt("Members",team.getPlayers().size());var leader=PlayerAdminData.get(server).leaders.get(selected);reply.putString("Leader",leader==null?"None":server.getProfileCache().get(leader).map(GameProfile::getName).orElse(leader.toString()));var metadata=data.metadata(selected);
            switch(p.section){
                case "members"->{for(String member:team.getPlayers())rows.add(row(member,member));}
                case "alliances"->{for(String id:metadata.getCompound("Allies").getAllKeys()){var ally=board.getPlayerTeam(id);if(ally!=null)rows.add(row(id,ally.getDisplayName().getString()));}}
                case "whitelist"->{var list=FactionData.whitelist(server,selected);for(String id:list.getAllKeys())rows.add(row(id,list.getString(id)+" | "+id));}
                case "cities"->{var list=metadata.getCompound("Cities");for(String id:list.getAllKeys()){var city=list.getCompound(id);rows.add(row(id,city.getString("Name")+" | "+city.getString("Dimension")+" | "+city.getInt("X")+", "+city.getInt("Y")+", "+city.getInt("Z")));}}
            }
        }
        rows.sort(Comparator.comparing(r->r.getString("Text"),String.CASE_INSENSITIVE_ORDER));int pages=Math.max(1,(rows.size()+2)/3),page=Math.max(0,Math.min(pages-1,p.page));reply.putInt("Page",page);reply.putInt("Pages",pages);reply.putInt("Count",rows.size());var list=new ListTag();for(var row:rows.subList(page*3,Math.min(rows.size(),page*3+3)))list.add(row);reply.put("Rows",list);
        CHANNEL.send(PacketDistributor.PLAYER.with(()->admin),new Reply(reply));
    }
    private static CompoundTag row(String id,String text){var r=new CompoundTag();r.putString("Id",id);r.putString("Text",text);return r;}
}
