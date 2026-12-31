package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class L333FlameTrackGameTests {
 private static final TankTrackMotion MOTION=new TankTrackMotion("l3_33_flamethrower_motion");
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void l333flamethrowerTracksLoopInBothDirections(GameTestHelper h){
        for(boolean right:new boolean[]{false,true}){
            String prefix=right?"rt":"lt";double length=MOTION.length(right),step=length/62;
            for(int i=1;i<=62;i++){
                String name=prefix+i;var b=MOTION.BONES.get(name);
                h.assertTrue(MOTION.point(name,b.center(),0).distanceTo(b.center())<1e-7,"Rest pose matches source");
                h.assertTrue(MOTION.point(name,b.center(),step).distanceTo(MOTION.BONES.get(prefix+((i-1+(int)MOTION.sequenceDirection(right)+62)%62+1)).center())<1e-7,"Forward advances to next link including 50 to 1");
                h.assertTrue(MOTION.point(name,b.center(),-step).distanceTo(MOTION.BONES.get(prefix+((i-1-(int)MOTION.sequenceDirection(right)+62)%62+1)).center())<1e-7,"Reverse advances to previous link including 1 to 50");
                h.assertTrue(MOTION.point(name,b.pivot(),length).distanceTo(b.pivot())<1e-7,"Full circuit returns to identical pose");
            }
        }
        for(var entry:MOTION.BONES.entrySet())if(!entry.getValue().link()){
            var b=entry.getValue();var bottom=b.pivot().add(0,-b.radius(),0);
            h.assertTrue(MOTION.point(entry.getKey(),bottom,.01).z<bottom.z,"Wheel contact travels in the same direction as the lower belt");
        }
        h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void l333flamethrowerMovingTracksUpdateElementCollision(GameTestHelper h) throws Exception {
        var world=PanzerIVHitboxes.class.getDeclaredMethod("world",M4ShermanEntity.class,net.minecraft.world.phys.Vec3.class,String.class);world.setAccessible(true);
        var tank=(L335Entity)ModEntities.L3_33_FLAMETHROWER.get().create(h.getLevel());var before=PanzerIVHitboxes.boxes(tank);
        tank.advanceTracks(.12,0);var after=PanzerIVHitboxes.boxes(tank);
        h.assertTrue(before!=after,"Belt movement invalidates hitbox cache without hull movement");
        for(int i=0;i<before.size();i++){
            var box=before.get(i);String name=box.element().motion();
            if(MOTION.BONES.containsKey(name)){
                var bone=MOTION.BONES.get(name);var expected=MOTION.point(name,box.element().center(),tank.trackDistance(bone.right(),1));
                var reference=(net.minecraft.world.phys.Vec3)world.invoke(null,tank,expected,"hull");h.assertTrue(after.get(i).center().distanceTo(reference)<1e-6,"Moving element follows common render pose: "+name+" actual "+after.get(i).center()+" expected "+reference);
            }
        }
        float left=tank.trackDistance(false,1),right=tank.trackDistance(true,1);tank.advanceTracks(0,.1);
        h.assertTrue(tank.trackDistance(false,1)<left&&tank.trackDistance(true,1)>right,"Pivot turn runs belts in opposite directions");
        h.assertTrue(PanzerIVHitboxes.boxes(tank)==PanzerIVHitboxes.boxes(tank),"Stationary pose keeps cache");tank.discard();h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void l333flamethrowerRiderMovementBetweenTicksAnimates(GameTestHelper h){
        var tank=(L335Entity)ModEntities.L3_33_FLAMETHROWER.get().create(h.getLevel());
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
}
