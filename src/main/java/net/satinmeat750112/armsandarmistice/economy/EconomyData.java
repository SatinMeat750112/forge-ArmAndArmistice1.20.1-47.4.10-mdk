package net.satinmeat750112.armsandarmistice.economy;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.ForgeRegistries;

public final class EconomyData extends SavedData {
 public static final List<String> CATEGORIES=List.of("Navy","Aircraft","Tanks","Trucks and half Tracks","Artillery","Small Arms","Industry","Domestic Goods");
 public final Map<String,CompoundTag> offers=new TreeMap<>(),nodes=new TreeMap<>();
 private CompoundTag players=new CompoundTag(),factions=new CompoundTag();
 public String physical="minecraft:emerald",currencyName="Credits",defaultCurrency="virtual";
 public long pointPrice=10;public boolean pointsForSale=false;
 public static EconomyData get(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(EconomyData::load,EconomyData::new,"aa_economy");}
 public static EconomyData load(CompoundTag tag){var d=new EconomyData();d.players=tag.getCompound("Players");d.factions=tag.getCompound("Factions");for(String id:tag.getCompound("Offers").getAllKeys())d.offers.put(id,tag.getCompound("Offers").getCompound(id));for(String id:tag.getCompound("Nodes").getAllKeys())d.nodes.put(id,tag.getCompound("Nodes").getCompound(id));if(tag.contains("Physical"))d.physical=tag.getString("Physical");if(tag.contains("CurrencyName"))d.currencyName=tag.getString("CurrencyName");if(tag.contains("Default"))d.defaultCurrency=tag.getString("Default");d.pointPrice=tag.contains("PointPrice")?tag.getLong("PointPrice"):10;d.pointsForSale=tag.getBoolean("PointsForSale");return d;}
 @Override public CompoundTag save(CompoundTag tag){tag.put("Players",players);tag.put("Factions",factions);var o=new CompoundTag();offers.forEach(o::put);tag.put("Offers",o);var n=new CompoundTag();nodes.forEach(n::put);tag.put("Nodes",n);tag.putString("Physical",physical);tag.putString("CurrencyName",currencyName);tag.putString("Default",defaultCurrency);tag.putLong("PointPrice",pointPrice);tag.putBoolean("PointsForSale",pointsForSale);return tag;}
 public CompoundTag account(UUID id){String k=id.toString();if(!players.contains(k))players.put(k,new CompoundTag());return players.getCompound(k);}
 public CompoundTag faction(String id){if(!factions.contains(id))factions.put(id,new CompoundTag());return factions.getCompound(id);}
 public void points(UUID id,long delta){var a=account(id);a.putLong("Points",Math.max(0,Math.addExact(a.getLong("Points"),delta)));setDirty();}
 public boolean unlocked(UUID player,String id){var node=nodes.get(id);if(node==null)return true;if(!node.getBoolean("Enabled"))return false;if(node.getBoolean("Bypass"))return true;return account(player).getCompound("Unlocked").getBoolean(id);}
 public boolean prerequisites(UUID player,CompoundTag node){for(Tag value:node.getList("Parents",Tag.TAG_STRING))if(!unlocked(player,value.getAsString()))return false;return true;}
 public static Item item(String id){var key=ResourceLocation.tryParse(id);if(key==null||!ForgeRegistries.ITEMS.containsKey(key))throw new IllegalArgumentException("Unknown item: "+id);var item=ForgeRegistries.ITEMS.getValue(key);if(item==Items.AIR)throw new IllegalArgumentException("Air is not an item.");return item;}
 public static String id(Item item){return ForgeRegistries.ITEMS.getKey(item).toString();}
 public static String team(ServerPlayer p){return p.getTeam()==null?"":p.getTeam().getName();}
 public void validateNode(String id,CompoundTag node){item(id);if(!CATEGORIES.contains(node.getString("Category")))throw new IllegalArgumentException("Choose a research category.");if(node.getString("Tree").isBlank()||node.getString("Tree").length()>48)throw new IllegalArgumentException("Enter a tree name (up to 48 characters).");for(String cost:List.of("Points","Cost"))if(node.getLong(cost)<0||node.getLong(cost)>1_000_000_000L)throw new IllegalArgumentException("Costs must be between 0 and 1 billion.");if(node.getList("Parents",Tag.TAG_STRING).size()>16)throw new IllegalArgumentException("At most 16 prerequisites.");var copy=new TreeMap<>(nodes);copy.put(id,node);checkCycle(id,copy,new HashSet<>(),new HashSet<>());}
 private static void checkCycle(String id,Map<String,CompoundTag> map,Set<String> visiting,Set<String> done){if(done.contains(id))return;if(!visiting.add(id))throw new IllegalArgumentException("Research prerequisites cannot form a cycle.");var n=map.get(id);if(n==null)throw new IllegalArgumentException("Prerequisite has no research node: "+id);for(Tag p:n.getList("Parents",Tag.TAG_STRING))checkCycle(p.getAsString(),map,visiting,done);visiting.remove(id);done.add(id);}
}
