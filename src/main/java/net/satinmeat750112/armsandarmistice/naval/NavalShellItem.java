package net.satinmeat750112.armsandarmistice.naval;
public final class NavalShellItem extends net.minecraft.world.item.Item {
 private final int caliber;public NavalShellItem(){this(356);}public NavalShellItem(boolean yamato){this(yamato?460:356);}public NavalShellItem(int caliber){super(new Properties());this.caliber=caliber;}
 @Override public void appendHoverText(net.minecraft.world.item.ItemStack stack,net.minecraft.world.level.Level level,java.util.List<net.minecraft.network.chat.Component> text,net.minecraft.world.item.TooltipFlag flag){text.add(net.minecraft.network.chat.Component.literal("High explosive | "+caliber+" mm | Impact burst").withStyle(net.minecraft.ChatFormatting.GRAY));}
}
