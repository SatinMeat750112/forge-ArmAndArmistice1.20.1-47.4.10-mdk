package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

/** 24000 sky ticks per 28800 game ticks: a 24-minute cycle at 20 TPS. */
@Mixin(ServerLevel.class)
public abstract class TwentyFourMinuteDayMixin {
    @Redirect(method="tickTime",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerLevel;setDayTime(J)V"))
    private void aa$longerDay(ServerLevel level,long time) {
        if(Math.floorMod(level.getGameTime(),6L)!=0)level.setDayTime(time);
    }
}
