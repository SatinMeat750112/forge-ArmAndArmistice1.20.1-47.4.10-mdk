package net.satinmeat750112.armsandarmistice.item.client;

import net.minecraft.world.entity.EquipmentSlot;
import net.satinmeat750112.armsandarmistice.item.UniformItem;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class UniformArmorRenderer extends GeoArmorRenderer<UniformItem> {
    public UniformArmorRenderer() {
        super(new UniformArmorModel());
    }

    @Override
    protected void applyBoneVisibilityBySlot(EquipmentSlot currentSlot) {
        setAllBonesVisible(true);
    }
}
