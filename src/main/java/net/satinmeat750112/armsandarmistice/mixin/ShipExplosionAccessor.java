package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.level.Explosion;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(Explosion.class) public interface ShipExplosionAccessor {@Accessor("radius") float shipBlastRadius();}
