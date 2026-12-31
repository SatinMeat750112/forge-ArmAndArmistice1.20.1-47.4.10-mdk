package net.satinmeat750112.armsandarmistice.minimap;

import net.minecraft.client.Minecraft;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;

/** Compressed 256-block regions, two blocks per pixel. All cache mutation is on the client thread. */
final class TerrainHistory {
    private static final ExecutorService IO=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"AA map storage");t.setDaemon(true);return t;});
    private static final LinkedHashMap<Long,Region> regions=new LinkedHashMap<>(128,.75F,true);
    private static Path directory;
    private static int generation;
    private static final class Region {final Path file;final int[] colors=new int[16384];boolean loaded,dirty;Region(Path file){this.file=file;}}
    static void open(){
        flush();regions.clear();generation++;directory=null;
        var mc=Minecraft.getInstance();if(mc.level==null)return;
        try{
            String identity=Waypoints.world()+"|"+mc.getUser().getGameProfile().getId()+"|"+mc.level.dimension().location();
            String key=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(identity.getBytes(StandardCharsets.UTF_8)));
            directory=mc.gameDirectory.toPath().resolve("arms_and_armistice/maps").resolve(key);
        }catch(Exception e){com.mojang.logging.LogUtils.getLogger().warn("Cannot open terrain history",e);}
    }
    private static Region region(int x,int z){
        if(directory==null)return null;
        int rx=Math.floorDiv(x,256),rz=Math.floorDiv(z,256);long key=((long)rx<<32)|(rz&0xffffffffL);
        Region found=regions.get(key);if(found!=null)return found;
        Region r=new Region(directory.resolve(rx+"_"+rz+".map.gz"));regions.put(key,r);int epoch=generation;
        IO.execute(()->{
            int[] data=new int[16384];
            try{if(Files.exists(r.file))try(var input=new DataInputStream(new GZIPInputStream(Files.newInputStream(r.file)))){
                if(input.readInt()!=0x41414D31)throw new IOException("Unknown map format");
                for(int i=0;i<data.length;i++)data[i]=input.readInt();
            }}catch(Exception e){com.mojang.logging.LogUtils.getLogger().warn("Cannot read terrain region {}",r.file,e);}
            Minecraft.getInstance().execute(()->{if(epoch==generation){System.arraycopy(data,0,r.colors,0,data.length);r.loaded=true;
                // Old builds wrote this placeholder as terrain for unloaded client chunks.
                for(int i=0;i<r.colors.length;i++)if(r.colors[i]==0xFF282828){r.colors[i]=0;r.dirty=true;}
                TerrainMap.invalidate();}});
        });
        if(regions.size()>128){var iterator=regions.entrySet().iterator();var eldest=iterator.next();save(eldest.getValue());iterator.remove();}
        return r;
    }
    private static int index(int x,int z){return (Math.floorMod(x,256)/2)+(Math.floorMod(z,256)/2)*128;}
    static int get(int x,int z){var r=region(x,z);return r==null||!r.loaded?0:r.colors[index(x,z)];}
    static void put(int x,int z,int color,boolean replace){var r=region(x,z);if(r==null||!r.loaded||color==0)return;int i=index(x,z);
        if(r.colors[i]!=color && (replace||r.colors[i]==0)){r.colors[i]=color;r.dirty=true;TerrainMap.invalidate();}}
    private static void save(Region r){
        if(!r.loaded||!r.dirty)return;r.dirty=false;int[] snapshot=r.colors.clone();
        IO.execute(()->{try{
            Files.createDirectories(r.file.getParent());Path tmp=r.file.resolveSibling(r.file.getFileName()+".tmp");
            try(var output=new DataOutputStream(new GZIPOutputStream(Files.newOutputStream(tmp)))){output.writeInt(0x41414D31);for(int color:snapshot)output.writeInt(color);}
            try{Files.move(tmp,r.file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,r.file,StandardCopyOption.REPLACE_EXISTING);}
        }catch(Exception e){Minecraft.getInstance().execute(()->r.dirty=true);com.mojang.logging.LogUtils.getLogger().warn("Cannot save terrain region {}",r.file,e);}});
    }
    static void flush(){for(var r:regions.values())save(r);}
}
