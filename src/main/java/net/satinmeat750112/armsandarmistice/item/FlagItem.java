package net.satinmeat750112.armsandarmistice.item;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class FlagItem extends Item {
    private final int variant;
    public FlagItem(int variant) { super(new Item.Properties()); this.variant = variant; }
    public int variant() { return variant; }
    @Override public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.arms_and_armistice.flag"));
    }
}
