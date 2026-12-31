package net.satinmeat750112.armsandarmistice.crate;
import java.util.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraftforge.registries.*;
import net.minecraftforge.eventbus.api.IEventBus;
public final class Crates {
 public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,"arms_and_armistice");
 public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,"arms_and_armistice");
 public static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES,"arms_and_armistice");
 public static final Map<String,RegistryObject<Block>> ALL=new LinkedHashMap<>();
 static {for(String wood:List.of("oak","spruce","birch","jungle","acacia","dark_oak","mangrove","cherry","bamboo","crimson","warped","maple")){
  boolean burns=!wood.equals("crimson")&&!wood.equals("warped");
  RegistryObject<Block> block=BLOCKS.register(wood+"_crate",()->new CrateBlock(burns));ALL.put(wood,block);
  ITEMS.register(wood+"_crate",()->new CrateItem(block.get(),burns));
 }}
 public static final RegistryObject<BlockEntityType<CrateEntity>> ENTITY=ENTITIES.register("crate",()->BlockEntityType.Builder.of(CrateEntity::new,ALL.values().stream().map(RegistryObject::get).toArray(Block[]::new)).build(null));
 public static void register(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);}
}
