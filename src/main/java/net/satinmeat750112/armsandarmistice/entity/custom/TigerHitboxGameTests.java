package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class TigerHitboxGameTests {
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void namedPlatesFollowPose(GameTestHelper h) {
        var tank=(TigerH1Var2Entity)ModEntities.TIGER_H1_VAR2.get().create(h.getLevel());
        tank.setPos(10,20,30);
        h.assertTrue(PanzerIVHitboxes.applies(tank),"Tiger uses element armor");
        var original=PanzerIVHitboxes.boxes(tank);
        h.assertTrue(original.stream().filter(b->b.element().name().contains("armor")).count()==104,"All 104 authored armor plates imported");
        h.assertTrue(original==PanzerIVHitboxes.boxes(tank),"Unchanged pose reuses cache");
        var hull=original.stream().filter(b->b.element().motion().equals("hull")).findFirst().orElseThrow();
        var turret=original.stream().filter(b->b.element().motion().equals("turret")).findFirst().orElseThrow();
        tank.setTurretYaw(60);
        var turned=PanzerIVHitboxes.boxes(tank);
        h.assertTrue(turned!=original,"Turret rotation invalidates cache");
        h.assertTrue(turned.get(original.indexOf(hull)).center().distanceTo(hull.center())<1e-8,"Hull stays fixed during traverse");
        h.assertTrue(turned.get(original.indexOf(turret)).center().distanceTo(turret.center())>.01,"Turret plates follow traverse");
        tank.setYRot(90); tank.setChassisRoll(7);
        for(var box:PanzerIVHitboxes.boxes(tank).stream().filter(b->b.element().name().contains("armor")).toList()) {
            h.assertTrue(PanzerIVHitboxes.contains(tank,box.element().part(),box.center()),"Rotated plate contains center");
            var axis=box.axes()[0].scale(box.element().half()[0]+.1);
            h.assertTrue(PanzerIVHitboxes.trace(tank,box.center().subtract(axis),box.center().add(axis)).isPresent(),"Rotated plate intercepts ray");
            h.assertTrue(box.element().mm()==20 || box.element().mm()==80 || box.element().mm()==100,"Uses existing Tiger armor thicknesses");
        }
        tank.discard(); h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void namedPlatesAreSolid(GameTestHelper h) throws Exception {
        var tank=(TigerH1Var2Entity)ModEntities.TIGER_H1_VAR2.get().create(h.getLevel());
        var method=KubelwagenCollision.class.getDeclaredMethod("boxes",net.minecraft.world.entity.Entity.class);
        method.setAccessible(true);
        var boxes=(java.util.List<?>)method.invoke(null,tank);
        h.assertTrue(boxes.size()==PanzerIVHitboxes.boxes(tank).size() && boxes.size()>104,"Entity collision includes armor and component elements");
        h.assertTrue(boxes==method.invoke(null,tank),"Solid collision geometry is cached");
        tank.discard(); h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void tracksLoopInBothDirections(GameTestHelper h){
        for(boolean right:new boolean[]{false,true}){
            String prefix=right?"rt":"lt";double length=TigerTrackMotion.length(right),step=length/50;
            for(int i=1;i<=50;i++){
                String name=prefix+i;var b=TigerTrackMotion.BONES.get(name);
                h.assertTrue(TigerTrackMotion.point(name,b.center(),0).distanceTo(b.center())<1e-7,"Rest pose matches source");
                h.assertTrue(TigerTrackMotion.point(name,b.center(),step).distanceTo(TigerTrackMotion.BONES.get(prefix+(i%50+1)).center())<1e-7,"Forward advances to next link including 50 to 1");
                h.assertTrue(TigerTrackMotion.point(name,b.center(),-step).distanceTo(TigerTrackMotion.BONES.get(prefix+((i+48)%50+1)).center())<1e-7,"Reverse advances to previous link including 1 to 50");
                h.assertTrue(TigerTrackMotion.point(name,b.pivot(),length).distanceTo(b.pivot())<1e-7,"Full circuit returns to identical pose");
            }
        }
        for(var entry:TigerTrackMotion.BONES.entrySet())if(!entry.getValue().link()){
            var b=entry.getValue();var bottom=b.pivot().add(0,-b.radius(),0);
            h.assertTrue(TigerTrackMotion.point(entry.getKey(),bottom,.01).z<bottom.z,"Wheel contact travels in the same direction as the lower belt");
        }
        h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void movingTracksUpdateElementCollision(GameTestHelper h) throws Exception {
        var world=PanzerIVHitboxes.class.getDeclaredMethod("world",M4ShermanEntity.class,net.minecraft.world.phys.Vec3.class,String.class);world.setAccessible(true);
        var tank=(TigerH1Var2Entity)ModEntities.TIGER_H1_VAR2.get().create(h.getLevel());var before=PanzerIVHitboxes.boxes(tank);
        tank.advanceTracks(.12,0);var after=PanzerIVHitboxes.boxes(tank);
        h.assertTrue(before!=after,"Belt movement invalidates hitbox cache without hull movement");
        for(int i=0;i<before.size();i++){
            var box=before.get(i);String name=box.element().motion();
            if(TigerTrackMotion.BONES.containsKey(name)){
                var bone=TigerTrackMotion.BONES.get(name);var expected=TigerTrackMotion.point(name,box.element().center(),tank.trackDistance(bone.right(),1));
                var reference=(net.minecraft.world.phys.Vec3)world.invoke(null,tank,expected,"hull");h.assertTrue(after.get(i).center().distanceTo(reference)<1e-6,"Moving element follows common render pose: "+name+" actual "+after.get(i).center()+" expected "+reference);
            }
        }
        float left=tank.trackDistance(false,1),right=tank.trackDistance(true,1);tank.advanceTracks(0,.1);
        h.assertTrue(tank.trackDistance(false,1)<left&&tank.trackDistance(true,1)>right,"Pivot turn runs belts in opposite directions");
        h.assertTrue(PanzerIVHitboxes.boxes(tank)==PanzerIVHitboxes.boxes(tank),"Stationary pose keeps cache");tank.discard();h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void riderMovementBetweenTicksAnimates(GameTestHelper h){
        var tank=(TigerH1Var2Entity)ModEntities.TIGER_H1_VAR2.get().create(h.getLevel());
        tank.setNoAi(true);tank.setNoGravity(true);tank.setYRot(0);tank.setPos(0,100,0);
        tank.tick();float initial=tank.trackDistance(true,1);
        // Simulate a rider packet relocating the vehicle before the server tick.
        tank.setPos(0,100,.2);tank.tick();float forward=tank.trackDistance(true,1);
        h.assertTrue(forward>initial+.19F,"Between-tick forward movement advances synchronized belt distance");
        tank.setPos(0,100,0);tank.tick();
        h.assertTrue(tank.trackDistance(true,1)<forward-.19F,"Between-tick reverse movement reverses synchronized belt distance");
        float left=tank.trackDistance(false,1),right=tank.trackDistance(true,1);
        tank.setYRot(10);tank.tick();
        h.assertTrue(tank.trackDistance(false,1)<left&&tank.trackDistance(true,1)>right,"Between-tick steering animates opposite belts");
        float stopped=tank.trackDistance(true,1);tank.tick();
        h.assertTrue(Math.abs(tank.trackDistance(true,1)-stopped)<1e-6,"Stationary tank does not keep cycling");
        tank.setPos(100,100,100);tank.tick();
        h.assertTrue(Math.abs(tank.trackDistance(true,1)-stopped)<1e-6,"Teleport does not spin tracks");
        h.assertTrue(tank.getEntityData().isDirty(),"Server publishes track phase through synchronized entity data");
        tank.discard();h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void tigerSteeringRespectsBeltSpeed(GameTestHelper h){
        double limit=.256,lever=1.544;
        for(double speed:new double[]{0,.1,.2,.25,.256,-.1,-.25}){
            double rate=TigerH1Var2Entity.limitedTurnRate(speed,limit,lever);
            h.assertTrue(rate<=.750001,"Tiger turn rate stays below 15 degrees per second");
            h.assertTrue(Math.abs(speed)+Math.toRadians(rate)*lever<=limit+1e-7,"Outer belt remains within its travel speed");
        }
        h.assertTrue(TigerH1Var2Entity.limitedTurnRate(.256,limit,lever)==0,"No turning headroom at maximum belt speed");
        h.assertTrue(TigerH1Var2Entity.limitedTurnRate(0,limit,lever)>0,"Stationary pivot turns remain available");
        h.succeed();
    }
}
