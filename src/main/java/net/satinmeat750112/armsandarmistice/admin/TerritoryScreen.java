package net.satinmeat750112.armsandarmistice.admin;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.Component;
/** Both operator and leader menus use the same server-validated claim controls. */
public final class TerritoryScreen extends Screen {
    private final Screen parent;private final String faction;private int page,ticks;private boolean requested;
    public TerritoryScreen(Screen parent,String faction){super(Component.literal("Faction Territories"));this.parent=parent;this.faction=faction;PublicFactionNetwork.state=new net.minecraft.nbt.CompoundTag();}
    private void send(String action,String id,String value){PublicFactionNetwork.send(action,faction,id,value,"territories",page);}
    public void refresh(){page=PublicFactionNetwork.state.getInt("Page");rebuildWidgets();}
    private void button(String label,int x,int y,int w,Runnable action){addRenderableWidget(Button.builder(Component.literal(label),b->action.run()).bounds(x,y,w,20).build());}
    @Override protected void init(){int x=width/2-160;var s=PublicFactionNetwork.state;boolean manage=s.getBoolean("Manage");
        if(manage)button("Get border tools / select faction",x,30,320,()->send("claim_tools","",""));
        var rows=s.getList("Rows",10);for(int i=0;i<rows.size();i++){var row=rows.getCompound(i);String id=row.getString("Id");int y=57+i*40;
            var b=addRenderableWidget(Button.builder(Component.literal(font.plainSubstrByWidth(row.getString("Text"),310)),ignored->{}).bounds(x,y,320,18).build());b.setTooltip(Tooltip.create(Component.literal(row.getString("Detail"))));
            if(manage){button(row.getBoolean("Enabled")?"Protected: ON":"Protected: OFF",x,y+19,100,()->minecraft.setScreen(new ConfirmScreen(yes->{minecraft.setScreen(this);if(yes)send("claim_toggle",id,"");},Component.literal("Change territory protection?"),Component.literal("Turning OFF allows everyone and mobs; also affects nested territories."))));
                button("Rename",x+105,y+19,65,()->minecraft.setScreen(new Rename(this,id,row.getString("Name"))));button("Remove",x+175,y+19,65,()->minecraft.setScreen(new ConfirmScreen(yes->{minecraft.setScreen(this);if(yes)send("claim_remove",id,"");},Component.literal("Release territory claim?"),Component.literal("Remove nested claims first. Border blocks remain unclaimed."))));var transfer=addRenderableWidget(Button.builder(Component.literal("Transfer"),ignored->selectTransfer(id)).bounds(x+245,y+19,75,20).build());transfer.active=row.getBoolean("Inside");transfer.setTooltip(Tooltip.create(Component.literal("Stand inside this ring, then select a player whose faction will receive it.")));}
        }
        button("<",x,height-25,35,()->{page=Math.max(0,page-1);send("refresh","","");});button(">",x+40,height-25,35,()->{page=Math.min(Math.max(0,s.getInt("Pages")-1),page+1);send("refresh","","");});button("Back",x+225,height-25,95,()->onClose());
        if(!requested){requested=true;send("refresh","","");}
    }
    @Override public void tick(){if(++ticks%100==0)send("refresh","","");}
    @Override public void render(GuiGraphics g,int mx,int my,float p){renderBackground(g);g.drawCenteredString(font,title,width/2,10,0xFFFFFF);g.drawCenteredString(font,font.plainSubstrByWidth(PublicFactionNetwork.state.getString("Message"),width-12),width/2,height-39,0xFFFF88);super.render(g,mx,my,p);}
    @Override public void onClose(){minecraft.setScreen(parent);if(parent instanceof PublicFactionScreen screen)screen.restoreView();}
    @Override public boolean isPauseScreen(){return false;}
    public static void openTransfer(net.minecraft.nbt.CompoundTag tag) {
        var mc=net.minecraft.client.Minecraft.getInstance();var screen=new TerritoryScreen(new PublicFactionScreen(),tag.getString("Faction"));
        mc.setScreen(screen);screen.selectTransfer(tag.getString("Claim"));
    }
    private void selectTransfer(String id) {
        minecraft.setScreen(new FactionPlayerSelectScreen(this,"Transfer territory: select a player",faction,"transfer",row->{
            String destination=row.getString("Id")+"|"+row.getString("Faction");
            minecraft.setScreen(new ConfirmScreen(yes->{minecraft.setScreen(this);if(yes)send("claim_transfer",id,destination);},Component.literal("Transfer to "+row.getString("Name")+"'s faction?"),Component.literal(row.getString("FactionName")+" receives this ring and its nested claims. You must remain inside.")));
        }));
    }
    private static final class Rename extends Screen {
        private final TerritoryScreen parent;private final String id,name;
        Rename(TerritoryScreen parent,String id,String name){super(Component.literal("Rename territory"));this.parent=parent;this.id=id;this.name=name;}
        @Override protected void init(){var field=new EditBox(font,width/2-150,60,300,20,title);field.setMaxLength(48);field.setValue(name);addRenderableWidget(field);setInitialFocus(field);addRenderableWidget(Button.builder(Component.literal("Apply"),b->{minecraft.setScreen(parent);parent.send("claim_rename",id,field.getValue());}).bounds(width/2-105,90,100,20).build());addRenderableWidget(Button.builder(Component.literal("Cancel"),b->onClose()).bounds(width/2+5,90,100,20).build());}
        @Override public void render(GuiGraphics g,int x,int y,float p){renderBackground(g);g.drawCenteredString(font,title,width/2,25,0xFFFFFF);super.render(g,x,y,p);}
        @Override public void onClose(){minecraft.setScreen(parent);}
        @Override public boolean isPauseScreen(){return false;}
    }
}
