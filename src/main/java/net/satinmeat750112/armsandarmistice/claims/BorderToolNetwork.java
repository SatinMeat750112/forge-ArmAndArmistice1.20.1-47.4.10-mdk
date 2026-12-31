package net.satinmeat750112.armsandarmistice.claims;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class BorderToolNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("arms_and_armistice","border_tools"),()->"3","3"::equals,"3"::equals);
    public static String feedback="";
    private record Feedback(String text){}
    private record Request(String action,BlockPos target){}
    private record Paint(BlockPos position,String dimension,Territories.Kind kind,boolean admin){}
    private static final Map<UUID,Paint> PAINT=new HashMap<>();
    private static final Map<UUID,Stroke> JOBS=new LinkedHashMap<>();
    private static final Map<UUID,Integer> LAST=new HashMap<>();
    private static final class Stroke {
        final List<Long> columns;final List<BlockPos> positions=new ArrayList<>();final String dimension,faction;final Territories.Kind kind;final boolean admin;final net.minecraft.world.item.Item tool;
        int checked,placed;
        Stroke(ServerPlayer player,BorderEditItem item,Territories.Kind kind,BlockPos from,BlockPos to){this.columns=BorderPath.line(from.getX(),from.getZ(),to.getX(),to.getZ());this.dimension=player.level().dimension().location().toString();this.faction=Territories.toolFaction(player,item.admin);this.kind=kind;this.admin=item.admin;this.tool=item;}
    }
    public static void send(String action,BlockPos target){CHANNEL.sendToServer(new Request(action,target));}
    public static void setup(FMLCommonSetupEvent e){e.enqueueWork(()->{CHANNEL.messageBuilder(Request.class,0,NetworkDirection.PLAY_TO_SERVER).encoder((p,b)->{b.writeUtf(p.action,12);b.writeBlockPos(p.target);}).decoder(b->new Request(b.readUtf(12),b.readBlockPos())).consumerMainThread((p,c)->{var player=c.get().getSender();if(player!=null)handle(player,p);c.get().setPacketHandled(true);}).add();CHANNEL.messageBuilder(Feedback.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder((p,b)->b.writeUtf(p.text,512)).decoder(b->new Feedback(b.readUtf(512))).consumerMainThread((p,c)->{feedback=p.text;c.get().setPacketHandled(true);}).add();});}
    public static void giveAdminTools(ServerPlayer p){
        if(!p.hasPermissions(2))throw new IllegalArgumentException("Operator permission required.");
        var items=new ArrayList<net.minecraft.world.item.Item>();for(var entry:BorderBlocks.TOOLS.values())items.add(entry.get());items.add(BorderBlocks.ADMIN_EDIT_STAFF.get());items.add(BorderBlocks.ADMIN_ERASER.get());
        items.removeIf(item->p.getInventory().contains(new ItemStack(item)));long empty=p.getInventory().items.stream().filter(ItemStack::isEmpty).count();
        if(empty<items.size())throw new IllegalArgumentException("Free "+items.size()+" inventory slots for the admin border tools.");
        for(var item:items)p.getInventory().add(new ItemStack(item));
    }
    private static void message(ServerPlayer p,String text){p.displayClientMessage(Component.literal(text),true);CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Feedback(text));}
    private static void clearAnchor(ItemStack stack){var t=stack.getOrCreateTag();t.remove("BorderLineStart");t.remove("BorderLineDimension");t.remove("BorderLineKind");}
    private static void handle(ServerPlayer p,Request request){
        if(request.action.equals("map_open")||request.action.equals("map_close")){ClaimNetwork.mapOpen(p,request.action.equals("map_open"));return;}
        if(request.action.equals("end")){PAINT.remove(p.getUUID());return;}
        if(request.action.equals("break_marker")){
            if(!p.isAlive()||p.isSpectator()||!(p.getMainHandItem().getItem() instanceof BorderItem))return;
            int tick=p.server.getTickCount();if(tick-LAST.getOrDefault(p.getUUID(),tick-4)<3)return;LAST.put(p.getUUID(),tick);
            var data=Territories.get(p.server);var hit=data.rayMarker(p,BorderBlocks.heldKind(p),6);
            if(hit!=null)try{data.breakBorder(p,hit);}catch(IllegalArgumentException ex){message(p,ex.getMessage());}
            return;
        }
        if(!(p.getMainHandItem().getItem() instanceof BorderEditItem item)||!p.isAlive()||p.isSpectator())return;
        try{
            Territories.toolFaction(p,item.admin);var stack=p.getMainHandItem();var tag=stack.getOrCreateTag();
            if(request.action.equals("cancel")){JOBS.remove(p.getUUID());PAINT.remove(p.getUUID());clearAnchor(stack);message(p,"Border selection / stroke canceled. Placed borders remain.");return;}
            int tick=p.server.getTickCount();if(tick-LAST.getOrDefault(p.getUUID(),tick-4)<3)return;LAST.put(p.getUUID(),tick);
            if(request.action.equals("mode")){if(item.eraser)return;tag.putBoolean("BorderLineMode",!tag.getBoolean("BorderLineMode"));clearAnchor(stack);PAINT.remove(p.getUUID());JOBS.remove(p.getUUID());message(p,"Edit staff: "+(tag.getBoolean("BorderLineMode")?"Line - click start, then end":"Paint - hold right-click"));return;}
            boolean map=request.action.equals("map_paint")||request.action.equals("map_line")||request.action.equals("map_erase");
            if(!request.action.equals("use")&&!map)return;
            if(map&&!ClaimNetwork.canEditMap(p))throw new IllegalArgumentException("Only faction leaders and operators may edit borders on the map.");
            if(map&&item.eraser!=request.action.equals("map_erase"))throw new IllegalArgumentException(request.action.equals("map_erase")?"Hold the eraser in your main hand.":"Hold the edit staff in your main hand.");
            var kind=BorderBlocks.offhandKind(p);if(kind==null)throw new IllegalArgumentException("Hold the border type in your off-hand.");
            if(JOBS.containsKey(p.getUUID()))return;
            var target=request.target;
            if(p.level().isOutsideBuildHeight(target)||!p.level().getWorldBorder().isWithinBounds(target))throw new IllegalArgumentException("Target is outside the world.");
            // No distance cap. Validate the target against the server's current sight ray.
            var eye=p.getEyePosition();var end=eye.add(p.getLookAngle().scale(eye.distanceTo(Vec3.atCenterOf(target))+3));
            if(!map&&new AABB(target).inflate(.35).clip(eye,end).isEmpty())throw new IllegalArgumentException("Aim at the border or ground block you want to edit.");
            var data=Territories.get(p.server);
            if(item.eraser){data.eraseTool(p,kind,target,item.admin);return;}
            if(!map&&!p.level().hasChunkAt(target))throw new IllegalArgumentException("Aim at visible, loaded terrain.");
            if(!map&&p.level().getBlockState(target).getCollisionShape(p.level(),target).isEmpty())throw new IllegalArgumentException("Aim at solid ground.");
            BlockPos point=Territories.surface(p.level(),target.getX(),target.getZ());data.checkToolColumn(p,kind,point,item.admin);
            String dimension=p.level().dimension().location().toString();
            if(map?request.action.equals("map_line"):tag.getBoolean("BorderLineMode")){
                if(!tag.contains("BorderLineStart")||!dimension.equals(tag.getString("BorderLineDimension"))||!kind.name().equals(tag.getString("BorderLineKind"))){tag.putLong("BorderLineStart",point.asLong());tag.putString("BorderLineDimension",dimension);tag.putString("BorderLineKind",kind.name());message(p,map?"Line start selected. Left-click the end; switch modes to cancel.":"Line start selected. Right-click the end; left-click cancels.");return;}
                BlockPos start=BlockPos.of(tag.getLong("BorderLineStart"));JOBS.put(p.getUUID(),new Stroke(p,item,kind,start,point));clearAnchor(stack);message(p,"Preparing terrain-following border line...");
            }else{
                var previous=PAINT.get(p.getUUID());BlockPos from=previous!=null&&previous.dimension.equals(dimension)&&previous.kind==kind&&previous.admin==item.admin?previous.position:point;
                JOBS.put(p.getUUID(),new Stroke(p,item,kind,from,point));PAINT.put(p.getUUID(),new Paint(point,dimension,kind,item.admin));
            }
        }catch(IllegalArgumentException ex){PAINT.remove(p.getUUID());message(p,ex.getMessage());}
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;int totalBudget=128;
        for(var entry:new ArrayList<>(JOBS.entrySet())){
            var p=e.getServer().getPlayerList().getPlayer(entry.getKey());var job=entry.getValue();
            if(p==null){JOBS.remove(entry.getKey());PAINT.remove(entry.getKey());continue;}
            try{
                if(!p.isAlive()||p.isSpectator()||p.getMainHandItem().getItem()!=job.tool||BorderBlocks.offhandKind(p)!=job.kind||!p.level().dimension().location().toString().equals(job.dimension)||!Territories.toolFaction(p,job.admin).equals(job.faction))throw new IllegalArgumentException("Border stroke canceled: tool, dimension or faction changed.");
                var data=Territories.get(p.server);int budget=Math.min(32,totalBudget);totalBudget-=budget;
                // Terrain sampling and placement are spread over ticks; a long line never floods the tick with chunk loads.
                while(budget-->0){
                    if(job.checked<job.columns.size()){
                        long column=job.columns.get(job.checked++);int x=(int)(column>>32),z=(int)column;
                        var pos=Territories.surface(p.level(),x,z);data.checkToolColumn(p,job.kind,pos,job.admin);job.positions.add(pos);
                    }else if(job.placed<job.positions.size())data.placeTool(p,job.kind,job.positions.get(job.placed++),job.admin);
                    else {JOBS.remove(entry.getKey());if(job.positions.size()>1)message(p,"Border stroke placed. Close the ring, then /claim.");break;}
                }
            }catch(IllegalArgumentException ex){JOBS.remove(entry.getKey());PAINT.remove(entry.getKey());message(p,ex.getMessage()+" Any borders already placed remain.");}
            if(totalBudget<=0)break;
        }
    }
    @SubscribeEvent public static void logout(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){UUID id=e.getEntity().getUUID();JOBS.remove(id);PAINT.remove(id);LAST.remove(id);}
    @SubscribeEvent public static void stop(net.minecraftforge.event.server.ServerStoppedEvent e){JOBS.clear();PAINT.clear();LAST.clear();}
}
