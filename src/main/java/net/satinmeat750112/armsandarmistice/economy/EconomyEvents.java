package net.satinmeat750112.armsandarmistice.economy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.satinmeat750112.armsandarmistice.admin.FactionData;
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class EconomyEvents {
 public static void experience(net.minecraft.world.entity.player.Player player,int amount){if(amount>0&&player instanceof ServerPlayer p)EconomyData.get(p.server).points(p.getUUID(),amount);}
 @SubscribeEvent public static void killed(LivingDeathEvent e){if(!(e.getEntity() instanceof ServerPlayer victim)||!(e.getSource().getEntity() instanceof ServerPlayer killer)||victim==killer)return;String a=EconomyData.team(killer),b=EconomyData.team(victim);if(a.isEmpty()||b.isEmpty()||a.equals(b)||FactionData.get(killer.server).metadata(a).getCompound("Allies").getBoolean(b))return;EconomyData.get(killer.server).points(killer.getUUID(),2);}
 @SubscribeEvent public static void interact(PlayerInteractEvent e){if(!e.isCancelable())return;
 boolean locked=EconomyService.locked(e.getEntity(),e.getItemStack());
 if(e instanceof PlayerInteractEvent.RightClickBlock)locked|=EconomyService.locked(e.getEntity(),new net.minecraft.world.item.ItemStack(e.getLevel().getBlockState(e.getPos()).getBlock()));
 if(e instanceof PlayerInteractEvent.EntityInteract hit){var stack=hit.getTarget().getPickResult();if(stack!=null)locked|=EconomyService.locked(e.getEntity(),stack);var egg=net.minecraft.world.item.SpawnEggItem.byId(hit.getTarget().getType());if(egg!=null)locked|=EconomyService.locked(e.getEntity(),new net.minecraft.world.item.ItemStack(egg));}
 if(!locked)return;e.setCanceled(true);e.setCancellationResult(InteractionResult.FAIL);e.getEntity().displayClientMessage(Component.literal("Research this item before using it."),true);}
 @SubscribeEvent public static void attack(AttackEntityEvent e){if(EconomyService.locked(e.getEntity(),e.getEntity().getMainHandItem())){e.setCanceled(true);e.getEntity().displayClientMessage(Component.literal("Research this item before using it."),true);}}
 @SubscribeEvent public static void use(net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Start e){if(e.getEntity() instanceof net.minecraft.world.entity.player.Player p&&EconomyService.locked(p,e.getItem()))e.setCanceled(true);}
 @SubscribeEvent public static void breakBlock(net.minecraftforge.event.level.BlockEvent.BreakEvent e){if(EconomyService.locked(e.getPlayer(),e.getPlayer().getMainHandItem()))e.setCanceled(true);}

 @SubscribeEvent public static void mounted(net.minecraftforge.event.entity.EntityMountEvent e){if(e.isMounting()&&e.getEntityMounting() instanceof ServerPlayer p){var egg=net.minecraft.world.item.SpawnEggItem.byId(e.getEntityBeingMounted().getType());if(egg!=null&&EconomyService.locked(p,new net.minecraft.world.item.ItemStack(egg)))e.setCanceled(true);}}
 @SubscribeEvent public static void equipment(net.minecraftforge.event.TickEvent.PlayerTickEvent e){if(e.phase!=net.minecraftforge.event.TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||p.tickCount%20!=0)return;
  for(int i=36;i<40;i++){var stack=p.getInventory().getItem(i);if(EconomyService.locked(p,stack)){p.getInventory().setItem(i,net.minecraft.world.item.ItemStack.EMPTY);if(!p.getInventory().add(stack))p.drop(stack,false);p.containerMenu.broadcastChanges();}}
 }
}
