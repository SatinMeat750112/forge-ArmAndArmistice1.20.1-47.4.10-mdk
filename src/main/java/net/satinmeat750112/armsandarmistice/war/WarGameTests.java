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
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.minecraft.nbt.CompoundTag;

@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class WarGameTests {
    static Zone ring(){
        Zone z=new Zone();z.dimension="minecraft:overworld";
        for(int[] v:new int[][]{{0,0},{5,0},{5,5},{0,5}})z.corners.add(new BlockPos(v[0],60,v[1]).asLong());
        return z;
    }
    static Battle setup(WarData db){
        var w=new Battle("north","south");db.data.wars.add(w);
        for(var f:List.of(w.a,w.b))for(int i=0;i<3;i++){
            String name=f.id+i;db.data.rings.put(name,ring());f.points.add(name);
        }
        w.duration=2;w.a.start=7;w.b.start=12;return w;
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void warCountdown(GameTestHelper h){
        var db=new WarData();var w=setup(db);String id=w.a.points.remove(2);
        try{w.begin(db.data,2);throw new AssertionError("Countdown without three rings");}catch(IllegalArgumentException expected){}
        w.a.points.add(id);w.begin(db.data,2);
        WarEvents.step(h.getLevel().getServer(),db,w);
        h.assertTrue(w.state==State.COUNTDOWN&&w.seconds==1,"Countdown tick");
        WarEvents.step(h.getLevel().getServer(),db,w);
        h.assertTrue(w.state==State.ACTIVE,"Start at zero");
        db.data.rings.remove(id);WarEvents.step(h.getLevel().getServer(),db,w);
        h.assertTrue(w.state==State.CEASEFIRE,"Missing rings pause battle");h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void warCounterattack(GameTestHelper h){
        var db=new WarData();var w=setup(db);w.begin(db.data,0);
        w.advance(1,1);h.assertTrue(w.progress==0,"Equal teams cannot capture");
        w.advance(2,1);w.advance(0,3);h.assertTrue(w.progress==1,"Retain partial capture");
        w.advance(1,0);h.assertTrue(w.objective().equals("south1"),"Next in order");
        w.advance(2,0);w.spend(w.b,12);h.assertTrue(w.b.tickets==12,"Defender exempt");
        w.spend(w.a,7);h.assertTrue(w.a.id.equals("south")&&w.a.tickets==12&&w.progress==0&&w.objective().equals("south0"),"Counterattack starts at lost ring");
        w.capture();h.assertTrue(w.objective().equals("north0"),"Advance after recovery");
        w.spend(w.a,14);h.assertTrue(w.a.id.equals("north")&&w.a.tickets==7,"Replenish on initiative");h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void warFinalStages(GameTestHelper h){
        var db=new WarData();var w=setup(db);w.b.last="south2";w.begin(db.data,0);
        w.capture();w.capture();h.assertTrue(w.finalStand(),"Last stand");
        w.spend(w.b,12);h.assertTrue(w.state==State.RESET,"Final defender exhausted");
        w=setup(db);w.begin(db.data,0);w.capture();w.capture();w.capture();
        h.assertTrue(w.state==State.RESET&&w.a.tickets==7,"End of points");
        w=setup(db);w.naval="north1";w.begin(db.data,0);
        w.advance(5,0);w.spend(w.a,7);h.assertTrue(w.state==State.RESET&&w.progress==0,"Naval exhaustion");
        h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void warSave(GameTestHelper h){
        var db=new WarData();var w=setup(db);w.begin(db.data,0);w.advance(2,1);
        w.a.allies.add("ally");w.blocked.add(Cost.TANK);db.data.prices.put(Cost.CARRIER,31);
        db=WarData.load(db.save(new CompoundTag()));w=db.find("ally");
        h.assertTrue(w.progress==1&&w.blocked.contains(Cost.TANK)&&db.data.prices.get(Cost.CARRIER)==31,"War state persists");
        var z=db.data.rings.get(w.objective());
        h.assertTrue(z.contains(z.dimension,new BlockPos(3,100,3))&&!z.contains("minecraft:the_nether",new BlockPos(3,100,3))&&!z.contains(z.dimension,new BlockPos(6,60,0)),"Ring membership");
        h.succeed();
    }

    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void warDeploymentsAndPacts(GameTestHelper h){
        var server=h.getLevel().getServer();var board=server.getScoreboard();
        var db=WarData.get(server);Store original=db.data;db.data=new Store();
        String suffix=UUID.randomUUID().toString().substring(0,6);
        String x="A"+suffix,y="B"+suffix,z="C"+suffix;
        var player=new net.minecraftforge.common.util.FakePlayer(h.getLevel(),
            new com.mojang.authlib.GameProfile(UUID.randomUUID(),"war"+suffix));
        var d=new Diplomacy(server);
        try{
            for(String name:List.of(x,y,z))board.addPlayerTeam(name);
            board.addPlayerToTeam(player.getScoreboardName(),board.getPlayerTeam(x));
            d.pact(y,z,true);Battle w=d.declare(x,y,true);
            h.assertTrue(w.side(z)==w.b,"Defensive pact called");
            db.data.rings.put("navy",ring());w.naval="navy";w.begin(db.data,0);
            db.data.prices.put(Cost.TANK,6);
            var tank=net.satinmeat750112.armsandarmistice.entity.ModEntities.MARK_V.get().create(h.getLevel());
            tank.setPos(h.absolutePos(BlockPos.ZERO).getCenter());
            w.blocked.add(Cost.TANK);
            boolean denied=Deployments.placing(player,()->h.getLevel().addFreshEntity(tank));
            h.assertTrue(!denied&&w.a.tickets==100,"Disabled spawns rejected before debit");
            w.blocked.clear();
            var next=net.satinmeat750112.armsandarmistice.entity.ModEntities.MARK_V.get().create(h.getLevel());
            next.setPos(tank.position());
            boolean ok=Deployments.placing(player,()->h.getLevel().addFreshEntity(next));
            next.discard();
            h.assertTrue(ok&&w.a.tickets==94,"One charge per deployment");
            h.assertTrue(WarData.exposed(h.getLevel(),BlockPos.ZERO,x),"Active border override");
            w.pause("test");h.assertTrue(!WarData.exposed(h.getLevel(),BlockPos.ZERO,x),"Ceasefire restores border");
            w.skirmishes.put("navy",true);
            h.assertTrue(WarData.exposed(h.getLevel(),new BlockPos(2,60,2),x),"Skirmish exception");
            db.data.wars.clear();d.add(x,z);h.assertTrue(d.chief(z).equals(x),"Founder leads");
            d.lead(x,z);h.assertTrue(d.chief(x).equals(z),"Transfer alliance leadership");d.remove(z);
            h.assertTrue(!d.group(x).contains(z),"Leave alliance");
        }finally{
            db.data=original;
            for(String name:List.of(x,y,z)){
                if(board.getPlayerTeam(name)!=null)board.removePlayerTeam(board.getPlayerTeam(name));
                FactionData.get(server).delete(name);
            }
        }
        h.succeed();
    }
}
