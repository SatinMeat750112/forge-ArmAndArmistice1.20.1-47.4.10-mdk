package net.satinmeat750112.armsandarmistice.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import net.satinmeat750112.armsandarmistice.item.FuelCans;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class BarrelBlockEntity extends BlockEntity implements Container, GeoBlockEntity {
    public static final int CAPACITY = 27;
    public static final int LIQUID_SLOT = 0;
    private final NonNullList<ItemStack> items = NonNullList.withSize(CAPACITY, ItemStack.EMPTY);
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    public BarrelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BARREL.get(), pos, state);
    }

    public static boolean isFuel(ItemStack stack) {
        return FuelCans.diesel(stack)
                || stack.is(Moditems.Raw_Oil.get())
                || FuelCans.gas(stack);
    }

    public int insert(ItemStack offered) {
        if (!isFuel(offered) || !canPlaceItem(0, offered)) return 0;
        int remaining = offered.getCount();
        for (int slot = 0; slot < CAPACITY && remaining > 0; slot++) {
            ItemStack stored = items.get(slot);
            if (stored.isEmpty() || !ItemStack.isSameItemSameTags(stored, offered)) continue;
            int moved = Math.min(remaining, Math.min(stored.getMaxStackSize(), getMaxStackSize()) - stored.getCount());
            if (moved > 0) {
                stored.grow(moved);
                remaining -= moved;
            }
        }
        for (int slot = 0; slot < CAPACITY && remaining > 0; slot++) {
            if (!items.get(slot).isEmpty()) continue;
            int moved = Math.min(remaining, Math.min(offered.getMaxStackSize(), getMaxStackSize()));
            ItemStack stored = offered.copy();
            stored.setCount(moved);
            items.set(slot, stored);
            remaining -= moved;
        }
        if (remaining != offered.getCount()) setChanged();
        return offered.getCount() - remaining;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        net.minecraft.world.ContainerHelper.saveAllItems(tag, items);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        for (int slot = 0; slot < CAPACITY; slot++) items.set(slot, ItemStack.EMPTY);
        net.minecraft.world.ContainerHelper.loadAllItems(tag, items);
    }

    @Override public int getContainerSize() { return CAPACITY; }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = net.minecraft.world.ContainerHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return net.minecraft.world.ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!stack.isEmpty() && !canPlaceItem(slot, stack)) return;
        ItemStack stored = stack.copy();
        stored.setCount(Math.min(stack.getCount(), getMaxStackSize()));
        items.set(slot, stored);
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64.0;
    }

    @Override
    public void clearContent() {
        for (int slot = 0; slot < CAPACITY; slot++) items.set(slot, ItemStack.EMPTY);
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= CAPACITY || !isFuel(stack)) return false;
        for (ItemStack existing : items) {
            if (!existing.isEmpty() && existing.getItem() != stack.getItem()) return false;
        }
        return true;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // No animation controller required; GeckoLib handles the block rendering.
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

}
