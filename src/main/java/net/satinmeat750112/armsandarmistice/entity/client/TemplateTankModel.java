package net.satinmeat750112.armsandarmistice.entity.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.satinmeat750112.armsandarmistice.entity.custom.TemplateTankEntity;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class TemplateTankModel extends GeoModel<TemplateTankEntity> {
    @Override
    public ResourceLocation getModelResource(TemplateTankEntity tank) {
        return new ResourceLocation("arms_and_armistice", "geo/" + tank.getModelName() + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(TemplateTankEntity tank) {
        return new ResourceLocation("arms_and_armistice", "textures/entity/" + tank.getTextureName() + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(TemplateTankEntity tank) {
        return new ResourceLocation("arms_and_armistice", switch (tank.getVehicleId()) {
            case "a7v", "mark_v", "t34_85", "churchill_iii", "panther_g", "flak_88", "char_b1", "kv2", "m3_stuart", "t26", "l3_35", "l3_33", "l3_33_flamethrower", "matilda_ii", "stug_iii_g", "tiger_ii", "tiger_h1_var2", "panzer_iv_f2", "sdkfz_234", "t34_57", "panzer_2c" -> "animations/" + tank.getVehicleId() + ".animation.json";
            default -> "animations/template_tank.animation.json";
        });
    }

    @Override
    public void setCustomAnimations(TemplateTankEntity tank, long instanceId,
                                    AnimationState<TemplateTankEntity> state) {
        super.setCustomAnimations(tank, instanceId, state);
        if(tank instanceof net.satinmeat750112.armsandarmistice.entity.custom.PantherGEntity panther) {
            getBone("mg34").ifPresent(bone -> {
                bone.setRotY(-Mth.wrapDegrees(panther.getMachineGunYaw(true)-tank.getRenderedTurretRelativeYaw(state.getPartialTick()))*Mth.DEG_TO_RAD);
                bone.setRotX(panther.getMachineGunPitch(true)*Mth.DEG_TO_RAD);
            });
            getBone("hull_machine_gun").ifPresent(bone -> {
                bone.setRotY(-panther.getMachineGunYaw(false)*Mth.DEG_TO_RAD);
                bone.setRotX(panther.getMachineGunPitch(false)*Mth.DEG_TO_RAD);
            });
        }
        if(tank instanceof net.satinmeat750112.armsandarmistice.entity.custom.StugIIIGEntity stug) {
            getBone("mg34").ifPresent(bone -> {
                bone.setRotY(-stug.getMachineGunYaw()*Mth.DEG_TO_RAD);
                bone.setRotX(stug.getMachineGunPitch()*Mth.DEG_TO_RAD);
            });
        }
        if(tank instanceof net.satinmeat750112.armsandarmistice.entity.custom.TrackedTankEntity tiger){
            for(var entry:tiger.getTrackMotion().BONES.entrySet())getBone(entry.getKey()).ifPresent(bone->{
                var base=entry.getValue();double distance=tiger.trackDistance(base.right(),state.getPartialTick());
                var pose=tiger.getTrackMotion().pose(entry.getKey(),distance);
                var movedPivot=tiger.getTrackMotion().point(entry.getKey(),base.pivot(),distance);var shift=movedPivot.subtract(base.pivot());
                bone.setPosX((float)(shift.x*16));bone.setPosY((float)(shift.y*16));bone.setPosZ((float)(-shift.z*16));bone.setRotX((float)(bone.getInitialSnapshot().getRotX()-pose.angle()));
            });
        }
        if(tank instanceof net.satinmeat750112.armsandarmistice.entity.custom.MarkVEntity mark){
            boolean gray = mark.getTextureName().equals("mark_v_gray");
            getBone("british_markings").ifPresent(b -> b.setHidden(gray));
            getBone("british_markings2").ifPresent(b -> b.setHidden(gray));
            for (int i=0; i<mark.NOZZLES.length; i++) {
                float elevation = mark.mountPitch(i)*Mth.DEG_TO_RAD;
                getBone(mark.NOZZLES[i]).ifPresent(bone -> bone.setRotX(elevation));
            }
            for(int i=0;i<mark.GUNS.length;i++){final int index=i;getBone(mark.GUNS[i]).ifPresent(bone->{
                float pitch=index<2 ? 0 : mark.mountPitch(index)*Mth.DEG_TO_RAD;
                bone.setRotY(-Mth.wrapDegrees(mark.mountYaw(index)-mark.mountBase(index))*Mth.DEG_TO_RAD);
                bone.setRotX(index==3||index==4?0:index==5?-pitch:pitch);
                bone.setRotZ(index==3?-pitch:index==4?pitch:0);
            });}
        }
        if(tank instanceof net.satinmeat750112.armsandarmistice.entity.custom.A7VEntity a7v){
            getBone("gun").ifPresent(bone->bone.setRotY(-tank.getRenderedTurretRelativeYaw(state.getPartialTick())*Mth.DEG_TO_RAD));
            for(int i=0;i<6;i++){final int index=i;getBone("a7v_mg_"+i).ifPresent(bone->{
                float pitch=a7v.machineGunPitch()*Mth.DEG_TO_RAD;
                bone.setRotY(-Mth.wrapDegrees(a7v.mountYaw(index)-a7v.mountBase(index))*Mth.DEG_TO_RAD);
                bone.setRotX(index<2?-pitch:0);bone.setRotZ(index<2?0:a7v.mountBase(index)>0?-pitch:pitch);
            });}
        }
        getBone(tank.getRootBone()).ifPresent(root -> {
            root.setRotX(tank.getChassisPitch() * Mth.DEG_TO_RAD);
            root.setRotZ(tank.getChassisRoll() * Mth.DEG_TO_RAD);
        });
        getBone(tank.getTurretBone()).ifPresent(turret ->
                turret.setRotY(-tank.getRenderedTurretRelativeYaw(state.getPartialTick()) * Mth.DEG_TO_RAD));
        if(tank instanceof net.satinmeat750112.armsandarmistice.entity.custom.TigerIIEntity)
            getBone("mg34").ifPresent(bone->bone.setRotX(tank.getRenderedGunPitch(state.getPartialTick())*Mth.DEG_TO_RAD));
        getBone(tank.getGunBone()).ifPresent(gun ->
                gun.setRotX(tank.getRenderedGunPitch(state.getPartialTick()) * Mth.DEG_TO_RAD));
    }
}
