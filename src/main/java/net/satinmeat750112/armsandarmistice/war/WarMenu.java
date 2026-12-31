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
import net.minecraft.nbt.*;
import java.util.function.*;

final class WarMenu {
    record Page(String name,String id){}
    static class Session {
        final boolean admin;
        int tab,serial;
        String war="",faction="",team="";
        Deque<Page> history=new ArrayDeque<>();
        List<String> keys=List.of();
        Session(boolean admin){this.admin=admin;root(0);}
        void root(int index){
            tab=index;history.clear();
            history.push(new Page(admin?List.of("War Manager","War Capture Manager","Ticket Manager","Alliances","Ship Manager").get(index):"Faction alliances",""));
        }
    }
    final ServerPlayer player;
    final Session s;
    final Diplomacy dip;
    final WarData db;
    final Store data;
    final List<Consumer<String>> actions=new ArrayList<>();
    final List<String> keys=new ArrayList<>();
    final ListTag rows=new ListTag();
    String info="",message="";
    WarMenu(ServerPlayer player,Session session){
        this.player=player;s=session;dip=new Diplomacy(player.server);db=dip.db;data=dip.d;
    }
    void add(String label,Runnable action){row(label,null,v->action.run());}
    void row(String label,String value,Consumer<String> action){
        var tag=new CompoundTag();tag.putString("Label",label);tag.putString("Key","r"+rows.size());
        if(value!=null){tag.putBoolean("Input",true);tag.putString("Value",value);}
        rows.add(tag);keys.add(label);actions.add(action);
    }
    void number(String label,int old,int min,IntConsumer change){
        row(label+" | "+old,""+old,text->{
            int n;try{n=Integer.parseInt(text);}catch(Exception e){throw new IllegalArgumentException("Enter a whole number.");}
            check(n>=min&&n<=1000000,"Use "+min+" to 1000000.");change.accept(n);
        });
    }
    void go(String page,String arg){s.history.push(new Page(page,arg));}
    void link(String label,String page,String arg){add(label,()->go(page,arg));}
    void back(){if(s.history.size()>1)s.history.pop();}
    void confirm(String label,Runnable action){
        row(label+" | type YES","",v->{check(v.equals("YES"),"Not confirmed.");action.run();});
    }
    static <T> void toggle(Set<T> set,T key){if(!set.remove(key))set.add(key);}
    void setting(String title,Set<String> disabled,String key){
        add(title+" | "+(disabled.contains(key)?"Disabled":"Enabled"),()->toggle(disabled,key));
    }
    List<String> factions(){return player.server.getScoreboard().getTeamNames().stream().sorted().toList();}
    void refresh(){
        actions.clear();rows.clear();keys.clear();info="";
        try{build();}
        catch(IllegalArgumentException ex){s.root(0);s.war="";actions.clear();rows.clear();keys.clear();build();message=ex.getMessage();}
    }
    CompoundTag handle(WarNetwork.Click click){
        if(!s.team.equals(team(player))){s.team=team(player);if(!s.admin){s.root(0);s.keys=List.of();}}
        String cmd=click.action();
        try{
            if(cmd.equals("back"))back();
            else if(s.admin&&cmd.matches("tab[0-4]"))s.root(cmd.charAt(3)-48);
            else if(cmd.matches("r[0-9]{1,6}")){
                refresh();int index=Integer.parseInt(cmd.substring(1));
                check(click.serial()==s.serial&&index<keys.size()&&s.keys.equals(keys),"Menu changed. Please choose again.");
                actions.get(index).accept(click.value().trim());db.setDirty();
            }
        }catch(IllegalArgumentException e){message=e.getMessage();}
        refresh();s.keys=List.copyOf(keys);
        var out=new CompoundTag();
        out.putString("Page",s.history.peek().toString()+s.war);
        out.putBoolean("Admin",s.admin);out.putBoolean("Back",s.history.size()>1);
        out.putString("Title",s.history.peek().name);out.putInt("Tab",s.tab);
        out.putString("Info",info);out.putString("Message",message);
        out.putInt("Serial",++s.serial);out.put("Rows",rows);return out;
    }
    void build(){
        var page=s.history.peek();String id=page.id;
        if(!s.admin){publicPage();return;}
        check(player.hasPermissions(2),"Operator required.");
        Battle w=db.find(s.war);
        if(w==null&&!data.wars.isEmpty()){w=data.wars.get(0);s.war=w.a.id;}
        if(w!=null)info=w.status();
        switch(page.name){
            case "War Manager" -> {
                link("Active wars ("+data.wars.size()+") / select","Active wars","");
                link("Create war","Choose attacker","");
                link("Global command overrides","Commands","global");
                if(w!=null)war(w);else info="No wars. Choose two independent factions to begin.";
            }
            case "Active wars" -> {
                for(var battle:data.wars)add(battle.status(),()->{s.war=battle.a.id;s.root(0);});
            }
            case "Choose attacker" -> {
                for(String x:factions())if(db.find(x)==null)link(x,"Choose defender",x);
            }
            case "Choose defender" -> {
                for(String y:factions())if(!id.equals(y)&&db.find(y)==null)add(id+" vs "+y,()->{
                    dip.declare(id,y,true);s.war=id;s.root(0);
                });
            }
            case "Commands" -> {
                boolean global=id.equals("global");check(global||w!=null,"No war selected.");
                for(String cmd:ACTIONS)if(global||!cmd.equals("declare"))
                    setting("/"+cmd,global?data.disabled:w.disabled,cmd);
            }
            case "Ticket Manager" -> {
                info="Server-wide costs per deployment";
                for(Cost cost:Cost.values())number(cost.label(),data.prices.getOrDefault(cost,1),0,n->data.prices.put(cost,n));
            }
            case "Ship Manager" -> {
                info="Assign each ship class a ticket category before deployment.";
                for(Cost cost:List.of(Cost.SMALL_SHIP,Cost.MEDIUM_SHIP,Cost.LARGE_SHIP,Cost.CARRIER))
                    row("Assign class name to "+cost.label(),"",v->{check(!v.isBlank()&&v.length()<=64,"Enter a ship class.");data.ships.put(v.toLowerCase(Locale.ROOT),cost);});
                data.ships.forEach((key,cost)->add("Remove "+key+" | "+cost.label(),()->data.ships.remove(key)));
            }
            case "Alliances" -> {
                if(w!=null)link("War participation | "+w.a.id+" vs "+w.b.id,"War alliances","");
                for(String x:factions())link(x+" | Allies "+dip.group(x).stream().filter(y->!y.equals(x)).toList()+" | Pacts "+data.pacts.getOrDefault(x,Set.of()),"Manage alliance",x);
            }
            case "Manage alliance" -> {
                check(dip.exists(id),"Faction no longer exists.");info=id+" | Leader "+dip.chief(id);
                for(String y:factions())if(!id.equals(y)){
                    boolean member=dip.group(id).contains(y),pact=data.pacts.getOrDefault(id,Set.of()).contains(y);
                    add((member?"Kick ":"Add ")+y,()->{if(member)dip.remove(y);else dip.add(id,y);});
                    add((pact?"Delete pact with ":"Create pact with ")+y,()->dip.pact(id,y,!pact));
                    if(member)add("Transfer leadership to "+y,()->dip.lead(id,y));
                }
            }
            case "War Capture Manager" -> {
                link("Capture Ring Tool / saved rings ("+data.rings.size()+")","Capture rings","");
                if(w!=null)capture(w);
                else info="Create a war in War Manager before assigning rings.";
            }
            case "Capture rings" -> rings();
            default -> {check(w!=null,"Select a war first.");subpage(w,page);}
        }
    }
    void war(Battle w){
        if(!w.reason.isEmpty())add(w.reason,()->message=w.reason);
        if(w.state==State.RESET)message="Clear the completed round below to assign new points.";
        if(w.state==State.ACTIVE&&!w.objective().isEmpty())add("Objective | "+data.rings.get(w.objective()).label(),()->message=w.status());
        if(!w.offer.isEmpty())info="Recovery requested by "+w.offer;
        add("Start / resume",()->{w.begin(data,0);WarData.notify(player.server,w,w.status());});
        add("Ceasefire / stop countdown",()->{check(w.state!=State.RESET,"Reset the round first.");w.pause("Admin ceasefire");WarData.notify(player.server,w,w.status());});
        number("Start countdown (seconds)",60,1,n->{check(w.state!=State.ACTIVE,"Pause first.");w.begin(data,n);WarData.notify(player.server,w,w.status());});
        for(var f:List.of(w.a,w.b)){
            number(f.id+" starting tickets",f.start,1,n->{f.start=n;if(!w.started)f.tickets=n;});
            if(w.started)number(f.id+" current tickets",f.tickets,1,n->f.tickets=n);
            if(f.raided)add("Renew raid | "+f.id,()->f.raided=false);
        }
        number("Capture time (seconds)",w.duration,1,n->{w.progress=(int)((long)w.progress*n/w.duration);w.duration=n;});
        link("Deployment switches","Spawn controls","");
        link("Spawn & skirmish zones","Deployment zones","");
        link("Last stands & objectives","War Capture Manager","");
        link("War alliances","War alliances","");
        link("Leader command overrides","Commands","war");
        add("NPCs | "+(w.npcs?"Enabled":"Disabled"),()->w.npcs=!w.npcs);
        if(!w.offer.isEmpty()||w.state==State.RECOVERY)add("Reject recovery",()->{w.offer="";if(w.state==State.RECOVERY)w.begin(data,0);});
        confirm("Clear points for a new round",()->{
            check(w.state!=State.ACTIVE,"Pause first.");w.pause("New round");w.state=State.SETUP;
            w.started=false;w.taken.clear();w.progress=0;w.naval="";
            for(var f:List.of(w.a,w.b)){f.points.clear();f.last="";f.tickets=f.start;}
        });
        confirm("End war",()->{WarData.notify(player.server,w,"War ended: "+w.a.id+" and "+w.b.id);data.wars.remove(w);s.war="";s.root(0);});
    }
    void rings(){
        info="Click aligned corners, then the first again. Shift-click clears.";
        add("Give Capture Ring Tool",()->check(player.addItem(BorderBlocks.CAPTURE_TOOL.get().getDefaultInstance()),"Inventory full."));
        for(var entry:data.rings.entrySet()){
            var z=entry.getValue();String key=entry.getKey();
            row("Rename "+key+" | "+z.label(),z.name,v->{check(!v.isBlank()&&v.length()<=32,"Use 1-32 characters.");z.name=v;});
            confirm("Delete "+key,()->{
                for(var w:data.wars){
                    check(!w.naval.equals(key)&&!w.skirmishes.containsKey(key),"Ring assigned to a battle.");
                    for(var f:List.of(w.a,w.b))check(!f.points.contains(key)&&!List.of(f.primary,f.secondary,f.navalSpawn).contains(key),"Ring assigned to a faction.");
                }
                data.rings.remove(key);
            });
        }
    }
    void capture(Battle w){
        for(var f:List.of(w.a,w.b)){
            link(f.id+" | "+f.points.size()+"/5 capture rings","Order points",f.id);
            link(f.id+" | Naval spawn "+f.navalSpawn,"Naval spawn",f.id);
            number("Target underfoot for "+f.id+" | award",10,1,value->{
                var t=new Target();t.owner=f.id;t.dimension=dim(player.level());t.pos=player.blockPosition().below().asLong();t.value=value;
                check(!player.level().getBlockState(BlockPos.of(t.pos)).isAir(),"Stand on a solid target.");
                check(w.targets.stream().noneMatch(x->x.pos==t.pos&&x.dimension.equals(t.dimension)),"Already marked.");
                w.targets.add(t);
            });
        }
        link("Naval battle | "+(w.naval.isEmpty()?"Off":w.naval),"Naval battle","");
        for(var t:w.targets)add("Remove "+t.owner+" target "+BlockPos.of(t.pos).toShortString()+" | "+t.value,()->w.targets.remove(t));
    }
    void editable(Battle w){check(!w.started&&(w.state==State.SETUP||w.state==State.CEASEFIRE),"Clear the round in War Manager before changing objectives.");}
    void points(Battle w,Front f){
        info=f.id+" | 3-5 in order. Last stand stays last.";
        link("Add ring","Add point",f.id);
        for(int i=0;i<f.points.size();i++){
            int index=i;String r=f.points.get(i);
            String label=(i+1)+". "+r+" "+data.rings.get(r).name;
            boolean last=f.last.equals(r);
            if(i>0&&!last)add(label+" | Move up",()->{editable(w);Collections.swap(f.points,index,index-1);});
            add(label+(last?" | Clear last stand":" | Make last stand"),()->{
                editable(w);f.last=last?"":r;if(!last){f.points.remove(r);f.points.add(r);}
            });
            add(label+" | Remove",()->{editable(w);f.points.remove(r);if(last)f.last="";});
        }
    }
    void subpage(Battle w,Page page){
        var f=w.side(page.id);
        switch(page.name){
            case "Spawn controls" -> {
                for(var cost:Cost.values())add(cost.label()+" | "+(w.blocked.contains(cost)?"Blocked":"Allowed"),()->toggle(w.blocked,cost));
            }
            case "War alliances" -> {
                for(var side:List.of(w.a,w.b))link(side.id+" | "+side.allies,"Call allies",side.id);
            }
            case "Call allies" -> {
                check(f!=null,"Faction missing.");info="Participation for "+f.id;
                var pool=dip.eligible(w,f);pool.addAll(f.allies);
                for(String x:pool)add(x+(f.allies.contains(x)?" | Deployed":f.excluded.contains(x)?" | Blocked":" | Available"),()->{
                    if(f.allies.remove(x))f.excluded.add(x);
                    else{check(db.find(x)==null,"Already deployed.");f.excluded.remove(x);f.allies.add(x);}
                });
            }
            case "Deployment zones" -> {
                for(var side:List.of(w.a,w.b)){
                    link(side.id+" | Primary "+side.primary,"Primary spawn",side.id);
                    link(side.id+" | Secondary "+side.secondary,"Secondary spawn",side.id);
                }
                link("Add skirmish zone","Skirmish","");
                add("Disable all skirmishes",()->w.skirmishes.replaceAll((k,v)->false));
                w.skirmishes.forEach((k,v)->{
                    add(data.rings.get(k).label()+" | "+(v?"Open":"Disabled"),()->w.skirmishes.put(k,!v));
                    add("Remove skirmish "+k,()->w.skirmishes.remove(k));
                });
            }
            case "Order points" -> {check(f!=null,"Faction missing.");points(w,f);}
            case "Add point","Primary spawn","Secondary spawn","Naval spawn","Naval battle","Skirmish" -> {
                info=page.name+" | "+page.id+" | First corner is the spawn anchor";
                if(!page.name.equals("Add point")&&!page.name.equals("Skirmish"))add("Clear assignment",()->assign(w,f,page.name,""));
                data.rings.forEach((k,z)->add(k+" | "+z.label()+" | "+z.dimension,()->assign(w,f,page.name,k)));
            }
            default -> throw new IllegalArgumentException("Choose a tab.");
        }
    }
    void assign(Battle w,Front f,String mode,String id){
        switch(mode){
            case "Add point" -> {
                editable(w);check(f!=null&&f.points.size()<5,"Maximum five points.");
                check(!w.a.points.contains(id)&&!w.b.points.contains(id),"Already assigned.");
                f.points.add(f.points.size()-(f.last.isEmpty()?0:1),id);
            }
            case "Naval battle" -> {editable(w);w.naval=id;}
            case "Skirmish" -> w.skirmishes.put(id,true);
            case "Primary spawn" -> f.primary=id;
            case "Secondary spawn" -> f.secondary=id;
            case "Naval spawn" -> f.navalSpawn=id;
        }
        back();
    }
    void publicPage(){
        String id=team(player);
        if(id.isEmpty()){info="Join a faction to participate.";return;}
        var group=dip.group(id);String chief=dip.chief(id);
        info=id+" | Alliance leader: "+chief;
        boolean leader=PublicFactions.isLeader(player,id);
        var w=db.find(id);
        if(w!=null)add(w.status(),()->message=w.reason);
        for(String member:group)add(member+(member.equals(chief)?" (leader)":""),()->message="Allied faction: "+member);
        for(String pact:data.pacts.getOrDefault(id,Set.of()))add("Defensive pact | "+pact,()->message=pact);
        if(!leader){message="Only faction leaders can manage alliances.";return;}
        String from=data.invitations.get(id);
        if(from!=null){
            add("Accept invitation from "+from,()->{check(dip.exists(from)&&dip.chief(from).equals(from),"Offer no longer valid.");dip.add(from,id);});
            add("Deny invitation from "+from,()->data.invitations.remove(id));
        }
        confirm("Disband my faction "+id,()->{
            check(db.find(id)==null,"End war participation first.");
            dip.remove(id);
            for(String other:new HashSet<>(data.pacts.getOrDefault(id,Set.of())))if(dip.exists(other))dip.pact(id,other,false);
            data.invitations.remove(id);
            PublicFactions.disbandOwn(player,id);
            s.root(0);
        });
        if(group.size()>1)confirm("Leave alliance",()->dip.remove(id));
        if(w!=null&&w.side(id).id.equals(id)&&!w.a.id.isEmpty())
            add("Call eligible allies",()->{dip.call(w,w.side(id));message="Eligible allies called.";});
        if(id.equals(chief)){
            if(group.size()>1)confirm("Disband alliance",()->{for(String member:group)dip.remove(member);});
            for(String target:factions())if(!target.equals(id)){
                if(group.contains(target)){
                    add("Transfer leadership to "+target,()->dip.lead(id,target));
                    confirm("Kick "+target,()->dip.remove(target));
                }else{
                    if(id.equals(data.invitations.get(target)))add("Withdraw invitation to "+target,()->data.invitations.remove(target));
                    else if(dip.group(target).size()==1)add("Propose alliance to "+target,()->{
                        check(!data.invitations.containsKey(target),"Faction has a pending proposal.");
                        data.invitations.put(target,id);message="Invitation sent.";
                        for(var p:player.server.getPlayerList().getPlayers())if(team(p).equals(target))
                            WarEvents.say(p,id+" proposed an alliance. Open /factionmenu > Alliances.");
                    });
                    if(w==null)confirm("Declare war on "+target,()->dip.declare(id,target,false));
                }
            }
        }
    }
}
