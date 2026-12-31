package net.satinmeat750112.armsandarmistice.admin;
import java.util.*;
import java.nio.file.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.stats.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
@Mod.EventBusSubscriber(modid="arms_and_armistice",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class PlayerAdminNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("arms_and_armistice","player_admin"),()->"1","1"::equals,"1"::equals);
    private record Request(String action,String target,String value,String search,int page){}
    private record Reply(CompoundTag data){}
    public static CompoundTag state=new CompoundTag();
    public static void send(String action,String target,String value,String search,int page){CHANNEL.sendToServer(new Request(action,target,value,search,page));}
    @SubscribeEvent public static void setup(FMLCommonSetupEvent event){event.enqueueWork(()->{
        CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER).encoder((p,b)->{b.writeUtf(p.action,24);b.writeUtf(p.target,36);b.writeUtf(p.value,256);b.writeUtf(p.search,64);b.writeVarInt(p.page);})
        .decoder(b->new Request(b.readUtf(24),b.readUtf(36),b.readUtf(256),b.readUtf(64),b.readVarInt()))
        .consumerMainThread((p,c)->{var admin=c.get().getSender();if(admin!=null&&admin.hasPermissions(2))handle(admin,p);c.get().setPacketHandled(true);}).add();
        CHANNEL.messageBuilder(Reply.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder((p,b)->b.writeNbt(p.data)).decoder(b->new Reply(b.readNbt()))
        .consumerMainThread((p,c)->{state=p.data==null?new CompoundTag():p.data;DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->PlayerManagementScreen::refreshOpen);c.get().setPacketHandled(true);}).add();
    });}
    private static Map<UUID,GameProfile> roster(MinecraftServer server)throws Exception{
        Map<UUID,GameProfile> result=new HashMap<>();Path dir=server.getWorldPath(LevelResource.PLAYER_DATA_DIR);
        if(Files.isDirectory(dir))try(var paths=Files.list(dir)){paths.filter(p->p.getFileName().toString().endsWith(".dat")).forEach(p->{try{UUID id=UUID.fromString(p.getFileName().toString().replace(".dat",""));GameProfile profile=server.getProfileCache().get(id).orElse(new GameProfile(id,id.toString()));result.put(id,profile);}catch(IllegalArgumentException ignored){}});}
        Path bans=net.minecraft.server.players.PlayerList.USERBANLIST_FILE.toPath();
        if(Files.exists(bans))try(var reader=Files.newBufferedReader(bans)){
            for(var value:com.google.gson.JsonParser.parseReader(reader).getAsJsonArray())try{
                var entry=value.getAsJsonObject();var profile=new GameProfile(UUID.fromString(entry.get("uuid").getAsString()),entry.get("name").getAsString());
                if(server.getPlayerList().getBans().isBanned(profile))result.put(profile.getId(),profile);
            }catch(IllegalArgumentException ignored){}
        }
        for(var p:server.getPlayerList().getPlayers())result.put(p.getUUID(),p.getGameProfile());for(var level:server.getAllLevels())for(var entity:level.getAllEntities())if(!(entity instanceof net.minecraft.world.entity.player.Player)&&entity.hasCustomName())result.put(entity.getUUID(),new GameProfile(entity.getUUID(),entity.getName().getString()));return result;
    }
    private static void handle(ServerPlayer admin,Request request){
        var server=admin.server;var reply=new CompoundTag();reply.putString("Search",request.search);reply.putString("Target",request.target);
        try{
            var all=roster(server);UUID id=request.target.isBlank()?null:UUID.fromString(request.target);GameProfile profile=id==null?null:all.get(id);
            var entity=id==null?null:NamedEntityAdmin.find(server,id);
            if(entity!=null && !request.action.equals("list") && !request.action.equals("banned_list") && !request.action.equals("view")){NamedEntityAdmin.action(admin,entity,request.action,request.value);reply.putString("Message","Entity action completed: "+request.action);}
            else if(profile!=null && !request.action.equals("list") && !request.action.equals("banned_list") && !request.action.equals("view")){
                var target=server.getPlayerList().getPlayer(id);var data=PlayerAdminData.get(server);
                switch(request.action){
                    case "kick"->{if(target==null)throw new IllegalArgumentException("Player is offline.");target.connection.disconnect(Component.literal(reason(request.value,"Kicked by an administrator")));}
                    case "ban"->{server.getPlayerList().getBans().add(new UserBanListEntry(profile,new Date(),admin.getGameProfile().getName(),null,reason(request.value,"Banned by an administrator")));if(target!=null)target.connection.disconnect(Component.literal(reason(request.value,"Banned by an administrator")));}
                    case "unban"->server.getPlayerList().getBans().remove(profile);
                    case "freeze"->{if(!data.frozen.add(id))data.frozen.remove(id);data.setDirty();}
                    case "leader"->FactionData.assignLeader(admin,request.value,id,profile.getName());
                    case "faction_remove"->{server.getScoreboard().removePlayerFromTeam(profile.getName());data.leaders.entrySet().removeIf(e->e.getValue().equals(id));data.setDirty();}
                    case "clear"->{if(target!=null){target.containerMenu.setCarried(ItemStack.EMPTY);target.getInventory().clearContent();target.closeContainer();target.getInventory().clearContent();target.getEnderChestInventory().clearContent();target.inventoryMenu.setCarried(ItemStack.EMPTY);target.getInventory().setChanged();target.inventoryMenu.broadcastChanges();}else{
                        Path file=server.getWorldPath(LevelResource.PLAYER_DATA_DIR).resolve(id+".dat");var tag=NbtIo.readCompressed(file.toFile());tag.put("Inventory",new ListTag());tag.put("EnderItems",new ListTag());Path tmp=file.resolveSibling(id+".admin.tmp");NbtIo.writeCompressed(tag,tmp.toFile());Files.copy(file,file.resolveSibling(id+".admin-backup.dat"),StandardCopyOption.REPLACE_EXISTING);Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);
                    }}
                    default->throw new IllegalArgumentException("Unknown action.");
                }
                reply.putString("Message","Completed: "+request.action+" for "+profile.getName());
                com.mojang.logging.LogUtils.getLogger().info("Admin {} performed {} on {} ({})",admin.getGameProfile().getName(),request.action,profile.getName(),id);
            }
            String search=request.search.toLowerCase(Locale.ROOT);var filtered=all.values().stream().filter(p->!request.action.equals("banned_list")||server.getPlayerList().getBans().isBanned(p)).filter(p->p.getName().toLowerCase(Locale.ROOT).contains(search)||p.getId().toString().contains(search)).sorted(Comparator.comparing(GameProfile::getName,String.CASE_INSENSITIVE_ORDER)).toList();
            int pages=Math.max(1,(filtered.size()+5)/6),page=Math.max(0,Math.min(pages-1,request.page));reply.putInt("Page",page);reply.putInt("Pages",pages);reply.putInt("Total",filtered.size());
            var list=new ListTag();for(var p:filtered.subList(page*6,Math.min(filtered.size(),page*6+6))){var t=new CompoundTag();t.putUUID("Id",p.getId());t.putString("Name",p.getName());t.putBoolean("Online",server.getPlayerList().getPlayer(p.getId())!=null);t.putBoolean("Entity",NamedEntityAdmin.find(server,p.getId())!=null);t.putBoolean("Banned",server.getPlayerList().getBans().isBanned(p));list.add(t);}reply.put("Players",list);
            var teams=new ListTag();var teamLabels=new CompoundTag();var teamLeaders=new CompoundTag();
            var factions=server.getScoreboard().getPlayerTeams().stream().sorted(Comparator.comparing(t->t.getDisplayName().getString(),String.CASE_INSENSITIVE_ORDER)).toList();
            for(var team:factions){FactionData.get(server).metadata(team.getName());teams.add(StringTag.valueOf(team.getName()));teamLabels.putString(team.getName(),team.getDisplayName().getString());
                UUID leader=PlayerAdminData.get(server).leaders.get(team.getName());String label="None";
                if(leader!=null){var leaderEntity=NamedEntityAdmin.find(server,leader);label=leaderEntity!=null?leaderEntity.getName().getString():server.getProfileCache().get(leader).map(GameProfile::getName).orElse(leader.toString());}
                teamLeaders.putString(team.getName(),label);
            }
            reply.put("Teams",teams);reply.put("TeamLabels",teamLabels);reply.put("TeamLeaders",teamLeaders);
            if(profile!=null){if(entity!=null && !entity.isRemoved())reply.put("Detail",NamedEntityAdmin.detail(server,entity));else if(entity==null)reply.put("Detail",detail(server,profile));}
        }catch(Exception e){reply.putString("Message","Unable to complete: "+Objects.toString(e.getMessage(),"unknown error"));com.mojang.logging.LogUtils.getLogger().warn("Player admin request failed",e);}
        CHANNEL.send(PacketDistributor.PLAYER.with(()->admin),new Reply(reply));
    }
    private static String reason(String text,String fallback){return text.isBlank()?fallback:text;}
    private static CompoundTag detail(MinecraftServer server,GameProfile profile)throws Exception{
        var result=new CompoundTag();var id=profile.getId();var p=server.getPlayerList().getPlayer(id);CompoundTag raw;
        if(p!=null){raw=new CompoundTag();p.saveWithoutId(raw);}else {Path file=server.getWorldPath(LevelResource.PLAYER_DATA_DIR).resolve(id+".dat");raw=Files.exists(file)?NbtIo.readCompressed(file.toFile()):new CompoundTag();}
        result.putString("Name",profile.getName());result.putUUID("Id",id);result.putBoolean("Online",p!=null);result.putBoolean("Frozen",PlayerAdminData.get(server).frozen.contains(id));result.putBoolean("Banned",server.getPlayerList().getBans().isBanned(profile));
        result.put("Inventory",raw.getList("Inventory",10));result.put("EnderItems",raw.getList("EnderItems",10));result.putFloat("Health",raw.getFloat("Health"));result.putInt("Food",raw.getInt("foodLevel"));result.putInt("XP",raw.getInt("XpLevel"));result.putString("Dimension",raw.getString("Dimension"));result.put("Pos",raw.getList("Pos",6));
        if(p!=null&&!p.containerMenu.getCarried().isEmpty())result.put("Cursor",p.containerMenu.getCarried().save(new CompoundTag()));
        var team=server.getScoreboard().getPlayersTeam(profile.getName());result.putString("FactionId",team==null?"":team.getName());result.putString("Faction",team==null?"None":team.getDisplayName().getString());result.putBoolean("Leader",team!=null&&id.equals(PlayerAdminData.get(server).leaders.get(team.getName())));
        var stats=p!=null?p.getStats():new ServerStatsCounter(server,server.getWorldPath(LevelResource.PLAYER_STATS_DIR).resolve(id+".json").toFile());
        result.putInt("Deaths",stats.getValue(Stats.CUSTOM.get(Stats.DEATHS)));result.putInt("Kills",stats.getValue(Stats.CUSTOM.get(Stats.PLAYER_KILLS)));result.putInt("MobKills",stats.getValue(Stats.CUSTOM.get(Stats.MOB_KILLS)));result.putInt("PlayTicks",stats.getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)));return result;
    }
}
