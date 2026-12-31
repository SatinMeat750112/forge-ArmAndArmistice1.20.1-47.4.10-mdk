package net.satinmeat750112.armsandarmistice.ship;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.*;
import net.minecraft.network.chat.Component;
public final class ShipCreationScreen extends Screen {
 private final ShipNetwork.CreateView data;private EditBox name,type;private Button create,refresh;private boolean uboat,waiting;private int left,top;
 public ShipCreationScreen(ShipNetwork.CreateView data){super(Component.literal("Create ship"));this.data=data;this.uboat=data.uboat();}
 public static void open(ShipNetwork.CreateView data){var mc=Minecraft.getInstance();ShipBreachHighlight.set(data);if(data.checks()<0){if(mc.screen instanceof ShipCreationScreen)mc.setScreen(null);}else mc.setScreen(new ShipCreationScreen(data));}
 @Override protected void init(){String oldName=name==null?data.name():name.getValue(),oldType=type==null?data.type():type.getValue();left=(width-252)/2;top=(height-222)/2;
 type=new EditBox(font,left+12,top+23,108,18,Component.literal("Ship class"));type.setMaxLength(32);type.setValue(oldType);addRenderableWidget(type);
 name=new EditBox(font,left+132,top+23,108,18,Component.literal("Ship name"));name.setMaxLength(48);name.setValue(oldName);addRenderableWidget(name);
 addRenderableWidget(Button.builder(Component.literal(uboat?"Type: U-boat":"Type: Regular boat"),b->{uboat=!uboat;b.setMessage(Component.literal(uboat?"Type: U-boat":"Type: Regular boat"));}).bounds(left+12,top+49,228,20).build());
 create=addRenderableWidget(Button.builder(Component.literal("Create"),b->submit(true)).bounds(left+132,top+190,108,20).build());
 refresh=addRenderableWidget(Button.builder(Component.literal("Refresh checks"),b->submit(false)).bounds(left+12,top+190,108,20).build());updateButtons();}
 private void submit(boolean assemble){if(waiting)return;waiting=true;updateButtons();ShipNetwork.creation(data.pos(),assemble,name.getValue(),type.getValue(),uboat);}
 private void updateButtons(){create.active=!waiting&&data.hullSafe()&&ShipAssembly.hasRequirements(data.checks(),uboat)&&!name.getValue().isBlank()&&!type.getValue().isBlank();refresh.active=!waiting;}
 @Override public boolean isPauseScreen(){return false;}
 @Override public void tick(){if(minecraft.player==null||minecraft.player.isPassenger()||minecraft.player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(data.pos()))>36){onClose();return;}name.tick();type.tick();updateButtons();}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g);g.fill(left,top,left+252,top+222,0xFFC6C6C6);g.drawString(font,"Ship class",left+12,top+11,0x303030,false);g.drawString(font,"Ship name",left+132,top+11,0x303030,false);
 String[] labels={"Engine","Helm","Rudder","Propeller / sails","Anchor","Ballast tank","Hatch","Fuel storage"};
 for(int row=0;row<(uboat?8:6);row++){int i=uboat||row<5?row:7;int x=left+12+(row%2)*120,y=top+79+(row/2)*15;boolean ok=(data.checks()&(1<<i))!=0;g.fill(x,y,x+10,y+10,0xFF897575);g.drawString(font,ok?"+":"-",x+2,y+1,ok?0x80FF80:0xFFAAAA,false);g.drawString(font,labels[i],x+14,y+1,0x303030,false);}
 var lines=font.split(Component.literal(data.hullMessage()),228);for(int i=0;i<Math.min(3,lines.size());i++)g.drawString(font,lines.get(i),left+12,top+143+i*10,data.hullMessage().startsWith("WARNING:")?0xAA3000:data.hullSafe()?0x205020:0x806000,false);
 super.render(g,mx,my,partial);
 if(mx>=left+12&&mx<left+240&&my>=top+143&&my<top+173)g.renderTooltip(font,font.split(Component.literal(data.hullMessage()),228),mx,my);
 if(!data.message().isEmpty())g.drawCenteredString(font,"Hover Create for details",width/2,top+177,0x806000);
 if(create.isHovered())g.renderTooltip(font,Component.literal(data.message().isEmpty()?"Requires a floating build clear of forbidden terrain. Server rechecks all blocks.":data.message()),mx,my);
 }
}
