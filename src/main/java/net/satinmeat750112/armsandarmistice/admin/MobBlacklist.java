package net.satinmeat750112.armsandarmistice.admin;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="arms_and_armistice",bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class MobBlacklist extends SavedData {
    private final Set<String> ids=new TreeSet<>();
    private String season="Summer";
    public String season() {return season;}
    public void season(String value) {if(Set.of("Winter","Spring","Summer","Autumn").contains(value)){season=value;setDirty();}}
    public static MobBlacklist get(MinecraftServer server) {return server.overworld().getDataStorage().computeIfAbsent(MobBlacklist::load,MobBlacklist::new,"aa_mob_blacklist");}
    private static MobBlacklist load(CompoundTag tag) {MobBlacklist d=new MobBlacklist();for(Tag t:tag.getList("Mobs",Tag.TAG_STRING))d.ids.add(t.getAsString());if(tag.contains("Season"))d.season(tag.getString("Season"));return d;}
    @Override public CompoundTag save(CompoundTag tag) {ListTag list=new ListTag();ids.forEach(id->list.add(StringTag.valueOf(id)));tag.put("Mobs",list);tag.putString("Season",season);return tag;}
    public List<String> entries() {return List.copyOf(ids);}
    public void change(String id,boolean ban) {if(ban?ids.add(id):ids.remove(id))setDirty();}
    public static boolean selectable(EntityType<?> type) {
        return type.getCategory()!=MobCategory.MISC || type==EntityType.VILLAGER || type==EntityType.WANDERING_TRADER
            || type==EntityType.IRON_GOLEM || type==EntityType.SNOW_GOLEM;
    }
    @SubscribeEvent public static void join(EntityJoinLevelEvent event) {
        // Preserve already-existing mobs when their chunks reload. This policy prevents new spawns.
        if(event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob))return;
        var id=ForgeRegistries.ENTITY_TYPES.getKey(event.getEntity().getType());
        if(id!=null && get(level.getServer()).ids.contains(id.toString())) {event.setCanceled(true);event.getEntity().discard();}
    }
}
