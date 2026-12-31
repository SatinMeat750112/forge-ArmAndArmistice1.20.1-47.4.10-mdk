package net.satinmeat750112.armsandarmistice.admin;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

/** Clickable online/offline player roster; filtering is optional. */
public final class FactionPlayerSelectScreen extends Screen {
    private final Screen parent;private final String faction,operation;private final Consumer<CompoundTag> select;
    private CompoundTag data=new CompoundTag();private String query="",token="";private int page,sequence;private boolean requested;
    public FactionPlayerSelectScreen(Screen parent,String title,String faction,String operation,Consumer<CompoundTag> select){super(Component.literal(title));this.parent=parent;this.faction=faction;this.operation=operation;this.select=select;}
    private void request(){token=Integer.toUnsignedString(System.identityHashCode(this),36)+Integer.toString(++sequence,36);PublicFactionNetwork.send("players",faction,operation,query,token,page);}
    public static void receive(CompoundTag reply){if(Minecraft.getInstance().screen instanceof FactionPlayerSelectScreen screen&&screen.token.equals(reply.getString("Token"))){screen.data=reply;screen.page=reply.getInt("Page");screen.rebuildWidgets();}}
    private void button(String text,int x,int y,int w,Runnable action){addRenderableWidget(Button.builder(Component.literal(text),b->action.run()).bounds(x,y,w,20).build());}
    @Override protected void init(){
        int x=width/2-160;var search=new EditBox(font,x,30,235,20,Component.literal("Optional player filter"));search.setMaxLength(64);search.setValue(query);search.setHint(Component.literal("Filter players (optional)"));search.setResponder(v->query=v);addRenderableWidget(search);
        button("Filter",x+240,30,80,()->{page=0;request();});var rows=data.getList("Rows",10);
        for(int i=0;i<rows.size();i++){var row=rows.getCompound(i).copy();String label=row.getString("Name")+" | "+row.getString("FactionName")+(row.getBoolean("Online")?" | Online":" | Offline");
            var b=addRenderableWidget(Button.builder(Component.literal(font.plainSubstrByWidth(label,306)),ignored->{minecraft.setScreen(parent);select.accept(row);}).bounds(x,57+i*22,320,20).build());b.setTooltip(Tooltip.create(Component.literal(label)));
        }
        button("<",x,height-26,35,()->{page=Math.max(0,page-1);request();});button(">",x+40,height-26,35,()->{page=Math.min(Math.max(0,data.getInt("Pages")-1),page+1);request();});button("Cancel",x+225,height-26,95,this::onClose);
        if(!requested){requested=true;request();}
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g);g.drawCenteredString(font,title,width/2,10,0xFFFFFF);String message=data.getString("Message");if(message.isEmpty())message=data.getList("Rows",10).isEmpty()?"No eligible players found.":"Select a player | Page "+(page+1)+"/"+Math.max(1,data.getInt("Pages"));g.drawCenteredString(font,font.plainSubstrByWidth(message,width-12),width/2,height-40,0xFFFF88);super.render(g,mx,my,partial);}
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
