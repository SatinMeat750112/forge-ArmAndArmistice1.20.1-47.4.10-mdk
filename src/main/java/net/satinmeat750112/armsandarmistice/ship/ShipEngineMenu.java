package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
public final class ShipEngineMenu extends AbstractContainerMenu {
 private final java.util.function.BooleanSupplier valid;private int page;
 public int page(){return page;}
 public ShipEngineMenu(int id,Inventory inv,net.minecraft.network.FriendlyByteBuf buf){this(id,inv,new ShipEngineInventory(),()->true);}
 public ShipEngineMenu(int id,Inventory inv,ShipEngineInventory fuel,java.util.function.BooleanSupplier valid){super(net.satinmeat750112.armsandarmistice.menu.ModMenus.SHIP_ENGINE.get(),id);this.valid=valid;
 addDataSlot(new DataSlot(){public int get(){return page;}public void set(int v){page=v;}});
 for(int i=0;i<128;i++){final int slotPage=i/32;addSlot(new Slot(fuel,i,17+(i%8)*18,30+((i%32)/8)*18){public boolean mayPlace(ItemStack stack){return fuel.canPlaceItem(0,stack);}public boolean isActive(){return page==slotPage;}});}
 for(int y=0;y<3;y++)for(int x=0;x<9;x++)addSlot(new Slot(inv,x+y*9+9,8+x*18,122+y*18));for(int x=0;x<9;x++)addSlot(new Slot(inv,x,8+x*18,180));}
 @Override public boolean stillValid(Player p){return valid.getAsBoolean();}
 @Override public boolean clickMenuButton(Player p,int id){if(id<0||id>3||!stillValid(p))return false;page=id;broadcastChanges();broadcastFullState();return true;}
 @Override public ItemStack quickMoveStack(Player p,int index){Slot slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;ItemStack original=slot.getItem(),copy=original.copy();if(index<128){if(!moveItemStackTo(original,128,164,true))return ItemStack.EMPTY;}else {if(!net.satinmeat750112.armsandarmistice.item.FuelCans.diesel(original)||!moveItemStackTo(original,0,128,false))return ItemStack.EMPTY;}if(original.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();return copy;}
}
