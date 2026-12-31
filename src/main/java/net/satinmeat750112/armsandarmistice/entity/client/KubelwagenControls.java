package net.satinmeat750112.armsandarmistice.entity.client;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity;
import net.satinmeat750112.armsandarmistice.network.KubelwagenNetwork;
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class KubelwagenControls {
    private static final net.minecraft.client.KeyMapping CANOPY = new net.minecraft.client.KeyMapping(
            "key.arms_and_armistice.kubelwagen_canopy",com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
            org.lwjgl.glfw.GLFW.GLFW_KEY_K,"key.categories.arms_and_armistice");
    private static final net.minecraft.client.KeyMapping CRUISE = new net.minecraft.client.KeyMapping(
            "key.arms_and_armistice.kubelwagen_cruise",com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
            org.lwjgl.glfw.GLFW.GLFW_KEY_C,"key.categories.arms_and_armistice");
    @Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Keys {
        @SubscribeEvent public static void register(net.minecraftforge.client.event.RegisterKeyMappingsEvent event){event.register(CRUISE);event.register(CANOPY);}
    }
    @SubscribeEvent public static void fire(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered event){
        var mc=Minecraft.getInstance();if(event.isUseItem()&&mc.screen==null&&!mc.isPaused()&&!DebugFreecamClient.active()&&mc.player!=null&&mc.player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.KatyushaEntity truck&&truck.isDriver(mc.player)&&truck.firingMode()){event.setCanceled(true);event.setSwingHand(false);KubelwagenNetwork.fire(truck.getId());}
    }
    private static final java.util.Map<Integer,KubelwagenEngineSound> SOUNDS = new java.util.HashMap<>();
    private static void sounds(Minecraft mc) {
        if(mc.level==null){SOUNDS.values().forEach(mc.getSoundManager()::stop);SOUNDS.clear();return;}
        SOUNDS.entrySet().removeIf(entry->{
            var entity=mc.level.getEntity(entry.getKey());
            if(!(entity instanceof KubelwagenEntity car) || !entry.getValue().matches(car) || entry.getValue().isStopped()) {
                mc.getSoundManager().stop(entry.getValue());return true;
            }
            return false;
        });
        for(var entity:mc.level.entitiesForRendering())if(entity instanceof KubelwagenEntity car && !SOUNDS.containsKey(car.getId())) {
            var sound=new KubelwagenEngineSound(car);SOUNDS.put(car.getId(),sound);mc.getSoundManager().play(sound);
        }
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();sounds(mc);
        if(DebugFreecamClient.active()) {
            if(mc.player!=null && mc.player.getVehicle() instanceof KubelwagenEntity car)KubelwagenNetwork.send(car.getId(),0,0,false);
            return;
        }
        while(CANOPY.consumeClick()) {
            if(mc.screen==null && !mc.isPaused() && mc.player!=null && mc.player.getVehicle() instanceof KubelwagenEntity car && car.isDriver(mc.player))
                KubelwagenNetwork.canopy(car.getId());
        }
        while(CRUISE.consumeClick()) {
            if(mc.screen==null && !mc.isPaused() && mc.player!=null && mc.player.getVehicle() instanceof KubelwagenEntity car && car.isDriver(mc.player))
                KubelwagenNetwork.cruise(car.getId());
        }
        if(mc.player==null||!(mc.player.getVehicle() instanceof KubelwagenEntity car)||!car.isDriver(mc.player))return;
        boolean active=mc.screen==null&&!mc.isPaused();
        float forward=active?(mc.options.keyUp.isDown()?1:0)-(mc.options.keyDown.isDown()?1:0):0;
        float turn=active?(mc.options.keyLeft.isDown()?1:0)-(mc.options.keyRight.isDown()?1:0):0;
        KubelwagenNetwork.send(car.getId(),turn,forward,active);
    }
}
