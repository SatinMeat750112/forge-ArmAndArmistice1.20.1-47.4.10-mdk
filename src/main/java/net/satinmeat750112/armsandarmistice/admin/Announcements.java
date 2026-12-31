package net.satinmeat750112.armsandarmistice.admin;
import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.commands.Commands;

@Mod.EventBusSubscriber(modid="arms_and_armistice",bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class Announcements extends SavedData {
    public enum Kind {ADMIN_ONLY,SYSTEM,ANNOUNCEMENT,HINT}
    public enum Trigger {REPEAT,ONE_TIME,SERVER_RESTART,SERVER_BACKUP,ITEM_CLEAR}
    public record Rule(UUID id,Kind kind,Trigger trigger,String message,int seconds) {}
    private final List<Rule> rules=new ArrayList<>();
    private final Map<UUID,Long> nextRun=new HashMap<>();
    private long ticks;
    public static Announcements get(MinecraftServer server) {return server.overworld().getDataStorage().computeIfAbsent(Announcements::load,Announcements::new,"aa_announcements");}
    private static Announcements load(CompoundTag tag) {
        Announcements data=new Announcements();
        for(Tag entry:tag.getList("Rules",Tag.TAG_COMPOUND)) {
            CompoundTag t=(CompoundTag)entry;
            try {if(data.rules.size()<128)data.rules.add(new Rule(t.getUUID("Id"),Kind.valueOf(t.getString("Kind")),Trigger.valueOf(t.getString("Trigger")),t.getString("Message"),Math.max(5,t.getInt("Seconds"))));}
            catch(IllegalArgumentException ignored) {}
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag) {
        ListTag list=new ListTag();for(Rule r:rules) {CompoundTag t=new CompoundTag();t.putUUID("Id",r.id());t.putString("Kind",r.kind().name());t.putString("Trigger",r.trigger().name());t.putString("Message",r.message());t.putInt("Seconds",r.seconds());list.add(t);}tag.put("Rules",list);return tag;
    }
    public List<Rule> rules(){return List.copyOf(rules);}
    public boolean add(Rule rule) {if(rules.size()>=128)return false;rules.add(rule);nextRun.put(rule.id(),ticks+rule.seconds()*20L);setDirty();return true;}
    public void remove(UUID id){if(rules.removeIf(r->r.id().equals(id))){nextRun.remove(id);setDirty();}}
    public static void deliver(MinecraftServer server,Kind kind,String text) {
        Component message=Component.literal("["+switch(kind){case ADMIN_ONLY->"Admin";case SYSTEM->"System";case ANNOUNCEMENT->"Announcement";case HINT->"Hint";}+"] ")
                .withStyle(kind==Kind.ANNOUNCEMENT?ChatFormatting.GOLD:kind==Kind.ADMIN_ONLY?ChatFormatting.RED:ChatFormatting.GRAY)
                .append(Component.literal(text).withStyle(ChatFormatting.WHITE));
        for(var player:server.getPlayerList().getPlayers())
            if(kind!=Kind.ADMIN_ONLY || player.hasPermissions(2))player.displayClientMessage(message,kind==Kind.HINT);
    }
    /** Call after a backup/item-clear operation; this only sends messages, never performs the operation. */
    public static void fire(MinecraftServer server,Trigger trigger) {
        for(Rule rule:get(server).rules())if(rule.trigger()==trigger)deliver(server,rule.kind(),rule.message());
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) {
        if(event.phase!=TickEvent.Phase.END)return;
        var server=event.getServer();var data=get(server);data.ticks++;
        for(Rule r:data.rules)if(r.trigger()==Trigger.REPEAT) {
            long due=data.nextRun.computeIfAbsent(r.id(),id->data.ticks+r.seconds()*20L);
            if(data.ticks>=due){deliver(server,r.kind(),r.message());data.nextRun.put(r.id(),data.ticks+r.seconds()*20L);}
        }
    }
    @SubscribeEvent public static void stopping(ServerStoppingEvent event){fire(event.getServer(),Trigger.SERVER_RESTART);}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        var command=Commands.literal("adminannounce").requires(source->source.hasPermission(2));
        for(Trigger trigger:List.of(Trigger.SERVER_RESTART,Trigger.SERVER_BACKUP,Trigger.ITEM_CLEAR)) {
            String name=switch(trigger){case SERVER_RESTART->"restart";case SERVER_BACKUP->"backup";default->"item_clear";};
            command.then(Commands.literal(name).executes(ctx->{fire(ctx.getSource().getServer(),trigger);ctx.getSource().sendSuccess(()->Component.literal("Announcement event sent; no server operation performed."),false);return 1;}));
        }
        event.getDispatcher().register(command);
    }
}
