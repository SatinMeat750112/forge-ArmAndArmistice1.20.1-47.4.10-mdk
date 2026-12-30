package net.satinmeat750112.armsandarmistice.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.satinmeat750112.armsandarmistice.blockentity.OilRefineryBlockEntity;
import net.satinmeat750112.armsandarmistice.item.Moditems;
import net.satinmeat750112.armsandarmistice.item.FuelCans;

public class OilRefineryMenu extends AbstractContainerMenu {
    private final OilRefineryBlockEntity refinery;
    private final ContainerData data;

    public OilRefineryMenu(int id, Inventory playerInventory, FriendlyByteBuf data) {
        this(id, playerInventory, (OilRefineryBlockEntity) playerInventory.player.level().getBlockEntity(data.readBlockPos()));
    }

    public OilRefineryMenu(int id, Inventory playerInventory, OilRefineryBlockEntity refinery) {
        super(ModMenus.OIL_REFINERY_MENU.get(), id);
        this.refinery = refinery;
        this.data = refinery.getData();
        addDataSlots(data);

        // Machine slots: match the supplied custom UI.
        addSlot(new Slot(refinery, OilRefineryBlockEntity.FUEL_SLOT, 17, 51) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(Items.COAL); }
        });
        addSlot(new Slot(refinery, OilRefineryBlockEntity.RAW_OIL_SLOT, 16, 16) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(Moditems.Raw_Oil.get()); }
        });
        addSlot(new OutputSlot(refinery, OilRefineryBlockEntity.RUBBER_SLOT, 55, 50));
        addSlot(new OutputSlot(refinery, OilRefineryBlockEntity.GAS_SLOT, 79, 58));
        addSlot(new OutputSlot(refinery, OilRefineryBlockEntity.DIESEL_SLOT, 102, 51));
        addSlot(new Slot(refinery, OilRefineryBlockEntity.EMPTY_CAN_SLOT, 79, 10) {
            @Override public boolean mayPlace(ItemStack stack) {
                return FuelCans.emptyGas(stack)
                        || FuelCans.emptyDiesel(stack);
            }
        });

        // Player inventory: standard 3x9 + hotbar, matching the PNG layout.
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack original = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            original = stack.copy();

            if (index < 6) {
                if (!moveItemStackTo(stack, 6, slots.size(), true)) return ItemStack.EMPTY;
            } else {
                if (stack.is(Items.COAL)) {
                    if (!moveItemStackTo(stack, OilRefineryBlockEntity.FUEL_SLOT, OilRefineryBlockEntity.FUEL_SLOT + 1, false)) return ItemStack.EMPTY;
                } else if (stack.is(Moditems.Raw_Oil.get())) {
                    if (!moveItemStackTo(stack, OilRefineryBlockEntity.RAW_OIL_SLOT, OilRefineryBlockEntity.RAW_OIL_SLOT + 1, false)) return ItemStack.EMPTY;
                } else if (FuelCans.emptyGas(stack)
                        || FuelCans.emptyDiesel(stack)) {
                    if (!moveItemStackTo(stack, OilRefineryBlockEntity.EMPTY_CAN_SLOT,
                            OilRefineryBlockEntity.EMPTY_CAN_SLOT + 1, false)) return ItemStack.EMPTY;
                } else {
                    return ItemStack.EMPTY;
                }
            }

            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
            if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, stack);
        }
        return original;
    }

    public OilRefineryBlockEntity getRefinery() { return refinery; }
    public boolean isBurning() { return data.get(0) > 0; }
    public int getCookTime() { return data.get(2); }
    public int getMaxCookTime() { return OilRefineryBlockEntity.MAX_COOK_TIME; }
    public int getStoredGasoline() { return data.get(3); }
    public int getStoredDiesel() { return data.get(4); }

    @Override public boolean stillValid(Player player) { return refinery.stillValid(player); }

    private static class OutputSlot extends Slot {
        OutputSlot(OilRefineryBlockEntity container, int index, int x, int y) { super(container, index, x, y); }
        @Override public boolean mayPlace(ItemStack stack) { return false; }
    }
}
