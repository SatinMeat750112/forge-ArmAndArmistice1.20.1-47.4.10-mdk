package net.satinmeat750112.armsandarmistice.port;

import java.util.*;
import java.nio.file.Files;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.world.Container;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.*;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.satinmeat750112.armsandarmistice.ship.*;
import net.satinmeat750112.armsandarmistice.entity.ModEntities;

@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class PortGameTests {
    @GameTest(template="ship_test_empty",timeoutTicks=40)
    public static void creativeBuildRequiresNoMaterials(GameTestHelper h) {
        var player=player(h);var port=port(h,player);
        h.getLevel().setBlock(h.absolutePos(new BlockPos(2,1,1)),Blocks.CHEST.defaultBlockState(),3);
        var chest=(Container)h.getLevel().getBlockEntity(h.absolutePos(new BlockPos(2,1,1)));
        chest.setItem(0,new ItemStack(Items.DIAMOND_BLOCK,3));
        var parts=List.of(new BuiltShipEntity.Part(BlockPos.ZERO,Blocks.DIAMOND_BLOCK.defaultBlockState(),null),new BuiltShipEntity.Part(new BlockPos(1,0,0),Blocks.GOLD_BLOCK.defaultBlockState(),null));
        player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        try(var reservation=PortMaterials.reserve(player,port,parts)){reservation.commit();}
        h.assertTrue(chest.getItem(0).getCount()==3,"Creative building must not consume nearby inventory");
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        boolean missing=false;try(var reservation=PortMaterials.reserve(player,port,parts)){reservation.commit();}catch(IllegalArgumentException expected){missing=true;}
        h.assertTrue(missing&&chest.getItem(0).getCount()==3,"Survival still requires all resources without partial consumption");h.succeed();
    }
    private static net.minecraft.server.level.ServerPlayer player(GameTestHelper h){return FakePlayerFactory.get(h.getLevel(),new GameProfile(UUID.randomUUID(),"port_"+UUID.randomUUID().toString().substring(0,8)));}
    private static PortBlockEntity port(GameTestHelper h,net.minecraft.server.level.ServerPlayer p){var pos=h.absolutePos(new BlockPos(1,1,1));h.getLevel().setBlock(pos,PortContent.PORT.get().defaultBlockState(),3);var port=(PortBlockEntity)h.getLevel().getBlockEntity(pos);port.owner=p.getUUID();p.setPos(Vec3.atCenterOf(pos));return port;}
    @GameTest(template="ship_test_empty",timeoutTicks=40)
    public static void ownershipAndCooldownPersist(GameTestHelper h) {
        var owner=player(h);var ally=player(h);var stranger=player(h);String id="port_"+UUID.randomUUID().toString().substring(0,8);var scoreboard=h.getLevel().getScoreboard();var team=scoreboard.addPlayerTeam(id);
        scoreboard.addPlayerToTeam(owner.getScoreboardName(),team);scoreboard.addPlayerToTeam(ally.getScoreboardName(),team);
        var port=port(h,owner);port.faction=id;
        h.assertTrue(port.permitted(owner)&&port.permitted(ally)&&!port.permitted(stranger),"Only owner and faction may use port");
        var ship=ModEntities.BUILT_SHIP.get().create(h.getLevel());ship.initialize(owner.getUUID(),Direction.NORTH,List.of(new BuiltShipEntity.Part(BlockPos.ZERO,Blocks.CHEST.defaultBlockState(),new CompoundTag())));ship.setOwnership(owner.getUUID(),id);
        h.assertTrue(ship.permitted(ally)&&!ship.permitted(stranger),"Ship uses same faction ownership");
        port.used();h.assertTrue(port.remaining()==12000,"Shared cooldown is ten minutes");
        var restored=new PortBlockEntity(port.getBlockPos(),port.getBlockState());restored.setLevel(h.getLevel());restored.load(port.saveWithoutMetadata());
        h.assertTrue(restored.owner.equals(owner.getUUID())&&restored.faction.equals(id)&&restored.remaining()==12000,"Port ownership and cooldown survive saving");
        var shipCopy=ModEntities.BUILT_SHIP.get().create(h.getLevel());shipCopy.load(ship.saveWithoutId(new CompoundTag()));h.assertTrue(shipCopy.permitted(ally),"Ship faction survives saving");
        shipCopy.discard();ship.discard();scoreboard.removePlayerTeam(team);h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=40)
    public static void designsDoNotCloneCargo(GameTestHelper h) throws Exception {
        var owner=player(h);var ship=ModEntities.BUILT_SHIP.get().create(h.getLevel());var cargo=new CompoundTag();var items=new ListTag();var item=new ItemStack(Items.DIAMOND,7).save(new CompoundTag());item.putByte("Slot",(byte)0);items.add(item);cargo.put("Items",items);
        ship.initialize(owner.getUUID(),Direction.NORTH,List.of(new BuiltShipEntity.Part(BlockPos.ZERO,Blocks.CHEST.defaultBlockState(),cargo)));
        var design=ShipSaves.snapshot(ship,false,.75);var stored=ShipSaves.snapshot(ship,true,.75);
        h.assertTrue(!design.getCompound("Entity").getCompound("Ship").getList("Blocks",10).getCompound(0).contains("Data"),"Design strips cargo and fuel");
        h.assertTrue(stored.getCompound("Entity").getCompound("Ship").getList("Blocks",10).getCompound(0).getCompound("Data").getList("Items",10).getCompound(0).getByte("Count")==7,"Physical storage retains cargo");
        UUID id=ShipSaves.saveDesign(ship,.75);var path=ShipSaves.file(h.getLevel().getServer(),false,id);var loaded=ShipSaves.read(path);
        h.assertTrue(loaded.getDouble("WaterlineOffset")==.75&&loaded.getDouble("Freeboard")==.25&&loaded.getDouble("Draft")==.75,"Waterline, air exposure and draft round trip");
        Files.delete(path);ship.discard();h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=40)
    public static void resourceConsumptionIsTransactional(GameTestHelper h) {
        var owner=player(h);var port=port(h,owner);h.setBlock(new BlockPos(2,1,1),Blocks.CHEST);var chest=(Container)h.getLevel().getBlockEntity(h.absolutePos(new BlockPos(2,1,1)));chest.setItem(0,new ItemStack(Items.CHEST,3));
        var parts=List.of(new BuiltShipEntity.Part(BlockPos.ZERO,Blocks.CHEST.defaultBlockState(),null));
        try(var reservation=PortMaterials.reserve(owner,port,parts)){h.assertTrue(chest.getItem(0).getCount()==2,"Reservation takes one building item");}
        h.assertTrue(chest.getItem(0).getCount()==3,"Failed/canceled build returns materials");
        try(var reservation=PortMaterials.reserve(owner,port,parts)){reservation.commit();}
        h.assertTrue(chest.getItem(0).getCount()==2,"Successful build consumes once");
        boolean missing=false;try(var unused=PortMaterials.reserve(owner,port,List.of(new BuiltShipEntity.Part(BlockPos.ZERO,Blocks.DIAMOND_BLOCK.defaultBlockState(),null)))){}catch(IllegalArgumentException e){missing=true;}
        h.assertTrue(missing&&chest.getItem(0).getCount()==2,"Missing materials consume nothing");h.succeed();
    }
    @GameTest(template="ship_test_empty",timeoutTicks=40)
    public static void storageRoundTripPreservesIdentityAndCargo(GameTestHelper h) throws Exception {
        var owner=player(h);var port=port(h,owner);port.min=h.absolutePos(new BlockPos(3,2,3));port.max=h.absolutePos(new BlockPos(8,8,8));port.waterY=h.absolutePos(new BlockPos(0,5,0)).getY();
        for(int x=3;x<=8;x++)for(int z=3;z<=8;z++)h.setBlock(new BlockPos(x,3,z),Blocks.WATER);
        var ship=ModEntities.BUILT_SHIP.get().create(h.getLevel());var origin=h.absolutePos(new BlockPos(5,4,5));ship.setPos(origin.getX()+.5,origin.getY(),origin.getZ()+.5);
        var data=new CompoundTag();var items=new ListTag();var item=new ItemStack(Items.GOLD_INGOT,11).save(new CompoundTag());item.putByte("Slot",(byte)0);items.add(item);data.put("Items",items);
        ship.initialize(owner.getUUID(),Direction.NORTH,List.of(new BuiltShipEntity.Part(BlockPos.ZERO,Blocks.CHEST.defaultBlockState(),data)));ship.setDesignWaterline(1);h.getLevel().addFreshEntity(ship);ship.rename("Port test","Cargo");UUID uuid=ship.getUUID();
        UUID stored=PortOperations.store(owner,port);h.assertTrue(stored.equals(uuid)&&ship.isRemoved(),"Store removes live ship only after writing file");
        h.assertTrue(port.remaining()>0,"Storage starts cooldown");port.readyAt=h.getLevel().getGameTime();
        PortOperations.launch(owner,port,stored,true);var restored=(BuiltShipEntity)h.getLevel().getEntity(uuid);
        h.assertTrue(restored!=null&&restored.shipName().equals("Port test"),"Launch restores same identity and name");
        h.assertTrue(restored.parts().get(0).data().getList("Items",10).getCompound(0).getByte("Count")==11,"Stored cargo retained");
        h.assertTrue(!Files.exists(ShipSaves.file(owner.server,true,stored)),"Stored record consumed exactly once");
        h.assertTrue(Math.abs(restored.getY()-(port.waterY-1))<1e-8,"Launch uses saved waterline offset");restored.discard();h.succeed();
    }
}

