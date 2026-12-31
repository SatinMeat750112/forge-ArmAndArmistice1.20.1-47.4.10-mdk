package net.satinmeat750112.armsandarmistice.claims;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
public final class BorderItem extends Item {
    private final Territories.Kind kind;
    public BorderItem(Territories.Kind kind){super(new Item.Properties().stacksTo(1));this.kind=kind;}
    public Territories.Kind kind(){return kind;}
    @Override public InteractionResult useOn(UseOnContext c){if(c.getPlayer() instanceof ServerPlayer p){try{if(p.getMainHandItem().getItem() instanceof BorderEditItem)return InteractionResult.CONSUME;var pos=Territories.surface(c.getLevel(),c.getClickedPos().getX(),c.getClickedPos().getZ());Territories.get(p.server).place(p,kind,pos);}catch(IllegalArgumentException e){p.sendSystemMessage(Component.literal(e.getMessage()));}return InteractionResult.CONSUME;}return InteractionResult.SUCCESS;}
    @Override public void appendHoverText(ItemStack s,net.minecraft.world.level.Level l,java.util.List<Component> lines,TooltipFlag flag){lines.add(Component.literal("Place a continuous, side-connected border ring."));lines.add(Component.literal("Use /claim to validate/update. Existing protection stays until then."));}
}
