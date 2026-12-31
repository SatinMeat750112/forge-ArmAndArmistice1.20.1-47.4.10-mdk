package net.satinmeat750112.armsandarmistice.naval;
import net.minecraft.world.item.*;import net.minecraft.server.level.ServerPlayer;import net.minecraft.network.chat.Component;
public final class LinkingTool extends Item {
 public LinkingTool(){super(new Properties().stacksTo(1));}
 @Override public boolean doesSneakBypassUse(ItemStack stack,net.minecraft.world.level.LevelReader level,net.minecraft.core.BlockPos pos,net.minecraft.world.entity.player.Player player){return true;}
 public static void select(ServerPlayer p,NavalNode n,ItemStack tool){if(!NavalControl.allowed(p,n))return;var tag=tool.getOrCreateTag();
  if(!n.gun()){tag.put("Station",NavalControl.reference(n));p.displayClientMessage(Component.literal("Station selected. Use the tool on guns to link them; sneak-use to unlink."),true);return;}
  if(!tag.contains("Station")){p.displayClientMessage(Component.literal("Select a gun control station first."),true);return;}
  var station=NavalControl.resolve(p,tag.getCompound("Station"));if(station==null||station.gun()||!NavalControl.allowed(p,station)){p.displayClientMessage(Component.literal("Station unavailable or too far away."),true);return;}
  boolean exists=station.links.removeIf(v->v.hasUUID("Id")&&v.getUUID("Id").equals(n.id));
  if(!p.isShiftKeyDown()){if(station.links.size()>=32){p.displayClientMessage(Component.literal("Station limit: 32 guns."),true);return;}station.links.add(NavalControl.reference(n));}
  station.changed();p.displayClientMessage(Component.literal(p.isShiftKeyDown()?(exists?"Gun unlinked.":"Gun was not linked."):"Gun linked. Station guns: "+station.links.size()),true);
 }
}
