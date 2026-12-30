package net.satinmeat750112.armsandarmistice.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.satinmeat750112.armsandarmistice.menu.OilRefineryMenu;

public class OilRefineryScreen extends AbstractContainerScreen<OilRefineryMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            "arms_and_armistice", "textures/gui/oil_refinery.png");
    public OilRefineryScreen(OilRefineryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        // Reserve space to the right of the 176-pixel panel for storage text.
        imageWidth = 256;
        imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, 176, imageHeight, 256, 256);

        // Animated flow through the refinery pipe while crude oil is processing.
        int progress = 40 * menu.getCookTime() / menu.getMaxCookTime();
        if (progress > 0) {
            graphics.fill(leftPos + 35, topPos + 29,
                    leftPos + 35 + progress, topPos + 32, 0xFFFFA52D);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, "Gas " + menu.getStoredGasoline() + "/64", 181, 50, 0xFFFF5A4B, true);
        graphics.drawString(font, "Diesel " + menu.getStoredDiesel() + "/64", 181, 61, 0xFFFFFF37, true);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
