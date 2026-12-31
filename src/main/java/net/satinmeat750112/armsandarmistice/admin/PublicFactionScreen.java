package net.satinmeat750112.armsandarmistice.admin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.Component;
/** Public browser, with management controls gated by the server snapshot. */
public final class PublicFactionScreen extends Screen {
    private String selected="",view="trades";private int page,ticks;private final String[] actions={"invite","leader","coleader","enforcer","rename","whitelist_add","trade_add","clear_coleader","clear_enforcer"};private int action;
    public PublicFactionScreen(){super(Component.literal("Faction Menu"));}
    public static void receive(boolean open){var mc=Minecraft.getInstance();if(open)mc.setScreen(new PublicFactionScreen());else if(mc.screen instanceof Create create){if(!PublicFactionNetwork.state.getString("Selected").isEmpty()){var screen=new PublicFactionScreen();screen.selected=PublicFactionNetwork.state.getString("Selected");mc.setScreen(screen);}else create.message=PublicFactionNetwork.state.getString("Message");}else if(mc.screen instanceof TerritoryScreen screen){screen.refresh();}else if(mc.screen instanceof PublicFactionScreen screen){screen.selected=PublicFactionNetwork.state.getString("Selected");screen.page=PublicFactionNetwork.state.getInt("Page");screen.view=PublicFactionNetwork.state.getString("View");screen.rebuildWidgets();}}
    public void restoreView(){send("refresh","","");}
    private void send(String action,String value,String extra){PublicFactionNetwork.send(action,selected,value,extra,view,page);}
    private void button(String text,int x,int y,int w,Runnable click){addRenderableWidget(Button.builder(Component.literal(text),b->click.run()).bounds(x,y,w,20).build());}
    @Override protected void init(){
        var state=PublicFactionNetwork.state;int left=width/2-160;boolean home=selected.isEmpty(),manage=state.getBoolean("Manage");
        if(home){if(state.getBoolean("CanCreate"))button("Create faction",left,29,320,()->minecraft.setScreen(new Create(this)));}
        else{if(state.getBoolean("Visitor")){button("Shop Display",left,51,155,()->{view="trades";page=0;send("refresh","","");});button("Request to join",left+165,51,155,()->send("join","",""));}else if(state.getBoolean("CanLeave"))button("Leave faction",left,51,155,()->minecraft.setScreen(new ConfirmScreen(yes->{minecraft.setScreen(this);if(yes)send("leave","","");},Component.literal("Leave this faction?"),Component.literal("You will lose membership access. Leaders must transfer leadership first."))));if(!state.getBoolean("Visitor"))button("Faction list",left+165,51,155,()->{selected="";page=0;send("refresh","","");});
            String[] names={"Trades","Members","Cities","Whitelist","Territory"},ids={"trades","members","cities","whitelist","territories"};for(int i=0;i<5;i++){String id=ids[i];if(state.getBoolean("Visitor")||i==3&&!manage)continue;button((view.equals(id)?"> ":"")+names[i],left+i*64,75,62,()->{if(id.equals("territories")){minecraft.setScreen(new TerritoryScreen(this,selected));return;}view=id;page=0;send("refresh","","");});}}
        var rows=state.getList("Rows",10);int top=home?56:100;
        for(int i=0;i<rows.size();i++){var row=rows.getCompound(i);String id=row.getString("Id"),text=row.getString("Text");
            if(home)button(font.plainSubstrByWidth(text,306),left,top+i*21,320,()->{selected=id;view="trades";page=0;send("refresh","","");});
            else{boolean editRow=view.equals("members")?state.getBoolean("CanKick"):manage;int w=editRow?245:320;var label=addRenderableWidget(Button.builder(Component.literal(font.plainSubstrByWidth(text,w-10)),b->{}).bounds(left,top+i*21,w,20).build());label.setTooltip(Tooltip.create(Component.literal(text)));
                if(editRow)button(view.equals("cities")?"Rename":view.equals("members")?"Kick":"Remove",left+250,top+i*21,70,()->{if(view.equals("cities"))minecraft.setScreen(new TextPrompt(this,"Rename city",text,newName->send("city_rename",id,newName)));else minecraft.setScreen(new ConfirmScreen(yes->{minecraft.setScreen(this);if(yes)send(view.equals("members")?"kick":view.equals("whitelist")?"whitelist_remove":"trade_remove",id,"");},Component.literal("Remove "+text+"?"),Component.literal("This changes the selected faction.")));});}
        }
        if(!home&&manage){button(label(actions[action]),left,height-67,155,()->{action=(action+1)%actions.length;rebuildWidgets();});button("Set / apply",left+165,height-67,155,()->{String operation=actions[action];if(operation.startsWith("clear_"))send(operation,"","");else if(java.util.Set.of("invite","leader","coleader","enforcer","whitelist_add").contains(operation))minecraft.setScreen(new FactionPlayerSelectScreen(this,label(operation),selected,operation,row->send(operation,row.getString("Id"),"")));else minecraft.setScreen(new TextPrompt(this,label(operation),"",value->send(operation,value,"")));});}
        button("Alliances",left+80,height-25,90,()->net.satinmeat750112.armsandarmistice.war.WarScreen.open(this,false));
        button("<",left,height-25,35,()->{page=Math.max(0,page-1);send("refresh","","");});button(">",left+40,height-25,35,()->{page=Math.min(Math.max(0,state.getInt("Pages")-1),page+1);send("refresh","","");});button(!home&&state.getBoolean("Visitor")?"Back":"Done",left+225,height-25,95,()->{if(!home&&state.getBoolean("Visitor")){selected="";page=0;send("refresh","","");}else onClose();});
    }
    private static String label(String action){return switch(action){case "invite"->"Invite player";case "leader"->"Transfer leadership";case "coleader"->"Assign co-leader";case "enforcer"->"Assign enforcer";case "rename"->"Edit faction name";case "whitelist_add"->"Allow outsider";case "trade_add"->"Add trade display";case "clear_coleader"->"Clear co-leader";default->"Clear enforcer";};}
    @Override public void tick(){if(++ticks%100==0)send("refresh","","");}
    @Override public void render(GuiGraphics g,int x,int y,float partial){renderBackground(g);var s=PublicFactionNetwork.state;g.drawCenteredString(font,selected.isEmpty()?"Faction Menu":s.getString("Name")+(s.getBoolean("Visitor")?"":" | "+s.getInt("Count")+" players"),width/2,9,0xFFFFFF);
        if(!selected.isEmpty()&&!s.getBoolean("Visitor")){g.drawCenteredString(font,"Leader: "+s.getString("Leader"),width/2,23,0xFFFFFF);g.drawCenteredString(font,"Co-leader: "+s.getString("Coleader")+" | Enforcer: "+s.getString("Enforcer"),width/2,35,0xAAAAAA);}
        String message=s.getString("Message");if(message.isEmpty()&&view.equals("whitelist"))message="Members have automatic access; whitelist permits outsiders.";g.drawCenteredString(font,font.plainSubstrByWidth(message,width-16),width/2,height-40,0xFFFF88);super.render(g,x,y,partial);}
    @Override public boolean isPauseScreen(){return false;}
    private static final class TextPrompt extends Screen {
        private final Screen parent;private final String initial;private final java.util.function.Consumer<String> apply;private EditBox input;
        TextPrompt(Screen parent,String title,String initial,java.util.function.Consumer<String> apply){super(Component.literal(title));this.parent=parent;this.initial=initial;this.apply=apply;}
        @Override protected void init(){input=new EditBox(font,width/2-150,70,300,20,title);input.setMaxLength(160);input.setValue(initial);addRenderableWidget(input);setInitialFocus(input);addRenderableWidget(Button.builder(Component.literal("Apply"),b->{String value=input.getValue();minecraft.setScreen(parent);apply.accept(value);}).bounds(width/2-105,105,100,20).build());addRenderableWidget(Button.builder(Component.literal("Cancel"),b->onClose()).bounds(width/2+5,105,100,20).build());}
        @Override public void render(GuiGraphics g,int x,int y,float p){renderBackground(g);g.drawCenteredString(font,title,width/2,30,0xFFFFFF);super.render(g,x,y,p);}
        @Override public void onClose(){minecraft.setScreen(parent);}
        @Override public boolean isPauseScreen(){return false;}
    }
    private static final class Create extends Screen {
        private final Screen parent;private String factionName="",coId="",coName="None",enId="",enName="None",message="";
        Create(Screen parent){super(Component.literal("Create Faction"));this.parent=parent;}
        private void roleButton(boolean co,int y) {
            String label=co?"Co-leader: "+coName:"Enforcer: "+enName;
            addRenderableWidget(Button.builder(Component.literal(font.plainSubstrByWidth(label,235)),b->minecraft.setScreen(new FactionPlayerSelectScreen(this,co?"Select co-leader":"Select enforcer","","create_role",row->{if(co){coId=row.getString("Id");coName=row.getString("Name");}else{enId=row.getString("Id");enName=row.getString("Name");}rebuildWidgets();}))).bounds(width/2-150,y,245,20).build());
            addRenderableWidget(Button.builder(Component.literal("Clear"),b->{if(co){coId="";coName="None";}else{enId="";enName="None";}rebuildWidgets();}).bounds(width/2+100,y,50,20).build());
        }
        @Override protected void init(){var name=new EditBox(font,width/2-150,55,300,20,Component.literal("Faction name"));name.setMaxLength(48);name.setValue(factionName);name.setHint(Component.literal("Faction name"));name.setResponder(v->factionName=v);addRenderableWidget(name);roleButton(true,85);roleButton(false,115);
            addRenderableWidget(Button.builder(Component.literal("Create"),b->PublicFactionNetwork.send("create","",factionName,coId+"|"+enId,"trades",0)).bounds(width/2-105,150,100,20).build());addRenderableWidget(Button.builder(Component.literal("Cancel"),b->onClose()).bounds(width/2+5,150,100,20).build());}
        @Override public void render(GuiGraphics g,int x,int y,float p){renderBackground(g);g.drawCenteredString(font,title,width/2,15,0xFFFFFF);g.drawCenteredString(font,"Leader: "+minecraft.player.getGameProfile().getName(),width/2,35,0xFFFFFF);g.drawCenteredString(font,font.plainSubstrByWidth(message,width-16),width/2,180,0xFFFF88);super.render(g,x,y,p);}
        @Override public void onClose(){minecraft.setScreen(parent);}
        @Override public boolean isPauseScreen(){return false;}
    }
}
