package net.satinmeat750112.armsandarmistice.ship;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
public final class ShipRegistry extends SavedData {
 private final Map<UUID,String> classes=new HashMap<>();
 public static ShipRegistry get(MinecraftServer s){return s.overworld().getDataStorage().computeIfAbsent(ShipRegistry::load,ShipRegistry::new,"aa_ship_registry");}
 public static ShipRegistry load(CompoundTag t){var d=new ShipRegistry();for(String k:t.getAllKeys())try{d.classes.put(UUID.fromString(k),t.getString(k));}catch(IllegalArgumentException ignored){}return d;}
 @Override public CompoundTag save(CompoundTag t){classes.forEach((k,v)->t.putString(k.toString(),v));return t;}
 public void update(BuiltShipEntity ship){if(!ship.shipClass().equals(classes.put(ship.getUUID(),ship.shipClass())))setDirty();}
 public boolean contains(UUID id){return classes.containsKey(id);}
 public void remove(UUID id){if(classes.remove(id)!=null)setDirty();}
 public long count(String type){return classes.values().stream().filter(v->v.equalsIgnoreCase(type)).count();}
}
