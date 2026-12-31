package net.satinmeat750112.armsandarmistice.entity.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.entity.custom.PolishWz37Entity;
import net.satinmeat750112.armsandarmistice.network.Wz37Network;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ArmsAndArmistice.MODID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Wz37ClientEvents {
    private static final KeyMapping DEPLOY = new KeyMapping(
            "key.arms_and_armistice.deploy_wz37", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V, "key.categories.arms_and_armistice");

    private Wz37ClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !(player.getVehicle() instanceof PolishWz37Entity gun)
                || gun.getFirstPassenger() != player) return;

        float steering = 0.0F;
        float forward = 0.0F;
        if (mc.screen == null) {
            if (!gun.isDeployed()) {
                if (mc.options.keyLeft.isDown()) steering += 1.0F;
                if (mc.options.keyRight.isDown()) steering -= 1.0F;
                if (mc.options.keyUp.isDown()) forward += 1.0F;
                if (mc.options.keyDown.isDown()) forward -= 1.0F;
            }
            while (DEPLOY.consumeClick()) Wz37Network.sendDeploy(gun.getId());
        }
        // Simulate the same input locally, as the Sherman does, while the
        // matching packet keeps the server authoritative.
        gun.receiveDriveInput(steering, forward);
        Wz37Network.sendDrive(gun.getId(), steering, forward);
    }

    @SubscribeEvent
    public static void onFire(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem()) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.getVehicle() instanceof PolishWz37Entity gun
                && gun.getFirstPassenger() == player) {
            event.setCanceled(true);
            Wz37Network.sendFire(gun.getId());
        }
    }

    @Mod.EventBusSubscriber(modid = ArmsAndArmistice.MODID, value = Dist.CLIENT,
            bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {}

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(DEPLOY);
        }
    }
}
