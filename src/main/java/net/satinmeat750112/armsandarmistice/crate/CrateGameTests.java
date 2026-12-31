package net.satinmeat750112.armsandarmistice.crate;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.gametest.*;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.TickEvent;
@GameTestHolder("arms_and_armistice") @PrefixGameTestTemplate(false)
public final class CrateGameTests {
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void storageRoundTrip(GameTestHelper h){
  var pos=h.absolutePos(new BlockPos(2,2,2));
  for(var entry:Crates.ALL.values()){
   var state=entry.get().defaultBlockState();var crate=new CrateEntity(pos,state);crate.setItem(0,new ItemStack(Items.DIAMOND,17));crate.setItem(26,new ItemStack(Items.APPLE,4));crate.setCustomName(Component.literal("Supplies"));
   var drops=Block.getDrops(state,h.getLevel(),pos,crate);h.assertTrue(drops.size()==1,"One packed crate drop");var packed=drops.get(0);
   var restored=new CrateEntity(pos,state);restored.load(packed.getTagElement("BlockEntityTag"));
   h.assertTrue(restored.getItem(0).is(Items.DIAMOND)&&restored.getItem(0).getCount()==17&&restored.getItem(26).getCount()==4,"Both ends of inventory survive packing");h.assertTrue(restored.getName().getString().equals("Supplies")&&packed.getHoverName().getString().equals("Supplies"),"Name survives packing");h.assertTrue(packed.getMaxStackSize()==1,"Crates do not stack");
  }h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void nestingAndFuel(GameTestHelper h){
  var block=Crates.ALL.get("oak").get();var crate=new CrateEntity(BlockPos.ZERO,block.defaultBlockState());var stack=new ItemStack(block);
  h.assertTrue(!crate.canPlaceItem(0,stack)&&!crate.canPlaceItem(0,new ItemStack(Items.SHULKER_BOX)),"No nested portable containers");h.assertTrue(crate.canPlaceItem(0,new ItemStack(Items.APPLE)),"Normal cargo accepted");
  h.assertTrue(((CrateItem)stack.getItem()).getBurnTime(stack,null)==300,"Empty wooden crate is fuel");crate.setItem(0,new ItemStack(Items.DIAMOND));var full=crate.packed();h.assertTrue(((CrateItem)full.getItem()).getBurnTime(full,null)==0,"Loaded crate cannot be consumed as fuel");
  var nether=new ItemStack(Crates.ALL.get("warped").get());h.assertTrue(((CrateItem)nether.getItem()).getBurnTime(nether,null)==0,"Nether wood follows vanilla fuel behavior");h.succeed();
 }
 @GameTest(template="ship_test_empty",timeoutTicks=20) public static void oneCrateAcrossVariants(GameTestHelper h){
  var p=FakePlayerFactory.getMinecraft(h.getLevel());p.getInventory().clearContent();p.containerMenu.setCarried(ItemStack.EMPTY);var oak=new ItemStack(Crates.ALL.get("oak").get());var birch=new ItemStack(Crates.ALL.get("birch").get());p.getInventory().setItem(0,oak);
  h.assertTrue(!new Slot(p.getInventory(),1,0,0).mayPlace(birch),"Second wood variant rejected");h.assertTrue(new Slot(p.getInventory(),0,0,0).mayPlace(oak),"Existing crate can move in own slot");
  p.getInventory().setItem(40,birch);CrateCarryLimit.tick(new TickEvent.PlayerTickEvent(TickEvent.Phase.END,p));h.assertTrue(CrateCarryLimit.isCrate(p.getInventory().getItem(0))&&p.getInventory().getItem(40).isEmpty(),"Offhand cannot bypass carrying limit");p.getInventory().clearContent();h.succeed();
 }
}
