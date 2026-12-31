package net.satinmeat750112.armsandarmistice.war;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.satinmeat750112.armsandarmistice.admin.*;
import net.satinmeat750112.armsandarmistice.claims.*;
import com.google.gson.Gson;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;
import java.nio.charset.StandardCharsets;

public final class WarData extends SavedData {
    static final Gson JSON=new Gson();
    public enum Cost {
        TANK, ARTILLERY, FIELD_GUN, ARMED_TRUCK, RESPAWN, NPC_BACKUP,
        SMALL_AIRCRAFT, MEDIUM_AIRCRAFT, LARGE_AIRCRAFT, PLANE_NUCLEAR_DROP,
        MISSILE_STRIKE, AIRSHIP, ARMORED_TRAIN, SMALL_SHIP, MEDIUM_SHIP, LARGE_SHIP, CARRIER;
        String label(){return name().replace('_',' ').toLowerCase(Locale.ROOT);}
    }
    enum State { SETUP, COUNTDOWN, ACTIVE, CEASEFIRE, RECOVERY, REINFORCE, RESET }
    static final List<String> ACTIONS=List.of("declare","ceasefire","retreat","surrender","reinforce","raid","recovery");
    static void check(boolean ok,String message){if(!ok)throw new IllegalArgumentException(message);}
    static String team(ServerPlayer p){return p.getTeam()==null?"":p.getTeam().getName();}
    static String dim(Level l){return l.dimension().location().toString();}
    static class Store {
        List<Battle> wars=new ArrayList<>();
        Map<String,Zone> rings=new LinkedHashMap<>();
        Map<String,String> leaders=new HashMap<>(), invitations=new HashMap<>();
        Map<String,Set<String>> pacts=new HashMap<>();
        Map<String,Cost> ships=new LinkedHashMap<>();
        Set<String> disabled=new HashSet<>();
        Map<Cost,Integer> prices=new EnumMap<>(Cost.class);
        int nextRing=1;
    }
    Store data=new Store();
    static WarData load(CompoundTag tag){
        var w=new WarData();
        w.data=JSON.fromJson(new String(tag.getByteArray("wars"),StandardCharsets.UTF_8),Store.class);
        return w;
    }
    public static WarData get(MinecraftServer s){
        return s.overworld().getDataStorage().computeIfAbsent(WarData::load,WarData::new,"aa_wars");
    }
    @Override public CompoundTag save(CompoundTag tag){
        tag.putByteArray("wars",JSON.toJson(data).getBytes(StandardCharsets.UTF_8));return tag;
    }
    static class Zone {
        String dimension,name;
        long anchor;
        List<Long> corners=new ArrayList<>();
        transient RingShape shape;
        RingShape shape(){
            if(shape!=null)return shape;
            Set<Long> edge=new HashSet<>();
            for(int i=0;i<corners.size();i++){
                BlockPos a=BlockPos.of(corners.get(i)),b=BlockPos.of(corners.get((i+1)%corners.size()));
                int dx=b.getX()-a.getX(),dz=b.getZ()-a.getZ();
                check(dx==0||dz==0,"Connect corners along X or Z only.");
                int length=Math.abs(dx)+Math.abs(dz);
                check(length>0&&length<=4096,"Invalid edge length.");
                for(int k=0;k<length;k++)
                    check(edge.add(RingShape.column(a.getX()+k*Integer.signum(dx),a.getZ()+k*Integer.signum(dz))),"Ring crosses itself.");
            }
            return shape=RingShape.enclose(edge);
        }
        boolean contains(String d,BlockPos p){
            if(!dimension.equals(d))return false;
            var s=shape();int x=p.getX()-s.minX(),z=p.getZ()-s.minZ();
            return x>=0&&x<s.width()&&z>=0&&z<s.depth()&&s.cells().get(z*s.width()+x);
        }
        String label(){return name+" @ "+BlockPos.of(anchor).toShortString();}
    }
    static class Target {String dimension,owner; long pos; int value;}
    static class Front {
        String id;
        int start=100,tickets=100;
        List<String> points=new ArrayList<>();
        String last="",primary="",secondary="",navalSpawn="";
        Set<String> allies=new HashSet<>(),excluded=new HashSet<>();
        boolean raided;
        Front(String id){this.id=id;}
        boolean member(String name){return id.equals(name)||allies.contains(name);}
    }
    static class Battle {
        Front a,b;
        State state=State.SETUP;
        String reason="Set three to five rings per faction",naval="",offer="";
        int seconds,progress,duration=60;
        boolean npcs=true,started;
        Set<Cost> blocked=EnumSet.noneOf(Cost.class);
        Set<String> disabled=new HashSet<>();
        Map<String,Boolean> skirmishes=new LinkedHashMap<>();
        List<Target> targets=new ArrayList<>();
        // Number of objectives lost by each original owner.
        Map<String,Integer> taken=new HashMap<>();
        Battle(String x,String y){a=new Front(x);b=new Front(y);}
        Front side(String id){return a.member(id)?a:b.member(id)?b:null;}
        Front other(Front f){return f==a?b:a;}
        int count(Front f){return taken.getOrDefault(f.id,0);}
        boolean recapturing(){return count(a)>0;}
        String objective(){
            if(!naval.isEmpty())return naval;
            if(recapturing())return a.points.get(count(a)-1);
            return count(b)<b.points.size()?b.points.get(count(b)):"";
        }
        boolean finalStand(){return !recapturing()&&!b.last.isEmpty()&&objective().equals(b.last);}
        boolean bilateral(){return !naval.isEmpty()||finalStand();}
        boolean valid(Store store){
            if(!naval.isEmpty())return store.rings.containsKey(naval);
            for(var f:List.of(a,b))
                if(f.points.size()<3||f.points.size()>5||!store.rings.keySet().containsAll(f.points))return false;
            return !objective().isEmpty();
        }
        void pause(String why){
            state=State.CEASEFIRE;seconds=0;offer="";reason=why;
        }
        void begin(Store store,int delay){
            check(state!=State.RESET,"Reset the completed round first.");
            check(valid(store),"Assign 3-5 capture rings per faction or a naval battle ring.");
            if(!started){a.tickets=a.start;b.tickets=b.start;started=true;}
            state=delay>0?State.COUNTDOWN:State.ACTIVE;seconds=delay;offer="";reason="";
        }
        void flip(){
            Front old=a;a=b;b=old;
            a.tickets=a.start;progress=0;offer="";
            if(finalStand())b.tickets=b.start;
        }
        void spend(Front f,int cost){
            if(state!=State.ACTIVE||f==null||f==b&&!bilateral())return;
            f.tickets=Math.max(0,f.tickets-cost);
            if(f.tickets>0)return;
            if(!naval.isEmpty()||f==b){finish("Tickets exhausted by "+f.id);return;}
            flip();
        }
        void finish(String message){pause(message);state=State.RESET;progress=0;}
        void capture(){
            progress=0;offer="";
            if(!naval.isEmpty()){finish("Naval retreat");return;}
            if(recapturing())taken.put(a.id,count(a)-1);
            else taken.put(b.id,count(b)+1);
            if(objective().isEmpty())finish("All objectives taken. Set up another round.");
            else if(finalStand())b.tickets=b.start;
        }
        void advance(int attackers,int defenders){
            if(state==State.ACTIVE&&naval.isEmpty()&&attackers>0&&attackers>=2*defenders&&++progress>=duration)capture();
        }
        String status(){
            return a.id+" "+a.tickets+" vs "+b.id+" "+b.tickets+" | "+state+
                (seconds>0?" "+seconds+"s":"")+(naval.isEmpty()?" | "+(100*progress/duration)+"%":" | Naval");
        }
    }
    Battle find(String id){
        if(id.isEmpty())return null;
        for(var w:data.wars)if(w.side(id)!=null)return w;
        return null;
    }
    public static boolean exposed(Level level,BlockPos pos,String faction){
        if(level.isClientSide||level.getServer()==null)return false;
        var store=get(level.getServer()).data;
        for(var w:store.wars){
            if(w.state==State.ACTIVE&&w.side(faction)!=null)return true;
            for(var e:w.skirmishes.entrySet())if(e.getValue()&&store.rings.get(e.getKey()).contains(dim(level),pos))return true;
        }
        return false;
    }
    static void notify(MinecraftServer server,Battle w,String text){
        for(var p:server.getPlayerList().getPlayers())
            if(p.hasPermissions(2)||w.side(team(p))!=null)p.sendSystemMessage(Component.literal("[War] "+text));
    }
}
