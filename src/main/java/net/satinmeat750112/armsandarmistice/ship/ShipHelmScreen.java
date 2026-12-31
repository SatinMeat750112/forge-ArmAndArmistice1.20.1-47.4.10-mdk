package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.*;
import net.minecraft.network.chat.Component;
import com.mojang.math.Axis;
public final class ShipHelmScreen extends Screen {
 private ShipNetwork.HelmView data;private int refreshTicks;private EditBox name,type;private int left,top;
 public ShipHelmScreen(ShipNetwork.HelmView data){super(Component.literal("Ship helm"));this.data=data;}
 public static void open(ShipNetwork.HelmView data){var mc=Minecraft.getInstance();if(mc.screen instanceof ShipHelmScreen screen && screen.data.id()==data.id())screen.data=data;else mc.setScreen(new ShipHelmScreen(data));}
 @Override protected void init(){left=(width-240)/2;top=(height-210)/2;
 addRenderableWidget(Button.builder(Component.literal("Guns"),b->net.satinmeat750112.armsandarmistice.naval.NavalNetwork.action(6,0,net.minecraft.world.phys.Vec3.ZERO)).bounds(left+178,top+12,44,18).build());
 name=new EditBox(font,left+16,top+88,208,16,Component.literal("Ship name"));name.setMaxLength(48);name.setValue(data.name());addRenderableWidget(name);
 type=new EditBox(font,left+124,top+157,100,16,Component.literal("Ship class"));type.setMaxLength(32);type.setValue(data.type());addRenderableWidget(type);
 addRenderableWidget(Button.builder(Component.literal("Save"),b->ShipNetwork.helm(data.id(),true,name.getValue(),type.getValue())).bounds(left+16,top+184,100,18).build());
 addRenderableWidget(Button.builder(Component.literal("Close"),b->onClose()).bounds(left+124,top+184,100,18).build());}
 @Override public boolean isPauseScreen(){return false;}
 @Override public void tick(){if(minecraft.player==null||!(minecraft.player.getVehicle() instanceof BuiltShipEntity ship)||ship.getId()!=data.id()){onClose();return;}name.tick();type.tick();if(++refreshTicks%20==0)ShipNetwork.helm(data.id(),false,"","");}
 private void field(GuiGraphics g,int x,int y,String text){g.fill(x,y,x+100,y+16,0xFF404040);g.drawString(font,text,x+4,y+4,0xFFFFFF,false);}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g);g.fill(left,top,left+240,top+210,0xFFC6C6C6);g.fill(left+16,top+10,left+224,top+74,0xFF000000);
 g.drawString(font,"Ship name",left+16,top+77,0x303030,false);
 field(g,left+16,top+111,"Fuel: "+data.fuel()+"%");field(g,left+124,top+111,data.uboat()?"Battery: "+(data.batteryCapacity()==0?0:Math.round(data.battery()*100.0/data.batteryCapacity()))+"%":"Hull: N/A");field(g,left+16,top+132,"Ammo: "+data.ammo());field(g,left+124,top+132,"Flooding: "+data.flooding()+"%");field(g,left+16,top+157,"Class count: "+data.count());g.drawString(font,"Ship class",left+124,top+147,0x303030,false);
 g.drawString(font,"Fuel units: "+Math.round(data.fuelTicks()/200.0)+" / "+data.capacity(),left+16,top+175,0x303030,false);
 if(minecraft.level!=null && minecraft.level.getEntity(data.id()) instanceof BuiltShipEntity ship){
 var bounds=ship.localBounds();var center=bounds.getCenter();double extent=Math.sqrt(bounds.getXsize()*bounds.getXsize()+bounds.getYsize()*bounds.getYsize()+bounds.getZsize()*bounds.getZsize());float scale=(float)(56/Math.max(1,extent));
 g.enableScissor(left+16,top+10,left+224,top+74);g.pose().pushPose();g.pose().translate(left+120,top+42,150);g.pose().scale(scale,-scale,scale);g.pose().mulPose(Axis.XP.rotationDegrees(20));g.pose().mulPose(Axis.YP.rotationDegrees(135));g.pose().translate(-center.x,-center.y,-center.z);g.pose().mulPose(Axis.YP.rotationDegrees(ship.getYRot()));
 var renderer=minecraft.getEntityRenderDispatcher().getRenderer(ship);renderer.render(ship,0,partial,g.pose(),g.bufferSource(),15728880);g.flush();g.pose().popPose();g.disableScissor();}
 super.render(g,mx,my,partial);
 if(my>=top+111&&my<top+149&&mx>=left+16&&mx<left+224)g.renderTooltip(font,Component.literal((data.uboat()?"Battery: "+data.battery()+" / "+data.batteryCapacity()+". Power: "+(data.batteryMode()?"battery":"diesel")+". ":"")+"Diesel in Ship Fuel Storage blocks; each adds 675 units (27 cans). Add storage blocks to expand capacity. Chests and engines add no capacity."),mx,my);
 }
}
