package net.satinmeat750112.armsandarmistice.network;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.satinmeat750112.armsandarmistice.entity.custom.KubelwagenEntity;
public final class KubelwagenNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(ResourceLocation.fromNamespaceAndPath("arms_and_armistice","kubelwagen"),()->"7","7"::equals,"7"::equals);
    public static void setup(FMLCommonSetupEvent event){event.enqueueWork(()->{
        CHANNEL.registerMessage(5,Launcher.class,Launcher::encode,Launcher::decode,Launcher::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(4,Fire.class,Fire::encode,Fire::decode,Fire::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(3,Canopy.class,Canopy::encode,Canopy::decode,Canopy::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(0,Drive.class,Drive::encode,Drive::decode,Drive::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1,Action.class,Action::encode,Action::decode,Action::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(2,Cruise.class,Cruise::encode,Cruise::decode,Cruise::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
    });}
    public static void launcher(int id,boolean toggle,float yaw,float pitch){CHANNEL.sendToServer(new Launcher(id,toggle,yaw,pitch));}
    private record Launcher(int id,boolean toggle,float yaw,float pitch){
     static void encode(Launcher p,FriendlyByteBuf b){b.writeVarInt(p.id);b.writeBoolean(p.toggle);b.writeFloat(p.yaw);b.writeFloat(p.pitch);}
     static Launcher decode(FriendlyByteBuf b){return new Launcher(b.readVarInt(),b.readBoolean(),b.readFloat(),b.readFloat());}
     static void handle(Launcher p,java.util.function.Supplier<NetworkEvent.Context> supplier){var c=supplier.get();c.enqueueWork(()->{var player=c.getSender();if(player!=null&&player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.KatyushaEntity truck&&truck.getId()==p.id){if(p.toggle)truck.toggleFiringMode(player);else truck.aimCamera(player,p.yaw,p.pitch);}});c.setPacketHandled(true);}
    }
    public static void fire(int id){CHANNEL.sendToServer(new Fire(id));}
    private record Fire(int id){
        static void encode(Fire p,FriendlyByteBuf b){b.writeVarInt(p.id);}static Fire decode(FriendlyByteBuf b){return new Fire(b.readVarInt());}
        static void handle(Fire p,java.util.function.Supplier<NetworkEvent.Context> supplier){var c=supplier.get();c.enqueueWork(()->{var player=c.getSender();if(player!=null&&player.getVehicle() instanceof net.satinmeat750112.armsandarmistice.entity.custom.KatyushaEntity truck&&truck.getId()==p.id)truck.requestVolley(player);});c.setPacketHandled(true);}
    }
    public static void send(int id,float turn,float forward,boolean active){CHANNEL.sendToServer(new Drive(id,turn,forward,active));}
    public static void action(int id,boolean engine){CHANNEL.sendToServer(new Action(id,engine));}
    private record Action(int id,boolean engine) {
        static void encode(Action p,FriendlyByteBuf b){b.writeVarInt(p.id);b.writeBoolean(p.engine);}
        static Action decode(FriendlyByteBuf b){return new Action(b.readVarInt(),b.readBoolean());}
        static void handle(Action p,java.util.function.Supplier<NetworkEvent.Context> supplier){var c=supplier.get();c.enqueueWork(()->{
            var player=c.getSender();if(player!=null && player.getVehicle() instanceof KubelwagenEntity car && car.getId()==p.id) {
                if(p.engine)car.toggleEngine(player);else car.switchSeat(player);
            }
        });c.setPacketHandled(true);}
    }
    public static void cruise(int id){CHANNEL.sendToServer(new Cruise(id));}
    private record Cruise(int id) {
        static void encode(Cruise p,FriendlyByteBuf b){b.writeVarInt(p.id);}
        static Cruise decode(FriendlyByteBuf b){return new Cruise(b.readVarInt());}
        static void handle(Cruise p,java.util.function.Supplier<NetworkEvent.Context> supplier){var c=supplier.get();c.enqueueWork(()->{
            var player=c.getSender();if(player!=null && player.getVehicle() instanceof KubelwagenEntity car && car.getId()==p.id)car.toggleCruise(player);
        });c.setPacketHandled(true);}
    }
    public static void canopy(int id){CHANNEL.sendToServer(new Canopy(id));}
    private record Canopy(int id) {
        static void encode(Canopy p,FriendlyByteBuf b){b.writeVarInt(p.id);}
        static Canopy decode(FriendlyByteBuf b){return new Canopy(b.readVarInt());}
        static void handle(Canopy p,java.util.function.Supplier<NetworkEvent.Context> supplier){var c=supplier.get();c.enqueueWork(()->{
            var player=c.getSender();if(player!=null && player.level().getEntity(p.id) instanceof KubelwagenEntity car)car.toggleCanopy(player);
        });c.setPacketHandled(true);}
    }
    private record Drive(int id,float turn,float forward,boolean active){
        static void encode(Drive p,FriendlyByteBuf b){b.writeVarInt(p.id);b.writeFloat(p.turn);b.writeFloat(p.forward);b.writeBoolean(p.active);}
        static Drive decode(FriendlyByteBuf b){return new Drive(b.readVarInt(),b.readFloat(),b.readFloat(),b.readBoolean());}
        static void handle(Drive p,java.util.function.Supplier<NetworkEvent.Context> supplier){var c=supplier.get();c.enqueueWork(()->{
            var player=c.getSender();if(player!=null && player.getVehicle() instanceof KubelwagenEntity car && car.getId()==p.id && car.isDriver(player)) car.drive(p.turn,p.forward,p.active);
        });c.setPacketHandled(true);}
    }
}
