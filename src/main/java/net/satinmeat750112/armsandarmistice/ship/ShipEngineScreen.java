package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class ShipEngineScreen extends AbstractContainerScreen<ShipEngineMenu>{
 public ShipEngineScreen(ShipEngineMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=176;imageHeight=204;inventoryLabelY=111;}
 @Override protected void init(){super.init();for(int i=0;i<4;i++){final int page=i;addRenderableWidget(Button.builder(Component.literal(""+(i+1)),b->minecraft.gameMode.handleInventoryButtonClick(menu.containerId,page)).bounds(leftPos+17+i*36,topPos+8,32,18).build());}}
 @Override protected void renderBg(GuiGraphics g,float partial,int x,int y){g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xffc6c6c6);for(var slot:menu.slots)if(slot.isActive())g.fill(leftPos+slot.x-1,topPos+slot.y-1,leftPos+slot.x+17,topPos+slot.y+17,0xff444444);g.drawString(font,"Diesel - page "+(menu.page()+1)+"/4",leftPos+17,topPos+104,0x303030,false);}
 @Override protected void renderLabels(GuiGraphics g,int x,int y){g.drawString(font,playerInventoryTitle,8,inventoryLabelY,0x404040,false);}
 @Override public void render(GuiGraphics g,int x,int y,float partial){renderBackground(g);super.render(g,x,y,partial);renderTooltip(g,x,y);}
}
