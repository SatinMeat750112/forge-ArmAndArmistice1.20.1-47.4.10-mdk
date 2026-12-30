package net.satinmeat750112.armsandarmistice.entity.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;
import net.satinmeat750112.armsandarmistice.network.ShermanNetwork;
import net.satinmeat750112.armsandarmistice.sound.ModSounds;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Mod.EventBusSubscriber(
        modid = "arms_and_armistice",
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class ShermanClientEvents {
    private static final KeyMapping TOGGLE_ENGINE = new KeyMapping(
            "key.arms_and_armistice.toggle_sherman_engine", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_X, "key.categories.arms_and_armistice");
    private static final KeyMapping MACHINE_GUNS = new KeyMapping("key.arms_and_armistice.vehicle_mgs_left",InputConstants.Type.MOUSE,GLFW.GLFW_MOUSE_BUTTON_LEFT,"key.categories.arms_and_armistice");
    private static final KeyMapping TOGGLE_HE = new KeyMapping("key.arms_and_armistice.toggle_he", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "key.categories.arms_and_armistice");
    private static final KeyMapping SWITCH_B1_GUN = new KeyMapping("key.arms_and_armistice.switch_b1_gun",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_N,"key.categories.arms_and_armistice");
    private static final Map<Integer, MovementSounds> MOVEMENT_SOUNDS = new HashMap<>();

    private ShermanClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        updateMovementSounds(mc);

        LocalPlayer player = mc.player;
        if(DebugFreecamClient.active()) {
            if(player!=null && player.getVehicle() instanceof M4ShermanEntity tank)ShermanNetwork.sendDriveInput(tank.getId(),0,0);
            return;
        }

        if(player!=null && mc.screen==null && mc.isWindowActive() && MACHINE_GUNS.isDown()
                && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.TigerIIEntity tiger)
            ShermanNetwork.sendPantherMachineGun(tiger.getId(),true);
        if(player!=null && mc.screen==null && mc.isWindowActive() && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.PantherGEntity panther) {
            if(MACHINE_GUNS.isDown() && panther.canOperateMachineGun(player,true))ShermanNetwork.sendPantherMachineGun(panther.getId(),true);
            if(MACHINE_GUNS.isDown() && panther.canOperateMachineGun(player,false))ShermanNetwork.sendPantherMachineGun(panther.getId(),false);
        }
        if(player!=null && mc.screen==null && mc.isWindowActive() && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.StugIIIGEntity stug) {
            if(MACHINE_GUNS.isDown() && stug.canOperateMachineGun(player))ShermanNetwork.sendPantherMachineGun(stug.getId(),true);
        }
        if(player!=null && mc.screen==null && mc.isWindowActive() && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.MarkVEntity mark && MACHINE_GUNS.isDown() && mark.canOperateMachineGun(player))ShermanNetwork.sendPantherMachineGun(mark.getId(),true);
        if(player!=null && mc.screen==null && mc.isWindowActive() && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.A7VEntity a7v && MACHINE_GUNS.isDown() && a7v.canOperateMachineGun(player))ShermanNetwork.sendPantherMachineGun(a7v.getId(),true);
        while(MACHINE_GUNS.consumeClick()) {}
        while (TOGGLE_HE.consumeClick()) {
            if (player != null && mc.screen == null && mc.isWindowActive()
                    && player.getVehicle() instanceof M4ShermanEntity tank && tank.canOperateMainGun(player))
                ShermanNetwork.sendToggleHE(tank.getId());
        }
        while(SWITCH_B1_GUN.consumeClick()) {
            if(player!=null && mc.screen==null && mc.isWindowActive() && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.CharB1Entity b1 && b1.canOperateMainGun(player))
                ShermanNetwork.sendToggleB1Gun(b1.getId());
        }
        if(player!=null && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity car) {
            while(TOGGLE_ENGINE.consumeClick()) if(mc.screen==null && car.isDriver(player))
                net.satinmeat750112.armsandarmistice.network.KubelwagenNetwork.action(car.getId(),true);
            return;
        }
        // Held trigger for the KwK 30; server owns rate, ammunition and seat checks.
        if (player != null && mc.screen == null && mc.isWindowActive()
                && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity autocannon
                && autocannon.hasAutomaticMainGun()
                && autocannon.canOperateMainGun(player) && mc.options.keyUse.isDown()) {
            ShermanNetwork.sendFireRequest(autocannon.getId());
        }
        if (player == null || !(player.getVehicle() instanceof M4ShermanEntity tank)
                || !tank.isDriver(player)) return;

        if (mc.screen == null) {
            while (TOGGLE_ENGINE.consumeClick()) {
                ShermanNetwork.sendToggleEngine(tank.getId());
            }
        }

        float steering = 0.0F;
        float forward = 0.0F;
        if (mc.screen == null) {
            if (mc.options.keyLeft.isDown()) steering += 1.0F;
            if (mc.options.keyRight.isDown()) steering -= 1.0F;
            if (mc.options.keyUp.isDown()) forward += 1.0F;
            if (mc.options.keyDown.isDown()) forward -= 1.0F;
        }
        ShermanNetwork.sendDriveInput(tank.getId(), steering, forward);
    }

    private static void updateMovementSounds(Minecraft mc) {
        if (mc.level == null) {
            MOVEMENT_SOUNDS.clear();
            return;
        }

        Iterator<Map.Entry<Integer, MovementSounds>> iterator = MOVEMENT_SOUNDS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, MovementSounds> entry = iterator.next();
            MovementSounds sounds = entry.getValue();
            Entity entity = mc.level.getEntity(entry.getKey());
            if (!(entity instanceof M4ShermanEntity) || sounds.engine().isStopped() || sounds.tracks().isStopped()) {
                iterator.remove();
            }
        }

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof M4ShermanEntity tank)
                    || MOVEMENT_SOUNDS.containsKey(tank.getId())) {
                continue;
            }

            M4ShermanMovingSound engine = new M4ShermanMovingSound(
                    tank, ModSounds.M4_SHERMAN_ENGINE.get(), M4ShermanMovingSound.Layer.ENGINE);
            M4ShermanMovingSound tracks = new M4ShermanMovingSound(
                    tank, ModSounds.M4_SHERMAN_TRACKS.get(), M4ShermanMovingSound.Layer.TRACKS);
            MOVEMENT_SOUNDS.put(tank.getId(), new MovementSounds(engine, tracks));
            mc.getSoundManager().play(engine);
            mc.getSoundManager().play(tracks);
        }
    }

    private record MovementSounds(M4ShermanMovingSound engine, M4ShermanMovingSound tracks) {}

    @Mod.EventBusSubscriber(
            modid = "arms_and_armistice",
            value = Dist.CLIENT,
            bus = Mod.EventBusSubscriber.Bus.MOD
    )
    public static final class Registration {
        private Registration() {}

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(TOGGLE_ENGINE);
            event.register(SWITCH_B1_GUN);
            event.register(TOGGLE_HE);
            event.register(MACHINE_GUNS);
        }
    }

    @SubscribeEvent
    public static void preventMining(net.minecraftforge.event.entity.player.PlayerInteractEvent.LeftClickBlock event) {
        if(event.getEntity().getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.TigerIIEntity || event.getEntity().getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.PantherGEntity || event.getEntity().getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.StugIIIGEntity || event.getEntity().getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.MarkVEntity || event.getEntity().getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.A7VEntity)
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        // Firing the machine guns must not also punch or break the targeted object.
        var rider = Minecraft.getInstance().player;
        if(event.isAttack() && rider != null && (rider.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.TigerIIEntity || rider.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.PantherGEntity || rider.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.StugIIIGEntity || rider.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.MarkVEntity || rider.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.A7VEntity)) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        if (!event.isUseItem()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        while(SWITCH_B1_GUN.consumeClick()) {
            if(player!=null && mc.screen==null && mc.isWindowActive() && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.CharB1Entity b1 && b1.canOperateMainGun(player))
                ShermanNetwork.sendToggleB1Gun(b1.getId());
        }
        if(player!=null && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity car) {
            while(TOGGLE_ENGINE.consumeClick()) if(mc.screen==null && car.isDriver(player))
                net.satinmeat750112.armsandarmistice.network.KubelwagenNetwork.action(car.getId(),true);
            return;
        }

        if (player == null) {
            return;
        }

        if (player.getVehicle() instanceof M4ShermanEntity tank
                && tank.getFirstPassenger() == player) {
            if (!tank.canOperateMainGun(player)) return;
            event.setCanceled(true);
            event.setSwingHand(false);
            if (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
            if (tank.isGunner(player) && ShermanSightClient.getSightTank() == tank) {
                ShermanNetwork.sendSightedFireRequest(tank.getId(),
                        ShermanSightClient.getDisplayedYaw(), ShermanSightClient.getDisplayedPitch(),
                        ShermanSightClient.getDisplayedOrigin());
            } else {
                ShermanNetwork.sendFireRequest(tank.getId());
            }
        }
    }
}
