package net.satinmeat750112.armsandarmistice.port;

import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.satinmeat750112.armsandarmistice.ship.*;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;
import net.satinmeat750112.armsandarmistice.claims.Territories;

public final class PortOperations {
    private PortOperations() {}
    public static void ready(ServerPlayer player,PortBlockEntity port) {
        if(!port.permitted(player)||!Territories.storage(player.level(),port.getBlockPos(),player))throw new IllegalArgumentException("You cannot use this port.");
        if(port.remaining()>0)throw new IllegalArgumentException("Port ready in "+((port.remaining()+19)/20)+" seconds.");
    }
    public static List<BuiltShipEntity.Part> parts(ServerPlayer player,CompoundTag tag) {
        List<BuiltShipEntity.Part> parts=new ArrayList<>();
        for(Tag entry:tag.getCompound("Entity").getCompound("Ship").getList("Blocks",Tag.TAG_COMPOUND)) {
            var row=(CompoundTag)entry;BlockState state=NbtUtils.readBlockState(player.level().holderLookup(Registries.BLOCK),row.getCompound("State"));
            if(state.isAir()||!ShipConstruction.allowed(state,player)||state.is(PortContent.PORT.get()))throw new IllegalArgumentException("Save contains a block that cannot be used on ships.");
            parts.add(new BuiltShipEntity.Part(BlockPos.of(row.getLong("Pos")),state,row.contains("Data")?row.getCompound("Data").copy():null));
        }
        return parts;
    }
    public static void launch(ServerPlayer player,PortBlockEntity port,UUID id,boolean stored) throws IOException {
        ready(player,port);var path=ShipSaves.file(player.server,stored,id);var tag=ShipSaves.read(path);
        if(tag.getBoolean("Stored")!=stored||!ShipSaves.permitted(player,tag))throw new IllegalArgumentException("This save belongs to another player or faction.");
        if(stored) {
            var entity=tag.getCompound("Entity");
            if(!entity.hasUUID("UUID"))throw new IllegalArgumentException("Stored ship has no identity.");
            UUID uuid=entity.getUUID("UUID");
            for(var level:player.server.getAllLevels())if(level.getEntity(uuid)!=null)throw new IllegalArgumentException("That ship already exists in the world.");
            if(ShipRegistry.get(player.server).contains(uuid))throw new IllegalArgumentException("That ship is still registered in the world. Load it before resolving its storage record.");
        }
        var build=tag.getCompound("Entity").getCompound("Ship");var parts=parts(player,tag);
        if(!stored && !ShipAssembly.hasRequirements(ShipAssembly.checks(parts.stream().map(BuiltShipEntity.Part::state).toList()),build.getBoolean("Uboat")))throw new IllegalArgumentException("Saved ship is missing required components.");
        var ship=ModEntities.BUILT_SHIP.get().create(player.serverLevel());if(ship==null)throw new IllegalArgumentException("Cannot initialize ship.");
        boolean spawned=false;
        try {
            if(stored)ship.load(tag.getCompound("Entity").copy());
            else {
                // Even manually imported designs are sanitized before construction.
                parts=parts.stream().map(p->{CompoundTag data=null;if(p.data()!=null&&p.data().contains("Materials")){data=new CompoundTag();data.put("Materials",p.data().getCompound("Materials").copy());}return new BuiltShipEntity.Part(p.offset(),p.state(),data);}).toList();
                Direction heading=Direction.byName(build.getString("Heading"));if(heading==null||heading.getAxis().isVertical())heading=Direction.NORTH;
                ship.initialize(player.getUUID(),heading,parts);ship.setOwnership(player.getUUID(),ShipOwnership.faction(player));ship.setUboat(build.getBoolean("Uboat"));
            }
            ship.setDesignWaterline(tag.getDouble("WaterlineOffset"));
            ship.refreshBounds();
            AABB berth=port.region();var local=ship.getBoundingBox();
            double x=(berth.minX+berth.maxX)/2-(local.getCenter().x-ship.getX());
            double z=(berth.minZ+berth.maxZ)/2-(local.getCenter().z-ship.getZ());
            ship.setPos(x,port.waterY-tag.getDouble("WaterlineOffset"),z);
            ship.refreshBounds();
            AABB bounds=ship.getBoundingBox();
            if(!berth.contains(bounds.minX,bounds.minY,bounds.minZ)||!berth.contains(bounds.maxX-.0001,bounds.maxY-.0001,bounds.maxZ-.0001))throw new IllegalArgumentException("Ship does not fit the configured berth bounds.");
            Map<BlockPos,BlockState> projected=new HashMap<>();
            for(var part:ship.parts()) {
                BlockPos at=BlockPos.containing(ship.localToWorld(new Vec3(part.offset().getX(),part.offset().getY()+.5,part.offset().getZ())));
                projected.put(at,part.state());
                if(!player.serverLevel().hasChunkAt(at)||!Territories.build(player.level(),at,player))throw new IllegalArgumentException("Destination must be loaded and accessible to your faction.");
            }
            if(!stored){
                if(ship.parts().stream().filter(p->p.state().is(net.satinmeat750112.armsandarmistice.Blocks.ModBlocks.HELM.get())).count()!=1)throw new IllegalArgumentException("A design must have exactly one helm.");
                var hull=ShipHullCheck.inspect(player.serverLevel(),projected);if(!hull.safe())throw new IllegalArgumentException(hull.message());
            }
            if(!ShipAssembly.canMove(ship,ship.position(),ship.getYRot()))throw new IllegalArgumentException("Berth is obstructed, overlaps another ship, or has no water.");
            if(!player.level().getEntitiesOfClass(Player.class,bounds).isEmpty())throw new IllegalArgumentException("Clear players from the berth before launching.");
            if(!net.satinmeat750112.armsandarmistice.war.WarEvents.allowShip(player,build.getString("ShipClass"),ship.blockPosition()))throw new IllegalArgumentException("War deployment not authorized.");
            if(stored) {
                // Reserve the file first; a failed spawn returns it to storage.
                var reserved=path.resolveSibling(path.getFileName()+".launching");Files.move(path,reserved);
                try {if(!player.serverLevel().addFreshEntity(ship))throw new IllegalArgumentException("Ship spawn was rejected.");spawned=true;Files.deleteIfExists(reserved);}
                finally {if(!spawned)Files.move(reserved,path);}
            } else try(var materials=PortMaterials.reserve(player,port,parts)) {
                if(!player.serverLevel().addFreshEntity(ship))throw new IllegalArgumentException("Ship spawn was rejected.");spawned=true;materials.commit();
            }
            ship.rename(build.getString("ShipName"),build.getString("ShipClass"));net.satinmeat750112.armsandarmistice.war.WarEvents.shipSpawned(player,build.getString("ShipClass"));port.used();
        } finally {if(!spawned)ship.discard();}
    }
    public static UUID store(ServerPlayer player,PortBlockEntity port) throws IOException {
        ready(player,port);AABB region=port.region();
        var candidates=BuiltShipEntity.nearby(player.level(),region).stream().filter(s->s.isAlive()&&s.permitted(player)&&region.contains(s.getBoundingBox().minX,s.getBoundingBox().minY,s.getBoundingBox().minZ)&&region.contains(s.getBoundingBox().maxX-.0001,s.getBoundingBox().maxY-.0001,s.getBoundingBox().maxZ-.0001)).toList();
        if(candidates.size()!=1)throw new IllegalArgumentException("Place exactly one ship you own or share entirely inside the berth.");
        var ship=candidates.get(0);
        if(ship.isVehicle()||!player.level().getEntitiesOfClass(Player.class,ship.getBoundingBox()).isEmpty())throw new IllegalArgumentException("Everyone must leave the ship before storage.");
        if(ship.getDeltaMovement().lengthSqr()>.0025)throw new IllegalArgumentException("Stop the ship before storing it.");
        for(var part:ship.parts())if(!Territories.build(player.level(),BlockPos.containing(ship.localToWorld(new Vec3(part.offset().getX(),part.offset().getY(),part.offset().getZ()))),player))throw new IllegalArgumentException("Ship overlaps protected territory.");
        UUID id=ship.getUUID();var tag=ShipSaves.snapshot(ship,true,ship.designWaterline());ShipSaves.validate(tag);
        ShipSaves.write(ShipSaves.file(player.server,true,id),tag);ship.discard();ShipRegistry.get(player.server).remove(id);port.used();return id;
    }
}
