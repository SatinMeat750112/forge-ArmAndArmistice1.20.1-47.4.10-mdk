package net.satinmeat750112.armsandarmistice.port;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;

public final class PortScreen extends Screen {
    private PortNetwork.View view;
    private final Screen parent;
    private UUID selected;
    private boolean editingBounds;
    private int offset;
    private final List<EditBox> bounds=new ArrayList<>();
    private final List<EditBox> shifts=new ArrayList<>();
    private boolean syncingOffsets;
    private int left,top,panelWidth,panelHeight,rows;
    private long receivedAt;
    private String error="";
    public PortScreen(Screen parent,PortNetwork.View view){super(Component.literal(view.admin()?"Server Saved ships":"Ship Port"));this.parent=parent;this.view=view;receivedAt=System.currentTimeMillis();}
    public static void admin(Screen parent){var view=new PortNetwork.View(true,BlockPos.ZERO,false,0,new CompoundTag());Minecraft.getInstance().setScreen(new PortScreen(parent,view));PortNetwork.send("admin_refresh",BlockPos.ZERO,"",false,0,new CompoundTag());}
    public static void receive(PortNetwork.View view){var mc=Minecraft.getInstance();if(mc.screen instanceof PortScreen screen&&screen.view.admin()==view.admin()&&screen.view.pos().equals(view.pos())){screen.view=view;screen.receivedAt=System.currentTimeMillis();screen.error="";screen.rebuildWidgets();}else if(!view.admin())mc.setScreen(new PortScreen(null,view));}
    private List<CompoundTag> entries(){List<CompoundTag> result=new ArrayList<>();for(var value:view.data().getList("Entries",Tag.TAG_COMPOUND))result.add((CompoundTag)value);return result;}
    private Button button(String text,int x,int y,int w,Runnable action){return addRenderableWidget(Button.builder(Component.literal(text),b->action.run()).bounds(x,y,w,20).build());}
    private void request(String action){PortNetwork.send(action,view.pos(),selected==null?"":selected.toString(),view.stored(),view.page(),settings());}
    private CompoundTag settings(){var tag=new CompoundTag();if(bounds.size()!=7)return tag;try{int[] n=bounds.stream().mapToInt(b->Integer.parseInt(b.getValue())).toArray();tag.putLong("Min",new BlockPos(n[0],n[1],n[2]).asLong());tag.putLong("Max",new BlockPos(n[3],n[4],n[5]).asLong());tag.putInt("WaterY",n[6]);}catch(NumberFormatException e){error="Enter whole-number coordinates.";}return tag;}
    @Override protected void init(){
        panelWidth=Math.min(470,width-16);panelHeight=Math.min(390,height-16);left=(width-panelWidth)/2;top=(height-panelHeight)/2;bounds.clear();shifts.clear();
        int y=top+27;
        if(view.admin())button("Ship Manager",left+6,top+3,83,()->net.satinmeat750112.armsandarmistice.war.WarScreen.ships(this));
        if(!view.admin() && editingBounds) {
            var config=view.data().getCompound("Settings");BlockPos min=BlockPos.of(config.getLong("Min")),max=BlockPos.of(config.getLong("Max"));
            int[] values={min.getX(),min.getY(),min.getZ(),max.getX(),max.getY(),max.getZ(),config.getInt("WaterY")};
            int cell=(panelWidth-112)/3;
            for(int i=0;i<7;i++){int row=i/3,col=i%3;var edit=new EditBox(font,left+74+col*cell,y+row*25,cell-5,18,Component.literal(i<3?"Minimum coordinate":i<6?"Maximum coordinate":"Water surface Y"));edit.setTextColor(i==6?0x66DD88:new int[]{0xFF7777,0x66DD88,0x77AAFF}[i%3]);edit.setMaxLength(10);edit.setValue(Integer.toString(values[i]));bounds.add(addRenderableWidget(edit));}
            for(int axis=0;axis<3;axis++){
                final int a=axis;
                var edit=new EditBox(font,left+74+axis*cell,y+75,cell-5,18,Component.literal("Offset "+new String[]{"X","Y","Z"}[axis]));
                edit.setMaxLength(10);edit.setTextColor(new int[]{0xFF7777,0x66DD88,0x77AAFF}[axis]);
                edit.setValue(Integer.toString(values[axis]-portCoordinate(axis)));
                shifts.add(addRenderableWidget(edit));edit.setResponder(value->shiftAxis(a,value));
            }
            for(int axis=0;axis<3;axis++){final int a=axis;bounds.get(axis).setResponder(value->{
                if(syncingOffsets)return;
                try{syncingOffsets=true;shifts.get(a).setValue(Integer.toString(Math.subtractExact(Integer.parseInt(value),portCoordinate(a))));}
                catch(ArithmeticException|NumberFormatException ignored){}finally{syncingOffsets=false;}
            });}
            button("Set berth",left+74+cell,y+50,cell*2-5,()->{if(saveBounds()){editingBounds=false;rebuildWidgets();}});
            button("Back",left+10,top+panelHeight-30,65,()->{if(saveBounds()){editingBounds=false;rebuildWidgets();}});return;
        }
        if(!view.admin()) {
            int w=(panelWidth-40)/3;
            button(view.stored()?"Stored ships":"Saved designs",left+10,y,w,()->{selected=null;offset=0;PortNetwork.send("refresh",view.pos(),"",!view.stored(),0,new CompoundTag());});
            button("Store ship in berth",left+20+w,y,w,()->request("store"));
            button("Berth settings",left+30+w*2,y,w,()->{editingBounds=true;rebuildWidgets();});y+=25;
        }
        rows=Math.max(1,(top+panelHeight-100-y)/22);var list=entries();offset=Math.min(offset,Math.max(0,list.size()-rows));
        for(int i=0;i<rows&&offset+i<list.size();i++) {var entry=list.get(offset+i);UUID id=entry.getUUID("Id");String prefix=id.equals(selected)?"> ":"";String label=prefix+entry.getString("Name")+" | "+entry.getString("Class")+" | "+entry.getInt("Blocks")+" blocks";button(font.plainSubstrByWidth(label,panelWidth-30),left+10,y+i*22,panelWidth-20,()->{selected=id;rebuildWidgets();});}
        int footer=top+panelHeight-75;
        button("<",left+10,footer,25,()->{if(offset>0){offset=Math.max(0,offset-rows);rebuildWidgets();}else if(view.page()>0){offset=0;PortNetwork.send(view.admin()?"admin_refresh":"refresh",view.pos(),"",view.stored(),view.page()-1,new CompoundTag());}});
        button(">",left+40,footer,25,()->{if(offset+rows<list.size()){offset+=rows;rebuildWidgets();}else if(view.data().getBoolean("More")){offset=0;PortNetwork.send(view.admin()?"admin_refresh":"refresh",view.pos(),"",view.stored(),view.page()+1,new CompoundTag());}});
        button("Refresh",left+70,footer,55,()->request(view.admin()?"admin_refresh":"refresh"));
        var action=button(view.admin()?"Delete design":view.stored()?"Launch stored":"Build ship",left+130,footer,90,()->{if(view.admin())minecraft.setScreen(new ConfirmScreen(yes->{minecraft.setScreen(this);if(yes)request("admin_delete");},Component.literal("Delete saved design?"),Component.literal("Existing ships and stored cargo are unaffected.")));else request(view.stored()?"launch":"build");});action.active=selected!=null;
        button("Close",left+panelWidth-60,footer,50,this::onClose);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        renderBackground(g);g.fill(left,top,left+panelWidth,top+panelHeight,0xEE242A32);g.drawCenteredString(font,title,width/2,top+8,0xFFFFFF);
        if(!view.admin()&&editingBounds){g.drawString(font,"Min",left+8,top+32,0xCCCCCC);g.drawString(font,"Max",left+8,top+57,0xCCCCCC);
            int cell=(panelWidth-112)/3;for(int i=0;i<3;i++)g.drawString(font,new String[]{"X","Y","Z"}[i],left+74+i*cell,top+17,new int[]{0xFF7777,0x66DD88,0x77AAFF}[i]);g.drawString(font,"Water Y",left+8,top+82,0xCCCCCC);g.drawString(font,"Offset",left+8,top+107,0xCCCCCC);}
        var selectedEntry=entries().stream().filter(e->e.getUUID("Id").equals(selected)).findFirst().orElse(null);
        if(selectedEntry!=null&&!editingBounds){String info=String.format(Locale.ROOT,"Draft %.1f  |  Above water %.1f  |  Air/water blocks %d/%d",selectedEntry.getDouble("Draft"),selectedEntry.getDouble("Freeboard"),selectedEntry.getInt("Above"),selectedEntry.getInt("Below"));g.drawString(font,font.plainSubstrByWidth(info,panelWidth-20),left+10,top+panelHeight-91,0xBBBBBB);}
        String message=error.isEmpty()?view.data().getString("Message"):error;
        if(message.isEmpty())message=view.admin()?"Files: <world>/ship_saves/*.nbt — refresh after changing files.":"Resources: containers within 32 blocks. Cooldown: "+Math.max(0,(view.data().getLong("Cooldown")+19)/20-(System.currentTimeMillis()-receivedAt)/1000)+"s";
        g.drawWordWrap(font,Component.literal(message),left+10,top+panelHeight-(editingBounds?65:49),panelWidth-20,0xDDDDDD);super.render(g,mx,my,delta);
    }
    @Override public boolean mouseScrolled(double x,double y,double amount){if(editingBounds)return false;offset=Math.max(0,Math.min(Math.max(0,entries().size()-rows),offset-(int)Math.signum(amount)));rebuildWidgets();return true;}
    private int portCoordinate(int axis){return axis==0?view.pos().getX():axis==1?view.pos().getY():view.pos().getZ();}
    private void shiftAxis(int axis,String value){
        if(syncingOffsets)return;
        try{
            int next=Math.addExact(portCoordinate(axis),Integer.parseInt(value));
            int delta=Math.subtractExact(next,Integer.parseInt(bounds.get(axis).getValue()));
            int max=Math.addExact(Integer.parseInt(bounds.get(axis+3).getValue()),delta);
            int water=axis==1?Math.addExact(Integer.parseInt(bounds.get(6).getValue()),delta):0;
            syncingOffsets=true;
            bounds.get(axis).setValue(Integer.toString(next));bounds.get(axis+3).setValue(Integer.toString(max));
            if(axis==1)bounds.get(6).setValue(Integer.toString(water));
        }catch(ArithmeticException|NumberFormatException ignored){}finally{syncingOffsets=false;}
    }
    private boolean saveBounds(){
        if(view.admin()||!editingBounds||bounds.size()!=7)return true;
        error="";
        try{for(var shift:shifts)Integer.parseInt(shift.getValue());}catch(NumberFormatException e){error="Enter whole-number offsets.";return false;}
        var data=settings();if(!error.isEmpty())return false;
        var lo=BlockPos.of(data.getLong("Min"));var hi=BlockPos.of(data.getLong("Max"));int water=data.getInt("WaterY");
        if(lo.getX()>hi.getX()||lo.getY()>hi.getY()||lo.getZ()>hi.getZ()||water<lo.getY()||water>hi.getY()
            ||lo.getY()<minecraft.level.getMinBuildHeight()||hi.getY()>=minecraft.level.getMaxBuildHeight()){
            error="Check minimum/maximum bounds and water height.";return false;
        }
        var old=view.data().getCompound("Settings");
        if(old.getLong("Min")!=data.getLong("Min")||old.getLong("Max")!=data.getLong("Max")||old.getInt("WaterY")!=water){
            PortNetwork.send("autosave",view.pos(),"",view.stored(),view.page(),data);
            old.putLong("Min",data.getLong("Min"));old.putLong("Max",data.getLong("Max"));old.putInt("WaterY",water);
        }
        return true;
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(editingBounds&&getFocused() instanceof EditBox edit&&!edit.isMouseOver(x,y))saveBounds();
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        if(key==258&&editingBounds)saveBounds();
        return super.keyPressed(key,scan,modifiers);
    }
    @Override public void removed(){saveBounds();super.removed();}
    @Override public void onClose(){if(saveBounds())minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
