package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
public final class ShipNetwork {
 private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("arms_and_armistice","ship_controls"),()->"10","10"::equals,"10"::equals);
 public static void setup(FMLCommonSetupEvent e){e.enqueueWork(()->{CHANNEL.registerMessage(7,Use.class,Use::encode,Use::decode,Use::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));CHANNEL.registerMessage(0,Drive.class,Drive::encode,Drive::decode,Drive::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));CHANNEL.registerMessage(1,HelmRequest.class,HelmRequest::encode,HelmRequest::decode,HelmRequest::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
 CHANNEL.registerMessage(2,HelmView.class,HelmView::encode,HelmView::decode,HelmView::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_CLIENT));CHANNEL.registerMessage(3,CreateRequest.class,CreateRequest::encode,CreateRequest::decode,CreateRequest::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
 CHANNEL.registerMessage(4,CreateView.class,CreateView::encode,CreateView::decode,CreateView::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_CLIENT));CHANNEL.registerMessage(6,Engine.class,Engine::encode,Engine::decode,Engine::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));CHANNEL.registerMessage(5,Edit.class,Edit::encode,Edit::decode,Edit::handle,java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));});}
 public static void send(int id,float forward,float turn,float vertical){CHANNEL.sendToServer(new Drive(id,forward,turn,vertical));}
 private record Drive(int id,float forward,float turn,float vertical){
  static void encode(Drive p,FriendlyByteBuf b){b.writeVarInt(p.id);b.writeFloat(p.forward);b.writeFloat(p.turn);b.writeFloat(p.vertical);}
  static Drive decode(FriendlyByteBuf b){return new Drive(b.readVarInt(),b.readFloat(),b.readFloat(),b.readFloat());}
  static void handle(Drive p,java.util.function.Supplier<NetworkEvent.Context> s){var c=s.get();c.enqueueWork(()->{var player=c.getSender();if(player!=null && player.getVehicle() instanceof BuiltShipEntity ship && ship.getId()==p.id)ship.input(player,p.forward,p.turn,p.vertical);});c.setPacketHandled(true);}
 }

 public static void helm(int id,boolean save,String name,String type){CHANNEL.sendToServer(new HelmRequest(id,save,name,type));}
 private record HelmRequest(int id,boolean save,String name,String type){
 static void encode(HelmRequest p,FriendlyByteBuf b){b.writeVarInt(p.id);b.writeBoolean(p.save);b.writeUtf(p.name,48);b.writeUtf(p.type,32);}
 static HelmRequest decode(FriendlyByteBuf b){return new HelmRequest(b.readVarInt(),b.readBoolean(),b.readUtf(48),b.readUtf(32));}
 static void handle(HelmRequest p,java.util.function.Supplier<NetworkEvent.Context> s){var c=s.get();c.enqueueWork(()->{var player=c.getSender();if(player==null||!(player.getVehicle() instanceof BuiltShipEntity ship)||ship.getId()!=p.id||!ship.permitted(player))return;
 if(p.save){String name=net.minecraft.SharedConstants.filterText(p.name).trim(),type=net.minecraft.SharedConstants.filterText(p.type).trim();if(!name.isEmpty()&&!type.isEmpty())ship.rename(name,type);}
 var registry=ShipRegistry.get(player.server);registry.update(ship);int ammo=0;for(var part:ship.parts())if(part.data()!=null)ammo+=ammo(part.data());
 CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new HelmView(ship.getId(),ship.shipName(),ship.shipClass(),registry.count(ship.shipClass()),ammo,ship.fuelPercent(),Math.round(ship.flooding()),ship.fuelRemainingTicks(),ship.fuelCapacity(),ship.isUboat(),ship.power().stored(),ship.power().capacity(),ship.batteryMode()));});c.setPacketHandled(true);}
 }
 private static int ammo(net.minecraft.nbt.Tag tag){int total=0;if(tag instanceof net.minecraft.nbt.CompoundTag t){String id=t.getString("id");if(id.startsWith("arms_and_armistice:")&&(id.contains("shell")||id.contains("round_")||id.contains("ammo")||id.startsWith("arms_and_armistice:he_")||id.endsWith("_round"))&&t.contains("Count"))return Math.max(0,t.getByte("Count"));for(String k:t.getAllKeys())total+=ammo(t.get(k));}else if(tag instanceof net.minecraft.nbt.ListTag list)for(var t:list)total+=ammo(t);return total;}
 public record HelmView(int id,String name,String type,long count,int ammo,int fuel,int flooding,long fuelTicks,int capacity,boolean uboat,long battery,long batteryCapacity,boolean batteryMode){
 static void encode(HelmView p,FriendlyByteBuf b){b.writeVarInt(p.id);b.writeUtf(p.name,48);b.writeUtf(p.type,32);b.writeLong(p.count);b.writeVarInt(p.ammo);b.writeVarInt(p.fuel);b.writeVarInt(p.flooding);b.writeVarLong(p.fuelTicks);b.writeVarInt(p.capacity);b.writeBoolean(p.uboat);b.writeVarLong(p.battery);b.writeVarLong(p.batteryCapacity);b.writeBoolean(p.batteryMode);}
 static HelmView decode(FriendlyByteBuf b){return new HelmView(b.readVarInt(),b.readUtf(48),b.readUtf(32),b.readLong(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarLong(),b.readVarInt(),b.readBoolean(),b.readVarLong(),b.readVarLong(),b.readBoolean());}
 static void handle(HelmView p,java.util.function.Supplier<NetworkEvent.Context> s){var c=s.get();c.enqueueWork(()->net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,()->()->ShipHelmScreen.open(p)));c.setPacketHandled(true);}
 }

 public static void creation(net.minecraft.core.BlockPos pos,boolean create,String name,String type,boolean uboat){CHANNEL.sendToServer(new CreateRequest(pos,create,name,type,uboat));}
 public static void creationView(net.minecraft.server.level.ServerPlayer p,net.minecraft.core.BlockPos pos,String name,String type,String message){creationView(p,pos,name,type,message,false);}
 public static void creationView(net.minecraft.server.level.ServerPlayer p,net.minecraft.core.BlockPos pos,String name,String type,String message,boolean uboat){var preview=ShipAssembly.preview(p,pos);CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new CreateView(pos,preview.checks(),name,type,message,preview.hull().safe(),preview.hull().message(),preview.hull().breaches(),uboat));}
 private record CreateRequest(net.minecraft.core.BlockPos pos,boolean create,String name,String type,boolean uboat){
 static void encode(CreateRequest p,FriendlyByteBuf b){b.writeBlockPos(p.pos);b.writeBoolean(p.create);b.writeUtf(p.name,48);b.writeUtf(p.type,32);b.writeBoolean(p.uboat);}
 static CreateRequest decode(FriendlyByteBuf b){return new CreateRequest(b.readBlockPos(),b.readBoolean(),b.readUtf(48),b.readUtf(32),b.readBoolean());}
 static void handle(CreateRequest p,java.util.function.Supplier<NetworkEvent.Context> s){var c=s.get();c.enqueueWork(()->{var player=c.getSender();if(player==null||!ShipAssembly.atHelm(player,p.pos))return;
 String name=net.minecraft.SharedConstants.filterText(p.name).trim(),type=net.minecraft.SharedConstants.filterText(p.type).trim();
 if(p.create&&!name.isEmpty()&&!type.isEmpty()){String result=ShipAssembly.create(player,p.pos,name,type,p.uboat);if(result.isEmpty())CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new CreateView(p.pos,-1,name,type,"",true,"",new long[0],p.uboat));else creationView(player,p.pos,name,type,result,p.uboat);}
 else creationView(player,p.pos,name,type,"",p.uboat);});c.setPacketHandled(true);}
 }
 public record CreateView(net.minecraft.core.BlockPos pos,int checks,String name,String type,String message,boolean hullSafe,String hullMessage,long[] breaches,boolean uboat){
 static void encode(CreateView p,FriendlyByteBuf b){b.writeBlockPos(p.pos);b.writeInt(p.checks);b.writeUtf(p.name,48);b.writeUtf(p.type,32);b.writeUtf(p.message,256);b.writeBoolean(p.hullSafe);b.writeUtf(p.hullMessage,256);b.writeLongArray(p.breaches);b.writeBoolean(p.uboat);}
 static CreateView decode(FriendlyByteBuf b){return new CreateView(b.readBlockPos(),b.readInt(),b.readUtf(48),b.readUtf(32),b.readUtf(256),b.readBoolean(),b.readUtf(256),b.readLongArray(new long[0],2048),b.readBoolean());}
 static void handle(CreateView p,java.util.function.Supplier<NetworkEvent.Context> s){var c=s.get();c.enqueueWork(()->net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,()->()->ShipCreationScreen.open(p)));c.setPacketHandled(true);}
 }

 public static void use(int id){CHANNEL.sendToServer(new Use(id));}
 private record Use(int id){static void encode(Use p,FriendlyByteBuf b){b.writeVarInt(p.id);}static Use decode(FriendlyByteBuf b){return new Use(b.readVarInt());}static void handle(Use p,java.util.function.Supplier<NetworkEvent.Context> s){var c=s.get();c.enqueueWork(()->{if(c.getSender()!=null)ShipBlockAccess.use(c.getSender(),p.id);});c.setPacketHandled(true);}}
 public static void engine(int id){CHANNEL.sendToServer(new Engine(id));}
 private record Engine(int id){static void encode(Engine p,FriendlyByteBuf b){b.writeVarInt(p.id);}static Engine decode(FriendlyByteBuf b){return new Engine(b.readVarInt());}static void handle(Engine p,java.util.function.Supplier<NetworkEvent.Context> supplier){var c=supplier.get();c.enqueueWork(()->{var player=c.getSender();if(player!=null&&player.level().getEntity(p.id) instanceof BuiltShipEntity ship)ship.openEngine(player);});c.setPacketHandled(true);}}
 public static void edit(int id,boolean place){CHANNEL.sendToServer(new Edit(id,place));}
 private record Edit(int id,boolean place){
 static void encode(Edit p,FriendlyByteBuf b){b.writeVarInt(p.id);b.writeBoolean(p.place);}
 static Edit decode(FriendlyByteBuf b){return new Edit(b.readVarInt(),b.readBoolean());}
 static void handle(Edit p,java.util.function.Supplier<NetworkEvent.Context> s){var c=s.get();c.enqueueWork(()->{if(c.getSender()!=null)ShipEditing.edit(c.getSender(),p.id,p.place);});c.setPacketHandled(true);}
 }
}
