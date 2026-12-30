package net.satinmeat750112.armsandarmistice.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraft.network.FriendlyByteBuf;
import net.satinmeat750112.armsandarmistice.entity.custom.M4ShermanEntity;

@Mod.EventBusSubscriber(
        modid = "arms_and_armistice",
        bus = Mod.EventBusSubscriber.Bus.MOD
)
public final class ShermanNetwork {
    private static final String PROTOCOL_VERSION = "11";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("arms_and_armistice", "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static boolean registered = false;

    private ShermanNetwork() {}

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            if (registered) return;

            CHANNEL.registerMessage(
                    0,
                    FireShermanPacket.class,
                    FireShermanPacket::encode,
                    FireShermanPacket::decode,
                    (packet, contextSupplier) ->
                            FireShermanPacket.handle(packet, contextSupplier.get())
            );

            CHANNEL.registerMessage(
                    1,
                    DriveShermanPacket.class,
                    DriveShermanPacket::encode,
                    DriveShermanPacket::decode,
                    (packet, contextSupplier) ->
                            DriveShermanPacket.handle(packet, contextSupplier.get())
            );

            CHANNEL.registerMessage(
                    2,
                    ToggleEnginePacket.class,
                    ToggleEnginePacket::encode,
                    ToggleEnginePacket::decode,
                    (packet, contextSupplier) ->
                            ToggleEnginePacket.handle(packet, contextSupplier.get())
            );

            CHANNEL.registerMessage(3, SwitchPositionPacket.class,
                    SwitchPositionPacket::encode, SwitchPositionPacket::decode,
                    (packet, context) -> SwitchPositionPacket.handle(packet, context.get()));
            CHANNEL.registerMessage(4, ToggleHatchPacket.class,
                    ToggleHatchPacket::encode, ToggleHatchPacket::decode,
                    (packet, context) -> ToggleHatchPacket.handle(packet, context.get()));
            CHANNEL.registerMessage(5, ToggleCommanderGunPacket.class,
                    ToggleCommanderGunPacket::encode, ToggleCommanderGunPacket::decode,
                    (packet, context) -> ToggleCommanderGunPacket.handle(packet, context.get()));
            CHANNEL.registerMessage(6, ToggleB1GunPacket.class, ToggleB1GunPacket::encode, ToggleB1GunPacket::decode,
                    (packet, context) -> ToggleB1GunPacket.handle(packet,context.get()));
            CHANNEL.registerMessage(7, ToggleHEPacket.class, ToggleHEPacket::encode, ToggleHEPacket::decode,
                    (packet, context) -> ToggleHEPacket.handle(packet, context.get()));
            CHANNEL.registerMessage(8, PantherMachineGunPacket.class, PantherMachineGunPacket::encode, PantherMachineGunPacket::decode,
                    (packet, context) -> PantherMachineGunPacket.handle(packet,context.get()));
            CHANNEL.registerMessage(9, SetGunnerSightPacket.class, SetGunnerSightPacket::encode, SetGunnerSightPacket::decode,
                    (packet, context) -> SetGunnerSightPacket.handle(packet,context.get()));
            CHANNEL.registerMessage(10, DebugCameraPacket.class, DebugCameraPacket::encode, DebugCameraPacket::decode,
                    (packet, context) -> DebugCameraPacket.handle(packet,context.get()),
                    java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
            CHANNEL.registerMessage(11,FreecamPacket.class,FreecamPacket::encode,FreecamPacket::decode,
                (packet,context)->FreecamPacket.handle(packet,context.get()),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
            registered = true;
        });
    }

