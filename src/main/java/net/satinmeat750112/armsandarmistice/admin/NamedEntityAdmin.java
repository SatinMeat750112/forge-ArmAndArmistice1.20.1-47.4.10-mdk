package net.satinmeat750112.armsandarmistice.admin;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.*;
final class NamedEntityAdmin {
    static Entity find(MinecraftServer server,UUID id){for(var level:server.getAllLevels()){var e=level.getEntity(id);if(e!=null && !(e instanceof net.minecraft.world.entity.player.Player) && e.hasCustomName())return e;}return null;}
    static void action(ServerPlayer admin,Entity e,String action,String value){var server=admin.server;var data=PlayerAdminData.get(server);var id=e.getUUID();
        switch(action){
            case "kick"->e.discard();
            case "ban"->{data.bannedEntities.add(id);data.setDirty();e.discard();}
            case "unban"->{data.bannedEntities.remove(id);data.setDirty();}
            case "freeze"->{if(!data.frozen.add(id))data.frozen.remove(id);data.setDirty();}
            case "leader"->FactionData.assignLeader(admin,value,id,e.getScoreboardName());
            case "faction_remove"->{server.getScoreboard().removePlayerFromTeam(e.getScoreboardName());data.leaders.entrySet().removeIf(entry->entry.getValue().equals(id));data.setDirty();}
            case "clear"->{if(e instanceof LivingEntity living)for(var slot:EquipmentSlot.values())living.setItemSlot(slot,ItemStack.EMPTY);if(e instanceof net.minecraft.world.Container container)container.clearContent();if(e instanceof net.minecraft.world.entity.npc.InventoryCarrier carrier)carrier.getInventory().clearContent();if(e instanceof net.minecraft.world.entity.item.ItemEntity item)item.discard();}
            default->throw new IllegalArgumentException("Unknown action.");
        }
        com.mojang.logging.LogUtils.getLogger().info("Admin {} performed {} on named entity {} ({})",admin.getGameProfile().getName(),action,e.getName().getString(),id);
    }
    static CompoundTag detail(MinecraftServer server,Entity e){var t=new CompoundTag();t.putUUID("Id",e.getUUID());t.putString("Name",e.getName().getString());t.putBoolean("Entity",true);t.putBoolean("Online",true);t.putString("Dimension",e.level().dimension().location().toString());t.putBoolean("Frozen",PlayerAdminData.get(server).frozen.contains(e.getUUID()));t.putFloat("Health",e instanceof LivingEntity l?l.getHealth():0);var pos=new ListTag();pos.add(DoubleTag.valueOf(e.getX()));pos.add(DoubleTag.valueOf(e.getY()));pos.add(DoubleTag.valueOf(e.getZ()));t.put("Pos",pos);
        var inventory=new ListTag();if(e instanceof LivingEntity l){add(inventory,l.getMainHandItem(),0);add(inventory,l.getOffhandItem(),150);for(int i=0;i<4;i++)add(inventory,l.getItemBySlot(EquipmentSlot.byTypeAndIndex(EquipmentSlot.Type.ARMOR,i)),100+i);}
        if(e instanceof net.minecraft.world.Container c)for(int i=0;i<Math.min(35,c.getContainerSize());i++)add(inventory,c.getItem(i),i+1);
        else if(e instanceof net.minecraft.world.entity.npc.InventoryCarrier c)for(int i=0;i<Math.min(35,c.getInventory().getContainerSize());i++)add(inventory,c.getInventory().getItem(i),i+1);
        if(e instanceof net.minecraft.world.entity.item.ItemEntity item)add(inventory,item.getItem(),0);t.put("Inventory",inventory);
        var team=e.getTeam();t.putString("FactionId",team==null?"":team.getName());t.putString("Faction",team==null?"None":team instanceof net.minecraft.world.scores.PlayerTeam factionTeam?factionTeam.getDisplayName().getString():team.getName());t.putBoolean("Leader",team!=null&&e.getUUID().equals(PlayerAdminData.get(server).leaders.get(team.getName())));return t;
    }
    private static void add(ListTag list,ItemStack stack,int slot){if(stack.isEmpty())return;var t=stack.save(new CompoundTag());t.putByte("Slot",(byte)slot);list.add(t);}
}
