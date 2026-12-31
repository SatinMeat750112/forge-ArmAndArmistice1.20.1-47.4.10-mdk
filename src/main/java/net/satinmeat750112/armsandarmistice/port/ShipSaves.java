package net.satinmeat750112.armsandarmistice.port;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.satinmeat750112.armsandarmistice.ship.*;

/** Versioned, portable design files; physical ships are stored separately to avoid cargo cloning. */
public final class ShipSaves {
    private ShipSaves() {}
    public static Path folder(MinecraftServer server,boolean stored) throws IOException {
        Path root=server.getWorldPath(LevelResource.ROOT).resolve(stored?"ship_storage":"ship_saves");
        Files.createDirectories(root);return root;
    }
    public static Path file(MinecraftServer server,boolean stored,UUID id) throws IOException {return folder(server,stored).resolve(id+".nbt");}
    public static void write(Path path,CompoundTag tag) throws IOException {
        Path temporary=Files.createTempFile(path.getParent(),"ship-",".tmp");
        try {NbtIo.writeCompressed(tag,temporary.toFile());try{Files.move(temporary,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(temporary,path,StandardCopyOption.REPLACE_EXISTING);}}
        finally {Files.deleteIfExists(temporary);}
    }
    public static CompoundTag read(Path path) throws IOException {
        if(Files.isSymbolicLink(path)||!Files.isRegularFile(path)||Files.size(path)>16*1024*1024)throw new IOException("Missing or oversized ship save.");
        try(var input=new DataInputStream(new BufferedInputStream(new GZIPInputStream(Files.newInputStream(path))))) {
            CompoundTag tag=NbtIo.read(input,new NbtAccounter(64L*1024*1024));validate(tag);return tag;
        }
    }
    public static void validate(CompoundTag tag) throws IOException {
        if(tag.getInt("Version")!=1)throw new IOException("Unsupported ship-save version.");
        CompoundTag build=tag.getCompound("Entity").getCompound("Ship");var blocks=build.getList("Blocks",Tag.TAG_COMPOUND);
        if(blocks.isEmpty()||blocks.size()>ShipAssembly.MAX_BLOCKS)throw new IOException("Ship must contain 1–20,000 blocks.");
        if(!Double.isFinite(tag.getDouble("WaterlineOffset"))||Math.abs(tag.getDouble("WaterlineOffset"))>4096)throw new IOException("Invalid waterline.");
        Set<Long> offsets=new HashSet<>();
        for(Tag value:blocks) {
            var row=(CompoundTag)value;var id=ResourceLocation.tryParse(row.getCompound("State").getString("Name"));
            if(id==null||!ForgeRegistries.BLOCKS.containsKey(id)||!offsets.add(row.getLong("Pos")))throw new IOException("Unknown block or duplicate block position.");
            if(ForgeRegistries.BLOCKS.getValue(id)==PortContent.PORT.get())throw new IOException("A ship cannot contain a port.");
        }
        if(!build.hasUUID("Owner"))throw new IOException("Ship save has no owner.");
    }
    public static boolean permitted(ServerPlayer player,CompoundTag tag) {
        var build=tag.getCompound("Entity").getCompound("Ship");
        return ShipOwnership.allows(player,build.hasUUID("Owner")?build.getUUID("Owner"):null,build.getString("Faction"));
    }
    public static CompoundTag snapshot(BuiltShipEntity ship,boolean stored,double waterOffset) {
        ship.flushEngines();CompoundTag entity=ship.saveWithoutId(new CompoundTag());
        entity.remove("Passengers");entity.remove("Leash");
        if(!stored) {
            CompoundTag build=entity.getCompound("Ship").copy();
            for(Tag value:build.getList("Blocks",Tag.TAG_COMPOUND)) {
                var row=(CompoundTag)value;var old=row.getCompound("Data");row.remove("Data");
                if(old.contains("Materials")){var appearance=new CompoundTag();appearance.put("Materials",old.getCompound("Materials").copy());row.put("Data",appearance);}
            }
            entity=new CompoundTag();entity.put("Ship",build);
        }
        CompoundTag tag=new CompoundTag();tag.putInt("Version",1);tag.putBoolean("Stored",stored);tag.put("Entity",entity);
        tag.putDouble("WaterlineOffset",waterOffset);int above=0,below=0;double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;
        for(var part:ship.parts()){double y=part.offset().getY();if(y>=waterOffset)above++;else below++;min=Math.min(min,y);max=Math.max(max,y+1);}
        tag.putInt("AboveWaterBlocks",above);tag.putInt("BelowWaterBlocks",below);tag.putDouble("Draft",Math.max(0,waterOffset-min));tag.putDouble("Freeboard",Math.max(0,max-waterOffset));
        return tag;
    }
    public static UUID saveDesign(BuiltShipEntity ship,double waterOffset) throws IOException {
        ship.setDesignWaterline(waterOffset);UUID id=UUID.randomUUID();var tag=snapshot(ship,false,waterOffset);validate(tag);write(file(ship.level().getServer(),false,id),tag);return id;
    }
    public static CompoundTag summary(UUID id,CompoundTag tag) {
        var build=tag.getCompound("Entity").getCompound("Ship");var out=new CompoundTag();out.putUUID("Id",id);
        out.putString("Name",clip(build.getString("ShipName"),48));out.putString("Class",clip(build.getString("ShipClass"),32));
        out.putInt("Blocks",build.getList("Blocks",Tag.TAG_COMPOUND).size());out.putDouble("Draft",tag.getDouble("Draft"));out.putDouble("Freeboard",tag.getDouble("Freeboard"));
        out.putInt("Above",tag.getInt("AboveWaterBlocks"));out.putInt("Below",tag.getInt("BelowWaterBlocks"));return out;
    }
    private static String clip(String value,int length){return value.substring(0,Math.min(length,value.length()));}
    public static CompoundTag catalogue(ServerPlayer player,boolean stored,int page) throws IOException {
        List<Path> files;try(var stream=Files.list(folder(player.server,stored))){files=stream.filter(p->p.getFileName().toString().matches("[0-9a-fA-F-]{36}\\.nbt")).sorted().toList();}
        int start=Math.min(Math.max(0,page),100000)*32;var entries=new ListTag();int invalid=0;
        for(int i=start;i<Math.min(files.size(),start+32);i++)try {
            var path=files.get(i);var data=read(path);if(data.getBoolean("Stored")!=stored||!permitted(player,data))continue;
            UUID id=UUID.fromString(path.getFileName().toString().replace(".nbt",""));entries.add(summary(id,data));
        }catch(IOException|RuntimeException e){invalid++;}
        var result=new CompoundTag();result.put("Entries",entries);result.putBoolean("More",start+32<files.size());result.putInt("Invalid",invalid);return result;
    }
}
