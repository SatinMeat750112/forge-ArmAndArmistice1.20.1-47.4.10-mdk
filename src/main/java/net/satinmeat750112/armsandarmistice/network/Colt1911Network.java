package net.satinmeat750112.armsandarmistice.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.item.Colt1911Item;
import net.satinmeat750112.armsandarmistice.item.Model10Item;
import net.satinmeat750112.armsandarmistice.item.Kar98kItem;
import net.satinmeat750112.armsandarmistice.item.M16Item;

@Mod.EventBusSubscriber(modid = ArmsAndArmistice.MODID)
public final class Colt1911Network {
    private static final String VERSION = "6";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(ArmsAndArmistice.MODID, "colt1911"), () -> VERSION, VERSION::equals, VERSION::equals);
    private Colt1911Network() {}
    public static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            CHANNEL.registerMessage(0, Action.class, Action::encode, Action::decode,
                    Action::handle, java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
            CHANNEL.registerMessage(1, Recoil.class, Recoil::encode, Recoil::decode,
                    Recoil::handle, java.util.Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        });
    }
    /** Sent only to the shooter after the server successfully launches a round. */
    public static void recoil(ServerPlayer player, float climb, float sideways) {
        CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), new Recoil(climb, sideways));
    }
    private record Recoil(float climb, float sideways) {
        static void encode(Recoil packet, FriendlyByteBuf buffer) { buffer.writeFloat(packet.climb); buffer.writeFloat(packet.sideways); }
        static Recoil decode(FriendlyByteBuf buffer) { return new Recoil(buffer.readFloat(), buffer.readFloat()); }
        static void handle(Recoil packet, Supplier<NetworkEvent.Context> supplier) {
            var context = supplier.get();
            context.enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                    net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> net.satinmeat750112.armsandarmistice.item.client.M16Recoil.apply(packet.climb, packet.sideways)));
            context.setPacketHandled(true);
        }
    }
    public static void send(int action) { send(action, 0, 0); }
    public static void send(int action, float yaw, float pitch) { CHANNEL.sendToServer(new Action(action, yaw, pitch)); }
    private record Action(int action, float yaw, float pitch) {
        static void encode(Action packet, FriendlyByteBuf buffer) { buffer.writeByte(packet.action); buffer.writeFloat(packet.yaw); buffer.writeFloat(packet.pitch); }
        static Action decode(FriendlyByteBuf buffer) { return new Action(buffer.readUnsignedByte(), buffer.readFloat(), buffer.readFloat()); }
        static void handle(Action packet, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null && packet.action <= 4) {
                    if (M16Item.canOperate(player)) M16Item.request(player, packet.action, packet.yaw, packet.pitch);
                    else if (Kar98kItem.canOperate(player)) Kar98kItem.request(player, packet.action, packet.yaw, packet.pitch);
                    else if (Model10Item.canOperate(player)) Model10Item.request(player, packet.action, packet.yaw, packet.pitch);
                    else Colt1911Item.request(player, packet.action, packet.yaw, packet.pitch);
                }
            });
            context.setPacketHandled(true);
        }
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) { Colt1911Item.tick(player); Model10Item.tick(player); Kar98kItem.tick(player); M16Item.tick(player); }
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) { Colt1911Item.forget(player); Model10Item.forget(player); Kar98kItem.forget(player); M16Item.forget(player); }
    }
    @SubscribeEvent public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) { Colt1911Item.forget(player); Model10Item.forget(player); Kar98kItem.forget(player); M16Item.forget(player); }
    }
}
