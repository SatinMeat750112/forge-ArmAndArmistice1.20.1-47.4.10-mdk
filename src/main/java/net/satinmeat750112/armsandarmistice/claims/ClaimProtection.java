package net.satinmeat750112.armsandarmistice.claims;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.event.level.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class ClaimProtection {
    private static void deny(ServerPlayer p){p.displayClientMessage(Component.literal("Faction territory is protected."),true);}
    @SubscribeEvent public static void breaking(BlockEvent.BreakEvent e){
        if(!(e.getLevel() instanceof Level l)||!(e.getPlayer() instanceof ServerPlayer p))return;
        if(e.getState().getBlock() instanceof BorderBlock){e.setCanceled(true);try{Territories.get(p.server).breakBorder(p,e.getPos());}catch(IllegalArgumentException ex){p.displayClientMessage(Component.literal(ex.getMessage()),true);}return;}
        if(!Territories.build(l,e.getPos(),p)||l.getBlockEntity(e.getPos()) instanceof net.minecraft.world.Container&&!Territories.storage(l,e.getPos(),p)){e.setCanceled(true);deny(p);}
    }
    @SubscribeEvent public static void placing(BlockEvent.EntityPlaceEvent e){if(e.getLevel() instanceof Level l&&!Territories.build(l,e.getPos(),e.getEntity()))e.setCanceled(true);}
    @SubscribeEvent public static void multiple(BlockEvent.EntityMultiPlaceEvent e){if(e.getLevel() instanceof Level l)for(var snapshot:e.getReplacedBlockSnapshots())if(!Territories.build(l,snapshot.getPos(),e.getEntity())){e.setCanceled(true);break;}}
    @SubscribeEvent public static void interact(PlayerInteractEvent.RightClickBlock e){if(!(e.getEntity() instanceof ServerPlayer p))return;var l=p.level();var pos=e.getPos();
        if(p.hasPermissions(2)&&e.getItemStack().is(BorderBlocks.CAPTURE_TOOL.get()))return;
        // Faction members and explicitly permitted outsiders may use storage.
        for(var check:java.util.List.of(pos,pos.north(),pos.south(),pos.east(),pos.west())){
            boolean clicked=check.equals(pos);boolean doubleChest=l.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.ChestBlock && l.getBlockState(check).getBlock() instanceof net.minecraft.world.level.block.ChestBlock;
            if((clicked||doubleChest)&&l.getBlockEntity(check) instanceof net.minecraft.world.Container && !Territories.storage(l,check,p)){e.setCanceled(true);deny(p);return;}
        }
        if(l.getBlockEntity(pos) instanceof net.minecraft.world.Container){p.getPersistentData().putLong("AA_ClaimOpenContainer",pos.asLong());p.getPersistentData().putString("AA_ClaimOpenDimension",l.dimension().location().toString());}
        if(!(l.getBlockEntity(pos) instanceof net.minecraft.world.Container)&&!Territories.build(l,pos,p)){e.setCanceled(true);deny(p);}
    }
    @SubscribeEvent public static void openedContainer(net.minecraftforge.event.TickEvent.PlayerTickEvent e){if(e.phase!=net.minecraftforge.event.TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;var data=p.getPersistentData();if(p.containerMenu==p.inventoryMenu){data.remove("AA_ClaimOpenContainer");data.remove("AA_ClaimOpenDimension");return;}if(data.contains("AA_ClaimOpenContainer")&&(!p.level().dimension().location().toString().equals(data.getString("AA_ClaimOpenDimension"))||!Territories.storage(p.level(),BlockPos.of(data.getLong("AA_ClaimOpenContainer")),p))){p.closeContainer();deny(p);}}
    @SubscribeEvent public static void bucket(FillBucketEvent e){if(e.getEntity() instanceof ServerPlayer p&&e.getTarget() instanceof net.minecraft.world.phys.BlockHitResult hit){if(!Territories.build(p.level(),hit.getBlockPos(),p)||!Territories.build(p.level(),hit.getBlockPos().relative(hit.getDirection()),p))e.setCanceled(true);}}
    @SubscribeEvent public static void explosion(ExplosionEvent.Detonate e){e.getAffectedBlocks().removeIf(p->Territories.protectedAt(e.getLevel(),p));e.getAffectedEntities().removeIf(entity->Territories.protectedAt(e.getLevel(),entity.blockPosition()));}
    @SubscribeEvent public static void grief(EntityMobGriefingEvent e){var l=e.getEntity().level();if(l.isClientSide)return;var pos=e.getEntity().blockPosition();if(!Territories.get(l.getServer()).nearby(l,pos))return;for(var c:Territories.get(l.getServer()).all())if(c.dimension.equals(l.dimension().location().toString())&&pos.getX()>=c.minX()-16&&pos.getX()<=c.maxX()+16&&pos.getZ()>=c.minZ()-16&&pos.getZ()<=c.maxZ()+16){for(int z=Math.max(c.minZ(),pos.getZ()-16);z<=Math.min(c.maxZ(),pos.getZ()+16);z++)for(int x=Math.max(c.minX(),pos.getX()-16);x<=Math.min(c.maxX(),pos.getX()+16);x++)if(c.contains(x,z)&&Territories.protectedAt(l,new BlockPos(x,pos.getY(),z))){e.setResult(Event.Result.DENY);return;}}}
    @SubscribeEvent public static void attack(LivingAttackEvent e){var entity=e.getEntity();if(e.getSource().getEntity()!=null&&!Territories.build(entity.level(),entity.blockPosition(),e.getSource().getEntity()))e.setCanceled(true);}
    @SubscribeEvent public static void attackEntity(AttackEntityEvent e){if(!Territories.build(e.getTarget().level(),e.getTarget().blockPosition(),e.getEntity())||e.getEntity() instanceof ServerPlayer p&&e.getTarget() instanceof net.minecraft.world.Container&&!Territories.storage(p.level(),e.getTarget().blockPosition(),p))e.setCanceled(true);}
    @SubscribeEvent public static void interactEntity(PlayerInteractEvent.EntityInteract e){if(!Territories.build(e.getTarget().level(),e.getTarget().blockPosition(),e.getEntity())||e.getEntity() instanceof ServerPlayer p&&e.getTarget() instanceof net.minecraft.world.Container&&!Territories.storage(p.level(),e.getTarget().blockPosition(),p))e.setCanceled(true);}
    @SubscribeEvent public static void trample(BlockEvent.FarmlandTrampleEvent e){if(e.getLevel() instanceof Level l&&!Territories.build(l,e.getPos(),e.getEntity()))e.setCanceled(true);}
    @SubscribeEvent public static void piston(PistonEvent.Pre e){if(!(e.getLevel() instanceof Level l))return;var resolver=e.getStructureHelper();if(resolver==null||!resolver.resolve())return;var positions=new java.util.ArrayList<BlockPos>(resolver.getToPush());positions.addAll(resolver.getToDestroy());positions.add(e.getPos());for(var pos:positions)if(Territories.protectedAt(l,pos)||Territories.protectedAt(l,pos.relative(e.getDirection()))||Territories.protectedAt(l,pos.relative(e.getDirection().getOpposite()))){e.setCanceled(true);return;}}
}
