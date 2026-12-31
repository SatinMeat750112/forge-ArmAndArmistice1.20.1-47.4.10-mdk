package net.satinmeat750112.armsandarmistice.minimap;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
final class WaypointScreen extends Screen {
    private final Screen parent;private final int x,z;private EditBox name;private Waypoints.Marker existing;private boolean failed;
    WaypointScreen(Screen parent,int x,int z){super(Component.literal("Map Marker"));this.parent=parent;this.x=x;this.z=z;
        existing=Waypoints.current().stream().filter(m->Math.abs(m.x-x)<=TerrainMap.drawZoom*4 && Math.abs(m.z-z)<=TerrainMap.drawZoom*4).min(java.util.Comparator.comparingDouble(m->Math.hypot(m.x-x,m.z-z))).orElse(null);}
    @Override protected void init(){name=new EditBox(font,width/2-100,60,200,20,Component.literal("Marker name"));name.setMaxLength(48);name.setValue(existing==null?"Waypoint":existing.name);addRenderableWidget(name);setInitialFocus(name);
        addRenderableWidget(Button.builder(Component.literal("Save"),b->{String text=name.getValue().trim();if(text.isEmpty())return;var m=existing==null?new Waypoints.Marker():existing;m.name=text;if(existing==null){m.x=x;m.z=z;m.world=Waypoints.world();m.dimension=minecraft.level.dimension().location().toString();Waypoints.markers.add(m);existing=m;}if(Waypoints.save())onClose();else failed=true;}).bounds(width/2-100,90,95,20).build());
        addRenderableWidget(Button.builder(Component.literal("Delete"),b->{if(existing!=null)Waypoints.markers.remove(existing);if(Waypoints.save())onClose();else failed=true;}).bounds(width/2+5,90,95,20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"),b->onClose()).bounds(width/2-50,120,100,20).build());}
    @Override public void render(GuiGraphics g,int mx,int my,float p){renderBackground(g);g.drawCenteredString(font,title,width/2,20,0xFFFFFF);g.drawCenteredString(font,"X: "+(existing==null?x:existing.x)+" Z: "+(existing==null?z:existing.z),width/2,40,0xFFFFFF);if(failed)g.drawCenteredString(font,"Unable to save markers; check the log.",width/2,150,0xFF5555);super.render(g,mx,my,p);}
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
