package net.satinmeat750112.armsandarmistice.projectile.client;

import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.projectile.LibraryProjectileEntity;
import software.bernie.geckolib.model.GeoModel;

public class LibraryProjectileModel extends GeoModel<LibraryProjectileEntity> {
    @Override public ResourceLocation getModelResource(LibraryProjectileEntity shell) { return shell.getDefinition().model(); }
    @Override public ResourceLocation getTextureResource(LibraryProjectileEntity shell) { return shell.getDefinition().texture(); }
    @Override public ResourceLocation getAnimationResource(LibraryProjectileEntity shell) { return shell.getDefinition().animation(); }
}
