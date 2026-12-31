package net.satinmeat750112.armsandarmistice.entity.custom;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.satinmeat750112.armsandarmistice.Blocks.VehiclePathBlock;
import net.satinmeat750112.armsandarmistice.claims.Territories;

public final class VehicleGroundWear {
    private record Contact(Vec3 position, Set<BlockPos> blocks) {}
    private static final Map<Entity,Contact> CONTACTS=new WeakHashMap<>();
    public static void tick(Entity vehicle) {
        if(!(vehicle.level() instanceof ServerLevel level) || (vehicle.tickCount+vehicle.getId())%5!=0) return;
        Contact old=CONTACTS.get(vehicle);
        Vec3 now=vehicle.position();
        if(old!=null && now.subtract(old.position()).horizontalDistanceSqr()<0.04) return;
        Set<BlockPos> contacts=new HashSet<>();
        double yaw=Math.toRadians(vehicle.getYRot()), half=vehicle instanceof M4ShermanEntity?1.05:0.65;
        double sin=Math.sin(yaw), cos=Math.cos(yaw);
        Entity actor=vehicle.getFirstPassenger();
        for(double side:new double[]{-half,half}) for(double along:new double[]{-0.7,0,0.7}) {
            double x=vehicle.getX()+side*cos-along*sin;
            double z=vehicle.getZ()+side*sin+along*cos;
            BlockPos p=BlockPos.containing(x,vehicle.getY()-0.05,z);
            if(!level.hasChunkAt(p)) continue;
            // Contact must be immediately below the chassis, never underground or below a flying vehicle.
            if(level.getBlockState(p).isAir()) p=p.below();
            double top=p.getY()+1;
            if(Math.abs(vehicle.getY()-top)>0.6) continue;
            if(!contacts.add(p)) continue;
            if(old==null || old.blocks().contains(p)) continue;
            var state=level.getBlockState(p);
            if(!state.is(Blocks.GRASS_BLOCK) && !(state.getBlock() instanceof VehiclePathBlock)) continue;
            if(state.getBlock() instanceof VehiclePathBlock path && (path.mud || (path.stage==4 && state.getValue(VehiclePathBlock.REST)==0))) continue;
            if(!Territories.build(level,p,actor==null?vehicle:actor)) continue;
            if(state.is(Blocks.GRASS_BLOCK)) {
                level.setBlockAndUpdate(p,VehiclePathBlock.path(1).defaultBlockState());
            } else if(state.getBlock() instanceof VehiclePathBlock path) {
                if(path.mud) continue;
                int wear=state.getValue(VehiclePathBlock.WEAR)+1;
                if(wear>=4 && path.stage<4) level.setBlockAndUpdate(p,VehiclePathBlock.path(path.stage+1).defaultBlockState());
                else level.setBlock(p,state.setValue(VehiclePathBlock.WEAR,Math.min(3,wear)).setValue(VehiclePathBlock.REST,0),Block.UPDATE_KNOWN_SHAPE);
            }
        }
        CONTACTS.put(vehicle,new Contact(now,contacts));
    }
}
