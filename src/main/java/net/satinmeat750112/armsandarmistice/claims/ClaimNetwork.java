package net.satinmeat750112.armsandarmistice.claims;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class ClaimNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("arms_and_armistice","claims"),()->"3","3"::equals,"3"::equals);
    private static final Map<UUID,Integer> mapEditors=new HashMap<>();
    public static boolean canEditMap(ServerPlayer p){return p.hasPermissions(2)||p.getTeam()!=null&&net.satinmeat750112.armsandarmistice.admin.PublicFactions.isLeader(p,p.getTeam().getName());}
    public static void mapOpen(ServerPlayer p,boolean open){if(open&&canEditMap(p))mapEditors.put(p.getUUID(),p.server.getTickCount()+120);else mapEditors.remove(p.getUUID());sync(p);}
    private static final Map<UUID,String> sent=new HashMap<>();
    public static CompoundTag client=new CompoundTag();private static CompoundTag pending=new CompoundTag();
    public static CompoundTag inspection=new CompoundTag();public static long inspectionUntil;
    private record Snapshot(CompoundTag tag){}
    public static void setup(FMLCommonSetupEvent e){e.enqueueWork(()->CHANNEL.messageBuilder(Snapshot.class,0,NetworkDirection.PLAY_TO_CLIENT).encoder((p,b)->b.writeNbt(p.tag)).decoder(b->new Snapshot(b.readNbt())).consumerMainThread((p,c)->{var t=p.tag;if(t!=null){if(t.contains("Inspection")){inspection=t.getCompound("Inspection");inspectionUntil=System.nanoTime()+30000000000L;}else if(t.getBoolean("Reset")){pending=new CompoundTag();pending.putString("Dimension",t.getString("Dimension"));pending.putBoolean("CanEditMap",t.getBoolean("CanEditMap"));pending.put("Claims",new ListTag());pending.put("Layouts",new ListTag());}else if(t.contains("Claim"))pending.getList("Claims",10).add(t.getCompound("Claim"));else if(t.contains("Layout"))pending.getList("Layouts",10).add(t.getCompound("Layout"));else if(t.getBoolean("End"))client=pending;}c.get().setPacketHandled(true);}).add());}
    private static void send(ServerPlayer p,CompoundTag tag){CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Snapshot(tag));}
    /** One bounded packet per ring; filled protection masks stay on the server. */
    public static void sync(ServerPlayer p){var data=Territories.get(p.server);String dim=p.level().dimension().location().toString();boolean canEdit=canEditMap(p);boolean held=BorderBlocks.held(p)||canEdit&&mapEditors.getOrDefault(p.getUUID(),-1)>=p.server.getTickCount();String key=dim+"/"+held+"/"+canEdit+"/"+(held?data.revision():0);if(key.equals(sent.get(p.getUUID())))return;sent.put(p.getUUID(),key);
        var start=new CompoundTag();start.putBoolean("Reset",true);start.putBoolean("CanEditMap",canEdit);start.putString("Dimension",dim);send(p,start);
        if(held){for(var c:data.all())if(c.dimension.equals(dim)){var t=c.save(false);var team=p.server.getScoreboard().getPlayerTeam(c.faction);t.putString("FactionName",team==null?c.faction:team.getDisplayName().getString());if(data.layouts().stream().anyMatch(l->l.replaces.equals(c.id)))t.putBoolean("Editing",true);var packet=new CompoundTag();packet.put("Claim",t);send(p,packet);}
            for(var l:data.layouts())if(l.dimension.equals(dim)){var t=l.save();t.remove("Creator");var packet=new CompoundTag();packet.put("Layout",t);send(p,packet);}}
        var end=new CompoundTag();end.putBoolean("End",true);send(p,end);
    }
    @SubscribeEvent public static void serverTick(TickEvent.ServerTickEvent e){if(e.phase==TickEvent.Phase.END&&e.getServer().getTickCount()%20==0)Territories.get(e.getServer()).reconcile(e.getServer());}
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase==TickEvent.Phase.END&&e.player instanceof ServerPlayer p&&p.tickCount%20==0)sync(p);}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p){sent.remove(p.getUUID());sync(p);}}
    @SubscribeEvent public static void clone(PlayerEvent.Clone e){for(String key:List.of("AA_ClaimFaction","AA_BorderLayout")){var value=e.getOriginal().getPersistentData().get(key);if(value!=null)e.getEntity().getPersistentData().put(key,value.copy());}}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){sent.remove(e.getEntity().getUUID());mapEditors.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stopped(net.minecraftforge.event.server.ServerStoppedEvent e){sent.clear();mapEditors.clear();}
    private static int command(net.minecraft.commands.CommandSourceStack source,String action) throws com.mojang.brigadier.exceptions.CommandSyntaxException {var p=source.getPlayerOrException();try{var d=Territories.get(p.server);switch(action){case "claim"->d.finalizeRing(p);case "claimcancel"->Territories.cancel(p);case "claimclear"->d.clearUnclaimed(p);}sync(p);return 1;}catch(IllegalArgumentException|IllegalStateException ex){source.sendFailure(Component.literal(ex.getMessage()));return 0;}}
    private static int setCity(net.minecraft.commands.CommandSourceStack source,String name) throws com.mojang.brigadier.exceptions.CommandSyntaxException {var p=source.getPlayerOrException();try{Territories.get(p.server).setCity(p,name);sync(p);return 1;}catch(IllegalArgumentException|IllegalStateException ex){source.sendFailure(Component.literal(ex.getMessage()));return 0;}}
    private static int checkClaim(net.minecraft.commands.CommandSourceStack source)throws com.mojang.brigadier.exceptions.CommandSyntaxException{
        var p=source.getPlayerOrException();try{var info=Territories.get(p.server).inspect(p);var packet=new CompoundTag();packet.put("Inspection",info);send(p,packet);
            p.sendSystemMessage(Component.literal("Claim: "+info.getString("Name")+" ("+info.getString("Kind")+")"));
            p.sendSystemMessage(Component.literal("Owner / country: "+info.getString("Country")+" | Leader: "+info.getString("Leader")));
            p.sendSystemMessage(Component.literal(info.getString("Status")+" | Highlighted for 30 seconds."));return 1;
        }catch(IllegalArgumentException ex){var clear=new CompoundTag();clear.put("Inspection",new CompoundTag());send(p,clear);source.sendFailure(Component.literal(ex.getMessage()));return 0;}
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){
        e.getDispatcher().register(Commands.literal("check").then(Commands.literal("claim").executes(c->checkClaim(c.getSource()))));
        e.getDispatcher().register(Commands.literal("set").then(Commands.literal("city").executes(c->setCity(c.getSource(),"")).then(Commands.argument("name",com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(c->setCity(c.getSource(),com.mojang.brigadier.arguments.StringArgumentType.getString(c,"name"))))));
for(String action:List.of("claim","claimcancel","claimclear"))e.getDispatcher().register(Commands.literal(action).requires(c->!action.equals("claimclear")||c.hasPermission(2)).executes(c->command(c.getSource(),action)));
        e.getDispatcher().register(Commands.literal("claimtransfer").executes(c->{var p=c.getSource().getPlayerOrException();try{var d=Territories.get(p.server);var kind=BorderBlocks.heldKind(p);var claim=d.all().stream().filter(v->v.dimension.equals(p.level().dimension().location().toString())&&v.contains(p.blockPosition())&&(kind==null||v.kind==kind)).min(java.util.Comparator.comparingLong(Territories.Claim::area)).orElseThrow(()->new IllegalArgumentException("Stand inside the territory; hold its border type to choose its level."));if(!net.satinmeat750112.armsandarmistice.admin.PublicFactions.canManage(p,claim.faction))throw new IllegalArgumentException("Only the owning faction leader or an operator can transfer land.");net.satinmeat750112.armsandarmistice.admin.PublicFactionNetwork.openTransfer(p,claim.faction,claim.id);return 1;}catch(IllegalArgumentException ex){c.getSource().sendFailure(Component.literal(ex.getMessage()));return 0;}}));
        e.getDispatcher().register(Commands.literal("claimoverride").requires(c->c.hasPermission(2)).executes(c->{var p=c.getSource().getPlayerOrException();boolean value=!p.getPersistentData().getBoolean("AA_ClaimOverride");p.getPersistentData().putBoolean("AA_ClaimOverride",value);p.sendSystemMessage(Component.literal("Operator claim bypass: "+value));return 1;}));
    }
}
