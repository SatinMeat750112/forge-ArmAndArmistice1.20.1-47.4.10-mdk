package net.satinmeat750112.armsandarmistice.minimap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.item.MapItem;
import com.mojang.math.Axis;

/** Client surface sampling: no chunk loads or world generation on the client. */
public final class TerrainMap {
    static int zoom=2,drawZoom=2,centerX,centerZ;
    private static Object level;
    private static DynamicTexture texture;
    private static ResourceLocation location;
    private static int chunkCursor,ticks,lastMapId=-1,scanRadius=-1;
    private static java.util.List<Integer> chunkOrder=java.util.List.of();
    private static boolean dirty=true;
    private static byte[] imported=new byte[16384];
    private static boolean panned;
    private static double viewX,viewZ;
    static void invalidate(){dirty=true;}
    static void follow(){panned=false;dirty=true;}
    static void pan(double dx,double dz){
        if(!panned){viewX=centerX;viewZ=centerZ;panned=true;}
        viewX=Math.max(-29999984,Math.min(29999984,viewX+dx));viewZ=Math.max(-29999984,Math.min(29999984,viewZ+dz));dirty=true;
    }
    public static void tick(){
        var mc=Minecraft.getInstance();
        if(mc.level!=level){TerrainHistory.open();level=mc.level;chunkCursor=0;ticks=0;lastMapId=-1;imported=new byte[16384];follow();
            if(location!=null)mc.getTextureManager().release(location);texture=null;location=null;Waypoints.load();}
        if(mc.level==null || mc.player==null)return;
        // Survey around the player independently of the viewport, including while panning away.
        int radius=Math.min(32,mc.options.renderDistance().get()),diameter=radius*2+1,total=diameter*diameter;
        if(scanRadius!=radius){scanRadius=radius;chunkCursor=0;chunkOrder=java.util.stream.IntStream.range(0,total).boxed()
            .sorted(java.util.Comparator.comparingDouble(i->Math.hypot(i%diameter-radius,i/diameter-radius))).toList();}
        var pos=new BlockPos.MutableBlockPos();
        for(int n=0;n<2;n++){
            int index=n==0 && ticks%20==0?radius*diameter+radius:chunkOrder.get(Math.floorMod(chunkCursor++,total)),cx=(mc.player.getBlockX()>>4)+index%diameter-radius,cz=(mc.player.getBlockZ()>>4)+index/diameter-radius;
            var chunk=mc.level.getChunkSource().getChunk(cx,cz,net.minecraft.world.level.chunk.ChunkStatus.FULL,false);
            if(chunk==null || chunk instanceof net.minecraft.world.level.chunk.EmptyLevelChunk)continue;
            for(int z=0;z<16;z+=2)for(int x=0;x<16;x+=2){
                int red=0,green=0,blue=0,count=0;
                // Average the entire 2x2 footprint, rather than picking one snow/grass column.
                for(int dz=0;dz<2;dz++)for(int dx=0;dx<2;dx++){
                    int lx=x+dx,lz=z+dz,wx=cx*16+lx,wz=cz*16+lz,h=chunk.getHeight(Heightmap.Types.WORLD_SURFACE,lx,lz);
                    pos.set(wx,h,wz);var state=chunk.getBlockState(pos);
                    while(h>mc.level.getMinBuildHeight() && state.getMapColor(mc.level,pos)==MapColor.NONE){pos.setY(--h);state=chunk.getBlockState(pos);}
                    int color=state.getMapColor(mc.level,pos).calculateRGBColor(MapColor.Brightness.NORMAL);
                    if(color!=0){red+=color&255;green+=(color>>>8)&255;blue+=(color>>>16)&255;count++;}
                }
                if(count>0)TerrainHistory.put(cx*16+x,cz*16+z,0xFF000000|(blue/count)<<16|(green/count)<<8|red/count,true);
            }
        }
        // Preserve distant scale-3 exploration and operator reveal when crossing map tile boundaries.
        if(++ticks%20==0 && mc.level.dimension().location().equals(MiniMapServer.clientDimension)){
            var data=mc.level.getMapData(MapItem.makeKey(MiniMapServer.clientMapId));
            if(lastMapId!=MiniMapServer.clientMapId){lastMapId=MiniMapServer.clientMapId;imported=new byte[16384];}
            if(data!=null)for(int i=0;i<16384;i++){
                byte value=data.colors[i];if(value==0||value==imported[i])continue;
                int wx=MiniMapServer.clientCenterX+(i%128-64)*8,wz=MiniMapServer.clientCenterZ+(i/128-64)*8;
                // Region reads are asynchronous: retry until available instead of losing the incoming pixel.
                int color=MapColor.getColorFromPackedId(value);
                for(int dz=0;dz<8;dz+=2)for(int dx=0;dx<8;dx+=2)TerrainHistory.put(wx+dx,wz+dz,color,false);
                if(TerrainHistory.get(wx,wz)!=0)imported[i]=value;
            }
        }
        if(ticks%200==0)TerrainHistory.flush();
    }
    private static void updateTexture(){
        var mc=Minecraft.getInstance();if(mc.player==null)return;
        int targetX=panned?(int)Math.floor(viewX):mc.player.getBlockX(),targetZ=panned?(int)Math.floor(viewZ):mc.player.getBlockZ();
        if(texture==null){texture=new DynamicTexture(128,128,true);location=mc.getTextureManager().register("aa_terrain_map",texture);dirty=true;}
        if(!dirty && centerX==targetX && centerZ==targetZ && drawZoom==zoom)return;
        centerX=targetX;centerZ=targetZ;drawZoom=zoom;dirty=false;
        for(int z=0;z<128;z++)for(int x=0;x<128;x++){
            int wx=centerX+(x-64)*drawZoom,wz=centerZ+(z-64)*drawZoom;
            int red=0,green=0,blue=0,count=0;
            for(int dz=0;dz<drawZoom;dz+=2)for(int dx=0;dx<drawZoom;dx+=2){
                int sample=TerrainHistory.get(wx+dx,wz+dz);if(sample==0)continue;
                red+=sample&255;green+=(sample>>>8)&255;blue+=(sample>>>16)&255;count++;
            }
            int color=count==0?0:0xFF000000|(blue/count)<<16|(green/count)<<8|red/count;
            texture.getPixels().setPixelRGBA(x,z,color==0?0xFF282828:color);
        }
        texture.upload();
    }
    private record BorderPixels(long[] positions,int color){}
    private static DynamicTexture borderTexture;private static ResourceLocation borderLocation;private static Object paintedBorders;private static int paintedX,paintedZ,paintedZoom;
    private static Object borderSnapshot;private static java.util.List<BorderPixels> borderPixels=java.util.List.of();
    private static void renderClaims(GuiGraphics g,int x,int y,int size){var mc=Minecraft.getInstance();var snapshot=net.satinmeat750112.armsandarmistice.claims.ClaimNetwork.client;if(mc.level==null||!net.satinmeat750112.armsandarmistice.claims.BorderBlocks.held(mc.player)||!mc.level.dimension().location().toString().equals(snapshot.getString("Dimension")))return;
        if(borderSnapshot!=snapshot){borderSnapshot=snapshot;var cached=new java.util.ArrayList<BorderPixels>();for(var entry:snapshot.getList("Claims",10)){var t=(net.minecraft.nbt.CompoundTag)entry;if(t.getBoolean("Editing"))continue;int color=!t.getBoolean("Enabled")?0xFFFF5555:switch(t.getString("Kind")){case "COUNTRY"->0xFF55FFAA;case "PROVINCE"->0xFF55AAFF;case "CITY"->0xFFAA88FF;default->0xFFFFDD55;};cached.add(new BorderPixels(t.getLongArray("Markers"),color));}for(var entry:snapshot.getList("Layouts",10))cached.add(new BorderPixels(((net.minecraft.nbt.CompoundTag)entry).getLongArray("Markers"),0xFFFFFFFF));borderPixels=java.util.List.copyOf(cached);}
        if(borderTexture==null){borderTexture=new DynamicTexture(128,128,true);borderLocation=mc.getTextureManager().register("aa_cached_borders",borderTexture);}
        if(paintedBorders!=snapshot||paintedX!=centerX||paintedZ!=centerZ||paintedZoom!=drawZoom){paintedBorders=snapshot;paintedX=centerX;paintedZ=centerZ;paintedZoom=drawZoom;var pixels=borderTexture.getPixels();for(int iz=0;iz<128;iz++)for(int ix=0;ix<128;ix++)pixels.setPixelRGBA(ix,iz,0);for(var border:borderPixels){int argb=border.color,abgr=(argb&0xFF00FF00)|((argb>>>16)&255)|((argb&255)<<16);for(long v:border.positions){int px=64+Math.floorDiv(BlockPos.getX(v)-centerX,drawZoom),pz=64+Math.floorDiv(BlockPos.getZ(v)-centerZ,drawZoom);if(px>=0&&px<128&&pz>=0&&pz<128)pixels.setPixelRGBA(px,pz,abgr);}}borderTexture.upload();}
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();g.blit(borderLocation,x,y,size,size,0,0,128,128,128,128);com.mojang.blaze3d.systems.RenderSystem.disableBlend();
    }
    private static final ResourceLocation CAPITAL_ICON=new ResourceLocation("arms_and_armistice","textures/gui/minimap/capital.png"),CITY_ICON=new ResourceLocation("arms_and_armistice","textures/gui/minimap/city.png"),TOWN_ICON=new ResourceLocation("arms_and_armistice","textures/gui/minimap/town.png");
    private static void mapLabel(GuiGraphics g,String text,int cx,int cy,int x,int y,int size,boolean faction){var font=Minecraft.getInstance().font;float scale=size>140?.8F:.65F;int maxWidth=(int)(Math.min(size-8,faction?150:115)/scale);var lines=font.split(net.minecraft.network.chat.Component.literal(text),maxWidth);int w=0;for(var line:lines)w=Math.max(w,font.width(line));float h=lines.size()*font.lineHeight*scale;float left=Math.max(x+3,Math.min(x+size-w*scale-3,cx-w*scale/2));float top=Math.max(y+2,Math.min(y+size-h-2,faction?cy-h/2:cy+7));g.pose().pushPose();g.pose().translate(left,top,5);g.pose().scale(scale,scale,1);g.fill(-2,-1,w+2,lines.size()*font.lineHeight,0xA0000000);int lineY=0;for(var line:lines){g.drawString(font,line,(w-font.width(line))/2,lineY,faction?0xFFE7A0:0xFFFFFF);lineY+=font.lineHeight;}g.pose().popPose();}
    static void render(GuiGraphics g,int x,int y,int size){
        updateTexture();var mc=Minecraft.getInstance();g.fill(x,y,x+size,y+size,0xFF282828);
        if(location==null || mc.player==null)return;
        g.blit(location,x,y,size,size,0,0,128,128,128,128);
        g.enableScissor(x,y,x+size,y+size);
        net.satinmeat750112.armsandarmistice.naval.NavalClient.map(g,x,y,size,centerX,centerZ,drawZoom);
        renderClaims(g,x,y,size);net.satinmeat750112.armsandarmistice.claims.ClaimInspectionClient.map(g,x,y,size,centerX,centerZ,drawZoom);
        for(var marker:Waypoints.current()){
            int px=x+(int)((64+(marker.x-centerX)/(double)drawZoom)*size/128),pz=y+(int)((64+(marker.z-centerZ)/(double)drawZoom)*size/128);
            if(px>=x && px<x+size && pz>=y && pz<y+size){g.drawCenteredString(mc.font,"+",px,pz-4,0xFFFF55);if(size>140)g.drawCenteredString(mc.font,marker.name,px,pz+5,0xFFFF55);}
        }
        if(mc.level!=null && mc.level.dimension().location().equals(FactionMapNetwork.dimension)){
            // Faction names occupy territory centers; city labels no longer repeat the faction name.
            for(var label:FactionMapNetwork.cities)if(label.kind().equals("TERRITORY")){int cx=x+(int)((64+(label.x()-centerX)/(double)drawZoom)*size/128),cz=y+(int)((64+(label.z()-centerZ)/(double)drawZoom)*size/128);if(cx>=x&&cx<x+size&&cz>=y&&cz<y+size)mapLabel(g,label.name(),cx,cz,x,y,size,true);}
            for(var city:FactionMapNetwork.cities){if(city.kind().equals("TERRITORY"))continue;int cx=x+(int)((64+(city.x()-centerX)/(double)drawZoom)*size/128),cz=y+(int)((64+(city.z()-centerZ)/(double)drawZoom)*size/128);if(cx<x||cx>=x+size||cz<y||cz>=y+size)continue;var icon=city.kind().equals("CAPITAL")?CAPITAL_ICON:city.kind().equals("TOWN")?TOWN_ICON:CITY_ICON;g.blit(icon,cx-5,cz-5,10,10,0,0,32,32,32,32);mapLabel(g,city.name(),cx,cz,x,y,size,false);}
        }
        double px=x+(64+(mc.player.getX()-centerX)/drawZoom)*size/128,pz=y+(64+(mc.player.getZ()-centerZ)/drawZoom)*size/128;
        // Keep the face upright, with a separate pointer following the player's yaw.
        g.pose().pushPose();g.pose().translate(px,pz,10);
        g.pose().pushPose();g.pose().mulPose(Axis.ZP.rotationDegrees(mc.player.getYRot()+180));
        for(int row=0;row<4;row++)g.fill(-row,-12+row,row+1,-11+row,0xFFFFDD55);
        g.pose().popPose();
        g.fill(-6,-6,6,6,0xFF202020);
        net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g,mc.player.getSkinTextureLocation(),-5,-5,10,
            mc.player.isModelPartShown(net.minecraft.world.entity.player.PlayerModelPart.HAT),false);
        g.pose().popPose();g.disableScissor();
    }
}
