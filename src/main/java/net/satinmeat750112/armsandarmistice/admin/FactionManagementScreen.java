package net.satinmeat750112.armsandarmistice.admin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.Component;
public final class FactionManagementScreen extends Screen {
    private final Screen parent;private String selected="",section="members",input="",rename="";private int page,ticks;private boolean requested;
    public FactionManagementScreen(Screen parent){super(Component.literal("Faction Management"));this.parent=parent;FactionNetwork.state=new net.minecraft.nbt.CompoundTag();}
    public static void refreshOpen(){if(Minecraft.getInstance().screen instanceof FactionManagementScreen screen){screen.selected=FactionNetwork.state.getString("Selected");screen.page=FactionNetwork.state.getInt("Page");screen.rebuildWidgets();}}
    private void send(String action,String value){FactionNetwork.send(action,selected,value,section,page);}
    private void confirm(String action,String value,String description){minecraft.setScreen(new ConfirmScreen(yes->{minecraft.setScreen(this);if(yes)send(action,value);},Component.literal(description),Component.literal(action.equals("delete")?"Membership, alliances, whitelist, cities, claims and leader entry will be removed; borders remain unclaimed.":"Apply this change to the selected faction?")));}
    private void button(String text,int x,int y,int w,Runnable action){addRenderableWidget(Button.builder(Component.literal(text),b->action.run()).bounds(x,y,w,20).build());}
    @Override protected void init(){
        int left=width/2-160;var state=FactionNetwork.state;boolean home=selected.isEmpty();
        if(!home){
            var name=new EditBox(font,left,28,220,20,Component.literal("Faction name"));name.setMaxLength(48);name.setValue(rename.isEmpty()?state.getString("Name"):rename);name.setResponder(s->rename=s);addRenderableWidget(name);
            button("Rename",left+225,28,95,()->send("rename",name.getValue()));
            String[] labels={"Members","Alliances","Whitelist","Cities","Territory"};String[] ids={"members","alliances","whitelist","cities","territories"};
            for(int i=0;i<5;i++){String id=ids[i];button((section.equals(id)?"> ":"")+labels[i],left+i*64,52,62,()->{if(id.equals("territories")){minecraft.setScreen(new TerritoryScreen(this,selected));return;}section=id;input="";page=0;send("refresh","");});}
        }
        var rows=state.getList("Rows",10);int top=home?50:77;
        for(int i=0;i<rows.size();i++){var row=rows.getCompound(i);String id=row.getString("Id"),text=row.getString("Text");
            if(home)button(font.plainSubstrByWidth(text,300),left,top+i*21,320,()->{selected=id;rename="";input="";page=0;send("refresh","");});
            else{var label=addRenderableWidget(Button.builder(Component.literal(font.plainSubstrByWidth(text,240)),b->{}).bounds(left,top+i*21,250,20).build());label.setTooltip(Tooltip.create(Component.literal(text)));button("Remove",left+255,top+i*21,65,()->confirm(section.equals("members")?"member_remove":section.equals("alliances")?"alliance_remove":section.equals("whitelist")?"whitelist_remove":"city_remove",id,"Remove "+text+"?"));}
        }
        if(!home&&(section.equals("members")||section.equals("whitelist"))){String operation=section.equals("members")?"member_add":"whitelist_add";button(section.equals("members")?"Select player to add":"Select outsider to allow",left,height-78,320,()->minecraft.setScreen(new FactionPlayerSelectScreen(this,"Select player",selected,operation,row->send(operation,row.getString("Id")))));}
        else {
        int addY=home?28:height-78;var add=new EditBox(font,left,addY,245,20,Component.literal("New entry"));add.setMaxLength(64);add.setValue(input);add.setHint(Component.literal(home?"New faction name":section.equals("cities")?"City name (uses your current location)":section.equals("alliances")?"Faction name or ID":"Player name or UUID"));add.setResponder(s->input=s);addRenderableWidget(add);
        button(home?"Create":"Add",left+250,addY,70,()->{send(home?"create":section.equals("members")?"member_add":section.equals("alliances")?"alliance_add":section.equals("whitelist")?"whitelist_add":"city_add",input);input="";});
        }
        button("<",left,height-26,30,()->{page=Math.max(0,page-1);send("refresh","");});button(">",left+35,height-26,30,()->{page=Math.min(Math.max(0,state.getInt("Pages")-1),page+1);send("refresh","");});
        button("Back",left+225,height-26,95,()->onClose());if(home)button("Admin border tools",left+85,height-26,135,()->send("border_tools",""));if(!home)button("Delete faction",left+90,height-26,125,()->confirm("delete","","Delete "+state.getString("Name")+"?"));
        if(!requested){requested=true;send("refresh","");}
    }
    @Override public void tick(){if(++ticks%100==0 && !(getFocused() instanceof EditBox))send("refresh","");}
    @Override public void render(GuiGraphics g,int mx,int my,float p){renderBackground(g);var s=FactionNetwork.state;g.drawCenteredString(font,title,width/2,10,0xFFFFFF);
        String footer=selected.isEmpty()?"Admin only":"Leader: "+s.getString("Leader")+" | Members: "+s.getInt("Members");g.drawCenteredString(font,footer+" | Page "+(page+1)+"/"+Math.max(1,s.getInt("Pages")),width/2,height-52,0xAAAAAA);
        g.drawCenteredString(font,font.plainSubstrByWidth(s.getString("Message"),width-16),width/2,height-39,0xFFFF88);super.render(g,mx,my,p);}
    @Override public void onClose(){if(!selected.isEmpty()){selected="";input="";rename="";page=0;send("refresh","");}else minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
