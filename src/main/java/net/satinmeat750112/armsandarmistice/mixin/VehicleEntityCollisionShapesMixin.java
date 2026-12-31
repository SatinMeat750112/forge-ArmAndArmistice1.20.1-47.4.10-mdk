package net.satinmeat750112.armsandarmistice.mixin;

import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenCollision;
import org.spongepowered.asm.mixin.Mixin;

/** Override EntityGetter's inherited default on both client and server levels. */
@Mixin(Level.class)
public abstract class VehicleEntityCollisionShapesMixin implements EntityGetter {
    @Override
    public List<VoxelShape> getEntityCollisions(Entity mover,AABB query) {
        return KubelwagenCollision.entityCollisionShapes((EntityGetter)(Object)this,mover,query);
    }
}
