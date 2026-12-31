package net.satinmeat750112.armsandarmistice.war;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.satinmeat750112.armsandarmistice.admin.*;
import net.satinmeat750112.armsandarmistice.claims.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public final class WarScreen extends Screen {
    private final Screen parent;
    private CompoundTag view=new CompoundTag();
    private int offset,ticks;
    private String edit="",previous="",draft="";
    private boolean busy;

    private WarScreen(Screen parent){super(Component.literal("War Manager"));this.parent=parent;}
    public static void open(Screen parent,boolean admin){
        var screen=new WarScreen(parent);Minecraft.getInstance().setScreen(screen);
        screen.send(admin?"admin":"public","");
    }
    public static void ships(Screen parent){
        var screen=new WarScreen(parent);Minecraft.getInstance().setScreen(screen);screen.send("ships","");
    }
    static void receive(CompoundTag data){
        if(data!=null&&Minecraft.getInstance().screen instanceof WarScreen w){
            w.busy=false;
            if(!w.view.getString("Page").equals(data.getString("Page")))w.offset=0;
            w.view=data;w.rebuildWidgets();
        }
    }
    private void send(String action,String value){
        if(busy)return;
        busy=true;ticks=0;WarNetwork.click(action,value,view.getInt("Serial"));
    }
    private int rows(){return Math.max(1,(height-120)/23);}
    private void button(String text,int x,int y,int w,Runnable run){
        var b=addRenderableWidget(Button.builder(Component.literal(font.plainSubstrByWidth(text,w-8)),k->run.run()).bounds(x,y,w,20).build());
        if(font.width(text)>w-8)b.setTooltip(Tooltip.create(Component.literal(text)));
    }
    @Override protected void init(){
        int w=Math.min(460,width-16),x=(width-w)/2;
        if(!edit.isEmpty()){
            var input=addRenderableWidget(new EditBox(font,x+6,82,w-12,20,Component.literal(previous)));
            input.setMaxLength(128);input.setValue(draft);input.setResponder(s->draft=s);setInitialFocus(input);
            button("Apply",x+6,110,w/2-10,()->{String id=edit;edit="";send(id,draft);});
            button("Cancel",width/2+4,110,w/2-10,this::onClose);
            return;
        }
        String[] names={"War","Capture","Tickets","Alliances","Ships"};
        if(view.getBoolean("Admin")){
            int step=w/names.length;
            for(int i=0;i<names.length;i++){
                int n=i;
                button((i==view.getInt("Tab")?"> ":"")+names[i],x+step*i,24,step-2,()->send("tab"+n,""));
            }
        }
        var list=view.getList("Rows",10);
        offset=Math.min(offset,Math.max(0,list.size()-rows()));
        for(int i=0;i<rows()&&i+offset<list.size();i++){
            var row=list.getCompound(offset+i);String id=row.getString("Key"),label=row.getString("Label");
            button(label,x+7,65+23*i,w-14,()->{
                if(row.getBoolean("Input")){
                    edit=id;previous=label;draft=row.getString("Value");rebuildWidgets();
                }else send(id,"");
            });
        }
        button("Back",x+5,height-29,60,this::onClose);
        button("<",width/2-51,height-29,24,()->{offset=Math.max(0,offset-rows());rebuildWidgets();});
        button(">",width/2+27,height-29,24,()->{offset=Math.min(Math.max(0,list.size()-rows()),offset+rows());rebuildWidgets();});
        button("Refresh",x+w-73,height-29,68,()->send("refresh",""));
    }
    @Override public void tick(){if(++ticks>=80&&!busy&&edit.isEmpty())send("refresh","");}
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(!edit.isEmpty()&&(key==257||key==335)){
            String id=edit;edit="";send(id,draft);return true;
        }
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean mouseScrolled(double x,double y,double delta){
        if(!edit.isEmpty())return false;
        offset=Math.max(0,offset-(int)Math.signum(delta));rebuildWidgets();return true;
    }
    @Override public void onClose(){
        if(!edit.isEmpty()){edit="";rebuildWidgets();}
        else if(view.getBoolean("Back"))send("back","");
        else minecraft.setScreen(parent);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);
        int w=Math.min(460,width-16),x=(width-w)/2;
        g.fill(x,3,x+w,height-4,0xF3222932);
        g.drawCenteredString(font,view.getString("Title"),width/2,10,0xFFFFFF);
        String info=edit.isEmpty()?view.getString("Info"):previous;
        g.drawCenteredString(font,font.plainSubstrByWidth(info,w-10),width/2,50,0xFFE598);
        if(edit.isEmpty()){
            int count=view.getList("Rows",10).size();
            g.drawCenteredString(font,count==0?"0":(offset+1)+"/"+count,width/2,height-23,0xFFFFFF);
            g.drawCenteredString(font,font.plainSubstrByWidth(view.getString("Message"),w-10),width/2,height-42,0x98DEFB);
        }
        super.render(g,mx,my,partial);
    }
}
