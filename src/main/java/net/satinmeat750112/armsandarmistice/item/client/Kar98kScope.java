package net.satinmeat750112.armsandarmistice.item.client;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.item.Kar98kItem;
import net.satinmeat750112.armsandarmistice.entity.client.ShermanSightClient;
@Mod.EventBusSubscriber(modid="arms_and_armistice", value=Dist.CLIENT)
public final class Kar98kScope {
    public record SightCamera(float magnification, float forwardOffset, float eyeRelief) {}
    public static final SightCamera IRON = new SightCamera(1.35F,0F,.10F);
    public static final SightCamera SCOPE = new SightCamera(4.5F,.10F,.09F);
    public static SightCamera profile() {
        var p=Minecraft.getInstance().player;
        return p!=null && Kar98kItem.scoped(p.getMainHandItem()) ? SCOPE : IRON;
    }
    public static float aim(float partial) {
        var mc=Minecraft.getInstance();
        return mc.player != null && (mc.player.getMainHandItem().getItem() instanceof Kar98kItem || mc.player.getMainHandItem().getItem() instanceof net.satinmeat750112.armsandarmistice.item.M16Item)
                && mc.getCameraEntity()==mc.player && !ShermanSightClient.isActive()
                ? Colt1911ClientEvents.aimProgress(partial) : 0;
    }
    public static boolean active(float partial) { return !net.satinmeat750112.armsandarmistice.entity.client.DebugFreecamClient.active() && aim(partial) > .001F; }
    public static Vec3 cameraPosition(Vec3 eye, float partial) {
        var p=Minecraft.getInstance().player;
        float aim=aim(partial);
        if(p==null || aim<=0)return eye;
        // Move along the firing ray, never sideways, so the zoom center stays on target.
        Vec3 movement=p.getViewVector(partial).scale(profile().forwardOffset()*aim);
        Vec3 end=eye.add(movement);
        var hit=p.level().clip(new ClipContext(eye,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        double distance=Math.max(0,Math.min(movement.length(),hit.getLocation().distanceTo(eye)-.015));
        return eye.add(p.getViewVector(partial).scale(distance));
    }
    @SubscribeEvent public static void zoom(ViewportEvent.ComputeFov event) {
        float aim=aim((float)event.getPartialTick());
        if(event.usedConfiguredFov() && aim>0) {
            double magnification=1+(profile().magnification()-1)*aim;
            event.setFOV(Math.toDegrees(2*Math.atan(Math.tan(Math.toRadians(event.getFOV())/2)/magnification)));
        }
    }
}
