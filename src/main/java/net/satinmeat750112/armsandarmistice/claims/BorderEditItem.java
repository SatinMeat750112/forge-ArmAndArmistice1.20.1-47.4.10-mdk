package net.satinmeat750112.armsandarmistice.claims;
import net.minecraft.world.item.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
/** Inputs are handled by the border-tool channel so vanilla reach never limits editing. */
public final class BorderEditItem extends Item {
    public final boolean eraser,admin;
    public BorderEditItem(boolean eraser,boolean admin){super(new Properties().stacksTo(1));this.eraser=eraser;this.admin=admin;}
    @Override public boolean isFoil(ItemStack stack){return admin||super.isFoil(stack);}
    @Override public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState s,Level l,net.minecraft.core.BlockPos p,Player player){return false;}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){return InteractionResultHolder.success(player.getItemInHand(hand));}
    @Override public InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context){return InteractionResult.SUCCESS;}
    @Override public void appendHoverText(ItemStack stack,Level level,java.util.List<Component> lines,TooltipFlag flag){
        lines.add(Component.literal("Put the border type to edit in your off-hand."));
        lines.add(Component.literal(eraser?"Hold right-click to erase matching borders at any distance.":"Right-click: paint, or select line start/end."));
        if(!eraser){lines.add(Component.literal("Sneak + right-click: switch Paint / Line."));lines.add(Component.literal("Left-click: cancel selection or pending stroke."));lines.add(Component.literal("Mode: "+(stack.hasTag()&&stack.getTag().getBoolean("BorderLineMode")?"Line":"Paint")));}
        lines.add(Component.literal(admin?"Operator only. Obtained from Admin > Faction Management.":"Faction leaders: only your own faction's borders."));
    }
}
