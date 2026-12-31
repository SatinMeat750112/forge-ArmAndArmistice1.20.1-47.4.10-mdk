package net.satinmeat750112.armsandarmistice.claims;
import net.minecraftforge.registries.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
public final class BorderBlocks {
    public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,"arms_and_armistice");
    public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,"arms_and_armistice");
    public static final java.util.Map<Territories.Kind,RegistryObject<Block>> BORDERS=new java.util.EnumMap<>(Territories.Kind.class);
    public static final java.util.Map<Territories.Kind,RegistryObject<Item>> TOOLS=new java.util.EnumMap<>(Territories.Kind.class);
    public static final RegistryObject<Item> CAPTURE_TOOL=ITEMS.register("capture_ring_tool",net.satinmeat750112.armsandarmistice.war.CaptureTool::new);
    public static final RegistryObject<Item> EDIT_STAFF=ITEMS.register("edit_staff",()->new BorderEditItem(false,false));
    public static final RegistryObject<Item> ERASER=ITEMS.register("eraser_tool",()->new BorderEditItem(true,false));
    public static final RegistryObject<Item> ADMIN_EDIT_STAFF=ITEMS.register("admin_edit_staff",()->new BorderEditItem(false,true));
    public static final RegistryObject<Item> ADMIN_ERASER=ITEMS.register("admin_eraser_tool",()->new BorderEditItem(true,true));
    public static Territories.Kind offhandKind(net.minecraft.world.entity.player.Player player){return player.getOffhandItem().getItem() instanceof BorderItem b?b.kind():null;}
    static{for(var kind:Territories.Kind.values()){String id=kind.name().toLowerCase(java.util.Locale.ROOT)+"_border";RegistryObject<Block> b=BLOCKS.register(id,BorderBlock::new);BORDERS.put(kind,b);TOOLS.put(kind,ITEMS.register(id,()->new BorderItem(kind)));}}
    public static Block block(Territories.Kind kind){return BORDERS.get(kind).get();}
    public static void register(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);}
    public static Territories.Kind heldKind(net.minecraft.world.entity.player.Player p){if(p.getMainHandItem().getItem() instanceof BorderItem b)return b.kind();if(p.getOffhandItem().getItem() instanceof BorderItem b)return b.kind();return null;}
    public static boolean held(net.minecraft.world.entity.player.Player p){return p.getMainHandItem().getItem() instanceof BorderEditItem||p.getMainHandItem().getItem() instanceof BorderItem||p.getOffhandItem().getItem() instanceof BorderItem;}
}
