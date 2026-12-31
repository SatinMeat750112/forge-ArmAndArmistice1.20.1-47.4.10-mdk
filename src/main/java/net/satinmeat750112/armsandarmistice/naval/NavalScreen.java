package net.satinmeat750112.armsandarmistice.naval;
import net.minecraft.client.Minecraft;import net.minecraft.client.gui.*;import net.minecraft.client.gui.screens.Screen;import net.minecraft.client.gui.components.*;import net.minecraft.network.chat.Component;import net.minecraft.world.phys.Vec3;
/** Coordinate entry only. Fire/selection/aim modes are key mappings, not menu buttons. */
public final class NavalScreen extends Screen {
 private NavalNetwork.View data;private EditBox x,z;private int left,top;
 public NavalScreen(NavalNetwork.View d){super(Component.literal("Gun coordinates"));data=d;}
 public static void open(NavalNetwork.View d){var mc=Minecraft.getInstance();if(mc.level==null)return;if(!d.valid()){NavalCameraClient.stop(false);if(mc.screen instanceof NavalScreen)mc.setScreen(null);return;}if(d.message().startsWith("Fired "))NavalClient.firingUntil=mc.level.getGameTime()+40;NavalClient.target=Double.isFinite(d.target().x)?d.target():null;NavalClient.targetUntil=mc.level.getGameTime()+2400;NavalCameraClient.status=d.message();NavalCameraClient.view=d;
  if(!d.coordinates()){if(mc.screen instanceof NavalScreen)mc.setScreen(null);if(!d.camera()&&!d.message().isEmpty()&&mc.player!=null)mc.player.displayClientMessage(Component.literal(d.message()),true);return;}
  if(mc.screen instanceof NavalScreen s)s.data=d;else mc.setScreen(new NavalScreen(d));
 }
 @Override protected void init(){left=(width-240)/2;top=(height-108)/2;x=field(left+12,data.target().x,"X");z=field(left+126,data.target().z,"Z");addRenderableWidget(Button.builder(Component.literal("Set coordinates"),b->submit()).bounds(left+12,top+76,144,20).build());addRenderableWidget(Button.builder(Component.literal("Cancel"),b->onClose()).bounds(left+162,top+76,66,20).build());setInitialFocus(x);}
 private EditBox field(int at,double value,String label){var f=new EditBox(font,at,top+33,102,18,Component.literal(label));f.setMaxLength(16);f.setValue(Double.isFinite(value)?String.format(java.util.Locale.ROOT,"%.1f",value):"");return addRenderableWidget(f);}
 private void submit(){try{NavalNetwork.action(1,0,new Vec3(Double.parseDouble(x.getValue()),0,Double.parseDouble(z.getValue())));}catch(NumberFormatException ignored){}}
 @Override public boolean keyPressed(int key,int scan,int modifiers){if(key==257||key==335){submit();return true;}return super.keyPressed(key,scan,modifiers);}
 @Override public boolean isPauseScreen(){return false;}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g);g.fill(left,top,left+240,top+108,0xEE30363D);g.drawString(font,"Target X",left+12,top+18,0xFFFFFF);g.drawString(font,"Target Z",left+126,top+18,0xFFFFFF);g.drawString(font,"Crouched coordinate entry",left+12,top+4,0xCCCCCC);g.drawString(font,font.plainSubstrByWidth(data.message(),216),left+12,top+59,0xFFCC88);super.render(g,mx,my,partial);}
}
