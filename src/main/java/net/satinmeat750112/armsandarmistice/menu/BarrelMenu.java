package net.satinmeat750112.armsandarmistice.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.satinmeat750112.armsandarmistice.blockentity.BarrelBlockEntity;

public class BarrelMenu extends AbstractContainerMenu {
    private final BarrelBlockEntity barrel;

    public BarrelMenu(int id, Inventory playerInventory, FriendlyByteBuf data) {
        this(id, playerInventory, (BarrelBlockEntity) playerInventory.player.level().getBlockEntity(data.readBlockPos()));
    }

    public BarrelMenu(int id, Inventory playerInventory, BarrelBlockEntity barrel) {
        super(ModMenus.BARREL_MENU.get(), id);
        this.barrel = barrel;

        addSlot(new Slot(barrel, BarrelBlockEntity.LIQUID_SLOT, 80, 20) {
            @Override public boolean mayPlace(ItemStack stack) { return barrel.canPlaceItem(0, stack); }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        8 + col * 18, 51 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 109));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack original = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            original = stack.copy();
            if (index == 0) {
                if (!moveItemStackTo(stack, 1, slots.size(), true)) return ItemStack.EMPTY;
            } else {
                if (!barrel.canPlaceItem(0, stack)
                        || !moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return original;
    }

    public BarrelBlockEntity getBarrel() { return barrel; }

    @Override public boolean stillValid(Player player) { return barrel.stillValid(player); }
}
