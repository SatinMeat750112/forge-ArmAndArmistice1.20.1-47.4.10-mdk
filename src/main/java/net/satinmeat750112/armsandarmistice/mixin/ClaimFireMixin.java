package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.Level;
import net.minecraft.core.*;
import net.minecraft.util.RandomSource;
import net.satinmeat750112.armsandarmistice.claims.Territories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(FireBlock.class)
public abstract class ClaimFireMixin {
    @Inject(method="tryCatchFire",at=@At("HEAD"),cancellable=true,remap=false)
    private void protect(Level level,BlockPos pos,int chance,RandomSource random,int age,Direction face,CallbackInfo ci){if(Territories.protectedAt(level,pos))ci.cancel();}
}
