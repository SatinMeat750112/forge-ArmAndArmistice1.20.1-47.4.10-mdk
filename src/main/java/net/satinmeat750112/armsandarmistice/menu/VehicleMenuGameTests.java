package net.satinmeat750112.armsandarmistice.menu;

import net.minecraft.gametest.framework.*;
import net.satinmeat750112.armsandarmistice.armor.ArmorSystem;
import net.minecraftforge.gametest.*;
import net.minecraft.world.item.*;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity.HitboxPart;
import net.satinmeat750112.armsandarmistice.item.Moditems;

@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class VehicleMenuGameTests {
    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void vehicleTabs(GameTestHelper h){
        var p=new net.minecraftforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"shop_test"));
        var t=ModEntities.TIGER_II.get().create(h.getLevel());
        t.setPos(p.position());
        var m=new M4ShermanMenu(1,p.getInventory(),t);
        var mg=new ItemStack(Moditems.ROUND_792_MG.get());
        var shell=new ItemStack(Moditems.SHELL_88MM.get());
        h.assertTrue(m.getSlot(1).mayPlace(shell)&&!m.getSlot(1).mayPlace(mg)&&m.getSlot(11).mayPlace(mg)&&!m.getSlot(11).mayPlace(shell),"Separate MG and shell slots");
        h.assertTrue(!m.getSlot(10).mayPlace(shell)&&!m.getSlot(18).mayPlace(mg),"Reserve utility slots");
        m.clickMenuButton(p,1);
        h.assertTrue(!m.getSlot(1).isActive()&&m.getSlot(19).isActive(),"Only storage active");
        m.getSlot(19).set(new ItemStack(Items.APPLE,3));
        var tag=new net.minecraft.nbt.CompoundTag();
        t.addAdditionalSaveData(tag);
        var copy=ModEntities.TIGER_II.get().create(h.getLevel());
        copy.readAdditionalSaveData(tag);
        h.assertTrue(copy.cargo.getItem(0).getCount()==3,"Save cargo");
        m.clickMenuButton(p,2);
        float health=t.getHealth();
        t.damageComponent(HitboxPart.RIGHT_TRACK,45);
        h.assertTrue(m.getComponentPercent(1)==0&&m.getComponentPercent(2)==100,"Separate track damage");
        h.assertTrue(!m.getSlot(38).mayPlace(shell),"Repair kit only");
        p.getInventory().setItem(9,new ItemStack(Moditems.REPAIR_KIT.get(),2));
        m.quickMoveStack(p,43);
        h.assertTrue(m.getComponentPercent(1)==100&&p.getInventory().getItem(9).getCount()==1&&Math.abs(t.getHealth()-health)<.01,"One kit restores track and health");
        var car=ModEntities.ZIS5.get().create(h.getLevel());
        car.setPos(p.position());
        var truck=new KubelwagenMenu(2,p.getInventory(),car);
        truck.clickMenuButton(p,1);
        var slot=truck.getSlot(9);
        h.assertTrue(slot.mayPlace(new ItemStack(Items.BARREL))&&slot.mayPlace(new ItemStack(net.satinmeat750112.armsandarmistice.crate.Crates.ALL.get("oak").get()))&&!slot.mayPlace(shell),"Truck restrictions");
        car.setYRot(0);
        p.setPos(car.getX(),car.getY()+car.getBbHeight()*.6,car.getZ()+car.getBbWidth()*.6);
        car.hurt(car.damageSources().playerAttack(p),4);
        h.assertTrue(truck.getComponentPercent(0)<100&&truck.getComponentPercent(3)<100,"Truck engine and chassis damage");
        truck.clickMenuButton(p,2);
        truck.quickMoveStack(p,33);
        h.assertTrue(truck.getComponentPercent(0)==100&&truck.getComponentPercent(3)<100,"Engine repairs independent of chassis");
        var panzer=ModEntities.PANZER_IV_F2.get().create(h.getLevel());
        panzer.setPos(p.position());
        var camo=new M4ShermanMenu(3,p.getInventory(),panzer);
        h.assertTrue(!camo.clickMenuButton(p,11),"Cannot paint outside cosmetics");
        camo.clickMenuButton(p,3);
        h.assertTrue(camo.clickMenuButton(p,11)&&panzer.finish()==1&&!camo.clickMenuButton(p,13),"Only configured finishes");
        t.discard();copy.discard();car.discard();panzer.discard();h.succeed();
    }

    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void componentFailure(GameTestHelper h){
        var t=ModEntities.TIGER_II.get().create(h.getLevel());
        var hit=new ArmorSystem.Result(ArmorSystem.Outcome.PENETRATED,130,30,0);
        float light=ArmorSystem.componentDamage(14,20,hit);
        float heavy=ArmorSystem.componentDamage(51,88,hit);
        t.damageComponent(HitboxPart.LEFT_TRACK,light);
        h.assertTrue(t.drivetrainOperational()&&t.getComponentHealth(HitboxPart.LEFT_TRACK)<45,"Light damage");
        t.damageComponent(HitboxPart.RIGHT_TRACK,heavy);
        h.assertTrue(!t.drivetrainOperational()&&t.repairSegment(1)&&t.drivetrainOperational(),"Broken track immobilizes until repaired");
        t.damageComponent(HitboxPart.FRONT_ARMOR,heavy);
        h.assertTrue(t.isAlive()&&t.hullBreached()&&ArmorSystem.remainingArmor(t,HitboxPart.HULL,150)==0,"Breached hull");
        h.assertTrue(ArmorSystem.remainingArmor(t,HitboxPart.TURRET,120)==120,"Turret retains protection");
        float hp=t.getHealth();
        t.damageComponent(HitboxPart.HULL,5);
        h.assertTrue(t.getHealth()<hp&&t.repairSegment(3)&&!t.hullBreached(),"Follow-up damage and repair");
        t.discard();
        h.succeed();
    }

    @GameTest(template="ship_test_empty",timeoutTicks=20)
    public static void directBlastDamage(GameTestHelper h){
        var t=ModEntities.TIGER_II.get().create(h.getLevel());
        t.setPos(0,200,0);
        var box=net.satinmeat750112.armsandarmistice.entity.custom.PanzerIVHitboxes.boxes(t).stream()
            .filter(b->b.element().part()==HitboxPart.RIGHT_TRACK).findFirst().orElseThrow();
        var shell=ModEntities.LIBRARY_PROJECTILE.get().create(h.getLevel());
        shell.setDefinition(net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary.highExplosiveFor(
            net.satinmeat750112.armsandarmistice.projectile.ProjectileLibrary.TIGER_AP));
        shell.setDeltaMovement(-1,0,0);
        ArmorSystem.impact(shell,new net.minecraft.world.phys.EntityHitResult(t,box.center()));
        h.assertTrue(t.isComponentDestroyed(HitboxPart.RIGHT_TRACK)&&!t.isComponentDestroyed(HitboxPart.LEFT_TRACK),"Direct HE hit breaks only struck track");
        t.discard();shell.discard();h.succeed();
    }
}
