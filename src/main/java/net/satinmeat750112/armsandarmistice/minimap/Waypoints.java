package net.satinmeat750112.armsandarmistice.minimap;
import net.minecraft.client.Minecraft;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.*;
import java.util.*;
public final class Waypoints {
    public static class Marker {public String world,dimension,name;public int x,z;}
    static final List<Marker> markers=new ArrayList<>();
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static Path file(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config/arms_and_armistice-waypoints.json");}
    static String world(){var mc=Minecraft.getInstance();return mc.getSingleplayerServer()!=null?"local:"+mc.getSingleplayerServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toAbsolutePath():mc.getCurrentServer()!=null?"server:"+mc.getCurrentServer().ip:"unknown";}
    static List<Marker> current(){var mc=Minecraft.getInstance();if(mc.level==null)return List.of();String w=world(),d=mc.level.dimension().location().toString();return markers.stream().filter(m->w.equals(m.world)&&d.equals(m.dimension)).toList();}
    static void load(){markers.clear();try{if(Files.exists(file())){var values=GSON.fromJson(Files.readString(file()),Marker[].class);if(values!=null)for(var m:values)if(m!=null && m.name!=null)markers.add(m);}}catch(Exception e){com.mojang.logging.LogUtils.getLogger().warn("Cannot load map waypoints",e);}}
    static boolean save(){try{Files.createDirectories(file().getParent());Path tmp=file().resolveSibling(file().getFileName()+".tmp");Files.writeString(tmp,GSON.toJson(markers));Files.move(tmp,file(),StandardCopyOption.REPLACE_EXISTING);return true;}catch(Exception e){com.mojang.logging.LogUtils.getLogger().warn("Cannot save map waypoints",e);return false;}}
}
