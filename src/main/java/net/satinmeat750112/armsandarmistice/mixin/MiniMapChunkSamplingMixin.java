package net.satinmeat750112.armsandarmistice.mixin;
import net.minecraft.world.item.MapItem;import net.minecraft.world.level.Level;import net.minecraft.world.level.chunk.LevelChunk;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import net.satinmeat750112.armsandarmistice.minimap.MiniMapServer;
@Mixin(MapItem.class) public abstract class MiniMapChunkSamplingMixin {
 @Redirect(method="update",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;getChunk(II)Lnet/minecraft/world/level/chunk/LevelChunk;")) private LevelChunk loadedOnly(Level level,int x,int z){return MiniMapServer.samplingChunk(level,x,z);}
}
