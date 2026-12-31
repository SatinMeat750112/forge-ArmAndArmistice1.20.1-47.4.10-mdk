package net.satinmeat750112.armsandarmistice.crate;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="arms_and_armistice")
public final class CrateCarryLimit {
 public static boolean isCrate(ItemStack s){return !s.isEmpty()&&s.getItem() instanceof CrateItem;}
 public static boolean hasCrate(Inventory inv,int except){for(int i=0;i<inv.getContainerSize();i++)if(i!=except&&isCrate(inv.getItem(i)))return true;return false;}
 @SubscribeEvent public static void pickup(EntityItemPickupEvent e){if(isCrate(e.getItem().getItem())&&(hasCrate(e.getEntity().getInventory(),-1)||isCrate(e.getEntity().containerMenu.getCarried())))e.setCanceled(true);}
 // Covers commands, creative inventory packets and third-party insertion paths without deleting contents.
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase!=TickEvent.Phase.END||e.player.level().isClientSide)return;var p=e.player;boolean found=false,changed=false;
  for(int i=0;i<p.getInventory().getContainerSize();i++){var stack=p.getInventory().getItem(i);if(!isCrate(stack))continue;if(!found){found=true;if(stack.getCount()>1){p.drop(stack.split(stack.getCount()-1),false);changed=true;}}else{p.getInventory().setItem(i,ItemStack.EMPTY);p.drop(stack,false);changed=true;}}
  var carried=p.containerMenu.getCarried();if(isCrate(carried)){if(found){p.containerMenu.setCarried(ItemStack.EMPTY);p.drop(carried,false);changed=true;}else if(carried.getCount()>1){p.drop(carried.split(carried.getCount()-1),false);changed=true;}}
  if(changed){p.getInventory().setChanged();p.containerMenu.broadcastChanges();}
 }
}
