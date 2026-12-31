package net.satinmeat750112.armsandarmistice.war;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.satinmeat750112.armsandarmistice.admin.*;
import net.satinmeat750112.armsandarmistice.claims.*;
import static net.satinmeat750112.armsandarmistice.war.WarData.*;

final class Diplomacy {
    final MinecraftServer server;
    final WarData db;
    final Store d;
    Diplomacy(MinecraftServer s){server=s;db=get(s);d=db.data;}
    boolean exists(String id){return server.getScoreboard().getPlayerTeam(id)!=null;}
    Set<String> group(String id){
        var result=new TreeSet<String>();result.add(id);
        var pending=new ArrayDeque<String>();pending.add(id);
        while(!pending.isEmpty()){
            var allies=FactionData.get(server).metadata(pending.remove()).getCompound("Allies");
            for(String f:allies.getAllKeys())if(exists(f)&&result.add(f))pending.add(f);
        }
        return result;
    }
    String chief(String id){
        var all=group(id);String candidate=d.leaders.get(id);
        return candidate!=null&&all.contains(candidate)?candidate:all.iterator().next();
    }
    void lead(String id,String leader){
        var members=group(id);check(members.contains(leader),"Choose an alliance member.");
        for(String f:members)d.leaders.put(f,leader);
        db.setDirty();
    }
    void add(String id,String target){
        check(exists(id)&&exists(target)&&!id.equals(target)&&group(target).size()==1,"Select an independent faction.");
        String boss=chief(id);
        for(String member:group(id)){
            check(db.find(member)==null||db.find(member)!=db.find(target),"Already in the same war.");
        }
        for(String member:group(id))FactionData.get(server).alliance(member,target,true);
        lead(id,boss);
        d.invitations.remove(target);d.invitations.values().removeIf(target::equals);
    }
    void remove(String id){
        var members=group(id);
        for(String member:members)if(!id.equals(member))FactionData.get(server).alliance(id,member,false);
        d.leaders.remove(id);d.invitations.values().removeIf(id::equals);
        for(var w:d.wars)for(var f:List.of(w.a,w.b)){
            if(f.id.equals(id))f.allies.clear();else f.allies.remove(id);
        }
        db.setDirty();
    }
    void pact(String x,String y,boolean enable){
        check(exists(x)&&exists(y)&&!x.equals(y),"Select two factions.");
        for(String id:List.of(x,y)){
            var set=d.pacts.computeIfAbsent(id,k->new HashSet<>());
            String other=id.equals(x)?y:x;
            if(enable)set.add(other);else set.remove(other);
        }
        db.setDirty();
    }
    Set<String> eligible(Battle w,Front f){
        var all=group(f.id);all.remove(f.id);
        if(f==w.b)all.addAll(d.pacts.getOrDefault(f.id,Set.of()));
        all.removeIf(x->!exists(x)||w.other(f).member(x));
        return all;
    }
    void call(Battle w,Front f){
        for(String x:eligible(w,f))if(!f.excluded.contains(x)&&db.find(x)==null)f.allies.add(x);
    }
    Battle declare(String x,String y,boolean admin){
        check(exists(x)&&exists(y)&&!group(x).contains(y),"Choose an existing non-allied opponent.");
        check(db.find(x)==null&&db.find(y)==null,"A faction is already deployed.");
        check(admin||!d.disabled.contains("declare"),"Declarations disabled.");
        var w=new Battle(x,y);d.wars.add(w);
        call(w,w.b);call(w,w.a);db.setDirty();
        WarData.notify(server,w,x+" declared war on "+y+". Awaiting setup.");
        return w;
    }
    void leader(ServerPlayer p){
        check(!team(p).isBlank()&&PublicFactions.isLeader(p,team(p)),"Faction leader required.");
    }
    void action(ServerPlayer p,String op,String value){
        leader(p);String id=team(p);
        if(op.equals("declare")){
            String other=server.getScoreboard().getPlayerTeams().stream()
                .filter(t->t.getName().equalsIgnoreCase(value)||t.getDisplayName().getString().equalsIgnoreCase(value))
                .map(t->t.getName()).findFirst().orElse("");
            declare(id,other,false);return;
        }
        var w=db.find(id);
        check(w!=null&&(id.equals(w.a.id)||id.equals(w.b.id)),"Only the two principal leaders can do this.");
        String rule=op.equals("accept")||op.equals("deny")?"recovery":op;
        check(!d.disabled.contains(rule)&&!w.disabled.contains(rule),"Disabled by the administrator.");
        check(w.state==State.ACTIVE,"No active battle.");
        String text=id+" requested "+op;
        switch(op){
            case "ceasefire","surrender" -> w.pause(text);
            case "retreat" -> {if(!w.naval.isEmpty())w.finish(text);else if(id.equals(w.a.id))w.flip();else w.capture();}
            case "reinforce" -> {
                check(w.naval.isEmpty()&&id.equals(w.a.id),"Land attacker only.");
                w.flip();w.pause(text);w.state=State.REINFORCE;w.seconds=600;
            }
            case "raid" -> {
                check(!value.isBlank()&&value.length()<=100,"Use /raid <target>.");
                check(!w.side(id).raided,"Raid already used.");
                w.side(id).raided=true;text+=" on "+value;w.pause(text);
            }
            case "recovery" -> {check(w.offer.isEmpty(),"Offer already pending.");w.offer=id;text+=". Opposing leader can /accept or /deny.";}
            case "accept","deny" -> {
                check(!w.offer.isEmpty()&&!w.offer.equals(id),"No opposing offer.");
                w.offer="";text=id+" "+(op.equals("accept")?"accepted":"denied")+" recovery.";
                if(op.equals("accept")){w.pause(text);w.state=State.RECOVERY;w.seconds=300;}
            }
            default -> throw new IllegalArgumentException("Unknown action.");
        }
        db.setDirty();WarData.notify(server,w,text+" | "+w.status());
    }
}
