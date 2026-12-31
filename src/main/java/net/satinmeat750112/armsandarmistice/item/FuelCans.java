package net.satinmeat750112.armsandarmistice.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Fuel classification and matching containers for both existing and metal cans. */
public final class FuelCans {
    private FuelCans() {}
    public static boolean gas(ItemStack s) { return s.is(Moditems.Gas_Jerry_Can.get()) || s.is(Moditems.METAL_GAS_JERRY_CAN.get()); }
    public static boolean diesel(ItemStack s) { return s.is(Moditems.Diesel_Jerry_Can.get()) || s.is(Moditems.METAL_DIESEL_JERRY_CAN.get()); }
    public static boolean emptyGas(ItemStack s) { return s.is(Moditems.Empty_Gas_Jerry_Can.get()) || s.is(Moditems.EMPTY_METAL_GAS_JERRY_CAN.get()); }
    public static boolean emptyDiesel(ItemStack s) { return s.is(Moditems.Empty_Diesel_Jerry_Can.get()) || s.is(Moditems.EMPTY_METAL_DIESEL_JERRY_CAN.get()); }
    public static Item emptyFor(ItemStack s) {
        if(s.is(Moditems.METAL_GAS_JERRY_CAN.get())) return Moditems.EMPTY_METAL_GAS_JERRY_CAN.get();
        if(s.is(Moditems.METAL_DIESEL_JERRY_CAN.get())) return Moditems.EMPTY_METAL_DIESEL_JERRY_CAN.get();
        return gas(s) ? Moditems.Empty_Gas_Jerry_Can.get() : Moditems.Empty_Diesel_Jerry_Can.get();
    }
    public static Item fullFor(ItemStack s) {
        if(s.is(Moditems.EMPTY_METAL_GAS_JERRY_CAN.get())) return Moditems.METAL_GAS_JERRY_CAN.get();
        if(s.is(Moditems.EMPTY_METAL_DIESEL_JERRY_CAN.get())) return Moditems.METAL_DIESEL_JERRY_CAN.get();
        return emptyGas(s) ? Moditems.Gas_Jerry_Can.get() : Moditems.Diesel_Jerry_Can.get();
    }
}
