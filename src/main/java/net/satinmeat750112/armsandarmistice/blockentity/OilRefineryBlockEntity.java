package net.satinmeat750112.armsandarmistice.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import net.satinmeat750112.armsandarmistice.item.Moditems;
import net.satinmeat750112.armsandarmistice.item.FuelCans;
import net.satinmeat750112.armsandarmistice.menu.OilRefineryMenu;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class OilRefineryBlockEntity extends BlockEntity implements Container, MenuProvider, GeoBlockEntity {
    public static final int FUEL_SLOT = 0;
    public static final int RAW_OIL_SLOT = 1;
    public static final int RUBBER_SLOT = 2;
    public static final int GAS_SLOT = 3;
    public static final int DIESEL_SLOT = 4;
    public static final int EMPTY_CAN_SLOT = 5;
    public static final int STORAGE_CAPACITY = 64;

    public static final int MAX_COOK_TIME = 200;
    public static final int COAL_BURN_TIME = 1600;

    private final NonNullList<ItemStack> items = NonNullList.withSize(6, ItemStack.EMPTY);
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private int burnTime;
    private int burnTimeTotal;
    private int cookTime;
    private int storedGasoline;
    private int storedDiesel;
    private final ContainerData data = new ContainerData() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> burnTime;
                case 1 -> burnTimeTotal;
                case 2 -> cookTime;
                case 3 -> storedGasoline;
                case 4 -> storedDiesel;
                default -> 0;
            };
        }
        @Override public void set(int index, int value) {
            switch (index) {
                case 0 -> burnTime = value;
                case 1 -> burnTimeTotal = value;
                case 2 -> cookTime = value;
                case 3 -> storedGasoline = value;
                case 4 -> storedDiesel = value;
            }
        }
        @Override public int getCount() { return 5; }
    };

    public OilRefineryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OIL_REFINERY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, OilRefineryBlockEntity refinery) {
        boolean wasBurning = refinery.isBurning();

        if (refinery.isBurning()) {
            refinery.burnTime--;
            refinery.setChanged();
        }

        if (!refinery.isBurning() && refinery.canProcess()) {
            ItemStack fuel = refinery.getItem(FUEL_SLOT);
            if (fuel.is(Items.COAL)) {
                refinery.burnTime = COAL_BURN_TIME;
                refinery.burnTimeTotal = COAL_BURN_TIME;
                fuel.shrink(1);
                refinery.setChanged();
            }
        }

        if (refinery.isBurning() && refinery.canProcess()) {
            refinery.cookTime++;
            refinery.setChanged();
            if (refinery.cookTime >= MAX_COOK_TIME) {
                refinery.cookTime = 0;
                refinery.processOil();
                refinery.setChanged();
            }
        } else if (!refinery.canProcess()) {
            refinery.cookTime = 0;
        }

        refinery.fillJerryCan();

        if (wasBurning != refinery.isBurning()) {
            BlockState current = refinery.getBlockState();
            if (current.hasProperty(BlockStateProperties.LIT)) {
                level.setBlock(pos, current.setValue(BlockStateProperties.LIT, refinery.isBurning()), 3);
            }
            refinery.setChanged();
        }
    }

    private boolean canProcess() {
        ItemStack rawOil = getItem(RAW_OIL_SLOT);
        if (rawOil.isEmpty() || !rawOil.is(Moditems.Raw_Oil.get())) {
            return false;
        }

        return canAccept(RUBBER_SLOT, Moditems.Processed_Rubber.get().getDefaultInstance())
                && storedGasoline < STORAGE_CAPACITY
                && storedDiesel < STORAGE_CAPACITY;
    }

    private boolean canAccept(int slot, ItemStack product) {
        ItemStack output = getItem(slot);
        return output.isEmpty() || (ItemStack.isSameItemSameTags(output, product)
                && output.getCount() < output.getMaxStackSize());
    }

    private void addProduct(int slot, ItemStack product) {
        ItemStack output = getItem(slot);
        if (output.isEmpty()) setItem(slot, product);
        else output.grow(1);
    }

    private void processOil() {
        addProduct(RUBBER_SLOT, new ItemStack(Moditems.Processed_Rubber.get()));
        storedGasoline++;
        storedDiesel++;
        removeItem(RAW_OIL_SLOT, 1);
    }

    private void fillJerryCan() {
        ItemStack emptyCan = getItem(EMPTY_CAN_SLOT);
        if (emptyCan.isEmpty()) return;

        if (FuelCans.emptyGas(emptyCan)
                && storedGasoline > 0 && getItem(GAS_SLOT).isEmpty()) {
            ItemStack filled = new ItemStack(FuelCans.fullFor(emptyCan));
            emptyCan.shrink(1);
            setItem(GAS_SLOT, filled);
            storedGasoline--;
            setChanged();
        } else if (FuelCans.emptyDiesel(emptyCan)
                && storedDiesel > 0 && getItem(DIESEL_SLOT).isEmpty()) {
            ItemStack filled = new ItemStack(FuelCans.fullFor(emptyCan));
            emptyCan.shrink(1);
            setItem(DIESEL_SLOT, filled);
            storedDiesel--;
            setChanged();
        }
    }

    public ContainerData getData() { return data; }

    public boolean isBurning() {
        return burnTime > 0;
    }

    public int getBurnTime() {
        return burnTime;
    }

    public int getBurnTimeTotal() {
        return burnTimeTotal;
    }

    public int getCookTime() {
        return cookTime;
    }

    public int getMaxCookTime() {
        return MAX_COOK_TIME;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.arms_and_armistice.oil_refinery");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, net.minecraft.world.entity.player.Inventory playerInventory,
                                            Player player) {
        return new OilRefineryMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelperCompat.saveAllItems(tag, items);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("BurnTimeTotal", burnTimeTotal);
        tag.putInt("CookTime", cookTime);
        tag.putInt("StoredGasoline", storedGasoline);
        tag.putInt("StoredDiesel", storedDiesel);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ContainerHelperCompat.loadAllItems(tag, items);
        burnTime = tag.getInt("BurnTime");
        burnTimeTotal = tag.getInt("BurnTimeTotal");
        cookTime = tag.getInt("CookTime");
        storedGasoline = Math.min(STORAGE_CAPACITY, Math.max(0, tag.getInt("StoredGasoline")));
        storedDiesel = Math.min(STORAGE_CAPACITY, Math.max(0, tag.getInt("StoredDiesel")));
    }

    @Override public int getContainerSize() { return items.size(); }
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
        items.set(slot, stack);
        stack.setCount(Math.min(stack.getCount(), getMaxStackSize()));
        setChanged();
    }

    @Override public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this &&
                player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64.0;
    }

    @Override
    public void clearContent() {
        for (int slot = 0; slot < items.size(); slot++) items.set(slot, ItemStack.EMPTY);
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case FUEL_SLOT -> stack.is(Items.COAL);
            case RAW_OIL_SLOT -> stack.is(Moditems.Raw_Oil.get());
            case EMPTY_CAN_SLOT -> FuelCans.emptyGas(stack)
                    || FuelCans.emptyDiesel(stack);
            default -> false;
        };
    }


    private static final class ContainerHelperCompat {
        static void saveAllItems(CompoundTag tag, NonNullList<ItemStack> items) {
            net.minecraft.world.ContainerHelper.saveAllItems(tag, items);
        }
        static void loadAllItems(CompoundTag tag, NonNullList<ItemStack> items) {
            net.minecraft.world.ContainerHelper.loadAllItems(tag, items);
        }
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
