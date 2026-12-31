package net.satinmeat750112.armsandarmistice.entity.custom;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class RunningGearGameTests {
    @GameTest(template="ship_test_empty",timeoutTicks=40)
    public static void componentsFollowPoseAndReuseHull(GameTestHelper h) throws Exception {
        var pitch=M4ShermanEntity.class.getDeclaredMethod("setGunPitch",float.class);pitch.setAccessible(true);
        var world=PanzerIVHitboxes.class.getDeclaredMethod("world",M4ShermanEntity.class,Vec3.class,String.class);world.setAccessible(true);
        for(var type:java.util.List.of(ModEntities.TIGER_H1_VAR2.get(),ModEntities.PANZER_IV_F2.get(),ModEntities.CHURCHILL_III.get(),ModEntities.TIGER_II.get())) {
            var tank=(M4ShermanEntity)type.create(h.getLevel());tank.setPos(4,8,12);
            var initial=PanzerIVHitboxes.boxes(tank);
            for(var part:java.util.List.of(M4ShermanEntity.HitboxPart.LEFT_TRACK,M4ShermanEntity.HitboxPart.RIGHT_TRACK,M4ShermanEntity.HitboxPart.GUN))
                h.assertTrue(initial.stream().anyMatch(b->b.element().part()==part),"Both tracks and guns have exact element hitboxes: "+type);
            tank.setTurretYaw(45);pitch.invoke(tank,10F);
            var aimed=PanzerIVHitboxes.boxes(tank);
            boolean gunMoved=false;
            for(int i=0;i<initial.size();i++) {
                var old=initial.get(i);var now=aimed.get(i);
                if(old.element().motion().equals("hull"))h.assertTrue(old==now,"Aiming reuses hull and running gear");
                if(old.element().motion().equals("gun")&&old.center().distanceTo(now.center())>.001)gunMoved=true;
            }
            h.assertTrue(gunMoved,"Gun elements follow traverse and elevation");
            tank.setYRot(73);tank.setChassisRoll(9);
            var moved=PanzerIVHitboxes.boxes(tank);
            for(int i=0;i<moved.size();i+=17) {
                var box=moved.get(i);var element=box.element();
                Vec3 reference=(Vec3)world.invoke(null,tank,element.center(),element.motion());
                h.assertTrue(reference.distanceTo(box.center())<1e-7,"Cached affine center matches original transform");
                for(int axis=0;axis<3;axis++) {
                    Vec3 referenceAxis=((Vec3)world.invoke(null,tank,element.center().add(element.axes()[axis]),element.motion())).subtract(reference).normalize();
                    h.assertTrue(referenceAxis.distanceTo(box.axes()[axis])<1e-7,"Cached affine axes match original transform");
                }
            }
            for(var part:java.util.List.of(M4ShermanEntity.HitboxPart.LEFT_TRACK,M4ShermanEntity.HitboxPart.RIGHT_TRACK,M4ShermanEntity.HitboxPart.GUN)) {
                var box=moved.stream().filter(b->b.element().part()==part).findFirst().orElseThrow();
                h.assertTrue(PanzerIVHitboxes.contains(tank,part,box.center()),"Component damage recognizes its rotated hitbox");
                var d=box.axes()[0].scale(box.element().half()[0]+.05);
                h.assertTrue(PanzerIVHitboxes.trace(tank,box.center().subtract(d),box.center().add(d)).isPresent(),"Component intercepts projectiles");
            }
            tank.discard();
        }
        h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void gunElevationMatchesRenderedBarrel(GameTestHelper h) throws Exception {
        var pitch=M4ShermanEntity.class.getDeclaredMethod("setGunPitch",float.class);pitch.setAccessible(true);
        var types=java.util.List.of(ModEntities.TIGER_H1_VAR2.get(),ModEntities.PANZER_IV_F2.get(),ModEntities.CHURCHILL_III.get(),ModEntities.TIGER_II.get());
        String[] pivots={"TIGER_GUN","GUN","CHURCHILL_GUN","TIGER_II_GUN"};
        for(int n=0;n<types.size();n++){
            var tank=(M4ShermanEntity)types.get(n).create(h.getLevel());tank.setYRot(0);tank.setTurretYaw(0);tank.setPos(0,0,0);
            var field=PanzerIVHitboxes.class.getDeclaredField(pivots[n]);field.setAccessible(true);Vec3 pivot=(Vec3)field.get(null);
            for(float degrees:new float[]{-12,12}){
                pitch.invoke(tank,degrees);float angle=(float)Math.toRadians(tank.getGunPitch());double c=net.minecraft.util.Mth.cos(angle),sin=net.minecraft.util.Mth.sin(angle);
                for(var box:PanzerIVHitboxes.boxes(tank))if(box.element().motion().equals("gun")){
                    Vec3 local=box.element().center().subtract(pivot);
                    // GeckoLib's positive X bone rotation, after the entity's 180-degree facing transform.
                    Vec3 expected=new Vec3(local.x,local.y*c+local.z*sin,local.z*c-local.y*sin).add(pivot);
                    h.assertTrue(expected.distanceTo(box.center())<1e-6,"Gun collision matches rendered elevation in both directions: "+types.get(n)+" expected="+expected+" actual="+box.center()+" pitch="+tank.getGunPitch()+" chassis="+tank.getChassisPitch()+","+tank.getChassisRoll());
                }
            }
            tank.discard();
        }
        h.succeed();
    }

    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void tigerIIMachineGuns(GameTestHelper h){
        for(int yaw:new int[]{0,90}){
            var t=(TigerIIEntity)ModEntities.TIGER_II.get().create(h.getLevel());
            var p=new net.minecraftforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"tiger_test"));
            t.setPos(0,200,0);t.setYRot(0);p.startRiding(t,true);p.setYRot(yaw);
            var ammo=new net.minecraft.world.item.ItemStack(net.satinmeat750112.armsandarmistice.item.Moditems.ROUND_792_MG.get(),8);
            h.assertTrue(t.acceptsMainGunAmmo(ammo),"MG ammo fits tank inventory");
            t.getTankInventory().setItem(1,ammo);
            t.fireMachineGuns(p);
            int expected=yaw==0?5:6;
            h.assertTrue(t.getTankInventory().getItem(1).getCount()==expected,"Three forward MGs, two outside hull arc");
            t.fireMachineGuns(p);
            h.assertTrue(t.getTankInventory().getItem(1).getCount()==expected,"Duplicate packet cannot fire twice");
            p.stopRiding();t.discard();
        }
        h.succeed();
    }
}
