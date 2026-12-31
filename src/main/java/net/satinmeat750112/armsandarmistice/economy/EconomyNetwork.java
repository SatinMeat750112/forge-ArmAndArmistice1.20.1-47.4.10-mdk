package net.satinmeat750112.armsandarmistice.economy;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
@Mod.EventBusSubscriber(modid="arms_and_armistice",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class EconomyNetwork {
 private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("arms_and_armistice","economy"),()->"1","1"::equals,"1"::equals);
 private record Request(String action,CompoundTag data){}
 private record View(CompoundTag data){}
 public static void send(String action,CompoundTag data){CHANNEL.sendToServer(new Request(action,data));}
 private static String text(CompoundTag t,String key,int max){String s=t.getString(key).trim();if(s.length()>max)throw new IllegalArgumentException(key+" is too long.");return s;}
 private static long cost(CompoundTag t,String key){long n=t.getLong(key);if(n<0||n>1_000_000_000L)throw new IllegalArgumentException("Prices must be 0–1 billion.");return n;}
 private static String currency(String s){if(!s.equals("physical")&&!s.equals("virtual"))throw new IllegalArgumentException("Choose physical or virtual currency.");return s;}
 private static void handle(Request r,ServerPlayer p){String message="";var d=EconomyData.get(p.server);var t=r.data;String id=t.getString("Id");try{
  if(r.action.startsWith("admin_")&&!p.hasPermissions(2))throw new IllegalArgumentException("Operator permission required.");
  switch(r.action){
   case "refresh" -> {}
   case "buy","sell" -> {EconomyService.trade(p,id,t.getInt("Qty"),r.action.equals("sell"));message="Trade complete.";}
   case "points" -> {EconomyService.buyPoints(p,t.getInt("Qty"));message="Research points purchased.";}
   case "research" -> {EconomyService.research(p,id,t.getBoolean("Currency"));message="Research complete.";}
   case "deposit","withdraw" -> {EconomyService.bank(p,t.getString("Currency"),t.getInt("Qty"),r.action.equals("withdraw"));message="Faction funds updated.";}
   case "admin_offer" -> {EconomyData.item(id);if(d.offers.size()>=2048&&!d.offers.containsKey(id))throw new IllegalArgumentException("Shop limit reached.");var o=new CompoundTag();String tab=text(t,"Tab",48);if(tab.isEmpty())throw new IllegalArgumentException("Enter a shop tab name.");o.putString("Tab",tab);o.putString("Currency",currency(t.getString("Currency")));o.putLong("Buy",cost(t,"Buy"));o.putLong("Sell",cost(t,"Sell"));o.putBoolean("BuyEnabled",t.getBoolean("BuyEnabled"));o.putBoolean("SellEnabled",t.getBoolean("SellEnabled"));d.offers.put(id,o);d.setDirty();message="Shop entry saved.";}
   case "admin_node" -> {if(d.nodes.size()>=512&&!d.nodes.containsKey(id))throw new IllegalArgumentException("Research node limit reached.");var n=new CompoundTag();n.putString("Category",text(t,"Category",48));n.putString("Tree",text(t,"Tree",48));n.putBoolean("Enabled",t.getBoolean("Enabled"));n.putBoolean("Bypass",t.getBoolean("Bypass"));n.putLong("Points",cost(t,"Points"));n.putLong("Cost",cost(t,"Cost"));var parents=new ListTag();String raw=text(t,"ParentText",2048);for(String parent:raw.split(","))if(!parent.isBlank())parents.add(StringTag.valueOf(parent.trim()));n.put("Parents",parents);d.validateNode(id,n);d.nodes.put(id,n);d.setDirty();message="Research node saved.";}
   case "admin_settings" -> {
    String physical=text(t,"Physical",128),name=text(t,"Name",32),kind=currency(t.getString("Default"));EconomyData.item(physical);
    if(name.isBlank())throw new IllegalArgumentException("Enter a currency name.");long pointPrice=cost(t,"PointPrice");
    var banks=d.save(new CompoundTag()).getCompound("Factions");
    if(!physical.equals(d.physical)&&banks.getAllKeys().stream().anyMatch(k->banks.getCompound(k).getLong("Physical")>0))throw new IllegalArgumentException("Withdraw faction physical funds before changing currency item.");
    d.physical=physical;d.currencyName=name;d.defaultCurrency=kind;d.pointPrice=pointPrice;d.pointsForSale=t.getBoolean("PointsForSale");d.setDirty();message="Currency settings saved.";
   }
   case "admin_grant" -> {var target=p.server.getPlayerList().getPlayerByName(text(t,"Player",16));if(target==null)throw new IllegalArgumentException("Player must be online.");long amount=cost(t,"Amount");var a=d.account(target.getUUID());a.putLong("Balance",Math.addExact(a.getLong("Balance"),amount));d.setDirty();message="Virtual currency granted.";}
   default -> throw new IllegalArgumentException("Unknown shop action.");
  }
 }catch(IllegalArgumentException|ArithmeticException e){message=e.getMessage()==null?"Invalid transaction.":e.getMessage();}
  snapshot(p,message);
 }
 public static void snapshot(ServerPlayer p,String message){var d=EconomyData.get(p.server);var t=new CompoundTag();var offers=new CompoundTag();d.offers.forEach((id,o)->offers.put(id,o.copy()));t.put("Offers",offers);var nodes=new CompoundTag();d.nodes.forEach((id,n)->nodes.put(id,n.copy()));t.put("Nodes",nodes);t.put("Account",d.account(p.getUUID()).copy());String team=EconomyData.team(p);t.put("Faction",team.isEmpty()?new CompoundTag():d.faction(team).copy());t.putString("Team",team);t.putString("Physical",d.physical);t.putString("Name",d.currencyName);t.putString("Default",d.defaultCurrency);t.putInt("PhysicalBalance",EconomyService.count(p,EconomyData.item(d.physical)));t.putLong("PointPrice",d.pointPrice);t.putBoolean("PointsForSale",d.pointsForSale);t.putBoolean("Admin",p.hasPermissions(2));t.putString("Message",message.length()>250?message.substring(0,250):message);CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new View(t));}
 @SubscribeEvent public static void setup(FMLCommonSetupEvent e){e.enqueueWork(()->{
  CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER).encoder((p,b)->{b.writeUtf(p.action,32);b.writeNbt(p.data);}).decoder(b->new Request(b.readUtf(32),Objects.requireNonNullElseGet(b.readNbt(),CompoundTag::new))).consumerMainThread((p,c)->{var player=c.get().getSender();if(player!=null)handle(p,player);c.get().setPacketHandled(true);}).add();
  CHANNEL.messageBuilder(View.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder((p,b)->b.writeNbt(p.data)).decoder(b->new View(Objects.requireNonNullElseGet(b.readNbt(),CompoundTag::new))).consumerMainThread((p,c)->{DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->EconomyScreen.receive(p.data));c.get().setPacketHandled(true);}).add();
 });}
}
