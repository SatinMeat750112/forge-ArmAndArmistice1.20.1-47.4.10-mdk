package net.satinmeat750112.armsandarmistice.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.entity.custom.PolishWz37Entity;

import java.util.function.Supplier;

public final class Wz37Network {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ArmsAndArmistice.MODID, "wz37"),
            () -> VERSION, VERSION::equals, VERSION::equals);
    private static boolean registered;

    private Wz37Network() {}

    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            if (registered) return;
            CHANNEL.registerMessage(0, GunPacket.class, GunPacket::encode,
                    GunPacket::decode, (packet, supplier) -> GunPacket.handle(packet, supplier.get()));
            registered = true;
        });
    }

    public static void sendDrive(int entityId, float steering, float forward) {
        CHANNEL.sendToServer(new GunPacket(entityId, 0, steering, forward));
    }

    public static void sendDeploy(int entityId) {
        CHANNEL.sendToServer(new GunPacket(entityId, 1, 0.0F, 0.0F));
    }

    public static void sendFire(int entityId) {
        CHANNEL.sendToServer(new GunPacket(entityId, 2, 0.0F, 0.0F));
    }

    private record GunPacket(int entityId, int action, float steering, float forward) {
        static void encode(GunPacket packet, FriendlyByteBuf buf) {
            buf.writeVarInt(packet.entityId);
            buf.writeByte(packet.action);
            buf.writeFloat(packet.steering);
            buf.writeFloat(packet.forward);
        }

        static GunPacket decode(FriendlyByteBuf buf) {
            return new GunPacket(buf.readVarInt(), buf.readUnsignedByte(), buf.readFloat(), buf.readFloat());
        }

        static void handle(GunPacket packet, NetworkEvent.Context context) {
            ServerPlayer player = context.getSender();
            context.enqueueWork(() -> {
                if (player == null || !(player.level().getEntity(packet.entityId) instanceof PolishWz37Entity gun)
                        || gun.getFirstPassenger() != player) return;
                switch (packet.action) {
                    case 0 -> gun.receiveDriveInput(packet.steering, packet.forward);
                    case 1 -> gun.toggleDeployment(player);
                    case 2 -> gun.fire(player);
                    default -> { }
                }
            });
            context.setPacketHandled(true);
        }
    }
}
