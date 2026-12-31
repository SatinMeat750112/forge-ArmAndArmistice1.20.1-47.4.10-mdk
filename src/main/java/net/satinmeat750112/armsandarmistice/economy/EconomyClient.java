package net.satinmeat750112.armsandarmistice.economy;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT)
public final class EconomyClient {
 public static final KeyMapping SHOP=new KeyMapping("key.arms_and_armistice.shop",InputConstants.UNKNOWN.getValue(),"key.categories.arms_and_armistice");
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(e.phase==TickEvent.Phase.END)while(SHOP.consumeClick()){var mc=Minecraft.getInstance();if(mc.player!=null&&mc.screen==null)EconomyScreen.open(null,"shop");}}
 @SubscribeEvent public static void inventory(ScreenEvent.Init.Post e){if(!(e.getScreen() instanceof InventoryScreen)&&!(e.getScreen() instanceof CreativeModeInventoryScreen))return;var screen=e.getScreen();var container=(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)screen;// Creative page arrows occupy topPos - 50 through -30; center the 26px icons on that row.
 int left=Math.max(0,container.getGuiLeft()-60),top=Math.max(0,container.getGuiTop()-(screen instanceof CreativeModeInventoryScreen?53:30));for(int i=0;i<2;i++){String name=i==0?"Shop":"Research",mode=i==0?"shop":"research";var icon=new ResourceLocation("arms_and_armistice","textures/gui/"+mode+"_icon.png");var hoverIcon=new ResourceLocation("arms_and_armistice","textures/gui/"+mode+"_icon_hover.png");var b=new Button(left+i*28,top,26,26,Component.literal(name),ignored->EconomyScreen.open(screen,mode),s->s.get()){
  @Override public void renderWidget(GuiGraphics g,int mx,int my,float p){g.blit(isHoveredOrFocused()?hoverIcon:icon,getX(),getY(),26,26,0,0,32,32,32,32);}
 };b.setTooltip(Tooltip.create(Component.literal(name)));e.addListener(b);}}
 @Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
 public static final class Keys {@SubscribeEvent public static void keys(RegisterKeyMappingsEvent e){e.register(SHOP);}}
}