    public record FreecamPacket(boolean enabled) {
        public static void encode(FreecamPacket p,FriendlyByteBuf b){b.writeBoolean(p.enabled());}
        public static FreecamPacket decode(FriendlyByteBuf b){return new FreecamPacket(b.readBoolean());}
        public static void handle(FreecamPacket p,net.minecraftforge.network.NetworkEvent.Context c){c.enqueueWork(()->net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,()->()->net.satinmeat750112.armsandarmistice.entity.client.DebugFreecamClient.set(p.enabled())));c.setPacketHandled(true);}
    }
    public record DebugCameraPacket(boolean enabled) {
        public static void encode(DebugCameraPacket p,FriendlyByteBuf b) {b.writeBoolean(p.enabled());}
        public static DebugCameraPacket decode(FriendlyByteBuf b) {return new DebugCameraPacket(b.readBoolean());}
        public static void handle(DebugCameraPacket p,net.minecraftforge.network.NetworkEvent.Context ctx) {
            ctx.enqueueWork(()->net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                ()->()->net.satinmeat750112.armsandarmistice.entity.client.ShermanSightClient.setDebugCamera(p.enabled())));
            ctx.setPacketHandled(true);
        }
    }
    public static void sendSetGunnerSight(int entityId,boolean enabled) {CHANNEL.sendToServer(new SetGunnerSightPacket(entityId,enabled));}
    public record SetGunnerSightPacket(int entityId,boolean enabled) {
        public static void encode(SetGunnerSightPacket p,FriendlyByteBuf b) {b.writeInt(p.entityId());b.writeBoolean(p.enabled());}
        public static SetGunnerSightPacket decode(FriendlyByteBuf b) {return new SetGunnerSightPacket(b.readInt(),b.readBoolean());}
        public static void handle(SetGunnerSightPacket p,net.minecraftforge.network.NetworkEvent.Context ctx) {
            var player=ctx.getSender();
            ctx.enqueueWork(()->{if(player!=null && player.getVehicle() instanceof M4ShermanEntity tank && tank.getId()==p.entityId())tank.setGunnerSight(player,p.enabled());});
            ctx.setPacketHandled(true);
        }
    }
    public static void sendPantherMachineGun(int entityId,boolean roof) { CHANNEL.sendToServer(new PantherMachineGunPacket(entityId,roof)); }
    public record PantherMachineGunPacket(int entityId,boolean roof) {
        public static void encode(PantherMachineGunPacket p,FriendlyByteBuf b) {b.writeInt(p.entityId());b.writeBoolean(p.roof());}
        public static PantherMachineGunPacket decode(FriendlyByteBuf b) {return new PantherMachineGunPacket(b.readInt(),b.readBoolean());}
        public static void handle(PantherMachineGunPacket p,net.minecraftforge.network.NetworkEvent.Context ctx) {
            var player=ctx.getSender();
            ctx.enqueueWork(()->{if(player!=null && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.PantherGEntity tank && tank.getId()==p.entityId()) tank.fireMachineGun(player,p.roof()); else if(player!=null && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.TigerIIEntity tiger && tiger.getId()==p.entityId()) tiger.fireMachineGuns(player); else if(player!=null && p.roof() && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.StugIIIGEntity stug && stug.getId()==p.entityId()) stug.fireMachineGun(player); else if(player!=null && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.MarkVEntity mark && mark.getId()==p.entityId())mark.fireMachineGun(player); else if(player!=null && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.A7VEntity a7v && a7v.getId()==p.entityId())a7v.fireMachineGun(player);});
            ctx.setPacketHandled(true);
        }
    }
    public static void sendToggleHE(int entityId) { CHANNEL.sendToServer(new ToggleHEPacket(entityId)); }
    public record ToggleHEPacket(int entityId) {
        public static void encode(ToggleHEPacket p, FriendlyByteBuf b) { b.writeInt(p.entityId()); }
        public static ToggleHEPacket decode(FriendlyByteBuf b) { return new ToggleHEPacket(b.readInt()); }
        public static void handle(ToggleHEPacket p, net.minecraftforge.network.NetworkEvent.Context ctx) {
            var player = ctx.getSender();
            ctx.enqueueWork(() -> {
                if (player != null && player.getVehicle() instanceof M4ShermanEntity tank && tank.getId() == p.entityId())
                    tank.toggleHE(player);
            });
            ctx.setPacketHandled(true);
        }
    }
    public static void sendToggleB1Gun(int entityId) {CHANNEL.sendToServer(new ToggleB1GunPacket(entityId));}
    public record ToggleB1GunPacket(int entityId) {
        public static void encode(ToggleB1GunPacket p,FriendlyByteBuf b){b.writeInt(p.entityId());}
        public static ToggleB1GunPacket decode(FriendlyByteBuf b){return new ToggleB1GunPacket(b.readInt());}
        public static void handle(ToggleB1GunPacket p,net.minecraftforge.network.NetworkEvent.Context ctx){
            var player=ctx.getSender();
            ctx.enqueueWork(()->{if(player!=null && player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.CharB1Entity tank && tank.getId()==p.entityId())tank.toggleSelectedGun(player);});
            ctx.setPacketHandled(true);
        }
    }
    public static void sendFireRequest(int entityId) {
        CHANNEL.sendToServer(new FireShermanPacket(entityId, false, 0.0F, 0.0F, Vec3.ZERO));
    }

    public static void sendSightedFireRequest(int entityId, float yaw, float pitch, Vec3 origin) {
        CHANNEL.sendToServer(new FireShermanPacket(entityId, true, yaw, pitch, origin));
    }

    public static void sendDriveInput(int entityId, float steering, float forward) {
        CHANNEL.sendToServer(new DriveShermanPacket(entityId, steering, forward));
    }

    public static void sendSwitchPosition(int entityId) {
        CHANNEL.sendToServer(new SwitchPositionPacket(entityId));
    }

    public static class SwitchPositionPacket {
        private final int entityId;
        public SwitchPositionPacket(int entityId) { this.entityId = entityId; }
        public static void encode(SwitchPositionPacket packet, FriendlyByteBuf buf) { buf.writeInt(packet.entityId); }
        public static SwitchPositionPacket decode(FriendlyByteBuf buf) { return new SwitchPositionPacket(buf.readInt()); }
        public static void handle(SwitchPositionPacket packet, net.minecraftforge.network.NetworkEvent.Context context) {
            ServerPlayer player = context.getSender();
            context.enqueueWork(() -> {
                if (player != null && player.level().getEntity(packet.entityId) instanceof M4ShermanEntity tank)
                    tank.switchCrewPosition(player);
            });
            context.setPacketHandled(true);
        }
    }

    public static void sendToggleCommanderGun(int entityId) {
        CHANNEL.sendToServer(new ToggleCommanderGunPacket(entityId));
    }

    public record ToggleCommanderGunPacket(int entityId) {
        public static void encode(ToggleCommanderGunPacket packet, FriendlyByteBuf buf) { buf.writeInt(packet.entityId()); }
        public static ToggleCommanderGunPacket decode(FriendlyByteBuf buf) { return new ToggleCommanderGunPacket(buf.readInt()); }
        public static void handle(ToggleCommanderGunPacket packet, net.minecraftforge.network.NetworkEvent.Context context) {
            ServerPlayer player = context.getSender();
            context.enqueueWork(() -> {
                if (player != null && player.level().getEntity(packet.entityId()) instanceof M4ShermanEntity tank)
                    tank.toggleCommanderGun(player);
            });
            context.setPacketHandled(true);
        }
    }

    public static void sendToggleHatch(int entityId) {
        CHANNEL.sendToServer(new ToggleHatchPacket(entityId));
    }

    public record ToggleHatchPacket(int entityId) {
        public static void encode(ToggleHatchPacket packet, FriendlyByteBuf buf) { buf.writeInt(packet.entityId()); }
        public static ToggleHatchPacket decode(FriendlyByteBuf buf) { return new ToggleHatchPacket(buf.readInt()); }
        public static void handle(ToggleHatchPacket packet, net.minecraftforge.network.NetworkEvent.Context context) {
            ServerPlayer player = context.getSender();
            context.enqueueWork(() -> {
                if (player != null && player.level().getEntity(packet.entityId()) instanceof M4ShermanEntity tank)
                    tank.toggleCommanderHatch(player);
            });
            context.setPacketHandled(true);
        }
    }

    public static void sendToggleEngine(int entityId) {
        CHANNEL.sendToServer(new ToggleEnginePacket(entityId));
    }

    public static class ToggleEnginePacket {
        private final int entityId;

        public ToggleEnginePacket(int entityId) {
            this.entityId = entityId;
        }

        public static void encode(ToggleEnginePacket packet, FriendlyByteBuf buf) {
            buf.writeInt(packet.entityId);
        }

        public static ToggleEnginePacket decode(FriendlyByteBuf buf) {
            return new ToggleEnginePacket(buf.readInt());
        }

        public static void handle(ToggleEnginePacket packet,
                                  net.minecraftforge.network.NetworkEvent.Context context) {
            ServerPlayer player = context.getSender();
            context.enqueueWork(() -> {
                if (player != null
                        && player.level().getEntity(packet.entityId) instanceof M4ShermanEntity tank
                        && tank.isDriver(player)) {
                    tank.toggleEngine();
                }
            });
            context.setPacketHandled(true);
        }
    }

    public static class DriveShermanPacket {
        private final int entityId;
        private final float steering;
        private final float forward;

        public DriveShermanPacket(int entityId, float steering, float forward) {
            this.entityId = entityId;
            this.steering = steering;
            this.forward = forward;
        }

        public static void encode(DriveShermanPacket packet, FriendlyByteBuf buf) {
            buf.writeInt(packet.entityId);
            buf.writeFloat(packet.steering);
            buf.writeFloat(packet.forward);
        }

        public static DriveShermanPacket decode(FriendlyByteBuf buf) {
            return new DriveShermanPacket(buf.readInt(), buf.readFloat(), buf.readFloat());
        }

        public static void handle(
                DriveShermanPacket packet,
                net.minecraftforge.network.NetworkEvent.Context context
        ) {
            ServerPlayer player = context.getSender();
            context.enqueueWork(() -> {
                if (player != null
                        && player.level().getEntity(packet.entityId) instanceof M4ShermanEntity tank
                        && tank.isDriver(player)) {
                    tank.receiveDriveInput(packet.steering, packet.forward);
                }
            });
            context.setPacketHandled(true);
        }
    }

    public static class FireShermanPacket {
        private final int entityId;
        private final boolean sighted;
        private final float yaw;
        private final float pitch;
        private final Vec3 sightOrigin;

        public FireShermanPacket(int entityId, boolean sighted, float yaw, float pitch, Vec3 sightOrigin) {
            this.entityId = entityId;
            this.sighted = sighted;
            this.yaw = yaw;
            this.pitch = pitch;
            this.sightOrigin = sightOrigin;
        }

        public static void encode(FireShermanPacket packet, FriendlyByteBuf buf) {
            buf.writeInt(packet.entityId);
            buf.writeBoolean(packet.sighted);
            buf.writeFloat(packet.yaw);
            buf.writeFloat(packet.pitch);
            buf.writeDouble(packet.sightOrigin.x);
            buf.writeDouble(packet.sightOrigin.y);
            buf.writeDouble(packet.sightOrigin.z);
        }

        public static FireShermanPacket decode(FriendlyByteBuf buf) {
            return new FireShermanPacket(buf.readInt(), buf.readBoolean(), buf.readFloat(), buf.readFloat(),
                    new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()));
        }

        public static void handle(FireShermanPacket packet,
                                  net.minecraftforge.network.NetworkEvent.Context context) {
            ServerPlayer player = context.getSender();
            context.enqueueWork(() -> {
                if (player != null
                        && player.level().getEntity(packet.entityId) instanceof M4ShermanEntity tank
                        && tank.canOperateMainGun(player)) {
                    if (packet.sighted) {
                        tank.fireSightedMainGun(player, packet.yaw, packet.pitch, packet.sightOrigin);
                    } else {
                        tank.fireMainGun(player);
                    }
                }
            });
            context.setPacketHandled(true);
        }
    }
}
