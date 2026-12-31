package net.satinmeat750112.armsandarmistice.minimap;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.math.Axis;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.MapItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;
import net.minecraft.core.BlockPos;
import net.satinmeat750112.armsandarmistice.claims.*;

@Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class MiniMapClient {
    private static final KeyMapping EXPAND=new KeyMapping("key.arms_and_armistice.expand_map",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_M,"key.categories.arms_and_armistice");
    private static final ResourceLocation FRAME=new ResourceLocation("arms_and_armistice","textures/gui/minimap/frame.png");
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();
        if(mc.level==null){MiniMapServer.clientMapId=-1;MiniMapServer.clientDimension=null;FactionMapNetwork.clearClient();net.satinmeat750112.armsandarmistice.claims.ClaimNetwork.client=new net.minecraft.nbt.CompoundTag();}
        if(mc.screen==null)TerrainMap.follow();
        TerrainMap.tick();
        while(EXPAND.consumeClick())if(mc.player!=null && mc.screen==null)mc.setScreen(new Expanded());
    }
    private static void map(GuiGraphics g,int x,int y,int size) {
        var mc=Minecraft.getInstance();if(mc.level==null || mc.player==null)return;
        TerrainMap.render(g,x+5,y+5,size-10);
        g.pose().pushPose();g.pose().translate(0,0,20);
        // Explicit 64x64 UVs: vanilla nine-slicing samples a 256x256 atlas.
        // Keep the border five GUI pixels wide, matching the terrain inset.
        int[] source={0,6,58}, sourceSize={6,52,6};
        int[] target={0,5,size-5}, targetSize={5,size-10,5};
        for(int row=0;row<3;row++)for(int col=0;col<3;col++) {
            if(row==1 && col==1)continue;
            g.blit(FRAME,x+target[col],y+target[row],targetSize[col],targetSize[row],
                    (float)source[col],(float)source[row],sourceSize[col],sourceSize[row],64,64);
        }
        g.pose().popPose();
        g.drawCenteredString(mc.font,Component.literal("N"),x+size/2,y+2,0xFFFFFF);
    }
    private static final int COORDINATE_HEIGHT=10;
    private static void coordinates(GuiGraphics g,int x,int y,int width) {
        var mc=Minecraft.getInstance();if(mc.player==null)return;
        var p=mc.player.blockPosition();String text=p.getX()+", "+p.getY()+", "+p.getZ();
        float scale=Math.min(1F,width/(float)Math.max(1,mc.font.width(text)));
        g.pose().pushPose();g.pose().translate(x+(width-mc.font.width(text)*scale)/2,y,0);g.pose().scale(scale,scale,1);
        g.drawString(mc.font,text,0,0,0xFFFFFF);g.pose().popPose();
    }
    private static void hud(GuiGraphics g,int width,int height) {
        var mc=Minecraft.getInstance();if(mc.player==null || mc.options.hideGui || mc.screen!=null)return;
        boolean showMap=MiniMapConfig.VISIBLE.get(),showCoords=MiniMapConfig.COORDINATES.get();
        int size=Math.min(MiniMapConfig.SIZE.get(),Math.min(width-16,height-16-(showCoords?COORDINATE_HEIGHT+4:0)));
        int total=(showMap?size:0)+(showCoords?COORDINATE_HEIGHT+(showMap?4:0):0);
        int corner=MiniMapConfig.CORNER.get();
        int x=corner%2==0?width-size-MiniMapConfig.X.get():MiniMapConfig.X.get();
        int y=corner>=2?height-total-MiniMapConfig.Y.get():MiniMapConfig.Y.get();
        x=Math.max(0,Math.min(width-size,x));y=Math.max(0,Math.min(height-total,y));
        if(showMap)map(g,x,y,size);if(showCoords)coordinates(g,x,y+(showMap?size+4:0),size);
    }
    @Mod.EventBusSubscriber(modid="arms_and_armistice",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        @SubscribeEvent public static void keys(RegisterKeyMappingsEvent e){e.register(EXPAND);}
        @SubscribeEvent public static void overlay(RegisterGuiOverlaysEvent e){e.registerAboveAll("minimap",(gui,g,partial,w,h)->hud(g,w,h));}
    }
    private static final class Expanded extends Screen {
        private boolean dragging;private int mode,ticks;private long lastStroke=-100;private Button editButton;
        private static final String[] MODES={"Pan", "Paint", "Line", "Erase"};
        Expanded(){super(Component.literal("Terrain Map"));TerrainMap.follow();BorderToolNetwork.feedback="";}
        private int mapSize(){return Math.max(32,Math.min(width-32,height-127));}
        private boolean inside(double x,double y){int size=mapSize();return x>=(width-size)/2+5&&x<(width+size)/2-5&&y>=27&&y<22+size-5;}
        private boolean canEdit(){return ClaimNetwork.client.getBoolean("CanEditMap");}
        @Override protected void init(){
            editButton=addRenderableWidget(Button.builder(Component.literal("Borders: "+MODES[mode]),b->{mode=(mode+1)%4;dragging=false;BorderToolNetwork.send("cancel",BlockPos.ZERO);BorderToolNetwork.feedback="";b.setMessage(Component.literal("Borders: "+MODES[mode]));}).bounds(width/2-155,height-80,150,20).build());editButton.visible=canEdit();editButton.active=canEdit();
            addRenderableWidget(Button.builder(Component.literal("HUD Settings"),b->minecraft.setScreen(new Settings(this))).bounds(width/2-155,height-25,100,20).build());
            addRenderableWidget(Button.builder(Component.literal("Recenter"),b->{TerrainMap.follow();dragging=false;}).bounds(width/2-50,height-25,100,20).build());
            addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose()).bounds(width/2+55,height-25,100,20).build());
            BorderToolNetwork.send("map_open",BlockPos.ZERO);
        }
        @Override public void tick(){if(++ticks%80==0)BorderToolNetwork.send("map_open",BlockPos.ZERO);editButton.visible=canEdit();editButton.active=canEdit();if(!canEdit())mode=0;}
        private BlockPos column(double x,double y){int size=mapSize(),left=(width-size)/2+5,inner=size-10;
            int wx=TerrainMap.centerX+(int)Math.floor(((x-left)/inner*128-64)*TerrainMap.drawZoom),wz=TerrainMap.centerZ+(int)Math.floor(((y-27)/inner*128-64)*TerrainMap.drawZoom);
            return new BlockPos(wx,minecraft.level.getMinBuildHeight(),wz);
        }
        private void edit(double x,double y,boolean initial){
            if(!canEdit())return;var item=minecraft.player.getMainHandItem().getItem();var kind=BorderBlocks.offhandKind(minecraft.player);
            if(!(item instanceof BorderEditItem tool)||tool.eraser!=(mode==3)){BorderToolNetwork.feedback=mode==3?"Hold the eraser in your main hand.":"Hold the edit staff in your main hand.";return;}
            if(kind==null){BorderToolNetwork.feedback="Hold the border type in your off-hand.";return;}
            long now=minecraft.level.getGameTime();if(!initial&&now-lastStroke<4)return;lastStroke=now;
            BlockPos target=column(x,y);
            if(mode==3){double radius=Math.max(1,128.0*TerrainMap.drawZoom/(mapSize()-10)*1.5),best=radius*radius;BlockPos nearest=null;
                for(String group:java.util.List.of("Claims","Layouts"))for(var entry:ClaimNetwork.client.getList(group,10)){var tag=(net.minecraft.nbt.CompoundTag)entry;if(tag.getBoolean("Editing")||!kind.name().equals(tag.getString("Kind")))continue;
                    for(long packed:tag.getLongArray("Markers")){var pos=BlockPos.of(packed);double d=Math.pow((double)pos.getX()-target.getX(),2)+Math.pow((double)pos.getZ()-target.getZ(),2);if(d<=best){best=d;nearest=pos;}}}
                if(nearest==null){BorderToolNetwork.feedback="No matching border here. Zoom in for precise editing.";return;}target=nearest;
            }
            BorderToolNetwork.send(mode==1?"map_paint":mode==2?"map_line":"map_erase",target);
        }
        @Override public void render(GuiGraphics g,int mx,int my,float partial){
            renderBackground(g);int size=mapSize();map(g,(width-size)/2,22,size);g.drawCenteredString(font,title,width/2,7,0xFFFFFF);
            if(canEdit()){var kind=BorderBlocks.offhandKind(minecraft.player);g.drawString(font,"Border: "+(kind==null?"off-hand required":kind.name()),width/2+3,height-74,0xFFFFFF);}
            if(minecraft.player!=null){var p=minecraft.player.blockPosition();String coords="X: "+p.getX()+"  Y: "+p.getY()+"  Z: "+p.getZ()+" | "+(128*TerrainMap.drawZoom)+" blocks";if(mode!=0&&inside(mx,my)){var hover=column(mx,my);coords="Target X: "+hover.getX()+" Z: "+hover.getZ()+" | /claim finalizes the ring";}g.drawCenteredString(font,coords,width/2,height-54,0xFFFFFF);}
            String hint=mode==0?"Drag: pan | Scroll: zoom | Right-click: marker":mode==2?"Left-click start/end | Right-drag: pan | Scroll: zoom":"Left-drag: "+MODES[mode].toLowerCase()+" | Right-drag: pan | Scroll: zoom";
            if(mode!=0&&!BorderToolNetwork.feedback.isEmpty())hint=BorderToolNetwork.feedback;g.drawCenteredString(font,font.plainSubstrByWidth(hint,width-12),width/2,height-42,0xFFFFFF);super.render(g,mx,my,partial);
        }
        @Override public boolean mouseScrolled(double x,double y,double delta){if(!inside(x,y))return super.mouseScrolled(x,y,delta);TerrainMap.zoom=Math.max(1,Math.min(8,TerrainMap.zoom+(delta>0?-1:1)));TerrainMap.invalidate();return true;}
        @Override public boolean mouseClicked(double x,double y,int button){if(inside(x,y)){
            if(mode!=0&&button==0){edit(x,y,true);return true;}
            if(mode==0&&button==0||mode!=0&&button==1){dragging=true;return true;}
            if(mode==0&&button==1){var p=column(x,y);minecraft.setScreen(new WaypointScreen(this,p.getX(),p.getZ()));return true;}
        }return super.mouseClicked(x,y,button);}
        @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
            if(dragging&&(mode==0&&button==0||mode!=0&&button==1)){double blocksPerPixel=128.0*TerrainMap.drawZoom/(mapSize()-10);TerrainMap.pan(-dx*blocksPerPixel,-dy*blocksPerPixel);return true;}
            if(button==0&&(mode==1||mode==3)&&inside(x,y)){edit(x,y,false);return true;}return super.mouseDragged(x,y,button,dx,dy);
        }
        @Override public boolean mouseReleased(double x,double y,int button){if(button==0)BorderToolNetwork.send("end",BlockPos.ZERO);if(dragging){dragging=false;return true;}return super.mouseReleased(x,y,button);}
        @Override public boolean keyPressed(int key,int scan,int mods){if(EXPAND.matches(key,scan)){onClose();return true;}return super.keyPressed(key,scan,mods);}
        @Override public void onClose(){BorderToolNetwork.send("end",BlockPos.ZERO);BorderToolNetwork.send("map_close",BlockPos.ZERO);TerrainMap.follow();super.onClose();}
        @Override public boolean isPauseScreen(){return false;}
    }
    private static final class Settings extends Screen {
        private final Screen parent;Settings(Screen parent){super(Component.literal("Minimap HUD Settings"));this.parent=parent;}
        private void button(String text,int row,Runnable action){addRenderableWidget(Button.builder(Component.literal(text),b->{action.run();MiniMapConfig.SPEC.save();rebuildWidgets();}).bounds(width/2-135,30+row*23,270,20).build());}
        @Override protected void init(){
            String[] corners={"Top right","Top left","Bottom right","Bottom left"};
            button("Corner: "+corners[MiniMapConfig.CORNER.get()],0,()->MiniMapConfig.CORNER.set((MiniMapConfig.CORNER.get()+1)%4));
            button("Size: "+MiniMapConfig.SIZE.get()+" (click to cycle)",1,()->MiniMapConfig.SIZE.set(MiniMapConfig.SIZE.get()>=192?64:MiniMapConfig.SIZE.get()+16));
            button("Horizontal inset: "+MiniMapConfig.X.get()+" (+8; Shift: -8)",2,()->MiniMapConfig.X.set(Math.max(0,Math.min(1000,MiniMapConfig.X.get()+(hasShiftDown()?-8:8)))));
            button("Vertical inset: "+MiniMapConfig.Y.get()+" (+8; Shift: -8)",3,()->MiniMapConfig.Y.set(Math.max(0,Math.min(1000,MiniMapConfig.Y.get()+(hasShiftDown()?-8:8)))));
            button("Show map: "+MiniMapConfig.VISIBLE.get(),4,()->MiniMapConfig.VISIBLE.set(!MiniMapConfig.VISIBLE.get()));
            button("Show coordinates: "+MiniMapConfig.COORDINATES.get(),5,()->MiniMapConfig.COORDINATES.set(!MiniMapConfig.COORDINATES.get()));
            button("Reset defaults",6,()->{MiniMapConfig.CORNER.set(0);MiniMapConfig.SIZE.set(80);MiniMapConfig.X.set(8);MiniMapConfig.Y.set(8);MiniMapConfig.VISIBLE.set(true);MiniMapConfig.COORDINATES.set(true);});
            addRenderableWidget(Button.builder(Component.translatable("gui.back"),b->onClose()).bounds(width/2-45,height-23,90,20).build());
        }
        @Override public void render(GuiGraphics g,int mx,int my,float p){renderBackground(g);g.drawCenteredString(font,title,width/2,12,0xFFFFFF);super.render(g,mx,my,p);}
        @Override public void onClose(){minecraft.setScreen(parent);}
        @Override public boolean isPauseScreen(){return false;}
    }
}
