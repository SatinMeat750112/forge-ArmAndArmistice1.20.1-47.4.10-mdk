package net.satinmeat750112.armsandarmistice.admin;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="arms_and_armistice",bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class ItemBlacklist extends SavedData {
    private final Set<String> ids=new TreeSet<>();
    public static Set<String> clientIds=Set.of();
    public static ItemBlacklist get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(ItemBlacklist::load,ItemBlacklist::new,"aa_item_blacklist");
    }
    private static ItemBlacklist load(CompoundTag tag) {
        ItemBlacklist data=new ItemBlacklist();
        for(Tag entry:tag.getList("Items",Tag.TAG_STRING)) data.ids.add(entry.getAsString());
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag) {
        ListTag list=new ListTag();ids.forEach(id -> list.add(StringTag.valueOf(id)));tag.put("Items",list);return tag;
    }
    public List<String> entries() {return List.copyOf(ids);}
    public void change(String id,boolean banned) {if(banned ? ids.add(id) : ids.remove(id)) setDirty();}
    public static boolean blocked(Level level,ItemStack stack) {
        if(stack.isEmpty()) return false;
        ResourceLocation id=ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id!=null && (level instanceof ServerLevel server ? get(server.getServer()).ids : clientIds).contains(id.toString());
    }
    public static void cleanPlayer(ServerPlayer player) {
        if(player.hasPermissions(2)) return;
        boolean changed=false;
        for(int i=0;i<player.getInventory().getContainerSize();i++) {
            if(blocked(player.level(),player.getInventory().getItem(i))) {player.getInventory().setItem(i,ItemStack.EMPTY);changed=true;}
        }
        if(blocked(player.level(),player.containerMenu.getCarried())) {player.containerMenu.setCarried(ItemStack.EMPTY);changed=true;}
        if(changed) {player.getInventory().setChanged();player.inventoryMenu.broadcastChanges();player.containerMenu.broadcastChanges();}
    }
    public static void enforceNow(MinecraftServer server) {
        for(ServerLevel level:server.getAllLevels())
            for(var entity:level.getAllEntities())
                if(entity instanceof ItemEntity item && blocked(level,item.getItem())) item.discard();
        for(ServerPlayer player:server.getPlayerList().getPlayers()) {
            cleanPlayer(player);
            // Invalidate any result that was already visible when an operator added the entry.
            for(var slot:player.containerMenu.slots)
                if((slot.container instanceof net.minecraft.world.inventory.ResultContainer
                    || slot instanceof net.minecraft.world.inventory.FurnaceResultSlot)
                    && blocked(player.level(),slot.getItem())) slot.set(ItemStack.EMPTY);
            player.containerMenu.broadcastChanges();
        }
    }
    @SubscribeEvent public static void join(EntityJoinLevelEvent event) {
        if(!event.getLevel().isClientSide && event.getEntity() instanceof ItemEntity item && blocked(event.getLevel(),item.getItem())) {
            event.setCanceled(true);item.discard();
        }
    }
    @SubscribeEvent public static void drops(LivingDropsEvent event) {
        if(!event.getEntity().level().isClientSide)
            event.getDrops().removeIf(item -> blocked(event.getEntity().level(),item.getItem()));
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event) {
        if(event.phase==TickEvent.Phase.END && event.player instanceof ServerPlayer player) cleanPlayer(player);
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if(event.getEntity() instanceof ServerPlayer player) {BlacklistNetwork.sync(player);cleanPlayer(player);}
    }
}
