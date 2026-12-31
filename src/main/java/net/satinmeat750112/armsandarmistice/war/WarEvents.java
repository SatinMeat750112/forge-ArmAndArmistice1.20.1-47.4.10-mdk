package net.satinmeat750112.armsandarmistice.war;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.satinmeat750112.armsandarmistice.admin.*;
import net.satinmeat750112.armsandarmistice.claims.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraft.commands.Commands;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import com.mojang.brigadier.arguments.StringArgumentType;
import static net.satinmeat750112.armsandarmistice.war.WarData.*;

@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class WarEvents {
    static void say(ServerPlayer p,String text){p.sendSystemMessage(Component.literal(text));}
    public static int run(ServerPlayer p,String action,String value){
        try{new Diplomacy(p.server).action(p,action,value);return 1;}
        catch(IllegalArgumentException e){say(p,e.getMessage());return 0;}
    }
    public static boolean recovery(ServerPlayer p){
        var w=get(p.server).find(team(p));
        return w!=null&&!w.offer.isEmpty()&&!team(p).equals(w.offer)&&PublicFactions.isLeader(p,team(p));
    }
    @SubscribeEvent public static void ceasefire(LivingAttackEvent event){
        if(!(event.getEntity() instanceof ServerPlayer victim)||
           !(event.getSource().getEntity() instanceof ServerPlayer attacker)||attacker==victim)return;
        var db=get(victim.server);var w=db.find(team(victim));
        if(w==null||w.state==State.ACTIVE||w.side(team(attacker))!=w.other(w.side(team(victim))))return;
        for(var battle:db.data.wars)for(var entry:battle.skirmishes.entrySet())
            if(entry.getValue()&&inside(db.data.rings.get(entry.getKey()),victim))return;
        event.setCanceled(true);
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){
        var spawn=Commands.literal("warspawn");
        for(String choice:List.of("primary","secondary"))spawn.then(Commands.literal(choice).executes(c->{
            var p=c.getSource().getPlayerOrException();
            var w=get(p.server).find(team(p));if(w==null)return 0;
            boolean alt=choice.equals("secondary");
            if(alt&&w.side(team(p)).secondary.isEmpty()){say(p,"No secondary spawn set.");return 0;}
            p.getPersistentData().putBoolean("AA_Secondary",alt);say(p,"Next war spawn: "+choice);return 1;
        }));
        e.getDispatcher().register(spawn);
        for(String key:List.of("ceasefire","Ceasefire","retreat","surrender","reinforce","Reinforce","raid","Raid","recovery","deny","declare")){
            String op=key.toLowerCase(Locale.ROOT);
            var root=Commands.literal(key);
            var value=Commands.argument("target",StringArgumentType.greedyString()).executes(c->
                run(c.getSource().getPlayerOrException(),op,StringArgumentType.getString(c,"target")));
            if(op.equals("declare"))root.then(Commands.literal("war").then(value));
            else if(op.equals("raid"))root.then(value);
            else root.executes(c->run(c.getSource().getPlayerOrException(),op,""));
            e.getDispatcher().register(root);
        }
        e.getDispatcher().register(Commands.literal("warstatus").executes(c->{
            var p=c.getSource().getPlayerOrException();var w=get(p.server).find(team(p));
            say(p,w==null?"No current war.":w.status()+" | "+w.reason+" | Objective "+w.objective());return 1;
        }));
        // Explicit integration point for server functions and future content.
        e.getDispatcher().register(Commands.literal("warticket").requires(s->s.hasPermission(2))
            .then(Commands.argument("player",net.minecraft.commands.arguments.EntityArgument.player())
            .then(Commands.argument("category",StringArgumentType.word()).suggests((ctx,b)->net.minecraft.commands.SharedSuggestionProvider.suggest(
                Arrays.stream(Cost.values()).map(Enum::name),b)).executes(c->{
                    var p=net.minecraft.commands.arguments.EntityArgument.getPlayer(c,"player");
                    try{return charge(p,Cost.valueOf(StringArgumentType.getString(c,"category").toUpperCase(Locale.ROOT)))?1:0;}
                    catch(IllegalArgumentException ex){return 0;}
                }))));
    }
    static boolean inside(Zone z,Entity e){return z!=null&&z.contains(dim(e.level()),e.blockPosition());}
    static void step(MinecraftServer server,WarData db,Battle w){
        if(w.state==State.SETUP||w.state==State.CEASEFIRE||w.state==State.RESET)return;
        var d=db.data;
        if(!w.valid(d)){w.pause("Missing capture rings");return;}
        if(w.state!=State.ACTIVE){
            if(--w.seconds<=0)w.begin(d,0);
            else if(w.seconds%30==0||w.seconds<=5)WarData.notify(server,w,w.status());
            return;
        }
        for(var it=w.targets.iterator();it.hasNext();){
            var t=it.next();
            for(var level:server.getAllLevels())if(dim(level).equals(t.dimension)){
                var pos=BlockPos.of(t.pos);
                if(level.hasChunkAt(pos)&&level.getBlockState(pos).isAir()){
                    Front recipient=w.other(w.side(t.owner));
                    recipient.tickets=Math.min(100000000,recipient.tickets+t.value);
                    WarData.notify(server,w,recipient.id+" gained "+t.value+" tickets for "+pos.toShortString());
                    it.remove();
                }
                break;
            }
        }
        var z=d.rings.get(w.objective());int a=0,b=0;
        for(var p:server.getPlayerList().getPlayers()){
            if(!p.isAlive()||p.isSpectator()||!inside(z,p))continue;
            var f=w.side(team(p));if(f==w.a)a++;if(f==w.b)b++;
        }
        String previous=w.objective();
        w.advance(a,b);
        if(!previous.equals(w.objective()))WarData.notify(server,w,"Captured "+z.name+". Next "+w.objective());
        for(var p:server.getPlayerList().getPlayers())if(w.side(team(p))!=null&&w.state==State.ACTIVE){
            var active=d.rings.get(w.objective());
            p.displayClientMessage(Component.literal((w.finalStand()?"Last stand | ":"")+active.label()+" | "+w.status()),true);
        }
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event){
        if(event.phase!=TickEvent.Phase.END||event.getServer().getTickCount()%20!=0)return;
        var server=event.getServer();var db=get(server);
        for(var w:db.data.wars){
            var before=w.state;int progress=w.progress,seconds=w.seconds,targets=w.targets.size();
            if(server.getScoreboard().getPlayerTeam(w.a.id)==null||server.getScoreboard().getPlayerTeam(w.b.id)==null){
                if(w.state!=State.CEASEFIRE)w.pause("Missing faction");
            }else step(server,db,w);
            if(w.state!=before)WarData.notify(server,w,w.status()+" "+w.reason);
            if(before!=w.state||progress!=w.progress||seconds!=w.seconds||targets!=w.targets.size())db.setDirty();
        }
    }
    static boolean allowed(ServerPlayer p,Cost cost,BlockPos pos){
        var db=get(p.server);var w=db.find(team(p));
        if(w==null||w.state!=State.ACTIVE)return true;
        if(cost==Cost.RESPAWN&&w.side(team(p))==w.b&&!w.bilateral())return true;
        if(w.blocked.contains(cost)||cost==Cost.NPC_BACKUP&&!w.npcs){say(p,"Disabled during battle: "+cost.label());return false;}
        var f=w.side(team(p));
        if(cost!=Cost.RESPAWN&&pos!=null){
            boolean naval=cost.ordinal()>=Cost.SMALL_SHIP.ordinal();
            var zones=naval?List.of(f.navalSpawn):List.of(f.primary,f.secondary);
            if(zones.stream().anyMatch(x->!x.isEmpty())&&zones.stream().noneMatch(x->!x.isEmpty()&&db.data.rings.get(x).contains(dim(p.level()),pos))){
                say(p,"Use your designated spawn zone.");return false;
            }
        }
        return true;
    }
    static void debit(MinecraftServer server,WarData db,Battle w,Front f,Cost cost){
        Front old=w.a;var state=w.state;
        w.spend(f,db.data.prices.getOrDefault(cost,1));db.setDirty();
        if(old!=w.a||state!=w.state)WarData.notify(server,w,w.status()+" "+w.reason);
    }
    public static boolean charge(ServerPlayer p,Cost category){
        if(!allowed(p,category,null))return false;
        var db=get(p.server);var w=db.find(team(p));
        if(w!=null&&w.state==State.ACTIVE)debit(p.server,db,w,w.side(team(p)),category);
        return true;
    }
    public static Cost shipCost(ServerPlayer p,String name){
        return get(p.server).data.ships.get(name.trim().toLowerCase(Locale.ROOT));
    }
    public static boolean allowShip(ServerPlayer p,String name,BlockPos pos){
        var w=get(p.server).find(team(p));
        if(w==null||w.state!=State.ACTIVE)return true;
        var cost=shipCost(p,name);
        if(cost==null){say(p,"Ship Manager must classify this ship class first.");return false;}
        return allowed(p,cost,pos);
    }
    public static void shipSpawned(ServerPlayer p,String name){
        var cost=shipCost(p,name);if(cost!=null)charge(p,cost);
    }
    @SubscribeEvent public static void clone(PlayerEvent.Clone e){
        if(e.getOriginal().getPersistentData().getBoolean("AA_Secondary"))
            e.getEntity().getPersistentData().putBoolean("AA_Secondary",true);
    }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){
        if(e.isEndConquered()||!(e.getEntity() instanceof ServerPlayer p))return;
        var db=get(p.server);var w=db.find(team(p));if(w==null||w.state!=State.ACTIVE)return;
        var f=w.side(team(p));
        if(w.blocked.contains(Cost.RESPAWN)&&(f==w.a||w.bilateral())){
            bench(p);return;
        }
        if(!w.naval.isEmpty()&&!f.navalSpawn.isEmpty())relocate(p,db.data.rings.get(f.navalSpawn));
        else if(!f.primary.isEmpty()||!f.secondary.isEmpty()){
            boolean alt=p.getPersistentData().getBoolean("AA_Secondary");
            if(!relocate(p,db.data.rings.get(alt?f.secondary:f.primary)))relocate(p,db.data.rings.get(alt?f.primary:f.secondary));
        }
        debit(p.server,db,w,f,Cost.RESPAWN);
    }
    static boolean relocate(ServerPlayer p,Zone z){
        if(z==null)return false;
        for(var level:p.server.getAllLevels())if(dim(level).equals(z.dimension)){
            BlockPos at=BlockPos.of(z.anchor);
            if(!level.noCollision(p,p.getBoundingBox().move(at.getX()+.5-p.getX(),at.getY()-p.getY(),at.getZ()+.5-p.getZ())))return false;
            p.teleportTo(level,at.getX()+.5,at.getY(),at.getZ()+.5,p.getYRot(),p.getXRot());return true;
        }
        return false;
    }
    static void bench(ServerPlayer p){
        var tag=p.getPersistentData();
        if(!p.isSpectator()){
            tag.putInt("AA_WarWaiting",p.gameMode.getGameModeForPlayer().getId());
            p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);say(p,"Respawns suspended until enabled or ceasefire.");
        }
    }
    @SubscribeEvent public static void waiting(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||p.tickCount%20!=0||!p.getPersistentData().contains("AA_WarWaiting"))return;
        var db=get(p.server);var w=db.find(team(p));
        if(w!=null&&w.state==State.ACTIVE&&w.blocked.contains(Cost.RESPAWN)&&(w.a.member(team(p))||w.bilateral()))return;
        var tag=p.getPersistentData();p.setGameMode(net.minecraft.world.level.GameType.byId(tag.getInt("AA_WarWaiting")));tag.remove("AA_WarWaiting");
        if(w!=null&&w.state==State.ACTIVE){
            var f=w.side(team(p));String spawn=!w.naval.isEmpty()?f.navalSpawn:p.getPersistentData().getBoolean("AA_Secondary")?f.secondary:f.primary;
            if(!relocate(p,db.data.rings.get(spawn)))relocate(p,db.data.rings.get(f.primary));
            charge(p,Cost.RESPAWN);
        }
    }
}
